package com.example.lab7_mob.model

data class MovieItem(
    val id: Int,
    val title: String,
    val type: ContentType,
    val status: WatchStatus,
    var rating: Int = 0,
    var review: String = "",
    var genre: String = "",
    var year: Int = 0,
    var duration: Int = 0
)

enum class ContentType {
    MOVIE, SERIES
}

enum class WatchStatus {
    WANT_TO_WATCH, WATCHED
}