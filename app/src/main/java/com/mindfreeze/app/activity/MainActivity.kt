package com.mindfreeze.app.activity

import android.content.Intent
import android.os.Bundle
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.findNavController
import com.google.android.material.navigation.NavigationView
import com.mindfreeze.app.R
import com.mindfreeze.app.base.BaseApplication
import com.mindfreeze.app.base.SessionManagement
import com.mindfreeze.app.databinding.ActivityMainBinding
import com.mindfreeze.app.di.NetworkResult
import com.mindfreeze.app.di.SessionEventBus
import com.mindfreeze.app.massage.ErrorMassage
import com.mindfreeze.app.viewmodel.ProfileViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch


@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    lateinit var toggle: ActionBarDrawerToggle
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: ProfileViewModel
    private lateinit var session: SessionManagement

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)
        viewModel = ViewModelProvider(this)[ProfileViewModel::class.java]
        session=SessionManagement(this)
        observeSessionExpiration()

        // Setup drawer toggle
        setupDrawerToggle()
        // Setup side navigation
        sideNav(view)

    }

    private fun observeSessionExpiration() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                SessionEventBus.sessionExpiredFlow.collect { reason ->
                    Log.d("MainActivity", "Session expired: ${reason.reason}")
                }
            }
        }
    }

    private fun setupDrawerToggle() {
        toggle = ActionBarDrawerToggle(this, binding.drawerLayout, R.string.open, R.string.close)
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

    }


    private fun sideNav(view: View) {

        // Access the NavigationView from the View Binding
        val sideNavBinding: NavigationView = view.findViewById(R.id.navigation_side_nav_bar)
        val rlinformation = sideNavBinding.findViewById<RelativeLayout>(R.id.rlinformation)
        val relProfile = sideNavBinding.findViewById<RelativeLayout>(R.id.relProfile)
        val relGameShow = sideNavBinding.findViewById<RelativeLayout>(R.id.relGameShow)
        val relCalendar = sideNavBinding.findViewById<RelativeLayout>(R.id.relCalendar)
        val relSupport = sideNavBinding.findViewById<RelativeLayout>(R.id.relSupport)
        val relLogout = sideNavBinding.findViewById<RelativeLayout>(R.id.relLogout)
        val nav_cancel = sideNavBinding.findViewById<ImageView>(R.id.nav_cancel)

        // Now we can use the side nav content binding to reference the views:
        rlinformation?.setOnClickListener {
            findNavController(R.id.fragmentMainContainerView).navigate(R.id.informationFragment)
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        }

        relProfile?.setOnClickListener {
            findNavController(R.id.fragmentMainContainerView).navigate(R.id.profileFragment)
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        }
        relGameShow?.setOnClickListener {
            findNavController(R.id.fragmentMainContainerView).navigate(R.id.myGameShowFragment)
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        }
        relCalendar?.setOnClickListener {
            findNavController(R.id.fragmentMainContainerView).navigate(R.id.calenderFragment)
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        }
        relSupport?.setOnClickListener {
            findNavController(R.id.fragmentMainContainerView).navigate(R.id.supportFragment)
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        }
        relLogout?.setOnClickListener {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            showAlert()
        }

        nav_cancel?.setOnClickListener {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        }

    }

    private fun showAlert() {
        val builder = AlertDialog.Builder(this, R.style.CustomAlertDialog)
        val inflater = LayoutInflater.from(this)
        // final View view = inflater.inflate(R.layout.custom_alert_dialog,null);
        val view: View = inflater.inflate(R.layout.custom_alert_dialog, null)
        val btnYes = view.findViewById<TextView>(R.id.btnYes)
        val btnNo = view.findViewById<TextView>(R.id.btnNo)

        builder.setView(view)
        val dialog = builder.create()
        dialog.show()
        val displayMetrics = DisplayMetrics()
        this.windowManager.defaultDisplay.getMetrics(displayMetrics)
        val displayWidth = displayMetrics.widthPixels
        val displayHeight = displayMetrics.heightPixels
        val layoutParams = WindowManager.LayoutParams()
        layoutParams.copyFrom(dialog.window!!.attributes)
        val dialogWindowWidth = (displayWidth * 0.85f).toInt()
        //  int dialogWindowHeight = (int) (displayHeight * 0.9f);
        layoutParams.width = dialogWindowWidth
        //layoutParams.height = dialogWindowHeight;
        dialog.window!!.attributes = layoutParams
        btnNo.setOnClickListener { dialog.dismiss() }

        btnYes.setOnClickListener {
            if (BaseApplication.isOnline(this)){
                logOutAPi(dialog)
            }else{
                alertError(null, ErrorMassage.netWork,false)
            }
        }

    }

    private fun logOutAPi(dialog: AlertDialog) {
        BaseApplication.showLoader(this)
        lifecycleScope.launch {
            val resultData = viewModel.logOutRequest()
            resultData.collect { result ->
                BaseApplication.dismissMe()
                when (result) {
                    is NetworkResult.Success -> {
                        val data = result.data
                        data?.let {
                            try {
                                if (data.status && data.code ==200){
                                    dialog.dismiss()
                                    session.logOut()
                                    val intent= Intent(this@MainActivity, AuthActivity::class.java)
                                    startActivity(intent)
                                    finish()
                                }else{
                                    alertError(null,data.message,false)
                                }
                            }catch (e:Exception){
                                alertError(null,e.message.toString(),false)
                            }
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
        BaseApplication.alertDialog(this, msg,error, status)
    }

    fun getDrawer(): DrawerLayout {
        return findViewById(R.id.drawer_layout)
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        Log.d("hbqwidbf","ilbiuq")
    }
}