package com.dam.ahorcado.data.model

import androidx.annotation.StringRes
import com.dam.ahorcado.R

enum class Category(@StringRes val labelRes: Int) {
    ANIMALES(R.string.category_animals),
    INFORMATICA(R.string.category_computing),
    DEPORTES(R.string.category_sports)
}
