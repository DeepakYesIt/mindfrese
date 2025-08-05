package com.mindfreeze.app.fragment.mainfragment

import android.app.Dialog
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
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.mindfreeze.app.R
import com.mindfreeze.app.apiresponsemodel.loginmodel.LoginModel
import com.mindfreeze.app.base.BaseApplication
import com.mindfreeze.app.base.SessionManagement
import com.mindfreeze.app.databinding.FragmentProfileBinding
import com.mindfreeze.app.di.NetworkResult
import com.mindfreeze.app.massage.ErrorMassage
import com.mindfreeze.app.viewmodel.ProfileViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private lateinit var binding: FragmentProfileBinding
    private  var dialog:Dialog?=null
    private lateinit var viewModel: ProfileViewModel
    private lateinit var session: SessionManagement

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this)[ProfileViewModel::class.java]
        session=SessionManagement(requireContext())

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnProfileBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.angryBtn.setOnClickListener {
            if (BaseApplication.isOnline(requireContext())) {
                if (validate()) {
                    upDateProfile()
                }
            } else {
                alertError( null, ErrorMassage.netWork, false)
            }
        }

        profileApi()

    }

    private fun upDateProfile(){
        if (BaseApplication.isOnline(requireContext())){
            BaseApplication.showLoader(requireContext())
            lifecycleScope.launch {
                val resultData = viewModel.upDateProfileRequest(binding.edProfilePhone.text.toString(),
                    binding.edProfileName.text.toString(),binding.edProfileEmail.text.toString())
                resultData.collect { result ->
                    BaseApplication.dismissMe()
                    when (result) {
                        is NetworkResult.Success -> {
                            val data = result.data
                            data?.let {
                                logicData(it,"Update")
                            }
                        }
                        is NetworkResult.Error -> {
                            val errorMessage = result.message
                            alertError(null,errorMessage,false)
                        }
                    }
                }

            }
        }else{
            alertError(null, ErrorMassage.netWork,false)
        }
    }


    private fun profileApi(){
        if (BaseApplication.isOnline(requireContext())){
            BaseApplication.showLoader(requireContext())
            lifecycleScope.launch {
                val resultData = viewModel.getProfileRequest()
                resultData.collect { result ->
                    BaseApplication.dismissMe()
                    when (result) {
                        is NetworkResult.Success -> {
                            val data = result.data
                            data?.let {
                                logicData(it,"ProfileData")
                            }
                        }
                        is NetworkResult.Error -> {
                            val errorMessage = result.message
                            alertError(null,errorMessage,false)
                        }
                    }
                }

            }
        }else{
            alertError(null, ErrorMassage.netWork,false)
        }
    }

    private fun logicData(data: LoginModel, type: String) {
        try {
            if (data.status && data.code ==200){
                if (type.equals("ProfileData",true)){
                   showUIData(data)
                }
                if (type.equals("Update",true)){
                    if (binding.edProfilePass.text.isEmpty()){
                        Toast.makeText(requireContext(),data.message,Toast.LENGTH_SHORT).show()
                        findNavController().navigateUp()
                    }else{
                        showAlert()
                    }
                }
                if (type.equals("SendOtp",true)){
                    dialog?.dismiss()
                    val value = if(session.getLoginType().toString().equals("email",true)){
                        binding.edProfilePhone.text.toString()
                    }else{
                        binding.edProfileEmail.text.toString()
                    }
                    val bundle=Bundle()
                    bundle.putString("emailOrPhone",value)
                    bundle.putString("password",binding.edProfilePass.text.toString())
                    bundle.putString("status","profile")
                    findNavController().navigate(R.id.newPasswordFragment2,bundle)
                }
            }else{
                alertError(null,data.message,false)
            }
        }catch (e:Exception){
            alertError(null,e.message.toString(),false)
        }
    }

    private fun showAlert() {
        val builder = androidx.appcompat.app.AlertDialog.Builder(requireContext(), R.style.CustomAlertDialog)
        val inflater = LayoutInflater.from(requireContext())
        val view = inflater.inflate(R.layout.reset_password_alert_dialog, null)
        val btnYes: TextView = view.findViewById(R.id.btnYes)
        val btnNo: TextView = view.findViewById(R.id.btnNo)

        builder.setView(view)
        dialog = builder.create()
        dialog?.show()

        val displayMetrics = DisplayMetrics()
        requireActivity().windowManager.defaultDisplay.getMetrics(displayMetrics)
        val displayWidth = displayMetrics.widthPixels
        val displayHeight = displayMetrics.heightPixels
        val layoutParams = WindowManager.LayoutParams()
        layoutParams.copyFrom(dialog?.window?.attributes)
        val dialogWindowWidth = (displayWidth * 0.85f).toInt()
        layoutParams.width = dialogWindowWidth
        dialog?.window?.attributes = layoutParams
        btnYes.setOnClickListener {
            if (BaseApplication.isOnline(requireContext())) {
                sendOtp()
            } else {
                alertError(null,ErrorMassage.netWork,false)
            }
        }
        btnNo.setOnClickListener {
            dialog?.dismiss()
        }
    }

    private fun sendOtp() {
        BaseApplication.showLoader(requireContext())
        val value = if(session.getLoginType().toString().equals("email",true)){
            binding.edProfilePhone.text.toString()
        }else{
            binding.edProfileEmail.text.toString()
        }
        lifecycleScope.launch {
            val resultData = viewModel.forgotRequest(
                value)
            resultData.collect { result ->
                BaseApplication.dismissMe()
                when (result) {
                    is NetworkResult.Success -> {
                        val data = result.data
                        data?.let {
                            logicData(it,"SendOtp")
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


    private fun showUIData(data: LoginModel) {
        try {
            data.data?.phone_number?.let { data->
                binding.edProfilePhone.setText(data)
                binding.edProfilePhone.isEnabled = data.equals("",true)
            }?:run {
                binding.edProfilePhone.isEnabled = true
            }
            data.data?.email?.let { data->
                binding.edProfileEmail.setText(data)
                binding.edProfileEmail.isEnabled = binding.edProfileEmail.text.toString().equals("",true)
            }?:run {
                binding.edProfileEmail.isEnabled = true
            }
            data.data?.name?.let { name->
                binding.edProfileName.setText(name)
            }
        }catch (e:Exception){
            Log.d("@@@@Error","********* :- "+e.message)
        }
    }

    private fun alertError(msg:String?,error:String?,status:Boolean){
        BaseApplication.alertDialog(requireContext(), msg,error, status)
    }

    private fun validate(): Boolean {
        val number1 = binding.edProfilePhone.text.toString().replace("(", "")
        val number2 = number1.replace(")", "")
        val number3 = number2.replace("-", "")
        val phoneNumber = number3.replace(" ", "")
        if (phoneNumber.isEmpty()) {
            Toast.makeText(requireContext(),ErrorMassage.phoneNumber, Toast.LENGTH_SHORT).show()
            return false
        } else if (binding.edProfileName.text.toString().isEmpty()) {
            Toast.makeText(requireContext(),ErrorMassage.name, Toast.LENGTH_SHORT).show()
            return false
        } else if (binding.edProfileEmail.text.toString().isEmpty()) {
            Toast.makeText(requireContext(),ErrorMassage.emailError, Toast.LENGTH_SHORT).show()
            return false
        } else if (!isValidMobile(phoneNumber.trim { it <= ' ' })) {
            Toast.makeText(requireContext(),ErrorMassage.phoneValidationError, Toast.LENGTH_SHORT).show()
            return false
        } else if (!isValidMail(binding.edProfileEmail.text.toString().trim())) {
            Toast.makeText(requireContext(),ErrorMassage.emailValidationError, Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }


    private fun isValidMail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun isValidMobile(phone: String): Boolean {
        return !(phone.length < 10 || !Patterns.PHONE.matcher(phone).matches())
    }

}