package com.example.ucp2pam_0262.view.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object DetailHewan : Screen("detail_hewan/{hewanId}") {
        fun createRoute(hewanId: Int) = "detail_hewan/$hewanId"
    }
    data object FormHewan : Screen("form_hewan?hewanId={hewanId}") {
        fun createRoute(hewanId: Int? = null): String {
            return if (hewanId != null) "form_hewan?hewanId=$hewanId" else "form_hewan"
        }
    }
}
