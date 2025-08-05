package com.mindfreeze.app.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mindfreeze.app.apiresponsemodel.gameshowmodel.Data
import com.mindfreeze.app.databinding.GameShowListBinding

class GameShowAdapter(
    private val mCtx: Context,
    private var gameshowlists: MutableList<Data>
) : RecyclerView.Adapter<GameShowAdapter.RecyclerViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerViewHolder {
        val binding = GameShowListBinding.inflate(LayoutInflater.from(mCtx), parent, false)
        return RecyclerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerViewHolder, position: Int) {
        val gameshow = gameshowlists[position]


    }

    fun upDateList(data: MutableList<Data>){
        gameshowlists=data
    }

    override fun getItemCount(): Int = gameshowlists.size

    inner class RecyclerViewHolder(val binding: GameShowListBinding) : RecyclerView.ViewHolder(binding.root)

}