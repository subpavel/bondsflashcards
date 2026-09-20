package com.example.bondsflashcards

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.bondsflashcards.ui.BondsFlashCardsApp
import com.example.bondsflashcards.ui.theme.BondsFlashCardsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BondsFlashCardsTheme {
                BondsFlashCardsApp()
            }
        }
    }
}