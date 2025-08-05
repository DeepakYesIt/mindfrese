package com.mindfreeze.app.base

import android.content.Context
import android.content.SharedPreferences
import com.mindfreeze.app.massage.ErrorMassage

class SessionManagement(var context: Context) {

    private var editor: SharedPreferences.Editor? = null
    private var pref: SharedPreferences? = null

    init {
        pref = context.getSharedPreferences(ErrorMassage.PREFERENCES, Context.MODE_PRIVATE)
        editor = pref?.edit()

    }


    fun setAuthToken(isFirstTime: String?) {
        editor?.putString(ErrorMassage.Token, isFirstTime)
        editor?.commit()
    }

    fun setProfileStatus(isFirstTime: Boolean) {
        editor?.putBoolean(ErrorMassage.PROFILESTATUS, isFirstTime)
        editor?.commit()
    }


    fun setLoginType(data: String) {
        editor?.putString(ErrorMassage.LOGINTYPE, data)
        editor?.commit()
    }

    fun getLoginType(): String? {
        return pref?.getString(ErrorMassage.LOGINTYPE, "email")
    }

    fun getAuthToken(): String? {
        return pref?.getString(ErrorMassage.Token, "")
    }


    fun getHasLogined(): Boolean {
        return pref!!.getBoolean(ErrorMassage.hasLogined, false)
    }

    fun getProfileStatus(): Boolean {
        return pref!!.getBoolean(ErrorMassage.PROFILESTATUS, false)
    }

    fun setHasLogined(value: Boolean) {
        editor?.putBoolean(ErrorMassage.hasLogined, value)
        editor?.commit()
    }

    fun logOut(){
        editor?.clear()
        editor?.commit()
    }


}