package com.mindfreeze.app.fragment.authfragment

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.DisplayMetrics
import android.util.Log
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.firebase.messaging.FirebaseMessaging
import com.mindfreeze.app.R
import com.mindfreeze.app.apiresponsemodel.loginmodel.LoginModel
import com.mindfreeze.app.base.BaseApplication
import com.mindfreeze.app.base.SessionManagement
import com.mindfreeze.app.databinding.FragmentLoginSignUpBinding
import com.mindfreeze.app.di.NetworkResult
import com.mindfreeze.app.massage.ErrorMassage
import com.mindfreeze.app.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint
import `in`.aabhasjindal.otptextview.OtpTextView
import kotlinx.coroutines.launch


@AndroidEntryPoint
class LoginSignUpFragment : Fragment() {

    private lateinit var binding: FragmentLoginSignUpBinding
    private lateinit var viewModel: LoginViewModel
    private lateinit var session: SessionManagement
    private var token: String = ""
    private var otpView: OtpTextView?=null
    private var deviceType: String = "android"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentLoginSignUpBinding.inflate(inflater, container, false)

        viewModel = ViewModelProvider(this)[LoginViewModel::class.java]
        session=SessionManagement(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        setView(true)

        backButton()

        binding.btnLogin.setOnClickListener {
            setView(true)
        }

        binding.btnRegister.setOnClickListener {
            setView(false)
        }

        binding.eventLogin.setOnClickListener {
            if (BaseApplication.isOnline(requireContext())){
                if (isValidation()){
                    if (binding.eventLogin.text.toString().equals("Login",true)){
                        loginRequest()
                    }else{
                        singUpRequest("SingUp")
                    }
                }
            }else{
                alertError(null,ErrorMassage.netWork,false)
            }
        }

        binding.txtForgotPassword.setOnClickListener {
            if (BaseApplication.isOnline(requireContext())){
                findNavController().navigate(R.id.forgotFragment)
            }else{
                alertError(null,ErrorMassage.netWork,false)
            }
        }


    }

    private fun singUpOtpVerifyRequest(otp: String, dialog: AlertDialog) {
        BaseApplication.showLoader(requireContext())
        lifecycleScope.launch {
            val resultData = viewModel.singUpOtpVerifyRequest(binding.edtEmail.text.toString(),
                binding.edtPassword.text.toString(),otp,token,deviceType)
            resultData.collect { result ->
                BaseApplication.dismissMe()
                when (result) {
                    is NetworkResult.Success -> {
                        val data = result.data
                        data?.let {
                            logicDataVerify(it,dialog)
                        }
                    }
                    is NetworkResult.Error -> {
                        val errorMessage = result.message
                        alertError(null,errorMessage,false)
                    }
                }
            }

        }
    }

    private fun logicDataVerify(data: LoginModel, dialog: AlertDialog) {
        try {
            if (data.status && data.code ==200){
                dialog.dismiss()
                moveToScreen(data)
            }else{
                alertError(null,data.message,false)
            }
        }catch (e:Exception){
            alertError(null,e.message.toString(),false)
        }
    }


    private fun singUpRequest(type:String) {
        BaseApplication.showLoader(requireContext())
        lifecycleScope.launch {
            val resultData = viewModel.singUpRequest(binding.edtEmail.text.toString())
            resultData.collect { result ->
                BaseApplication.dismissMe()
                when (result) {
                    is NetworkResult.Success -> {
                        val data = result.data
                        data?.let {
                            logicData(it,type)
                        }
                    }
                    is NetworkResult.Error -> {
                        val errorMessage = result.message
                        alertError(null,errorMessage,false)
                    }
                }
            }

        }
    }

    private fun backButton(){
        val callback: OnBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val startMain = Intent(Intent.ACTION_MAIN)
                startMain.addCategory(Intent.CATEGORY_HOME)
                startMain.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(startMain)
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
    }

    private fun loginRequest(){
        BaseApplication.showLoader(requireContext())
        lifecycleScope.launch {
            val resultData = viewModel.logInRequest(
                binding.edtEmail.text.toString(),
                binding.edtPassword.text.toString(),
                token,
                deviceType)
            resultData.collect { result ->
                BaseApplication.dismissMe()
                when (result) {
                    is NetworkResult.Success -> {
                        val data = result.data
                        data?.let {
                            logicData(it,"Login")
                        }
                    }
                    is NetworkResult.Error -> {
                        val errorMessage = result.message
                        alertError(null,errorMessage,false)
                    }
                }
            }

        }
    }

    private fun logicData(data : LoginModel,type:String) {
        try {
            otpView?.otp=""
            if (data.status && data.code ==200){
                if(binding.edtEmail.text.toString().contains("@")){
                   session.setLoginType("email")
                }else{
                    session.setLoginType("phone")
                }
                if (type.equals("Login",true)){
                    moveToScreen(data)
                }
                if (type.equals("SingUp",true)){
                    showAlert()
                }
            }else{
                alertError(null,data.message,false)
            }
        }catch (e:Exception){
            alertError(null,e.message.toString(),false)
        }
    }

    private fun moveToScreen(data: LoginModel) {
        data.data?.let {
            session.setAuthToken(it.token)
        }
        data.data?.let {
            session.setProfileStatus(it.profile_status)
        }

        session.setHasLogined(true)
        findNavController().navigate(R.id.startedFragment)

    }

    private fun alertError(msg:String?,error:String?,status:Boolean){
        BaseApplication.alertDialog(requireContext(), msg,error, status)
    }

    private fun isValidation() :Boolean{
        if (binding.edtEmail.text.toString().trim().isEmpty()) {
            Toast.makeText(requireContext(),ErrorMassage.email, Toast.LENGTH_SHORT).show()
            return false
        } else if (binding.edtPassword.text.toString().trim().isEmpty()) {
            Toast.makeText(requireContext(),ErrorMassage.passwordError, Toast.LENGTH_SHORT).show()
            return false
        } else if (!checkValidEmailOrPhone()) {
            Toast.makeText(requireContext(),ErrorMassage.emailValidation, Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun checkValidEmailOrPhone(): Boolean {
        val input = binding.edtEmail.text.toString()
        if (isValidMail(input)) {
            Patterns.EMAIL_ADDRESS.matcher(input).matches()
            return true
        } else if (isValidMobile(input)) {
            return true
        }

        return false
    }

    private fun isValidMail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun isValidMobile(phone: String): Boolean {
        return !(phone.length < 10 || !Patterns.PHONE.matcher(phone).matches())
    }

    @SuppressLint("SetTextI18n")
    private fun showAlert() {
        val builder = AlertDialog.Builder(requireContext(), R.style.CustomAlertDialog)
        val inflater = LayoutInflater.from(activity)
        // final View view = inflater.inflate(R.layout.custom_alert_dialog,null);
        val view: View = inflater.inflate(R.layout.verification_alert_dialog, null)
        val btnYes = view.findViewById<TextView>(R.id.btnYes)
        val btnNo = view.findViewById<TextView>(R.id.btnNo)
        val txtThird = view.findViewById<TextView>(R.id.txtThird)
        if (binding.edtEmail.text.toString().contains("@")) {
            txtThird.text = "to your " + "email" + " please enter below"
        } else {
            txtThird.text = "to your " + "phone" + " please enter below"
        }
        val txtResend = view.findViewById<TextView>(R.id.txtResend)
        otpView = view.findViewById(R.id.otp_view)
        builder.setView(view)
        val dialog = builder.create()
        dialog.show()
        //sendOtp();
        val displayMetrics = DisplayMetrics()
        requireActivity().windowManager.defaultDisplay.getMetrics(displayMetrics)
        val displayWidth = displayMetrics.widthPixels
        val layoutParams = WindowManager.LayoutParams()
        layoutParams.copyFrom(dialog.window!!.attributes)
        val dialogWindowWidth = (displayWidth * 0.85f).toInt()
        //  int dialogWindowHeight = (int) (displayHeight * 0.9f);
        layoutParams.width = dialogWindowWidth
        //layoutParams.height = dialogWindowHeight;
        dialog.window!!.attributes = layoutParams


        btnYes.setOnClickListener {
            if (BaseApplication.isOnline(requireContext())){
                if (otpView?.otp.toString().isEmpty()){
                    Toast.makeText(requireContext(),ErrorMassage.otp,Toast.LENGTH_SHORT).show()
                }else{
                    singUpOtpVerifyRequest(otpView?.otp.toString(),dialog)
                }
            }else{
                alertError(null,ErrorMassage.netWork,false)
            }
        }

        btnNo.setOnClickListener { dialog.dismiss() }

        txtResend.setOnClickListener {
            if (BaseApplication.isOnline(requireContext())){
                singUpRequest("Resend")
            }else{
                alertError(null,ErrorMassage.netWork,false)
            }
        }

    }

    @SuppressLint("SetTextI18n")
    private fun setView(isLogin: Boolean) {
        binding.edtEmail.text.clear()
        binding.edtPassword.text.clear()
        binding.loginView.visibility = if (isLogin) View.VISIBLE else View.GONE
        binding.registerView.visibility = if (isLogin) View.GONE else View.VISIBLE
        binding.txtForgotPassword.visibility = if (isLogin) View.VISIBLE else View.GONE
        binding.eventLogin.text = if (isLogin) "Login" else "Sign up"
        binding.btnLogin.setTextColor(Color.parseColor(if (isLogin) "#FFFFFF" else "#000000"))
        binding.btnRegister.setTextColor(Color.parseColor(if (isLogin) "#000000" else "#FFFFFF"))
    }

    private fun getFcmToken() {
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    token=task.result
                    Log.d("FCM", "FCM Token: ${task.result}")
                } else {
                    token="Fetching FCM token failed"
                    Log.e("FCM", "Fetching FCM token failed", task.exception)
                }
            }
    }

    override fun onStart() {
        super.onStart()
        getFcmToken()
    }

}