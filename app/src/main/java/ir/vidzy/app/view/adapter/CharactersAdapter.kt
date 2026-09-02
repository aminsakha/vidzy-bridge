package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowCharacterItemBinding
import ir.vidzy.app.model.CharacterUiModel
import ir.vidzy.app.util.extension.loadCircleImage
import ir.vidzy.app.util.extension.setVidzyClickListener

class CharactersAdapter(
    objects: MutableList<CharacterUiModel>,
    val onClick: (CharacterUiModel) -> Unit,
) : BaseRecyclerAdapter<CharacterUiModel, CharactersAdapter.CharacterViewHolder>(objects) {

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CharacterViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return CharacterViewHolder(RowCharacterItemBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: CharacterViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CharacterViewHolder(private val binding: RowCharacterItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(character: CharacterUiModel) {
            binding.executePendingBindings()
            binding.characterImage.loadCircleImage(character.image)
            binding.root.setVidzyClickListener { onClick(character) }
        }
    }
}
