package com.mindfreeze.app.fragment.authfragment

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mindfreeze.app.R
import com.mindfreeze.app.activity.MainActivity
import com.mindfreeze.app.databinding.FragmentLoginSignUpBinding
import com.mindfreeze.app.databinding.FragmentStartedBinding
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class StartedFragment : Fragment() {


    private lateinit var binding: FragmentStartedBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentStartedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rlnext.setOnClickListener {
            val intent= Intent(requireContext(), MainActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }
    }
}