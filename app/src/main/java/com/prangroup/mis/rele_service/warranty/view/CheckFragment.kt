package com.prangroup.mis.rele_service.warranty.view

import android.os.Bundle
import android.text.TextUtils
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanIntentResult
import com.journeyapps.barcodescanner.ScanOptions
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.common.Constant
import com.prangroup.mis.rele_service.common.SP
import com.prangroup.mis.rele_service.common.Utils.Companion.getOrgCode
import com.prangroup.mis.rele_service.common.Utils.Companion.hideKeyboard
import com.prangroup.mis.rele_service.common.fromHtml
import com.prangroup.mis.rele_service.databinding.FragmentCheckBinding
import com.prangroup.mis.rele_service.warranty.WarrantyVM
import com.prgmis.libservice.models.ItemInfo
import com.prgmis.libservice.utils.Status
import kotlinx.coroutines.launch

class CheckFragment : Fragment() {
    private var _binding: FragmentCheckBinding? = null
    private val binding get() = _binding!!

    private val warrantyVM: WarrantyVM by activityViewModels()

    private val sp by lazy { SP(requireActivity()) }
    private val checkedItem by lazy { sp.getIntData(Constant.SP_ORG_SELECTION_SHOWCASE_COUNT) }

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
        _binding = FragmentCheckBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setToolbarTitle()
        observeData()
        // click event
        binding.scanner.ibSearch.setOnClickListener {
            if (!TextUtils.isEmpty(binding.scanner.tilBarCode.editText!!.text.toString())) {
                binding.scanner.tilBarCode.isErrorEnabled = false
                checkWarranty(binding.scanner.tilBarCode.editText!!.text.toString())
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
        // enter click event
        binding.scanner.tilBarCode.editText!!.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                if (!TextUtils.isEmpty(binding.scanner.tilBarCode.editText!!.text.toString())) {
                    checkWarranty(binding.scanner.tilBarCode.editText!!.text.toString())
                    hideKeyboard(requireActivity())
                }
            }
            false
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        warrantyVM.resetWarrantyItemResponseSF()
    }

    private fun setToolbarTitle() {
        warrantyVM.setToolbarTitle("${getString(R.string.warranty)} ${getString(R.string.check)}")
        // set barcode focus
        binding.scanner.tilBarCode.requestFocus()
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

    private fun observeData() {
        lifecycleScope.launch {
            warrantyVM.mWarrantyItemResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        shPB(false)
                        try {
                            if (it.data != null) {
                                if (it.data!!.errorStatus.status) setData(
                                    isEmpty = false,
                                    itemInfo = it.data!!.itemInfo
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
    }

    private fun checkWarranty(barcode: String) {
        warrantyVM.checkWarranty(barcode.trim(), getOrgCode(checkedItem))
        // clear barcode field
        binding.scanner.tilBarCode.editText!!.setText("")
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
                    // get dates
                    val productionDate = if (itemInfo.productionDate != null)
                        itemInfo.productionDate!!.replace("T00:00:00", "") else "null"
                    val salesDate = if (itemInfo.salesDate != null)
                        itemInfo.salesDate!!.replace("T00:00:00", "") else "null"
                    val warrantyDate = if (itemInfo.warrantyDate != null)
                        itemInfo.warrantyDate!!.replace("T00:00:00", "") else "null"
                    val ocSendDate = try {
                        if (itemInfo.warrantyDate != null)
                            itemInfo.ocSendDate!!.split("T")[0] else "null"
                    } catch (e: Exception) {
                        "null"
                    }
                    binding.tvProductInfoDetail.text = getString(
                        R.string.product_detail,
                        itemInfo.barcode,
                        itemInfo.brandName,
                        itemInfo.modelName,
                        itemInfo.salesCode,
                        itemInfo.color,
                        itemInfo.grade,
                        itemInfo.weight,
                        itemInfo.specification
                    ).fromHtml()
                    binding.tvDateDetail.text = getString(
                        R.string.date_detail, productionDate, ocSendDate, salesDate, warrantyDate
                    ).fromHtml()
                    binding.tvCustomerDetail.text = getString(
                        R.string.dl_customer_detail,
                        itemInfo.customerName,
                        itemInfo.customerMobileNo,
                        itemInfo.customerAddress
                    ).fromHtml()
                }
            }
        } else {
            binding.tvProductInfoDetail.text = ""
            binding.tvDateDetail.text = ""
            binding.tvCustomerDetail.text = ""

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


}