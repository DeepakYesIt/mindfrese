package com.mindfreeze.app.fragment.authfragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.mindfreeze.app.R
import com.mindfreeze.app.activity.AuthActivity
import com.mindfreeze.app.apiresponsemodel.loginmodel.LoginModel
import com.mindfreeze.app.base.BaseApplication
import com.mindfreeze.app.base.SessionManagement
import com.mindfreeze.app.databinding.FragmentNewPasswordBinding
import com.mindfreeze.app.di.NetworkResult
import com.mindfreeze.app.massage.ErrorMassage
import com.mindfreeze.app.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class NewPasswordFragment : Fragment() {

    private lateinit var binding: FragmentNewPasswordBinding
    private lateinit var viewModel: LoginViewModel
    private var emailOrPhone:String=""
    private var password:String=""
    private var status:String=""
    private lateinit var session: SessionManagement

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentNewPasswordBinding.inflate(inflater, container, false)
        session=SessionManagement(requireContext())
        viewModel = ViewModelProvider(this)[LoginViewModel::class.java]
        emailOrPhone=arguments?.getString("emailOrPhone")?: "0"
        password=arguments?.getString("password")?: ""
        status=arguments?.getString("status")?: ""

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        if (!password.equals("",true)){
           binding.edtPassword.setText(password)
           binding.edtRePassword.setText(password)
        }

        binding.imgBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnSubmit.setOnClickListener {
            if (BaseApplication.isOnline(requireContext())){
                if (isValidation()){
                    resetPassword()
                }
            }else{
                alertError( null, ErrorMassage.netWork, false)
            }
        }

        binding.imgRefresh.setOnClickListener {
            if (BaseApplication.isOnline(requireContext())){
                forgotApi()
            }else{
                alertError( null, ErrorMassage.netWork, false)
            }
        }

    }

    private fun forgotApi() {
        BaseApplication.showLoader(requireContext())
        lifecycleScope.launch {
            val resultData = viewModel.forgotRequest(
                emailOrPhone)
            resultData.collect { result ->
                BaseApplication.dismissMe()
                when (result) {
                    is NetworkResult.Success -> {
                        val data = result.data
                        data?.let {
                            logicData(it,"resend")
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

    private fun alertError(msg:String?,error:String?,status:Boolean){
        BaseApplication.alertDialog(requireContext(), msg,error, status)
    }


    private fun resetPassword(){
        BaseApplication.showLoader(requireContext())
        lifecycleScope.launch {
            val resultData = viewModel.resetPasswordRequest(emailOrPhone,
                binding.edtOTP.text.toString(),binding.edtPassword.text.toString(),binding.edtRePassword.text.toString())
            resultData.collect { result ->
                BaseApplication.dismissMe()
                when (result) {
                    is NetworkResult.Success -> {
                        val data = result.data
                        data?.let {
                            logicData(it, "submit")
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

    private fun logicData(data : LoginModel, type:String) {
        try {
            if (data.status && data.code ==200){
                Toast.makeText(requireContext(),data.message,Toast.LENGTH_SHORT).show()
                if (type.equals("submit",true)){
                    if (status.equals("profile",true)){
                        session.logOut()
                        val intent= Intent(requireContext(), AuthActivity::class.java)
                        startActivity(intent)
                        requireActivity().finish()
                    }else{
                        findNavController().navigate(R.id.loginSignUpFragment)
                    }
                }
                if (type.equals("resend",true)){
                    binding.edtOTP.text.clear()
                }
            }else{
                alertError(null,data.message,false)
            }
        }catch (e:Exception){
            alertError(null,e.message.toString(),false)
        }
    }



    private fun isValidation() : Boolean{
        if (binding.edtOTP.text.toString().trim().isEmpty()) {
            Toast.makeText(requireContext(),ErrorMassage.otp,Toast.LENGTH_SHORT).show()
            return false
        } else if (binding.edtPassword.text.toString().trim().isEmpty()) {
            Toast.makeText(requireContext(),ErrorMassage.passNew,Toast.LENGTH_SHORT).show()
            return false
        } else if (binding.edtRePassword.text.toString().trim().isEmpty()) {
            Toast.makeText(requireContext(),ErrorMassage.passReNew,Toast.LENGTH_SHORT).show()
            return false
        } else if (!binding.edtRePassword.text.toString().equals(binding.edtPassword.text.toString(),true)) {
            Toast.makeText(requireContext(),ErrorMassage.passNotMatch,Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

}