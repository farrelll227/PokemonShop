package com.example.e_media.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.e_media.model.Movie

@Entity(tableName = "watchlist")
data class MovieEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val imageUrl: String,
    val rating: String,
    val release_date: String,
    val overview: String
)

fun MovieEntity.toMovie() = Movie(
    id = id,
    title = title,
    overview = overview,
    poster_path = imageUrl.removePrefix("https://image.tmdb.org/t/p/w500"),
    vote_average = rating.removePrefix("⭐ ").toDoubleOrNull() ?: 0.0,
    release_date = release_date
)

fun Movie.toEntity() = MovieEntity(
    id = id,
    title = title,
    imageUrl = imageUrl,
    rating = rating,
    release_date = release_date,
    overview = overview
)
