package com.example.ternakku.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val DETAIL = "detail/{id}"

    fun detail(id: Int) = "detail/$id"
}