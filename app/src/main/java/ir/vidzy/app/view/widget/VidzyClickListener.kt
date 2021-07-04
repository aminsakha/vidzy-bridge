package ir.vidzy.app.view.widget

import android.view.View
import javax.inject.Inject

class VidzyClickListener @Inject constructor() : View.OnClickListener{


    override fun onClick(view: View?) {
        view?.let {
            // play sound

            // play animation


        }
    }


}