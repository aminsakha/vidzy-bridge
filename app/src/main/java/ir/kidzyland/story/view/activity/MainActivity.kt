package ir.kidzyland.story.view.activity

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import ir.kidzyland.story.R

class MainActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }
}