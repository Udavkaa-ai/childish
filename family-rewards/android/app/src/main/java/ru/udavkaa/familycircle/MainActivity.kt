package ru.udavkaa.familycircle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.udavkaa.familycircle.data.FamilyRepository
import ru.udavkaa.familycircle.ui.FamilyApp
import ru.udavkaa.familycircle.ui.FamilyCircleTheme
import ru.udavkaa.familycircle.ui.FamilyViewModel
import ru.udavkaa.familycircle.ui.FamilyViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FamilyCircleTheme {
                val repository = remember { FamilyRepository(applicationContext) }
                val model: FamilyViewModel = viewModel(factory = FamilyViewModelFactory(repository))
                FamilyApp(model)
            }
        }
    }
}
