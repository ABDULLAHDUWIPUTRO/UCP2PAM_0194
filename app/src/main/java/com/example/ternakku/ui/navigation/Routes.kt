package com.example.ternakku.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val DETAIL = "detail/{id}"
    const val ADD = "tambah"
    const val EDIT = "ubah/{id}"

    fun detail(id: Int) = "detail/$id"
    fun edit(id: Int) = "ubah/$id"
}