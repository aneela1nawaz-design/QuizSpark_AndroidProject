package com.example.quizspark.UserInterface.Navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.quizspark.HistoryScreen
import com.example.quizspark.UserInterface.Screens.HomeScreen
import com.example.quizspark.UserInterface.Screens.QuizScreen
import com.example.quizspark.UserInterface.Screens.ResultScreen
import com.example.quizspark.viewmodel.HistoryViewModel
import com.example.quizspark.viewmodel.QuizViewModel

@Composable

fun QuizSparkNavHost(navController: NavHostController =
                         rememberNavController()) {
    val quizViewModel: QuizViewModel = viewModel()
    NavHost(navController = navController, startDestination =
        Screen.Home.route){
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = quizViewModel,
                onStartQuiz = { navController.navigate(Screen.Quiz.route) },
                onOpenHistory = {
                    navController.navigate(Screen.History.route) }
            )
        }
        composable(Screen.Quiz.route) {
            QuizScreen(
                viewModel = quizViewModel,
                onQuizFinished = {
                    navController.navigate(Screen.Result.route) {
                        popUpTo(Screen.Home.route) // remove Quiz from the back stack
                    }
                },
                        onBack = { navController.popBackStack() }
            )
    }
        composable(Screen.Result.route) {
            ResultScreen(
                viewModel = quizViewModel,
                onPlayAgain = {
                    quizViewModel.resetQuiz()
                    navController.popBackStack(Screen.Home.route, inclusive =
                        false)
                },
                onViewHistory = {
                    navController.navigate(Screen.History.route) }
            )
        }
        composable(Screen.History.route) {
            val historyViewModel: HistoryViewModel = viewModel()
            HistoryScreen(viewModel = historyViewModel, onBack = {
                navController.popBackStack() })
        }
    }
}
