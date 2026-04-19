package ir.vidzy.app.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.databinding.RowQuestionItemBinding
import ir.vidzy.app.model.ChallengeQuestionUiModel
import ir.vidzy.app.model.FormOptionUiModel
import ir.vidzy.app.model.QuestionOptionUiModel
import ir.vidzy.app.util.extension.bindImageUrl
import ir.vidzy.app.util.extension.gone
import ir.vidzy.app.util.extension.show
import ir.vidzy.domain.model.ChallengeQuestionValidator

class ChallengeQuestionsAdapter(
    objects: MutableList<ChallengeQuestionUiModel>,
    private val onWriteAnswer: (answer: String, questionId: Long) -> Unit,
    private val onItemSelect: (answer: String, questionId: Long) -> Unit,
    private val onItemsSelect: (answer: String, questionId: Long) -> Unit,
    private val onRemoveItem: (optionId: String) -> Unit,
) :
    BaseRecyclerAdapter<
        ChallengeQuestionUiModel,
        ChallengeQuestionsAdapter.ChallengeQuestionsViewHolder,
    >(objects) {

    private val invalidQuestionIds: MutableSet<Long> = mutableSetOf()

    fun showTextValidationError(questionId: Long) {
        invalidQuestionIds.add(questionId)
        val position = allItems.indexOfFirst { it.id == questionId }
        if (position != -1) notifyItemChanged(position)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ChallengeQuestionsViewHolder {
        val binding =
            RowQuestionItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChallengeQuestionsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChallengeQuestionsViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ChallengeQuestionsViewHolder(val binding: RowQuestionItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ChallengeQuestionUiModel) =
            with(binding) {
                val showTextValidationError = invalidQuestionIds.remove(item.id)

                txtQuestionTitle.text = item.title

                item.imageUrl?.let { imageHash ->
                    imgQuestion.apply {
                        bindImageUrl(imageUrl = imageHash, cornerRadius = 0f)
                        imgQuestionContainer.show()
                    }
                } ?: imgQuestionContainer.gone()

                when (item.type) {
                    QuestionOptionUiModel.TextBox ->
                        rvAnswerList.initAnswerItem(
                            item = item,
                            questionValidator = item.validator,
                            showTextValidationError = showTextValidationError,
                            onItemSelect = { answer -> onWriteAnswer(answer, item.id) },
                            onRemoveItem = onRemoveItem,
                        )

                    QuestionOptionUiModel.TextArea ->
                        rvAnswerList.initAnswerItem(
                            item = item,
                            questionValidator = item.validator,
                            showTextValidationError = showTextValidationError,
                            onItemSelect = { answer -> onWriteAnswer(answer, item.id) },
                            onRemoveItem = onRemoveItem,
                        )

                    QuestionOptionUiModel.Radio ->
                        rvAnswerList.initAnswerItem(
                            item = item,
                            onItemSelect = { answer -> onItemSelect(answer, item.id) },
                            onRemoveItem = onRemoveItem,
                        )

                    QuestionOptionUiModel.ChackBox ->
                        rvAnswerList.initAnswerItem(
                            item = item,
                            onItemSelect = { answer -> onItemsSelect(answer, item.id) },
                            onRemoveItem = onRemoveItem,
                        )

                    QuestionOptionUiModel.ImageChoice ->
                        rvAnswerList.initAnswerItem(
                            item = item,
                            spanCount = 2,
                            onItemSelect = { answer -> onItemsSelect(answer, item.id) },
                            onRemoveItem = onRemoveItem,
                        )

                    QuestionOptionUiModel.None -> rvAnswerList.adapter = null
                }
            }
    }
}

private fun RecyclerView.initAnswerItem(
    item: ChallengeQuestionUiModel,
    questionValidator: ChallengeQuestionValidator? = null,
    showTextValidationError: Boolean = false,
    spanCount: Int = 1,
    onItemSelect: (answer: String) -> Unit,
    onRemoveItem: (optionId: String) -> Unit,
) {
    val emptyData = listOf(FormOptionUiModel(0L, item.id, "", item.type, null)).toMutableList()
    val adapter =
        ChallengeAnswersAdapter(
            items = item.options?.toMutableList() ?: emptyData,
            questionValidator = questionValidator,
            showTextValidationErrorOnBind = showTextValidationError,
            selectedAnswerIds = emptySet(),
            onItemSelected = onItemSelect,
            onRemoveItem = onRemoveItem,
        )
    layoutManager = GridLayoutManager(context, spanCount)
    setHasFixedSize(true)
    this.adapter = adapter
}
