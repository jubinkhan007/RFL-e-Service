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
import com.prangroup.mis.rele_service.BuildConfig
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.common.Utils
import com.prangroup.mis.rele_service.login.LoginActivity
import com.prgmis.libservice.utils.Status
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private val splashVM by lazy { ViewModelProvider(this)[SplashVM::class.java] }
    private val appVersionCode: Int = BuildConfig.VERSION_CODE
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_main)
        observerData()
        splashVM.checkAppVersion(appVersionCode.toString())
    }

    private fun observerData() {
        lifecycleScope.launch {
            splashVM.mStatusResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        if (it.data != null) {
                            if (it.data!!.status) {
                                startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                                finish()
                            } else {
                                dialogUpdateMessage(
                                    this@MainActivity,
                                    getString(R.string.update_app),
                                    getString(R.string.new_version_available),
                                    updateLink = it.data!!.message
                                )
                            }

                        } else {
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
            MaterialAlertDialogBuilder(activity!!).setTitle(title).setMessage(message)
                .setCancelable(isCancelable).setPositiveButton(
                    "UPDATE"
                ) { _: DialogInterface?, _: Int ->
                    if (updateLink != null) {
                        updateLink(updateLink)
                        finish()
                    }
                }.setNegativeButton(
                    "EXIT"
                ) { _: DialogInterface?, _: Int -> finish() }.show()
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