package com.prangroup.mis.rele_service.common

import android.app.Activity
import android.app.DatePickerDialog
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import android.widget.ViewFlipper
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import com.google.gson.Gson
import com.prangroup.mis.rele_service.R
import com.prgmis.libservice.models.DepotResponse
import com.prgmis.libservice.models.UserResponse
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale


class Utils {
    companion object {

        fun hideKeyboard(activity: Activity) {
            // Check if no view has focus:
            val view = activity.currentFocus
            if (view != null) {
                val imm =
                    activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(view.windowToken, 0)
            }
        }

        fun nextAnimation(view: ViewFlipper, activity: Activity) {
            view.setInAnimation(
                activity, R.anim.slide_left
            )
            view.setOutAnimation(
                activity, R.anim.slide_right
            )
        }

        fun previousAnimation(view: ViewFlipper, activity: Activity) {
            view.setInAnimation(
                activity, R.anim.slide_right
            )
            view.setOutAnimation(
                activity, R.anim.slide_left
            )
        }

        fun oTs(user: UserResponse): String {
            val gson = Gson()
            return gson.toJson(user)
        }

        fun sTo(string: String): UserResponse {
            val gson = Gson()
            return gson.fromJson(string, UserResponse::class.java)
        }

        fun oTsDepot(depotResponse: DepotResponse): String {
            val gson = Gson()
            return gson.toJson(depotResponse)
        }

        fun sToDepot(string: String): DepotResponse {
            val gson = Gson()
            return gson.fromJson(string, DepotResponse::class.java)
        }

        fun customSnackBar(activity: Activity, message: String, colorCode: Int, lengthCode: Int) {
            val snackBar = Snackbar.make(
                activity.findViewById(android.R.id.content), message, lengthCode
            )
            val view: View = snackBar.view
            view.setBackgroundColor(ContextCompat.getColor(activity, colorCode))
            snackBar.setActionTextColor(Color.BLACK)
            snackBar.setTextColor(Color.BLACK)
            snackBar.setAction("ok") {
                snackBar.dismiss()
            }
            snackBar.show()
        }

        fun tilValidation(
            activity: Activity, til1: TextInputLayout, til2: TextInputLayout
        ): Pair<Boolean, String> {
            return if (TextUtils.isEmpty(til1.editText!!.text.toString())) {
                til1.error = activity.getString(R.string.required)
                Pair(true, activity.getString(R.string.required))
            } else {
                if (TextUtils.isEmpty(til2.editText!!.text.toString())) {
                    til1.isErrorEnabled = false
                    til2.isErrorEnabled = false
                    til2.error = activity.getString(R.string.required)
                    Pair(true, activity.getString(R.string.required))
                } else {
                    til2.isErrorEnabled = false
                    Pair(false, "")
                }
            }
        }

        fun showErrorContainer(
            isEmpty: Boolean = false,
            isError: Boolean = false,
            hasList: Boolean = true,
            cl: ConstraintLayout,
            clMain: ConstraintLayout,
            tv: TextView,
            errorMessage: String = ""
        ) {
            when {
                isEmpty -> {
                    cl.visibility = View.VISIBLE
                    clMain.visibility = View.INVISIBLE
                    tv.text = errorMessage
                }

                isError -> {
                    cl.visibility = View.VISIBLE
                    clMain.visibility = View.INVISIBLE
                    tv.text = errorMessage
                }

                hasList -> {
                    cl.visibility = View.GONE
                    clMain.visibility = View.VISIBLE
                }
            }
        }

        fun datePickerDialog(
            activity: Activity,
            tv: TextView? = null,
            edtText: EditText? = null,
            pastDate: Long = 0,
            okClickEvent: (() -> Unit)
        ) {
            val calendar = Calendar.getInstance()
            val mYear = calendar[Calendar.YEAR]
            val mMonth = calendar[Calendar.MONTH]
            val mDay = calendar[Calendar.DAY_OF_MONTH]

            val datePickerDialog = DatePickerDialog(activity, { _, year, monthOfYear, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, monthOfYear)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                val format = "yyyy-MM-dd"
                val sdf = SimpleDateFormat(format, Locale.US)
                // set value
                tv?.text = sdf.format(calendar.time)
                edtText?.setText(sdf.format(calendar.time))
                // set ok click event
                okClickEvent()

            }, mYear, mMonth, mDay)
            datePickerDialog.datePicker.maxDate = System.currentTimeMillis()
            // if past date given
            if (pastDate > 0) datePickerDialog.datePicker.minDate = pastDate
            datePickerDialog.show()
        }

        @JvmStatic
        fun getDecimalFormattedValueTwoDigit(value: Double): String? {
            return DecimalFormat("0.##").format(value)
        }

        fun compareDate(
            date1: String = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(
                Date()
            ), date2: String
        ): Long {
            try {
                val output = SimpleDateFormat(
                    "MM/dd/yyyy", Locale.getDefault()
                ).format(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(date2))
                // creating a date format
                val sdf = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())

                // converting the dates from string to date format
                val mDate1 = sdf.parse(date1)
                val mDate2 = sdf.parse(output)
                //Log.i("TAG", "compareDate: date1:${date1} date2:${date2}")
                // Finding the absolute difference between
                // the two dates.time (in milli seconds)
                val mDifference = kotlin.math.abs(mDate1!!.time - mDate2!!.time)
                // Converting milli seconds to dates
                return mDifference / (24 * 60 * 60 * 1000)
            } catch (e: Exception) {
                return 0
            }
        }

        fun calculateWarrantyMonth(
            salesDate: String,
            complainDate: String,
        ): Pair<Boolean, Int> {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val startDate = sdf.parse(salesDate)
            val endDate = sdf.parse(complainDate)

            val startCal = Calendar.getInstance()
            val endCal = Calendar.getInstance()
            startCal.time = startDate
            endCal.time = endDate
            var monthBetween = 0
            var yearDiff = endCal.get(Calendar.YEAR) - startCal.get(Calendar.YEAR)
            var monthDiff = endCal.get(Calendar.MONTH) - startCal.get(Calendar.MONTH)
            //Log.i("TAG", "onClick: $yearDiff $monthDiff")
            if (startDate.time <= endDate.time) {
                monthBetween = yearDiff * 12 + monthDiff
                if (startCal.get(Calendar.DAY_OF_MONTH) > endCal.get(Calendar.DAY_OF_MONTH)) {
                    monthBetween--
                }
                return Pair(true, monthBetween)
            }
            return Pair(false, monthBetween)
        }

        fun customerCall(activity: Activity, phoneNumber: String) {
            try {
                val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:$phoneNumber")
                }
                activity.startActivity(dialIntent)
            } catch (ex: ActivityNotFoundException) {
                Toast.makeText(activity, "${ex.message}", Toast.LENGTH_SHORT).show()
            }
        }

        fun copyText(context: Context, text: String) {
            val clipboard =
                context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            val clip = ClipData.newPlainText("Copied", text)
            clipboard.setPrimaryClip(clip)
        }

        fun getOrgCode(checkedItem: Int): String {
            // THA 8
            // RAC 7
            // 2 = unsolved 1 = solved
            // RMIL 0
            // 1 = unsolved 5 = solved
            return if (checkedItem == 0) "8" else if (checkedItem == 1) "7" else "0"
        }

    }

}