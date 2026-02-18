package com.prangroup.mis.rele_service.common

import android.app.Activity
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import com.prangroup.mis.rele_service.common.Constant.MY_SP


class SP constructor(activity: Activity) {

    private var sp: SharedPreferences = activity.getSharedPreferences(MY_SP, MODE_PRIVATE)
    private var mEdit: SharedPreferences.Editor = sp.edit()

    fun saveIntValue(key: String, value: Int) {
        if (!sp.contains(key))
            mEdit.putInt(key, value)
        else {
            mEdit.remove(key)
            mEdit.putInt(key, value)
        }
        mEdit.commit()
    }

    fun saveStringValue(key: String, value: String) {
        if (!sp.contains(key))
            mEdit.putString(key, value)
        else {
            mEdit.remove(key)
            mEdit.putString(key, value)
        }
        mEdit.commit()
    }

    fun saveBooleanValue(key: String, value: Boolean) {
        if (!sp.contains(key))
            mEdit.putBoolean(key, value)
        else {
            mEdit.remove(key)
            mEdit.putBoolean(key, value)
        }
        mEdit.commit()
    }

    fun removeData(key: String?) {
        if (sp.contains(key)) {
            mEdit.remove(key).apply()
        }
    }

    fun getStringData(key: String): String {
        if (sp.contains(key)) {
            return sp.getString(key, "").toString()
        }
        return ""
    }

    fun getBooleanData(key: String): Boolean {
        if (sp.contains(key)) {
            return sp.getBoolean(key, false)
        }
        return false
    }

    fun getIntData(key: String): Int {
        if (sp.contains(key)) {
            return sp.getInt(key, -1)
        }
        return -1
    }

    fun cleanSP() {
        sp.edit().clear().apply()
    }

}