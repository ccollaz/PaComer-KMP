package com.unicauca.pacomer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.google.firebase.FirebaseApp // 👇 Asegúrate de importar esto
import com.google.firebase.FirebaseOptions

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        if (FirebaseApp.getApps(this).isEmpty()) {
            val options = FirebaseOptions.Builder()
                .setProjectId("pacomer-eb903")
                .setApplicationId("1:405344610530:android:bd8b137a1255a1af2856bb")
                .setApiKey("AIzaSyACuyYCJ15ve-j5zVUPRNFihB7SIfLBw48")
                .build()

            FirebaseApp.initializeApp(this, options)
        }

        setContent {
            App()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}