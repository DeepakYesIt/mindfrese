package com.mindfreeze.app.base

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.Application
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.ConnectivityManager
import android.net.NetworkInfo
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.installations.FirebaseInstallations
import com.google.firebase.messaging.FirebaseMessaging
import com.mindfreeze.app.R
import com.mindfreeze.app.activity.AuthActivity
import dagger.hilt.android.HiltAndroidApp


@HiltAndroidApp
class BaseApplication : Application() {

    companion object {
        @Volatile
        var instance: BaseApplication? = null

        private var dialog: Dialog? = null


        fun getAppContext(): Context {
            return instance?.applicationContext
                ?: throw IllegalStateException("Application instance is null")
        }

        fun isOnline(context: Context?): Boolean {
            if (context != null) {
                val connectivity =
                    context.getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
                if (connectivity != null) {
                    val info = connectivity.allNetworkInfo
                    if (info != null) for (i in info.indices) if (info[i].state == NetworkInfo.State.CONNECTED) {
                        return true
                    }
                }
            }
            return false
        }

        fun alertDialog(context: Context, msg: String?, error: String?, finish: Boolean) {
            val inflator = LayoutInflater.from(context)
            val dialogView: View = inflator.inflate(R.layout.alert_dialog_error, null)
            val alert = AlertDialog.Builder(context).create()
            alert.setCancelable(false)
            alert.setView(dialogView)

            alert.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

            val tvSubTitle = dialogView.findViewById<TextView>(R.id.tvSubTitle)
            if (!TextUtils.isEmpty(msg)) {
                tvSubTitle.visibility = View.VISIBLE
                tvSubTitle.text = msg
            } else {
                tvSubTitle.visibility = View.GONE
            }

            val tvMessage = dialogView.findViewById<TextView>(R.id.tvMessage)
            tvMessage.text = error

            val tvOk = dialogView.findViewById<TextView>(R.id.tvOk)
            tvOk.setOnClickListener {
                if (finish) {
                    SessionManagement(context).logOut()
                    val intent= Intent(context, AuthActivity::class.java)
                    context.startActivity(intent)
                }
                if (alert != null && alert.isShowing) {
                    alert.dismiss()
                }
            }

            alert!!.show()
        }

        fun showLoader(context: Context?) {
            dialog?.dismiss()
            dialog = Dialog(context!!, R.style.CustomDialog)
            dialog?.setContentView(R.layout.my_progess)
            dialog?.setCancelable(false)
            dialog?.window?.setDimAmount(0f)
            dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog?.show()
        }

        fun dismissMe() {
            dialog?.dismiss()
        }


    }

    @SuppressLint("RestrictedApi")
    override fun onCreate() {
        super.onCreate()
        instance = this
        FirebaseApp.initializeApp(this)
        FirebaseMessaging.getInstance().isAutoInitEnabled = true
        FirebaseInstallations.getInstance().id
            .addOnCompleteListener { task: Task<String> ->
                if (!task.isSuccessful) {
                    Log.w("FIS", "getId failed", task.exception)
                    return@addOnCompleteListener
                }
                Log.d("FIS", "Installation ID: " + task.result)
            }

    }



}
