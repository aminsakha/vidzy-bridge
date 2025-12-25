package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowQuestionItemBinding
import ir.vidzy.app.model.ChallengeSingleQuestionModel
import ir.vidzy.app.model.FormOptionModel
import ir.vidzy.app.model.QuestionOptionModel
import ir.vidzy.app.util.extension.bindImageUrl
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.show

class ChallengeQuestionsAdapter(
    objects: MutableList<ChallengeSingleQuestionModel>,
    private val onWriteAnswer: (answer: String, questionId: Long) -> Unit,
    private val onItemSelect: (answer: String, questionId: Long) -> Unit,
    private val onItemsSelect: (answer: String, questionId: Long) -> Unit,
    private val onRemoveItem: (optionId: String) -> Unit
) : BaseRecyclerAdapter<ChallengeSingleQuestionModel, ChallengeQuestionsAdapter.ChallengeQuestionsViewHolder>(
    objects
) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ChallengeQuestionsViewHolder {
        val binding =
            RowQuestionItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChallengeQuestionsViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ChallengeQuestionsViewHolder,
        position: Int
    ) {
        holder.bind(getItem(position))
    }

    inner class ChallengeQuestionsViewHolder(val binding: RowQuestionItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ChallengeSingleQuestionModel) = with(binding) {

            txtQuestionTitle.text = item.title

            item.config?.imageUrl?.let { imageHash ->
                imgQuestion.apply {
                    bindImageUrl(
                        imageUrl = imageHash,
                        cornerRadius = resources.getDimensionPixelSize(R.dimen.corner_radius_xNormal)
                            .toFloat()
                    )
                    show()
                }
            } ?: imgQuestion.gone()


            when (item.type) {
                QuestionOptionModel.TextBox ->
                    rvAnswerList.initAnswerItem(
                        item = item,
                        onItemSelect = { answer ->
                            onWriteAnswer(answer, item.id)
                        },
                        onRemoveItem = onRemoveItem
                    )

                QuestionOptionModel.TextArea ->
                    rvAnswerList.initAnswerItem(
                        item = item,
                        onItemSelect = { answer ->
                            onWriteAnswer(answer, item.id)
                        },
                        onRemoveItem = onRemoveItem
                    )

                QuestionOptionModel.Radio ->
                    rvAnswerList.initAnswerItem(
                        item = item,
                        onItemSelect = { answer ->
                            onItemSelect(answer, item.id)
                        },
                        onRemoveItem = onRemoveItem
                    )

                QuestionOptionModel.ChackBox ->
                    rvAnswerList.initAnswerItem(
                        item = item,
                        onItemSelect = { answer ->
                            onItemsSelect(answer, item.id)
                        },
                        onRemoveItem = onRemoveItem
                    )

                QuestionOptionModel.ImageChoice ->
                    rvAnswerList.initAnswerItem(
                        item = item,
                        spanCount = 2,
                        onItemSelect = { answer ->
                            onItemsSelect(answer, item.id)
                        },
                        onRemoveItem = onRemoveItem
                    )

                QuestionOptionModel.None ->
                    rvAnswerList.adapter = null
            }
        }
    }
}

private fun RecyclerView.initAnswerItem(
    item: ChallengeSingleQuestionModel,
    spanCount: Int = 1,
    onItemSelect: (answer: String) -> Unit,
    onRemoveItem: (optionId: String) -> Unit
) {
    val emptyData = listOf(
        FormOptionModel(
            0L, "", item.type, 0, null
        )
    ).toMutableList()
    val adapter = ChallengeAnswersAdapter(
        items = item.options?.toMutableList() ?: emptyData,
        onItemSelected = onItemSelect,
        onRemoveItem = onRemoveItem
    )
    layoutManager = GridLayoutManager(context, spanCount)
    setHasFixedSize(true)
    this.adapter = adapter
}