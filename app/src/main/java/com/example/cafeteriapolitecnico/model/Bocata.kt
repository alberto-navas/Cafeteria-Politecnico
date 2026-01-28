package com.example.cafeteriapolitecnico.model

import androidx.annotation.DrawableRes

data class Bocata(
    val nombre: String,
    val precio: Int,
    @DrawableRes val imagenRes: Int
)
