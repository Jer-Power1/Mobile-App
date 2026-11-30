package org.setu.movieapp.views.movielist

import org.setu.movieapp.models.Movie

interface OnMovieListener {

    fun onMovieClick(movie: Movie)

    fun onMovieLongClick(movie: Movie): Boolean

}
