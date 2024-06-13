package com.prangroup.mis.rele_service.warranty.view

import android.os.Bundle
import android.text.TextUtils
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.gson.JsonObject
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanIntentResult
import com.journeyapps.barcodescanner.ScanOptions
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.common.Constant
import com.prangroup.mis.rele_service.common.LoadingDialog
import com.prangroup.mis.rele_service.common.SP
import com.prangroup.mis.rele_service.common.Utils.Companion.customSnackBar
import com.prangroup.mis.rele_service.common.Utils.Companion.datePickerDialog
import com.prangroup.mis.rele_service.common.Utils.Companion.getOrgCode
import com.prangroup.mis.rele_service.common.Utils.Companion.hideKeyboard
import com.prangroup.mis.rele_service.common.Utils.Companion.sTo
import com.prangroup.mis.rele_service.common.toast
import com.prangroup.mis.rele_service.databinding.FragmentRegBinding
import com.prangroup.mis.rele_service.warranty.WarrantyVM
import com.prgmis.libservice.models.ItemInfo
import com.prgmis.libservice.utils.Status
import kotlinx.coroutines.launch

class RegFragment : Fragment() {
    private var _binding: FragmentRegBinding? = null
    private val binding get() = _binding!!

    private val loadingDialog by lazy { LoadingDialog(requireActivity()) }
    private val warrantyVM: WarrantyVM by activityViewModels()
    private val sp by lazy { SP(requireActivity()) }
    private val checkedItem by lazy { sp.getIntData(Constant.SP_ORG_SELECTION_SHOWCASE_COUNT) }
    private val userResponse by lazy { sTo(sp.getStringData(Constant.SP_USER_INFO)) }

    private val barcodeLauncher: ActivityResultLauncher<ScanOptions> = registerForActivityResult(
        ScanContract()
    ) { result: ScanIntentResult ->
        if (result.contents != null) {
            binding.scanner.tilBarCode.editText!!.setText(result.contents)
            binding.scanner.ibSearch.performClick()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setToolbarTitle()
        observeData()
        // click event
        binding.tvProductInfo.setOnClickListener {
            exProductInfo(
                binding.clProductInfoContainer,
                binding.clProductInfoContainer,
                binding.tvProductInfo
            )
        }
        binding.scanner.ibSearch.setOnClickListener {
            if (!TextUtils.isEmpty(binding.scanner.tilBarCode.editText!!.text.toString())) {
                binding.scanner.tilBarCode.isErrorEnabled = false
                getRegistrationData(
                    binding.scanner.tilBarCode.editText!!.text.toString().trim(),
                    getOrgCode(checkedItem)
                )
                hideKeyboard(requireActivity())
            } else binding.scanner.tilBarCode.error = getString(R.string.required)
        }
        binding.scanner.tilBarCode.setEndIconOnClickListener {
            binding.scanner.tilBarCode.editText!!.setText("")
            barcodeLauncher.launch(scanItem())
        }
        binding.scanner.tilBarCode.setErrorIconOnClickListener {
            binding.scanner.tilBarCode.editText!!.setText("")
            barcodeLauncher.launch(scanItem())
        }
        binding.tilSalesDate.setEndIconOnClickListener {
            warrantyVM.mWarrantyItemResponseSF1.value.data?.itemInfo?.convertProductionDateIntoLong()
                ?.let { it1 ->
                    datePickerDialog(
                        activity = requireActivity(),
                        edtText = binding.tilSalesDate.editText,
                        pastDate = it1
                    ){}
                }
        }
        binding.tilSalesDate.setErrorIconOnClickListener {
            warrantyVM.mWarrantyItemResponseSF1.value.data?.itemInfo?.convertProductionDateIntoLong()
                ?.let { it1 ->
                    datePickerDialog(
                        activity = requireActivity(),
                        edtText = binding.tilSalesDate.editText,
                        pastDate = it1
                    ) {}
                }
        }
        binding.tilSalesDate.editText!!.setOnClickListener {
            warrantyVM.mWarrantyItemResponseSF1.value.data?.itemInfo?.convertProductionDateIntoLong()
                ?.let { it1 ->
                    datePickerDialog(
                        activity = requireActivity(),
                        edtText = binding.tilSalesDate.editText,
                        pastDate = it1
                    ) {}
                }
        }
        binding.btnSave.setOnClickListener {
            if (formValidation() && userResponse.users != null) {
                warrantyVM.activateWarranty(setupActivateData(), getOrgCode(checkedItem))
            }
        }
        // enter click event
        binding.scanner.tilBarCode.editText!!.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                if (!TextUtils.isEmpty(binding.scanner.tilBarCode.editText!!.text.toString())) {
                    getRegistrationData(
                        binding.scanner.tilBarCode.editText!!.text.toString().trim(),
                        getOrgCode(checkedItem)
                    )
                    hideKeyboard(requireActivity())
                }
            }
            false
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        warrantyVM.resetWarrantyItemResponseSF1()
    }

    private fun setToolbarTitle() {
        warrantyVM.setToolbarTitle("${getString(R.string.warranty)} ${getString(R.string.registration)}")
        // set barcode focus
        binding.scanner.tilBarCode.requestFocus()
    }

    private fun observeData() {
        lifecycleScope.launch {
            warrantyVM.mWarrantyItemResponseSF1.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        shPB(false)
                        try {
                            if (it.data != null) {
                                if (it.data!!.errorStatus.status) setData(
                                    isEmpty = false, itemInfo = it.data!!.itemInfo
                                )
                                else setData(
                                    isError = true,
                                    isEmpty = true,
                                    message = it.data!!.errorStatus.message
                                )
                            } else {
                                setData(isEmpty = true)
                            }
                        } catch (e: Exception) {
                            setData(
                                isError = true,
                                isEmpty = true,
                                message = getString(R.string.network_error)
                            )
                        }
                    }

                    Status.LOADING -> {
                        shPB(true)
                    }

                    Status.ERROR -> {
                        shPB(false)
                        setData(
                            isError = true,
                            isEmpty = true,
                            message = getString(R.string.network_error)
                        )
                    }

                    Status.EMPTY -> {

                    }
                }
            }
        }
        lifecycleScope.launch {
            warrantyVM.mActivateWarrantyResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        loadingDialog.dismiss()
                        try {
                            if (it.data != null) {
                                //Log.i("TAG", "observeData: ${it.data}")
                                val result: JsonObject = it.data!!
                                if (result.has("Status")) {
                                    if (result.get("Status").asBoolean) {
                                        result.get("Message").toString().replace("\"", "")
                                            .toast(requireContext())
                                        // set barcode focus and reset
                                        setData(
                                            isError = true,
                                            isEmpty = true,
                                            message = getString(R.string.scan_barcode_first)
                                        )
                                        binding.scanner.tilBarCode.requestFocus()
                                    } else {
                                        customSnackBar(
                                            requireActivity(),
                                            result.get("Message").toString().replace("\"", ""),
                                            R.color.error_color,
                                            0
                                        )
                                    }
                                } else {
                                    customSnackBar(
                                        requireActivity(),
                                        getString(R.string.no_data_available),
                                        R.color.error_color,
                                        0
                                    )
                                }
                            } else {
                                customSnackBar(
                                    requireActivity(),
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }

                        } catch (e: Exception) {
                            customSnackBar(
                                requireActivity(),
                                getString(R.string.network_error),
                                R.color.error_color,
                                0
                            )
                            //Log.i("TAG", "observeData: ${it.message}")
                        }
                    }

                    Status.LOADING -> {
                        loadingDialog.show()
                    }

                    Status.ERROR -> {
                        loadingDialog.dismiss()
                        customSnackBar(
                            requireActivity(),
                            getString(R.string.network_error),
                            R.color.error_color,
                            0
                        )
                        //Log.i("TAG", "observeData: ${it.message}")
                    }

                    Status.EMPTY -> {

                    }
                }
            }
        }
    }

    private fun getRegistrationData(barcode: String, orgCode: String) {
        warrantyVM.checkWarranty1(barcode, orgCode)
        // clear barcode field
        binding.scanner.tilBarCode.editText!!.setText("")
        binding.tilSalesDate.editText!!.setText("")
        binding.tilName.editText!!.setText("")
        binding.tilMobileNo.editText!!.setText("")
        binding.tilAddress.editText!!.setText("")
        binding.tilEmail.editText!!.setText("")
    }

    private fun scanItem(): ScanOptions {
        val options = ScanOptions()
        options.setDesiredBarcodeFormats(ScanOptions.ONE_D_CODE_TYPES)
        options.setPrompt("Scan a barcode")
        options.setCameraId(0) // Use a specific camera of the device
        options.setBeepEnabled(true)
        options.setBarcodeImageEnabled(true)
        return options
    }

    private fun exProductInfo(
        clMain: ConstraintLayout, llSubMain: ConstraintLayout, tvArrow: TextView
    ) {
        // if already expanded
        if (llSubMain.visibility == View.VISIBLE) {
            llSubMain.visibility = View.GONE
            tvArrow.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_arrow_down_24, 0)
        } else {
            TransitionManager.beginDelayedTransition(clMain, AutoTransition())
            llSubMain.visibility = View.VISIBLE
            tvArrow.setCompoundDrawablesWithIntrinsicBounds(
                0, 0, R.drawable.ic_arrow_up_24, 0
            )
        }
    }

    private fun setData(
        isError: Boolean = false, isEmpty: Boolean, message: String = "", itemInfo: ItemInfo? = null
    ) {
        if (!isError) {
            binding.clDataContainer.visibility = View.VISIBLE
            binding.clErrorContainer.clEmptyView.visibility = View.INVISIBLE

            if (isEmpty) {
                binding.clDataContainer.visibility = View.INVISIBLE
                binding.clErrorContainer.clEmptyView.visibility = View.VISIBLE
                binding.clErrorContainer.tvEmpty.text = getString(R.string.no_data_available)
            } else {
                if (itemInfo != null) {
                    var productionDate = ""
                    if (itemInfo.productionDate != null) productionDate =
                        itemInfo.productionDate!!.replace("T00:00:00", "")
                    binding.tilBarcode.editText!!.setText(itemInfo.barcode)
                    binding.tilBrandName.editText!!.setText(itemInfo.brandName)
                    binding.tilModelName.editText!!.setText(itemInfo.modelName)
                    binding.tilSalesCode.editText!!.setText(itemInfo.salesCode)
                    binding.tilGrade.editText!!.setText(itemInfo.grade)
                    binding.tilColor.editText!!.setText(itemInfo.color)
                    binding.tilSpecification.editText!!.setText(itemInfo.specification)
                    binding.tilWeight.editText!!.setText(itemInfo.weight)
                    binding.tilProductionDate.editText!!.setText(productionDate)
                }
            }
        } else {
            binding.tilBarcode.editText!!.setText("")
            binding.tilBrandName.editText!!.setText("")
            binding.tilModelName.editText!!.setText("")
            binding.tilSalesCode.editText!!.setText("")
            binding.tilGrade.editText!!.setText("")
            binding.tilColor.editText!!.setText("")
            binding.tilSpecification.editText!!.setText("")
            binding.tilWeight.editText!!.setText("")
            binding.tilProductionDate.editText!!.setText("")
            binding.tilDistId.editText!!.setText("")

            binding.clDataContainer.visibility = View.INVISIBLE
            binding.clErrorContainer.clEmptyView.visibility = View.VISIBLE
            binding.clErrorContainer.tvEmpty.text = message
        }
    }

    private fun shPB(isShowed: Boolean) {
        binding.clDataContainer.visibility = View.GONE
        binding.clErrorContainer.clEmptyView.visibility = View.VISIBLE
        if (isShowed) {
            binding.scanner.pb.visibility = View.VISIBLE
            binding.scanner.ibSearch.visibility = View.INVISIBLE
            binding.clErrorContainer.tvEmpty.text = getString(R.string.loading)
        } else {
            binding.scanner.pb.visibility = View.INVISIBLE
            binding.scanner.ibSearch.visibility = View.VISIBLE
            binding.clErrorContainer.tvEmpty.text = getString(R.string.scan_barcode_first)
        }
    }

    private fun formValidation(): Boolean {
        if (!TextUtils.isEmpty(binding.tilBarcode.editText!!.text.toString())) {
            binding.tilBarcode.isErrorEnabled = false
            if (!TextUtils.isEmpty(binding.tilSalesDate.editText!!.text.toString())) {
                binding.tilSalesDate.isErrorEnabled = false
                if (!TextUtils.isEmpty(binding.tilName.editText!!.text.toString())) {
                    binding.tilName.isErrorEnabled = false
                    if (binding.tilMobileNo.editText!!.text.toString().length == 11) {
                        binding.tilMobileNo.isErrorEnabled = false
                        if (!TextUtils.isEmpty(binding.tilAddress.editText!!.text.toString())) {
                            binding.tilAddress.isErrorEnabled = false
                            return true
                        } else {
                            binding.tilAddress.error = getString(R.string.required)
                        }
                    } else {
                        binding.tilMobileNo.error = getString(R.string.mobile_no_error)
                    }
                } else {
                    binding.tilName.error = getString(R.string.required)
                }
            } else {
                binding.tilSalesDate.error = getString(R.string.required)
            }
        } else {
            binding.tilBarcode.error = getString(R.string.required)
        }
        return false
    }

    private fun setupActivateData(): HashMap<String, String> {
        return hashMapOf(
            "Barcode" to binding.tilBarcode.editText!!.text.toString(),
            "TechStaffID" to userResponse.users!!.userId,
            "TechName" to userResponse.users!!.userName,
            "DistId" to binding.tilBarcode.editText!!.text.toString(),
            "SalesDate" to binding.tilSalesDate.editText!!.text.toString(),
            "CustomerName" to binding.tilName.editText!!.text.toString(),
            "CustomerMobileNo" to binding.tilMobileNo.editText!!.text.toString(),
            "CustomerAddress" to binding.tilAddress.editText!!.text.toString(),
            "CustomerEmail" to binding.tilEmail.editText!!.text.toString()
        )
    }

}