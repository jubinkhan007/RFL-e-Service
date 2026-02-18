package com.prangroup.mis.rele_service.splash

import android.app.Activity
import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
//import com.prangroup.mis.rele_service.BuildConfig
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.common.Utils
import com.prangroup.mis.rele_service.login.LoginActivity
import com.prgmis.libservice.utils.Status
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private val splashVM by lazy { ViewModelProvider(this)[SplashVM::class.java] }
    //private val appVersionCode: Int = BuildConfig.VERSION_CODE
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_main)
        //observerData()
        //splashVM.checkAppVersion()
        startActivity(Intent(this@MainActivity, LoginActivity::class.java))
        finish()
    }

    /*private fun observerData() {
        lifecycleScope.launch {
            splashVM.mAppVersionsResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        if (it.data != null) {
                            try {
                                if (it.data!!.appVersions.isNotEmpty()) {
                                    if (it.data!!.appVersions[1].isMaintain.toInt() == 0) {
                                        if (it.data!!.appVersions[1].code.toInt() <= appVersionCode) {
                                            startActivity(
                                                Intent(
                                                    this@MainActivity, LoginActivity::class.java
                                                )
                                            )
                                            finish()
                                        }
                                        else {
                                            val versions =
                                                getVersions(it.data!!.appVersions[1].versions)
                                            if (versions.isNotEmpty()) {
                                                var isCancelable = false
                                                for (version in versions) {
                                                    if (version == appVersionCode) {
                                                        isCancelable = true
                                                        break
                                                    }
                                                }
                                                dialogUpdateMessage(
                                                    this@MainActivity,
                                                    getString(R.string.update_app),
                                                    getString(R.string.new_version_available),
                                                    updateLink = it.data!!.appVersions[1].updateLink,
                                                    isCancelable = isCancelable
                                                )
                                            } else {
                                                dialogUpdateMessage(
                                                    this@MainActivity,
                                                    getString(R.string.update_app),
                                                    getString(R.string.new_version_available),
                                                    updateLink = it.data!!.appVersions[1].updateLink
                                                )
                                            }
                                        }

                                    } else {
                                        dialogUpdateMessage(
                                            this@MainActivity,
                                            getString(R.string.maintain_app),
                                            getString(R.string.maintain_state),
                                            isMaintain = true
                                        )
                                    }
                                }
                            } catch (e: Exception) {
                                Utils.customSnackBar(
                                    this@MainActivity,
                                    getString(R.string.data_not_found),
                                    R.color.error_color,
                                    0
                                )
                            }

                        }
                        else {
                            Utils.customSnackBar(
                                this@MainActivity,
                                getString(R.string.server_error),
                                R.color.error_color,
                                0
                            )
                        }
                    }

                    Status.LOADING -> {

                    }

                    Status.ERROR -> {
                        Utils.customSnackBar(
                            this@MainActivity,
                            getString(R.string.network_error),
                            R.color.error_color,
                            0
                        )
                        //Log.i("TAG", "observerData: $it")
                    }

                    Status.EMPTY -> {
                    }
                }
            }
        }
    }*/

    private fun getVersions(data: String): List<Int> {
        val intList: List<Int> = if (data.trim('[', ']').isNotEmpty()) {
            data.trim('[', ']').split(',').map { it.trim().toInt() }
        } else {
            return emptyList()
        }
        return intList
    }

    /**
     * UPDATE DIALOG*/
    private fun dialogUpdateMessage(
        activity: Activity?,
        title: String?,
        message: String?,
        isCancelable: Boolean = false,
        isMaintain: Boolean = false,
        updateLink: String? = null
    ) {
        if (!isMaintain) {
            //MaterialAlertDialogBuilder(activity!!, R.style.AlertDialogTheme)
            MaterialAlertDialogBuilder(activity!!)
                .setTitle(title)
                .setMessage(message)
                .setCancelable(isCancelable).setPositiveButton(
                    "UPDATE"
                ) { _: DialogInterface?, _: Int ->
                    if (updateLink != null) {
                        updateLink(updateLink)
                        finish()
                    }
                }.setNegativeButton(
                    if (isCancelable) "LATER" else "EXIT"
                ) { _: DialogInterface?, _: Int ->
                    if (isCancelable) {
                        startActivity(
                            Intent(
                                this@MainActivity, LoginActivity::class.java
                            )
                        )
                        finish()
                    } else finish()
                }.show()
        } else {
            MaterialAlertDialogBuilder(activity!!).setTitle(title).setMessage(message)
                .setCancelable(isCancelable).setNegativeButton(
                    "EXIT"
                ) { _: DialogInterface?, _: Int -> finish() }.show()
        }
    }


    private fun updateLink(updateLink: String?) {
        if (updateLink != null && updateLink != "") {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(updateLink))
            startActivity(browserIntent)
        }
    }

}