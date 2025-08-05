package com.mindfreeze.app.fragment.mainfragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mindfreeze.app.R
import com.mindfreeze.app.databinding.FragmentMultipleChoiceQuizBinding
import com.mindfreeze.app.databinding.FragmentMyGameShowBinding


class MultipleChoiceQuizFragment : Fragment() {

    private lateinit var binding: FragmentMultipleChoiceQuizBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentMultipleChoiceQuizBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
    }


}