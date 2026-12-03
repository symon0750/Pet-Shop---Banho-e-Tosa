package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.local.PetShopDatabase
import com.example.data.repository.PetShopRepository
import com.example.ui.navigation.PetShopApp
import com.example.ui.theme.PetShopTheme
import com.example.ui.viewmodel.PetShopViewModelFactory

class MainActivity : ComponentActivity() {

  private val repository by lazy {
    val database = PetShopDatabase.getInstance(applicationContext)
    PetShopRepository(database.petShopDao())
  }

  private val viewModelFactory by lazy { PetShopViewModelFactory(repository) }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      PetShopTheme {
        PetShopApp(viewModelFactory = viewModelFactory)
      }
    }
  }
}
