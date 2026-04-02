package com.sharker.bean.user




data class SelfInfo(
    val menuList: List<Menu>,

    val badgeTime: String,
    )

data class Redirect(

    val redirectId: String,

    val redirectType: Int
)



data class Menu(

    val badgeTime: String,

    val icon: String,

    val redirect: Redirect,

    val title: String
)

