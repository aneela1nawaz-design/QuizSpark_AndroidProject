package com.example.quizspark.UserInterface.Navigation

sealed class Screen (val route: String){
    data object Home : Screen("home")
    data object Quiz : Screen("quiz")
    data object Result : Screen("result")
    data object History : Screen("history")

}