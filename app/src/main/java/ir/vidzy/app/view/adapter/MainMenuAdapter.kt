package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowMainMenuBinding
import ir.vidzy.app.model.CategoryModel
import ir.vidzy.app.model.SerialModel
import ir.vidzy.app.util.extension.loadCircleImage
import ir.vidzy.app.util.extension.setVidzyClickListener

class MainMenuAdapter(objects: MutableList<SerialModel>, val onClick: (SerialModel) -> Unit) :
    BaseRecyclerAdapter<SerialModel, MainMenuAdapter.MainMenuViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainMenuViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return MainMenuViewHolder(RowMainMenuBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: MainMenuViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MainMenuViewHolder(private val binding: RowMainMenuBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(serial: SerialModel) {
            binding.serial = serial
            binding.executePendingBindings()
            binding.root.setVidzyClickListener { onClick(serial) }
        }
    }
}