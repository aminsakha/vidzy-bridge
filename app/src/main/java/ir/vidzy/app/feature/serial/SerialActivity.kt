package ir.vidzy.app.feature.serial

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.feature.serial.seasonlist.SeasonListScreenRoot
import ir.vidzy.app.view.activity.BaseActivity

@AndroidEntryPoint
class SerialActivity : BaseActivity() {

    companion object {
        private const val EXTRA_SERIAL_ID = "serial_id_extra"
        fun showSerial(context: Context, serialId: Long) {
            val intent = Intent(context, SerialActivity::class.java)
            intent.putExtra(EXTRA_SERIAL_ID, serialId)
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProvideVidzyTheme {
                intent.extras?.let {
                    SeasonListScreenRoot(
                        serialId = it.getLong(EXTRA_SERIAL_ID),
                        onNavigateBack = { finish() }
                    )
                }
            }
        }
    }
}