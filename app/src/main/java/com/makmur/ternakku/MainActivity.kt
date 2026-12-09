package com.makmur.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.makmur.ternakku.ui.KatalogScreen
import com.makmur.ternakku.ui.LoginScreen
import com.makmur.ternakku.ui.RegisterScreen
import com.makmur.ternakku.ui.TemaTernak
import com.makmur.ternakku.ui.TernakViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TemaTernak {
                val vm: TernakViewModel = viewModel()
                val nav = rememberNavController()

                Scaffold { padding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(16.dp)
                    ) {
                        vm.pesan?.let { pesan ->
                            Text(
                                text = pesan,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        NavHost(
                            navController = nav,
                            startDestination = "login",
                            modifier = Modifier.fillMaxSize(),
                            enterTransition = {
                                fadeIn(animationSpec = tween(250))
                            },
                            exitTransition = {
                                fadeOut(animationSpec = tween(150))
                            }
                        ) {
                            composable("login") {
                                LaunchedEffect(vm.sudahLogin) {
                                    if (vm.sudahLogin) {
                                        nav.navigate("katalog") {
                                            popUpTo("login") { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    }
                                }

                                LoginScreen(
                                    sibuk = vm.sibuk || vm.sudahLogin,
                                    onMasuk = vm::masuk,
                                    onBukaDaftar = {
                                        vm.siapkanFormDaftar()
                                        nav.navigate("register") {
                                            launchSingleTop = true
                                        }
                                    },
                                    emailTerdaftar = vm.emailTerdaftar
                                )
                            }

                            composable("register") {
                                LaunchedEffect(vm.emailTerdaftar) {
                                    if (vm.emailTerdaftar != null) {
                                        nav.navigate("login") {
                                            popUpTo("login") { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    }
                                }

                                RegisterScreen(
                                    sibuk = vm.sibuk || vm.emailTerdaftar != null,
                                    onDaftar = vm::daftar,
                                    onKembali = {
                                        vm.siapkanFormDaftar()
                                        nav.popBackStack()
                                    }
                                )
                            }

                            composable("katalog") {
                                if (vm.sudahLogin) {
                                    KatalogScreen(vm)
                                } else {
                                    LaunchedEffect(Unit) {
                                        nav.navigate("login") {
                                            popUpTo("katalog") { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}