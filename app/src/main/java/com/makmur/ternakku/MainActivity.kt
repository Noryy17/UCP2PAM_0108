package com.makmur.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.makmur.ternakku.ui.KatalogScreen
import com.makmur.ternakku.ui.LoginScreen
import com.makmur.ternakku.ui.TernakViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                val vm: TernakViewModel = viewModel()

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

                        if (vm.sudahLogin) {
                            KatalogScreen(vm)
                        } else {
                            LoginScreen(vm.sibuk, vm::masuk)
                        }
                    }
                }
            }
        }
    }
}