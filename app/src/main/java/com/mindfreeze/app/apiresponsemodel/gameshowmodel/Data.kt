package com.mindfreeze.app.apiresponsemodel.gameshowmodel

data class Data(
    val created_at: String,
    val game_date: String,
    val game_id: Int,
    val game_location: String,
    val game_name: String,
    val game_qrcode: Any,
    val game_status: String,
    val game_time: String,
    val game_type: String,
    val img: String,
    val quizid: String,
    val total_ques: Int,
    val updated_at: String,
    val video: Any,
    val wager_ques: Int
)