package ir.vidzy.app.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import androidx.constraintlayout.widget.ConstraintLayout
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.setTvFocusableChange
import ir.vidzy.app.util.extension.setVidzyClickListener
import ir.vidzy.app.util.extension.show

class KeyboardGridViewAdapter(
    private val courseList: List<String>,
    private val context: Context,
    val onClick: (String) -> Unit
) : BaseAdapter() {
    private var layoutInflater: LayoutInflater? = null
    private lateinit var courseTV: TextView
    private lateinit var numberImageView: AppCompatImageView
    private lateinit var keyboardHolder: ConstraintLayout

    // below method is use to return the count of course list
    override fun getCount(): Int {
        return courseList.size
    }

    // below function is use to return the item of grid view.
    override fun getItem(position: Int): Any? {
        return null
    }

    // below function is use to return item id of grid view.
    override fun getItemId(position: Int): Long {
        return 0
    }

    // in below function we are getting individual item of grid view.
    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View? {
        var convertView = convertView
        if (layoutInflater == null) {
            layoutInflater =
                context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        }
        if (convertView == null) {
            convertView = layoutInflater!!.inflate(R.layout.item_cardview_keyboard, null)
        }
        courseTV = convertView!!.findViewById(R.id.numberTextView)
        numberImageView = convertView!!.findViewById(R.id.numberImageView)
        keyboardHolder = convertView!!.findViewById(R.id.keyboardHolder)

        keyboardHolder.setTvFocusableChange()
        keyboardHolder.setVidzyClickListener {
            onClick(courseList[position])
        }
        courseTV.text = courseList[position]
        if (position == 11) {
            numberImageView.show()
            courseTV.gone()
            numberImageView.setImageResource(R.drawable.ic_back_space)
        }
        return convertView
    }
}
