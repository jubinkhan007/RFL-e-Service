package com.prangroup.mis.rele_service.login

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.common.Constant.SP_ORG_SELECTION_SHOWCASE_COUNT
import com.prangroup.mis.rele_service.common.Constant.SP_REMEMBER_ME
import com.prangroup.mis.rele_service.common.Constant.SP_USER_INFO
import com.prangroup.mis.rele_service.common.SP
import com.prangroup.mis.rele_service.common.Utils.Companion.customSnackBar
import com.prangroup.mis.rele_service.common.Utils.Companion.hideKeyboard
import com.prangroup.mis.rele_service.common.Utils.Companion.oTs
import com.prangroup.mis.rele_service.common.Utils.Companion.sTo
import com.prangroup.mis.rele_service.common.Utils.Companion.tilValidation
import com.prangroup.mis.rele_service.dashboard.HomeActivity
import com.prangroup.mis.rele_service.databinding.ActivityLoginBinding
import com.prgmis.libservice.models.UserResponse
import com.prgmis.libservice.utils.Status
import kotlinx.coroutines.launch
import smartdevelop.ir.eram.showcaseviewlib.GuideView
import smartdevelop.ir.eram.showcaseviewlib.config.DismissType


class LoginActivity : AppCompatActivity(), View.OnClickListener {
    private val binding by lazy { ActivityLoginBinding.inflate(layoutInflater) }
    private val loginVM by lazy { ViewModelProvider(this)[LoginVM::class.java] }
    private val sp by lazy { SP(this) }

    private var tempPassword: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //loadLanguage(getLanguageCode(sp.getStringData(SP_SELECTED_LANGUAGE)))
        setContentView(binding.root)
        ssData(saved = false)
        observerData()
        setupSelectionBox()
        // click listener
        binding.btnLogin.setOnClickListener(this)
        binding.ibSelection.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.btn_login -> {
                val checkedItem = sp.getIntData(SP_ORG_SELECTION_SHOWCASE_COUNT)
                if (checkedItem > -1) {
                    val validation = tilValidation(this, binding.tilUsername, binding.tilPassword)
                    if (!validation.first) {
                        hideKeyboard(this)
                        loginVM.login(
                            binding.tilUsername.editText?.text.toString(),
                            binding.tilPassword.editText?.text.toString(),
                            if (checkedItem == 0) "8" else if (checkedItem == 1) "7" else "0"
                        )
                        // set temp password
                        tempPassword = binding.tilPassword.editText?.text.toString()
                    }
                    //loginVM.login("516671", "Prg@12345")
                } else {
                    showShowcase()
                }
            }

            R.id.ib_selection -> {
                dialogSelection()
            }
        }
    }

    /*private fun getLanguageCode(value: String): String {
        return if (value == "0") "bn" else "en"
    }*/

    /*private fun checkForLanguage() {
        val index = sp.getStringData(SP_SELECTED_LANGUAGE)
        if (index != null) {
            if (index.toInt() == 0) {
                binding.spinner.setSelection(0)
                sp.saveStringValue(SP_SELECTED_LANGUAGE, "1")
                loadLanguage(getLanguageCode("1"))
            } else {
                binding.spinner.setSelection(1)
                sp.saveStringValue(SP_SELECTED_LANGUAGE, "0")
                loadLanguage(getLanguageCode("0"))
            }
        }
    }*/

    private fun observerData() {
        lifecycleScope.launch {
            loginVM.mUserResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        shPB(false)
                        if (it.data != null) {
                            if (it.data!!.users != null) {
                                if (tempPassword != null) {
                                    it.data!!.users!!.password = tempPassword!!
                                }
                                ssData(it.data, true)
                                startActivity(
                                    Intent(
                                        this@LoginActivity, HomeActivity::class.java
                                    )
                                )
                                finish()

                            } else {
                                customSnackBar(
                                    this@LoginActivity,
                                    getString(R.string.unauthorized_access),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } else {
                            customSnackBar(
                                this@LoginActivity,
                                getString(R.string.server_error),
                                R.color.error_color,
                                0
                            )
                        }
                    }

                    Status.LOADING -> {
                        shPB(true)
                    }

                    Status.ERROR -> {
                        shPB(false)
                        customSnackBar(
                            this@LoginActivity,
                            getString(R.string.network_error),
                            R.color.error_color,
                            0
                        )
                        //Log.i("TAG", "observerData: $it")
                    }

                    Status.EMPTY -> {
                        shPB(false)
                    }
                }
            }
        }
    }

    /*private fun loadLanguage(languageCode: String) {
        val context = LocaleHelper.setLocale(this, languageCode)
        val resources = context.resources
        // method 2
        val config = resources.configuration
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        config.locale = locale
        resources.updateConfiguration(config, resources.displayMetrics)
        //Log.i("TAG", "loadLanguage: $languageCode")
    }*/

    @SuppressLint("SetTextI18n")
    private fun ssData(userResponse: UserResponse? = null, saved: Boolean) {
        if (!saved) {
            val rememberMe = sp.getBooleanData(SP_REMEMBER_ME)
            if (rememberMe) {
                val mUser = sTo(sp.getStringData(SP_USER_INFO))
                if (mUser.users != null) {
                    binding.tilUsername.editText!!.setText(mUser.users!!.userId)
                    binding.tilPassword.editText!!.setText(mUser.users!!.password)
                    binding.cbRememberMe.isChecked = sp.getBooleanData(SP_REMEMBER_ME)
                }
            }
        } else {
            if (userResponse != null) sp.saveStringValue(SP_USER_INFO, oTs(userResponse))

            if (binding.cbRememberMe.isChecked) sp.saveBooleanValue(SP_REMEMBER_ME, true)
            else sp.saveBooleanValue(SP_REMEMBER_ME, false)
        }
        // language value
        /*binding.tvLanguageSelection.text =
            if (sp.getStringData(SP_SELECTED_LANGUAGE) == "0") getString(R.string.bangla) else getString(
                R.string.english
            )*/
    }

    private fun shPB(isShowPB: Boolean) {
        if (isShowPB) {
            binding.pb.visibility = View.VISIBLE
            binding.btnLogin.visibility = View.INVISIBLE
        } else {
            binding.pb.visibility = View.GONE
            binding.btnLogin.visibility = View.VISIBLE
        }
    }

    private fun setupSelectionBox() {
        val list = resources.getStringArray(R.array.selection)
        val arrayAdapter = ArrayAdapter(this, R.layout.item_sp_option, list)
        binding.actSelection.setAdapter(arrayAdapter)
    }

    private fun dialogSelection() {
        var checkedItem = sp.getIntData(SP_ORG_SELECTION_SHOWCASE_COUNT)
        MaterialAlertDialogBuilder(this)
            .setTitle(resources.getString(R.string.select_from_below))
            .setNeutralButton(resources.getString(R.string.cancel)) { _, _ ->
            }
            .setPositiveButton(resources.getString(R.string.ok)) { _, _ ->
            }
            .setSingleChoiceItems(R.array.selection, checkedItem) { _, which ->
                checkedItem = which
                if (checkedItem > -1)
                    sp.saveIntValue(
                        SP_ORG_SELECTION_SHOWCASE_COUNT, checkedItem
                    )
            }
            .show()
    }

    private fun showShowcase() {
        GuideView.Builder(this@LoginActivity)
            .setTitle(getString(R.string.click_this_button))
            .setContentText(getString(R.string.before_login_please_select))
            .setDismissType(DismissType.anywhere) //optional - default DismissType.targetView
            .setTargetView(binding.ibSelection)
            .setContentTextSize(10) //optional
            .setTitleTextSize(12) //optional
            .setGuideListener {}
            .build()
            .show()
    }


}