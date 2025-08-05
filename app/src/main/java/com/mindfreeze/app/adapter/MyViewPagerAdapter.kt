package com.mindfreeze.app.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat.getDrawable
import androidx.viewpager.widget.PagerAdapter
import com.mindfreeze.app.R

class MyViewPagerAdapter(var layouts: IntArray, var requireContext: Context) : PagerAdapter() {

    private var layoutInflater: LayoutInflater? = null

    override fun instantiateItem(container: ViewGroup, position: Int): Any {
        layoutInflater = requireContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val view = layoutInflater!!.inflate(R.layout.image_viewpager_layout, container, false)
        val imageView = view.findViewById<ImageView>(R.id.viewPagerItem_image1)
        imageView.setImageDrawable(getDrawable(requireContext,layouts[position]))
        container.addView(view)
        return view
    }

    override fun getCount(): Int = layouts.size

    override fun isViewFromObject(view: View, obj: Any): Boolean = view === obj

    override fun destroyItem(container: ViewGroup, position: Int, obj: Any) {
        container.removeView(obj as View)
    }
}