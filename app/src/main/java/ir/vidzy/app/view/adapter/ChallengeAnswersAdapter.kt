package ir.vidzy.app.view.adapter

import android.os.Build
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import ir.vidzy.app.R
import ir.vidzy.app.databinding.RowAnswerImageChoiceBinding
import ir.vidzy.app.databinding.RowAnswerRadioBinding
import ir.vidzy.app.databinding.RowAnswerTextAreaBinding
import ir.vidzy.app.databinding.RowAnswerTextBoxBinding
import ir.vidzy.app.model.FormOptionUiModel
import ir.vidzy.app.model.QuestionOptionUiModel
import ir.vidzy.app.util.extension.bindImageUrl
import ir.vidzy.domain.model.ChallengeQuestionValidator

class ChallengeAnswersAdapter(
    items: MutableList<FormOptionUiModel>,
    private val questionValidator: ChallengeQuestionValidator? = null,
    private val showTextValidationErrorOnBind: Boolean = false,
    private val maxSelection: Int = 4,
    private val selectedAnswerIds: Set<String> = emptySet(),
    private val onItemSelected: (String) -> Unit,
    private val onRemoveItem: ((String) -> Unit)? = null,
) : BaseRecyclerAdapter<FormOptionUiModel, RecyclerView.ViewHolder>(items) {

    companion object {
        private const val DEFAULT_TEXT_BOX_MAX_LENGTH = 45
        private const val DEFAULT_TEXT_AREA_MAX_LENGTH = 500
        private const val VIEW_TYPE_TEXT_BOX = 1
        private const val VIEW_TYPE_TEXT_AREA = 2
        private const val VIEW_TYPE_RADIO = 3
        private const val VIEW_TYPE_CHECK_BOX = 4
        private const val VIEW_TYPE_CHECK_IMAGE_CHOICE = 5
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position).type) {
            is QuestionOptionUiModel.TextBox -> VIEW_TYPE_TEXT_BOX
            is QuestionOptionUiModel.TextArea -> VIEW_TYPE_TEXT_AREA
            is QuestionOptionUiModel.Radio -> VIEW_TYPE_RADIO
            is QuestionOptionUiModel.ChackBox -> VIEW_TYPE_CHECK_BOX
            is QuestionOptionUiModel.ImageChoice -> VIEW_TYPE_CHECK_IMAGE_CHOICE
            is QuestionOptionUiModel.None ->
                throw IllegalArgumentException("Unknown question type at position $position")
        }
    }

    private var selectedPosition = RecyclerView.NO_POSITION
    private val selectedPositions = mutableSetOf<Int>()
    private var isNewSelection = false
    private var shouldShowTextValidationError = showTextValidationErrorOnBind

    private val questionType: QuestionOptionUiModel? = allItems.firstOrNull()?.type
    private val maxLength: Int?
        get() =
            when (questionType) {
                QuestionOptionUiModel.TextBox ->
                    questionValidator?.maxLength ?: DEFAULT_TEXT_BOX_MAX_LENGTH
                QuestionOptionUiModel.TextArea ->
                    questionValidator?.maxLength ?: DEFAULT_TEXT_AREA_MAX_LENGTH
                else -> null
            }

    fun showTextValidationError() {
        shouldShowTextValidationError = true
        notifyDataSetChanged()
    }

    private fun applyTextInputRules(maxLength: Int?, text: String): Boolean {
        if (maxLength != null && text.length > maxLength) return false

        val minLength = questionValidator?.minLength
        if (minLength != null && text.length < minLength) return false

        val regex = questionValidator?.regex
        if (!regex.isNullOrEmpty()) {
            val matches = runCatching { Regex(regex).matches(text) }.getOrElse { true }
            if (!matches) return false
        }

        return true
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_TEXT_BOX -> {
                val binding = RowAnswerTextBoxBinding.inflate(LayoutInflater.from(parent.context))
                TextBoxAnswerViewHolder(binding)
            }

            VIEW_TYPE_TEXT_AREA -> {
                val binding = RowAnswerTextAreaBinding.inflate(LayoutInflater.from(parent.context))
                TextAreaAnswerViewHolder(binding)
            }

            VIEW_TYPE_RADIO -> {
                val binding = RowAnswerRadioBinding.inflate(LayoutInflater.from(parent.context))
                RadioAnswerViewHolder(binding)
            }

            VIEW_TYPE_CHECK_BOX -> {
                val binding = RowAnswerRadioBinding.inflate(LayoutInflater.from(parent.context))
                CheckBoxAnswerViewHolder(binding)
            }

            VIEW_TYPE_CHECK_IMAGE_CHOICE -> {
                val binding =
                    RowAnswerImageChoiceBinding.inflate(LayoutInflater.from(parent.context))
                ImageChoiceAnswerViewHolder(binding)
            }

            else -> throw IllegalStateException("Unknown view type")
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)
        when (holder) {
            is TextBoxAnswerViewHolder -> holder.bind(item)
            is TextAreaAnswerViewHolder -> holder.bind(item)
            is RadioAnswerViewHolder -> holder.bind(item)
            is CheckBoxAnswerViewHolder -> holder.bind(item, position)
            is ImageChoiceAnswerViewHolder -> holder.bind(item, position)
        }
    }

    inner class TextBoxAnswerViewHolder(private val binding: RowAnswerTextBoxBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private var watcher: TextWatcher? = null

        private fun showError() {
            binding.textInputLayout.error = " "
        }

        private fun clearError() {
            binding.textInputLayout.error = null
        }

        private fun updateValidationState(answer: String) {
            if (applyTextInputRules(maxLength, answer)) clearError() else showError()
        }

        fun bind(item: FormOptionUiModel) =
            with(binding) {
                val previousText = selectedAnswerIds.firstOrNull {
                    it != item.questionId.toString()
                }

                maxLength?.let { configuredMaxLength ->
                    textInputLayout.counterMaxLength = configuredMaxLength
                    edtQuestion.filters = arrayOf(InputFilter.LengthFilter(configuredMaxLength))
                }

                if (!previousText.isNullOrEmpty() && edtQuestion.text?.toString() != previousText) {
                    edtQuestion.setText(previousText)
                    edtQuestion.post {
                        val safeOffset =
                            previousText.length.coerceAtMost(edtQuestion.text?.length ?: 0)
                        runCatching { edtQuestion.setSelection(safeOffset) }
                    }
                    onItemSelected(previousText)
                }

                watcher?.let { edtQuestion.removeTextChangedListener(it) }
                edtQuestion.addTextChangedListener(
                    object : TextWatcher {
                            override fun afterTextChanged(s: Editable?) {
                                val answer = s?.toString().orEmpty()
                                updateValidationState(answer)
                                onItemSelected(answer)
                            }

                            override fun beforeTextChanged(
                                s: CharSequence?,
                                start: Int,
                                count: Int,
                                after: Int,
                            ) {}

                            override fun onTextChanged(
                                s: CharSequence?,
                                start: Int,
                                before: Int,
                                count: Int,
                            ) {}
                        }
                        .also { watcher = it }
                )

                if (shouldShowTextValidationError) {
                    val answer = edtQuestion.text?.toString().orEmpty()
                    updateValidationState(answer)
                    shouldShowTextValidationError = false
                } else {
                    clearError()
                }
            }
    }

    inner class TextAreaAnswerViewHolder(private val binding: RowAnswerTextAreaBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private var watcher: TextWatcher? = null

        private fun showError() {
            binding.textInputLayout.error = " "
        }

        private fun clearError() {
            binding.textInputLayout.error = null
        }

        private fun updateValidationState(answer: String) {
            if (applyTextInputRules(maxLength, answer)) clearError() else showError()
        }

        fun bind(item: FormOptionUiModel) =
            with(binding) {
                val previousText = selectedAnswerIds.firstOrNull {
                    it != item.questionId.toString()
                }

                maxLength?.let { configuredMaxLength ->
                    textInputLayout.counterMaxLength = configuredMaxLength
                    edtQuestion.filters = arrayOf(InputFilter.LengthFilter(configuredMaxLength))
                }

                if (!previousText.isNullOrEmpty() && edtQuestion.text?.toString() != previousText) {
                    edtQuestion.setText(previousText)
                    edtQuestion.post {
                        val safeOffset =
                            previousText.length.coerceAtMost(edtQuestion.text?.length ?: 0)
                        runCatching { edtQuestion.setSelection(safeOffset) }
                    }
                    onItemSelected(previousText)
                }

                watcher?.let { edtQuestion.removeTextChangedListener(it) }
                edtQuestion.addTextChangedListener(
                    object : TextWatcher {
                            override fun afterTextChanged(s: Editable?) {
                                val answer = s?.toString().orEmpty()
                                updateValidationState(answer)
                                onItemSelected(answer)
                            }

                            override fun beforeTextChanged(
                                s: CharSequence?,
                                start: Int,
                                count: Int,
                                after: Int,
                            ) {}

                            override fun onTextChanged(
                                s: CharSequence?,
                                start: Int,
                                before: Int,
                                count: Int,
                            ) {}
                        }
                        .also { watcher = it }
                )

                if (shouldShowTextValidationError) {
                    val answer = edtQuestion.text?.toString().orEmpty()
                    updateValidationState(answer)
                    shouldShowTextValidationError = false
                } else {
                    clearError()
                }
            }
    }

    inner class RadioAnswerViewHolder(private val binding: RowAnswerRadioBinding) :
        RecyclerView.ViewHolder(binding.root) {
        @RequiresApi(Build.VERSION_CODES.M)
        fun bind(item: FormOptionUiModel) =
            with(binding.btnAnswer) {
                val answerId = item.id.toString()
                if (selectedAnswerIds.contains(answerId) && !isNewSelection) {
                    selectedPosition = layoutPosition
                    onItemSelected(answerId)
                    isNewSelection = true
                }

                val isSelected = getBindingAdapterPosition() == selectedPosition

                text = item.title

                if (isSelected) {
                    setBackgroundColor(
                        context.resources.getColor(R.color.primary_color_purple_500, null)
                    )
                    setTextColor(context.resources.getColor(R.color.white, null))
                } else {
                    setBackgroundColor(
                        context.resources.getColor(R.color.primary_color_purple_25, null)
                    )
                    setTextColor(context.resources.getColor(R.color.primary_color_purple_500, null))
                }

                setOnClickListener {
                    val previousPosition = selectedPosition
                    selectedPosition = layoutPosition
                    notifyItemChanged(previousPosition)
                    notifyItemChanged(selectedPosition)
                    onItemSelected(answerId)
                }
            }
    }

    inner class CheckBoxAnswerViewHolder(private val binding: RowAnswerRadioBinding) :
        RecyclerView.ViewHolder(binding.root) {
        @RequiresApi(Build.VERSION_CODES.M)
        fun bind(item: FormOptionUiModel, position: Int) =
            with(binding.btnAnswer) {
                val answerId = item.id.toString()
                val isSelected = selectedPositions.contains(position)

                text = item.title

                if (isSelected) {
                    setBackgroundColor(context.getColor(R.color.primary_color_purple_500))
                    setTextColor(context.getColor(R.color.white))
                } else {
                    setBackgroundColor(context.getColor(R.color.primary_color_purple_25))
                    setTextColor(context.getColor(R.color.primary_color_purple_500))
                }

                setOnClickListener {
                    if (isSelected) {
                        selectedPositions.remove(position)
                        onRemoveItem?.invoke(answerId)
                    } else {
                        if (selectedPositions.size < maxSelection) {
                            selectedPositions.add(position)
                            onItemSelected(answerId)
                        } else return@setOnClickListener
                    }

                    notifyItemChanged(position)
                }
            }
    }

    inner class ImageChoiceAnswerViewHolder(private val binding: RowAnswerImageChoiceBinding) :
        RecyclerView.ViewHolder(binding.root) {
        @RequiresApi(Build.VERSION_CODES.M)
        fun bind(item: FormOptionUiModel, position: Int) =
            with(binding) {
                val answerId = item.id.toString()
                val isSelected = selectedPositions.contains(position)

                imgAnswer.apply { bindImageUrl(imageUrl = item.imageUrl, cornerRadius = 0F) }

                cardItem.apply {
                    strokeColor =
                        if (isSelected)
                            context.resources.getColor(R.color.primary_color_purple_500, null)
                        else context.resources.getColor(R.color.primary_color_purple_50, null)
                }

                root.setOnClickListener {
                    val currentPosition = bindingAdapterPosition
                    if (currentPosition == RecyclerView.NO_POSITION) return@setOnClickListener

                    val isCurrentItemSelected = selectedPositions.contains(currentPosition)
                    if (isCurrentItemSelected) {
                        selectedPositions.remove(currentPosition)
                        onRemoveItem?.invoke(answerId)
                        cardItem.strokeColor =
                            root.context.resources.getColor(R.color.primary_color_purple_50, null)
                    } else {
                        if (selectedPositions.size < maxSelection) {
                            selectedPositions.add(currentPosition)
                            onItemSelected(answerId)
                            cardItem.strokeColor =
                                root.context.resources.getColor(
                                    R.color.primary_color_purple_500,
                                    null,
                                )
                        } else return@setOnClickListener
                    }
                }
            }
    }

    fun setPreSelectedAnswers() {
        selectedPositions.clear()
        allItems.forEachIndexed { index, item ->
            if (selectedAnswerIds.contains(item.id.toString())) {
                selectedPositions.add(index)
                onItemSelected(item.id.toString())
            }
        }
        notifyDataSetChanged()
    }
}
