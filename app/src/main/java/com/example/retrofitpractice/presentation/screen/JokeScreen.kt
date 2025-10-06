package com.example.retrofitpractice.presentation.screen

import android.annotation.SuppressLint
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.retrofitpractice.data.remote.networkCacheing.isNetWorkAvailable
import com.example.retrofitpractice.presentation.JokeViewModel
import com.example.retrofitpractice.presentation.util.Result

@SuppressLint("SuspiciousIndentation", "ServiceCast")
@Composable
fun JokeScreen(
    context: Context,
    userViewModel: JokeViewModel,
) {

    val result by userViewModel.liveData.observeAsState()
    var buttonText by remember {
        mutableStateOf(
            if (isNetWorkAvailable(context)) {
                "Online Api Fetch ✅"
            } else {
                "Offline network cache Fetch 🔴"
            }
        )
    }

    DisposableEffect(Unit) {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                buttonText = "Online Api Fetch ✅"
                userViewModel.resetLiveData()
                super.onAvailable(network)
            }
            override fun onLost(network: Network) {
                buttonText = "Offline network cache Fetch 🔴"
                userViewModel.resetLiveData()
                super.onLost(network)
            }
        }
        connectivityManager.registerDefaultNetworkCallback(callback)
        onDispose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.fillMaxSize(),
    ) {
        Box(
            Modifier
                .height(150.dp)
                .fillMaxWidth()
                .padding(top = 30.dp)
                .border(BorderStroke(2.dp, Color(0xFFEC857D))),
            contentAlignment = Alignment.TopStart
        ) {
            Button(
                onClick = {
                    userViewModel.resetLiveData()
                    userViewModel.getData()
                },
                Modifier.align(Alignment.TopCenter)
            ) {
                Text(text = buttonText, fontSize = 11.sp)
            }
            Button(
                onClick = {
                    userViewModel.resetDb()
                }, Modifier
                    .align(Alignment.BottomCenter)
            ) {
                Text(text = "Reset Room DB", fontSize = 11.sp)

            }
        }

        when (val state = result) {
            is Result.Success -> {
                Text(
                    "JOKES", Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 20.dp)
                )
                LazyColumn(
                    Modifier
                        .align(Alignment.Start)
                        .padding(bottom = 10.dp)
                        .fillMaxWidth()

                ) {
                    items(state.data.size) {
                        Card(
                            Modifier
                                .padding(8.dp)
                                .fillMaxWidth()

                                .graphicsLayer {
                                    translationX = 2f
                                    translationY = 3f
                                    transformOrigin = TransformOrigin.Center
                                }
                        ) {
                            Text(
                                buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color.Red
                                        )
                                    ) {
                                        append("Type: ")
                                    }
                                    append(state.data[it].type)
                                })
                            Text(
                                buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color.Red
                                        )
                                    ) {
                                        append("Question: ")
                                    }
                                    append(state.data[it].setup)
                                })
                            Text(
                                buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color.Red
                                        )
                                    ) {
                                        append("Joke Answer: ")
                                    }
                                    append(state.data[it].punchline)
                                })

                        }
                    }
                }
            }
            is Result.Error -> {

            }
            else -> {
                Row {
                }
            }
        }
    }
}