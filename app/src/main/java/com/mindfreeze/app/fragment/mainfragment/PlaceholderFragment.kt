package com.mindfreeze.app.fragment.mainfragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.mindfreeze.app.R


class PlaceholderFragment : Fragment() {


    private var monthNumber: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            monthNumber = it.getInt(ARG_MONTH)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_placeholder, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val textView: TextView = view.findViewById(R.id.monthTextView)
        val monthNames = resources.getStringArray(R.array.month_names)
        textView.text = "Welcome to ${monthNames[monthNumber - 1]}"
    }

    companion object {
        private const val ARG_MONTH = "month_number"

        fun newInstance(month: Int): PlaceholderFragment {
            val fragment = PlaceholderFragment()
            val args = Bundle()
            args.putInt(ARG_MONTH, month)
            fragment.arguments = args
            return fragment
        }
    }

}