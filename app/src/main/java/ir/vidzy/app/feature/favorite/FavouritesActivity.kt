package ir.vidzy.app.feature.favorite

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.view.activity.BaseActivity

@AndroidEntryPoint
class FavouritesActivity : BaseActivity() {

    companion object {
        fun openFavouritesActivity(context: Context) {
            context.startActivity(Intent(context, FavouritesActivity::class.java))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProvideVidzyTheme {
                FavoritesListScreenRoot(
                    onNavigateBack = { finish() }
                )
            }
        }
    }
}