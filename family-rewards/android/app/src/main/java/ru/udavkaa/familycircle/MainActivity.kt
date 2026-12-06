package ru.udavkaa.familycircle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.udavkaa.familycircle.data.FamilyRepository
import ru.udavkaa.familycircle.ui.FamilyApp
import ru.udavkaa.familycircle.ui.FamilyCircleTheme
import ru.udavkaa.familycircle.ui.FamilyViewModel
import ru.udavkaa.familycircle.ui.FamilyViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 41)
        }
        setContent {
            val repository = remember { FamilyRepository(applicationContext) }
            val model: FamilyViewModel = viewModel(factory = FamilyViewModelFactory(repository))
            val fontScale by model.fontScale.collectAsState()
            FamilyCircleTheme(fontScale = fontScale) {
                FamilyApp(model)
            }
        }
    }
}
