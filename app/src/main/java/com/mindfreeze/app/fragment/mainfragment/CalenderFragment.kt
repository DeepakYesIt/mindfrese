package com.mindfreeze.app.fragment.mainfragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.mindfreeze.app.adapter.SectionsPagerAdapter
import com.mindfreeze.app.databinding.FragmentCalenderBinding
import java.util.Calendar
import java.util.GregorianCalendar


class CalenderFragment : Fragment() {

    private lateinit var binding: FragmentCalenderBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentCalenderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sectionsPagerAdapter = SectionsPagerAdapter(requireContext(), childFragmentManager)
        binding.viewPager.adapter = sectionsPagerAdapter
        binding.tabs.setupWithViewPager(binding.viewPager)
        binding.viewPager.currentItem = getcorrentmonth()

        binding.imgBack.setOnClickListener {
            findNavController().navigateUp()
        }

    }

    fun getcorrentmonth(): Int {
        var month: Int
        val date = GregorianCalendar()
        month = date[Calendar.MONTH]
        month += 1
        Log.d(
            "date...",
            "getcorrentmonth: $month"
        )
        return month - 1
    }

}