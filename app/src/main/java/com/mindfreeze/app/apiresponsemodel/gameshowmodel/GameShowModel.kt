package com.mindfreeze.app.apiresponsemodel.gameshowmodel

data class GameShowModel(
    val code: Int,
    val `data`: MutableList<Data>?,
    val message: String,
    val status: Boolean
)