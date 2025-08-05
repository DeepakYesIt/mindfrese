package com.mindfreeze.app.fragment.mainfragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.mindfreeze.app.adapter.GameShowAdapter
import com.mindfreeze.app.apiresponsemodel.gameshowmodel.Data
import com.mindfreeze.app.apiresponsemodel.gameshowmodel.GameShowModel
import com.mindfreeze.app.apiresponsemodel.loginmodel.LoginModel
import com.mindfreeze.app.base.BaseApplication
import com.mindfreeze.app.databinding.FragmentMyGameShowBinding
import com.mindfreeze.app.di.NetworkResult
import com.mindfreeze.app.massage.ErrorMassage
import com.mindfreeze.app.viewmodel.MyGameShowViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch


@AndroidEntryPoint
class MyGameShowFragment : Fragment() {

    private lateinit var binding: FragmentMyGameShowBinding
    private lateinit var viewModel: MyGameShowViewModel
    private lateinit var adapter: GameShowAdapter
    private var list:MutableList<Data> = mutableListOf()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentMyGameShowBinding.inflate(inflater, container, false)

        viewModel = ViewModelProvider(this)[MyGameShowViewModel::class.java]
        adapter   = GameShowAdapter(requireContext(),list)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadApi()

        binding.pullToRefresh.setOnRefreshListener {
            loadApi()
        }

        binding.imgBack.setOnClickListener {
            findNavController().navigateUp()
        }

    }

    private fun loadApi() {
        if (BaseApplication.isOnline(requireContext())){
            BaseApplication.showLoader(requireContext())
            lifecycleScope.launch {
                val resultData = viewModel.myGameShowRequest()
                resultData.collect { result ->
                    binding.pullToRefresh.isRefreshing=false
                    BaseApplication.dismissMe()
                    when (result) {
                        is NetworkResult.Success -> {
                            val data = result.data
                            data?.let {
                                logicData(it)
                            }
                        }
                        is NetworkResult.Error -> {
                            binding.gameShowRecyclerView.visibility=View.GONE
                            binding.tvNoEvent.visibility=View.VISIBLE
                            val errorMessage = result.message
                            alertError(null,errorMessage,false)
                        }
                    }
                }
            }
        }else{
            binding.pullToRefresh.isRefreshing=false
            alertError(null,ErrorMassage.netWork,false)
        }
    }

    private fun logicData(data: GameShowModel) {
        try {
            if (data.status && data.code ==200){
                list.clear()
                data.data?.let {
                    list.addAll(it)
                }
                if (list.size>0){
                    adapter.upDateList(list)
                    binding.gameShowRecyclerView.visibility=View.VISIBLE
                    binding.tvNoEvent.visibility=View.GONE
                }else{
                    binding.gameShowRecyclerView.visibility=View.GONE
                    binding.tvNoEvent.visibility=View.VISIBLE
                }
            }else{
                binding.gameShowRecyclerView.visibility=View.GONE
                binding.tvNoEvent.visibility=View.VISIBLE
                alertError(null,data.message,false)
            }
        }catch (e:Exception){
            binding.gameShowRecyclerView.visibility=View.GONE
            binding.tvNoEvent.visibility=View.VISIBLE
            Log.d("@@@@Error ","******"+e.message)
        }
    }


    private fun alertError(msg:String?,error:String?,status:Boolean){
        BaseApplication.alertDialog(requireContext(), msg,error, status)
    }

}