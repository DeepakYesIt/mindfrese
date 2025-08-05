package com.mindfreeze.app.fragment.mainfragment

import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.mindfreeze.app.apiresponsemodel.loginmodel.LoginModel
import com.mindfreeze.app.base.BaseApplication
import com.mindfreeze.app.base.SessionManagement
import com.mindfreeze.app.databinding.FragmentSupportBinding
import com.mindfreeze.app.di.NetworkResult
import com.mindfreeze.app.massage.ErrorMassage
import com.mindfreeze.app.viewmodel.SupportViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch


@AndroidEntryPoint
class SupportFragment : Fragment() {

    private lateinit var binding: FragmentSupportBinding
    private lateinit var viewModel: SupportViewModel


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentSupportBinding.inflate(inflater, container, false)

        viewModel = ViewModelProvider(this)[SupportViewModel::class.java]


        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.imgBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnSubmit.setOnClickListener {
            if (BaseApplication.isOnline(requireContext())){
                if (isValidation()){
                   supportApi()
                }
            }else{
                alertError(null,ErrorMassage.netWork,false)
            }
        }

    }

    private fun supportApi(){
        BaseApplication.showLoader(requireContext())
        lifecycleScope.launch {
            val resultData = viewModel.supportRequest(binding.etContectName.text.toString(),
                binding.etContectPhone.text.toString(),
                binding.etContectEmail.text.toString(),
                binding.etContectMessage.text.toString())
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
                Toast.makeText(requireContext(),data.message,Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }else{
                alertError(null,data.message,false)
            }
        }catch (e:Exception){
            Log.d("@@@Error","*******"+e.message)
        }
    }

    private fun alertError(msg:String?,error:String?,status:Boolean){
        BaseApplication.alertDialog(requireContext(), msg,error, status)
    }

    private fun isValidation(): Boolean {

        if (binding.etContectName.text.toString().isEmpty()) {
            Toast.makeText(requireContext(),ErrorMassage.name, Toast.LENGTH_SHORT).show()
            return false
        } else if (binding.etContectPhone.text.toString().isEmpty()) {
            Toast.makeText(requireContext(),ErrorMassage.phoneNumber, Toast.LENGTH_SHORT).show()
            return false
        } else if (binding.etContectEmail.text.toString().isEmpty()) {
            Toast.makeText(requireContext(),ErrorMassage.emailError, Toast.LENGTH_SHORT).show()
            return false
        } else if (binding.etContectMessage.text.toString().isEmpty()) {
            Toast.makeText(requireContext(),ErrorMassage.query, Toast.LENGTH_SHORT).show()
            return false
        } else if (!isValidMobile(binding.etContectPhone.text.toString().trim())) {
            Toast.makeText(requireContext(),ErrorMassage.phoneValidationError, Toast.LENGTH_SHORT).show()
            return false
        } else if (!isValidMail(binding.etContectEmail.text.toString().trim())) {
            Toast.makeText(requireContext(),ErrorMassage.emailValidationError, Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun isValidMail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun isValidMobile(phone: String): Boolean {
        if (phone.length < 10 || !Patterns.PHONE.matcher(phone).matches()) {
            return false
        }
        return true
    }

}