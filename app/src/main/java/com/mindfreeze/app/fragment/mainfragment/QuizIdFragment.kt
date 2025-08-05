package com.mindfreeze.app.fragment.mainfragment

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.zxing.Result
import com.google.zxing.ResultPoint
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.CompoundBarcodeView
import com.karumi.dexter.Dexter
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionDeniedResponse
import com.karumi.dexter.listener.PermissionGrantedResponse
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.single.PermissionListener
import com.mindfreeze.app.R
import com.mindfreeze.app.activity.MainActivity
import com.mindfreeze.app.base.BaseApplication
import com.mindfreeze.app.base.SessionManagement
import com.mindfreeze.app.databinding.FragmentQuizIdBinding
import com.mindfreeze.app.massage.ErrorMassage
import dagger.hilt.android.AndroidEntryPoint
import me.dm7.barcodescanner.zxing.ZXingScannerView

@AndroidEntryPoint
class QuizIdFragment : Fragment() {

    private lateinit var binding: FragmentQuizIdBinding
    private lateinit var session: SessionManagement


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentQuizIdBinding.inflate(inflater, container, false)

        session=SessionManagement(requireContext())

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        backButton()

        binding.txtProfileBack.visibility = View.GONE
        binding.imgProfile.setOnClickListener {
            (requireActivity() as MainActivity).getDrawer().openDrawer(GravityCompat.START)
        }
        binding.scan1.setOnClickListener {
            getPictureFromGallery()
        }


        binding.scann.setStatusText("")
        binding.scann.decodeContinuous(callback)

        binding.txtProfileBack.setOnClickListener {
            binding.scann.pause()
            binding.txtProfileBack.visibility = View.GONE
            binding.scannerView.visibility = View.GONE
            binding.scan1.visibility = View.VISIBLE
        }

//        if (!session.getProfileStatus()){
//            showupdateprofiledialog(null, ErrorMassage.profileError)
//        }

        binding.btnSubmit.setOnClickListener {
            if (BaseApplication.isOnline(requireContext())) {
                if (binding.edtquizId.text.toString().isEmpty()){
                    Toast.makeText(requireContext(),ErrorMassage.quizId,Toast.LENGTH_SHORT).show()
                }else {
                    findNavController().navigate(R.id.multipleChoiceQuizFragment)
                }
            } else {
                alertError( null, ErrorMassage.netWork, false)
            }
        }
    }

    private val callback = object : BarcodeCallback {
        override fun barcodeResult(result: BarcodeResult?) {
            if (result?.text != null) {
                binding.txtProfileBack.visibility = View.GONE
                binding.scann.barcodeView.visibility = View.GONE
                binding.scann.pause()
                binding.scann.visibility = View.GONE
                binding.scannerView.visibility = View.GONE


                Toast.makeText(requireContext(), "sms   :-$result",Toast.LENGTH_SHORT).show()

               /* if (BaseApplication.isOnline(requireContext())) {
                    *//*val parts = result.text.split("_")
                    if (parts.size > 1) {
                        getquestionlist(parts[1])
                    } else {
                        BaseApplication.alertDialog(this@MainActivity, null, "Invalid barcode format", false)
                    }*//*
                } else {
                    alertError( null, ErrorMassage.netWork, false)
                }*/
            }
        }

        override fun possibleResultPoints(resultPoints: List<ResultPoint>) {
            // No-op
        }
    }


    private fun alertError(msg:String?,error:String?,status:Boolean){
        BaseApplication.alertDialog(requireContext(), msg,error, status)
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

    /*@Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            //if qrcode has nothing in it
            if (result.getContents() == null) {
                Toast.makeText(this, "Result Not Found", Toast.LENGTH_LONG).show();
            } else {
                //if qr contains data
                //converting the data to json
                String s = result.getContents();
                Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
              //  startActivity(new Intent(MainActivity.this,QuizActivity.class));

            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }*/
    private fun getPictureFromGallery() {

        Dexter.withActivity(requireActivity())
            .withPermission(Manifest.permission.CAMERA)
            .withListener(object : PermissionListener {
                override fun onPermissionGranted(response: PermissionGrantedResponse?) {
                    binding.txtProfileBack.visibility = View.VISIBLE
                    binding.scann.resume()
                    binding.scannerView.visibility = View.VISIBLE
                }

                override fun onPermissionDenied(response: PermissionDeniedResponse) {
                    if (response.isPermanentlyDenied) {
                        showPermissionDialog()
                    }
                }

                override fun onPermissionRationaleShouldBeShown(permission: PermissionRequest?, token: PermissionToken) {
                    token.continuePermissionRequest()
                }
            })
            .check()
    }

    private fun showPermissionDialog() {
        val builder = androidx.appcompat.app.AlertDialog.Builder(requireContext())
        builder.setTitle("Need Permissions")
        builder.setMessage(ErrorMassage.permissionError)
        builder.setPositiveButton("GOTO SETTINGS") { dialog, _ ->
            dialog.dismiss()
            openSettings()
        }
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }
        builder.show()
    }

    private fun openSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        val uri = Uri.fromParts("package", requireContext().packageName, null)
        intent.data = uri
        startActivityForResult(intent, 101)
    }

    private fun showupdateprofiledialog(msg: String?, error: String) {
        val inflator = LayoutInflater.from(requireContext())
        val dialogView: View = inflator.inflate(R.layout.alert_dialog_error, null)
        val alert = AlertDialog.Builder(requireContext()).create()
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
            if (alert != null && alert.isShowing) {
                alert.dismiss()
               findNavController().navigate(R.id.profileFragment)
            }
        }
        alert.show()
    }


}