package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowCommentItemBinding
import ir.vidzy.app.model.CommentModel
import ir.vidzy.app.util.extension.loadAvatar
import ir.vidzy.app.util.extension.setVidzyClickListener


class CommentAdapter(
    objects: MutableList<CommentModel>,
    val onClick: (CommentModel) -> Unit,
    val onLikeClicked: (CommentModel) -> Unit,
    val onDisLikeClicked: (CommentModel) -> Unit
) :
    RecyclerView.Adapter<CommentAdapter.CommentViewHolder>() {

    val differ = AsyncListDiffer(this, CommentCallback())


    class CommentCallback : DiffUtil.ItemCallback<CommentModel>() {
        override fun areItemsTheSame(oldItem: CommentModel, newItem: CommentModel): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: CommentModel, newItem: CommentModel): Boolean {
            return oldItem.numOfLikes == newItem.numOfLikes && oldItem.numOfDislikes == newItem.numOfDislikes
        }
    }

    private lateinit var inflater: LayoutInflater

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        if (!::inflater.isInitialized) {
            inflater = LayoutInflater.from(parent.context)
        }

        return CommentViewHolder(RowCommentItemBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val item = differ.currentList[position]
        holder.bind(item)
    }


    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    fun submitList(list: List<CommentModel>) {
        differ.submitList(list)
    }

    fun updateList(newList: List<CommentModel>) {
        val list = differ.currentList + newList
        differ.submitList(list)
    }

    inner class CommentViewHolder(private val binding: RowCommentItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(comment: CommentModel) {
            binding.comment = comment
            binding.executePendingBindings()

            binding.likeCommentTextView.text = comment.numOfLikes.toString()
            binding.disLikeCommentTextView.text = comment.numOfDislikes.toString()

            comment.user.name?.let {
                if (it.isNotEmpty())
                    binding.nameTextView.text = comment.user.name
                else
                    binding.nameTextView.text = "کاربر جدید"
            } ?: kotlin.run {
                binding.nameTextView.text = "کاربر جدید"
            }
//            binding.userAvatar.loadAvatar(comment.user.profileImage)

            if (comment.liked) binding.likeIcon.setImageResource(R.drawable.ic_like_selected) else binding.likeIcon.setImageResource(
                R.drawable.ic_like_unselected
            )

            if (comment.disliked) binding.disLikeIcon.setImageResource(R.drawable.ic_dislike_selected) else binding.disLikeIcon.setImageResource(
                R.drawable.ic_dislike_unselected
            )

            binding.likeHolder.setVidzyClickListener {
                onLikeClicked(comment)
            }

            binding.disLikeHolder.setVidzyClickListener {
                onDisLikeClicked(comment)
            }

        }
    }
}