package com.mindfreeze.app.fragment.authfragment

import android.os.Bundle
import android.util.Patterns
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.mindfreeze.app.R
import com.mindfreeze.app.apiresponsemodel.loginmodel.LoginModel
import com.mindfreeze.app.base.BaseApplication
import com.mindfreeze.app.base.SessionManagement
import com.mindfreeze.app.databinding.FragmentForgotBinding
import com.mindfreeze.app.di.NetworkResult
import com.mindfreeze.app.massage.ErrorMassage
import com.mindfreeze.app.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch



@AndroidEntryPoint
class ForgotFragment : Fragment() {

    private lateinit var binding: FragmentForgotBinding
    private lateinit var viewModel: LoginViewModel
    private lateinit var session: SessionManagement



    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentForgotBinding.inflate(inflater, container, false)

        viewModel = ViewModelProvider(this)[LoginViewModel::class.java]
        session=SessionManagement(requireContext())

        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSubmit.setOnClickListener {
            if (BaseApplication.isOnline(requireContext())){
                if (isValidation()){
                    forgotApi()
                }
            }else{
                alertError( null, ErrorMassage.netWork, false)
            }
        }
    }

    private fun forgotApi() {
        BaseApplication.showLoader(requireContext())
        lifecycleScope.launch {
            val resultData = viewModel.forgotRequest(
                binding.editForMobile.text.toString())
            resultData.collect { result ->
                BaseApplication.dismissMe()
                when (result) {
                    is NetworkResult.Success -> {
                        val data = result.data
                        data?.let {
                            logicData(it)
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

    private fun logicData(data: LoginModel) {
        try {
            if (data.status && data.code ==200){
                if(binding.editForMobile.text.toString().contains("@")){
                    session.setLoginType("email")
                }else{
                    session.setLoginType("phone")
                }
                val bundle=Bundle()
                bundle.putString("emailOrPhone",binding.editForMobile.text.toString())
                bundle.putString("status","forgot")
                bundle.putString("password","")
                findNavController().navigate(R.id.newPasswordFragment,bundle)
            }else{
                alertError(null,data.message,false)
            }
        }catch (e:Exception){
            alertError(null,e.message.toString(),false)
        }
    }

    private fun alertError(msg:String?,error:String?,status:Boolean){
        BaseApplication.alertDialog(requireContext(), msg,error, status)
    }


    private fun isValidation() :Boolean{
        if (binding.editForMobile.text.toString().trim().isEmpty()) {
            Toast.makeText(requireContext(),ErrorMassage.email, Toast.LENGTH_SHORT).show()
            return false
        } else if (!checkValidEmailOrPhone()) {
            Toast.makeText(requireContext(),ErrorMassage.emailValidation, Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun checkValidEmailOrPhone(): Boolean {
        val input = binding.editForMobile.text.toString()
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

}