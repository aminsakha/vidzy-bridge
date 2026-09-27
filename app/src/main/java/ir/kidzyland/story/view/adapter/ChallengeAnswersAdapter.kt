package ir.kidzyland.story.view.adapter

import android.content.Context
import android.os.Build
import android.text.*
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.annotation.RequiresApi
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ir.kidzyland.domain.models.challenge.ChallengeQuestionValidator
import ir.kidzyland.story.R
import ir.kidzyland.story.databinding.RowAnswerImageChoiceBinding
import ir.kidzyland.story.databinding.RowAnswerRadioBinding
import ir.kidzyland.story.databinding.RowAnswerTextAreaBinding
import ir.kidzyland.story.model.challenge.FormOptionUiModel
import ir.kidzyland.story.model.challenge.QuestionOptionUiModel
import ir.kidzyland.story.view.adapter.basaAdapter.BaseRecyclerAdapter
import ir.kidzyland.story.view.utils.extension.loadImageWithRetry

class ChallengeAnswersAdapter(
    private val items: MutableList<FormOptionUiModel>,
    private val questionImageIsNull: Boolean,
    private val selectedAnswerIds: Set<String>,
    private val maxSelection: Int = 4,
    private val validator: ChallengeQuestionValidator? = null,
    private val onItemSelected: (String) -> Unit,
    private val onRemoveItem: ((String) -> Unit)? = null,
) : BaseRecyclerAdapter<FormOptionUiModel, RecyclerView.ViewHolder>(items) {

    companion object {
        private const val DEFAULT_TEXT_BOX_MAX_LENGTH = 45
        private const val DEFAULT_TEXT_AREA_MAX_LENGTH = 500
        private const val DEFAULT_MIN_LENGTH = 0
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
                throw kotlin.IllegalArgumentException("Unknown question type at position $position")

            else ->
                throw kotlin.IllegalArgumentException("Unknown question type at position $position")
        }
    }

    private var selectedPosition = RecyclerView.NO_POSITION
    private val selectedPositions = mutableSetOf<Int>()
    private var isNewSelection = false

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_TEXT_BOX -> {
                val binding = RowAnswerTextAreaBinding.inflate(LayoutInflater.from(parent.context))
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

            else -> throw kotlin.IllegalStateException("Unknown view type")
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)
        when (holder) {
            is TextBoxAnswerViewHolder -> holder.bind(item)
            is TextAreaAnswerViewHolder -> holder.bind(item)
            is RadioAnswerViewHolder -> holder.bind(item, position)
            is CheckBoxAnswerViewHolder -> holder.bind(item, position)
            is ImageChoiceAnswerViewHolder -> holder.bind(item, position)
        }
    }

    inner class TextBoxAnswerViewHolder(private val binding: RowAnswerTextAreaBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private var textWatcher: TextWatcher? = null

        fun bind(item: FormOptionUiModel) {
            bindTextAnswer(
                binding = binding,
                previousWatcher = textWatcher,
                onWatcherAttached = { textWatcher = it },
                item = item,
                defaultMaxLength = DEFAULT_TEXT_BOX_MAX_LENGTH,
            )
        }
    }

    inner class TextAreaAnswerViewHolder(private val binding: RowAnswerTextAreaBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private var textWatcher: TextWatcher? = null

        fun bind(item: FormOptionUiModel) {
            bindTextAnswer(
                binding = binding,
                previousWatcher = textWatcher,
                onWatcherAttached = { textWatcher = it },
                item = item,
                defaultMaxLength = DEFAULT_TEXT_AREA_MAX_LENGTH,
            )
        }
    }

    private fun bindTextAnswer(
        binding: RowAnswerTextAreaBinding,
        previousWatcher: TextWatcher?,
        onWatcherAttached: (TextWatcher) -> Unit,
        item: FormOptionUiModel,
        defaultMaxLength: Int,
    ) =
        with(binding) {
            val previousText = selectedAnswerIds.firstOrNull { it != item.questionId.toString() }
            val maxLength = validator?.maxLength ?: defaultMaxLength
            val minLength = validator?.minLength ?: DEFAULT_MIN_LENGTH
            val regex = validator?.regex?.takeIf { it.isNotBlank() }

            if (questionImageIsNull)
                textInputLayout.post {
                    textInputLayout.layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
                    textInputLayout.requestLayout()
                }

            textInputLayout.counterMaxLength = maxLength
            edtQuestion.filters = arrayOf(InputFilter.LengthFilter(maxLength))
            edtQuestion.setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    edtQuestion.clearFocus()
                    val inputMethodManager =
                        edtQuestion.context.getSystemService(Context.INPUT_METHOD_SERVICE)
                            as InputMethodManager
                    inputMethodManager.hideSoftInputFromWindow(edtQuestion.windowToken, 0)
                    true
                } else {
                    false
                }
            }

            if (questionImageIsNull) edtQuestion.minLines = 3

            previousWatcher?.let { edtQuestion.removeTextChangedListener(it) }

            var hasUserEdited = false
            var isProgrammaticTextChange = false
            val watcher =
                object : TextWatcher {
                    override fun afterTextChanged(s: Editable?) {
                        val value = s?.toString().orEmpty()
                        val isValid =
                            isTextValueValid(value = value, minLength = minLength, regex = regex)
                        if (!isProgrammaticTextChange) {
                            hasUserEdited = true
                        }
                        val shouldShowError = hasUserEdited && value.isNotBlank() && !isValid

                        textInputLayout.error =
                            if (shouldShowError) {
                                textInputLayout.context.getString(
                                    R.string.challenge_invalid_input_error_text
                                )
                            } else {
                                null
                            }
                        textInputLayout.isErrorEnabled = shouldShowError

                        if (isValid) onItemSelected(value) else onItemSelected("")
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

            edtQuestion.addTextChangedListener(watcher)
            onWatcherAttached(watcher)

            val resolvedPreviousText = previousText.orEmpty()
            if (edtQuestion.text?.toString() != resolvedPreviousText) {
                edtQuestion.setText(resolvedPreviousText)
                edtQuestion.setSelection(resolvedPreviousText.length)
            } else {
                val isValid =
                    isTextValueValid(
                        value = resolvedPreviousText,
                        minLength = minLength,
                        regex = regex,
                    )
                textInputLayout.error = null
                textInputLayout.isErrorEnabled = false

                if (isValid) onItemSelected(resolvedPreviousText) else onItemSelected("")
            }
        }

    private fun isTextValueValid(value: String, minLength: Int, regex: String?): Boolean {
        if (value.isBlank()) {
            val hasLengthRule = minLength > DEFAULT_MIN_LENGTH
            val hasRegexRule = !regex.isNullOrBlank()
            return !hasLengthRule && !hasRegexRule
        }

        if (value.length < minLength) {
            return false
        }

        if (!regex.isNullOrBlank()) {
            val matchesRegex = runCatching { Regex(regex).matches(value) }.getOrDefault(false)
            if (!matchesRegex) {
                return false
            }
        }

        return true
    }

    inner class RadioAnswerViewHolder(private val binding: RowAnswerRadioBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: FormOptionUiModel, position: Int) =
            with(binding.btnAnswer) {
                // Enable marquee scrolling
                post { isSelected = true }
                val answerId = item.id.toString()

                if (selectedAnswerIds.contains(answerId) && !isNewSelection) {
                    selectedPosition = layoutPosition
                    onItemSelected(answerId)
                    isNewSelection = true
                }

                val isSelected = getBindingAdapterPosition() == selectedPosition

                text = item.title

                if (isSelected) {
                    setBackgroundResource(R.drawable.bg_button_primary)
                    setTextColor(ContextCompat.getColor(context, R.color.white))
                } else {
                    setBackgroundResource(R.drawable.bg_button_outline)
                    setTextColor(ContextCompat.getColor(context, R.color.primary_color_500))
                }

                setOnClickListener {
                    val previousPosition = selectedPosition
                    selectedPosition = layoutPosition
                    notifyItemChanged(previousPosition)
                    notifyItemChanged(selectedPosition)
                    onItemSelected(answerId)
                }

                if (questionImageIsNull) {
                    layoutParams =
                        (layoutParams as ConstraintLayout.LayoutParams).apply {
                            setMargins(
                                if (position % 2 == 0) 0
                                else resources.getDimension(R.dimen.margin_padding_normal).toInt(),
                                resources.getDimension(R.dimen.margin_padding_normal).toInt(),
                                if (position % 2 == 0)
                                    resources.getDimension(R.dimen.margin_padding_normal).toInt()
                                else 0,
                                resources.getDimension(R.dimen.margin_padding_xSmall).toInt(),
                            )
                            height = resources.getDimensionPixelSize(R.dimen.primary_btn_height)
                        }
                }
            }
    }

    inner class CheckBoxAnswerViewHolder(private val binding: RowAnswerRadioBinding) :
        RecyclerView.ViewHolder(binding.root) {
        @RequiresApi(Build.VERSION_CODES.M)
        fun bind(item: FormOptionUiModel, position: Int) =
            with(binding.btnAnswer) {
                // Enable marquee scrolling
                post { isSelected = true }
                val answerId = item.id.toString()
                val isSelected = selectedPositions.contains(position)

                text = item.title

                if (isSelected) {
                    setBackgroundResource(R.drawable.bg_button_primary)
                    setTextColor(ContextCompat.getColor(context, R.color.white))
                } else {
                    setBackgroundResource(R.drawable.bg_button_outline)
                    setTextColor(ContextCompat.getColor(context, R.color.primary_color_500))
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

                if (questionImageIsNull) {
                    layoutParams =
                        (layoutParams as ConstraintLayout.LayoutParams).apply {
                            setMargins(
                                if (position % 2 == 0) 0
                                else resources.getDimension(R.dimen.margin_padding_normal).toInt(),
                                resources.getDimension(R.dimen.margin_padding_normal).toInt(),
                                if (position % 2 == 0)
                                    resources.getDimension(R.dimen.margin_padding_normal).toInt()
                                else 0,
                                resources.getDimension(R.dimen.margin_padding_xSmall).toInt(),
                            )
                            height = resources.getDimensionPixelSize(R.dimen.primary_btn_height)
                        }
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

                imgAnswer.apply { loadImageWithRetry(imageUrl = item.imageUrl) }

                cardItem.apply {
                    strokeColor =
                        if (isSelected) ContextCompat.getColor(context, R.color.primary_color_700)
                        else ContextCompat.getColor(context, R.color.primary_color_400)

                    if (!questionImageIsNull) {
                        layoutParams =
                            (layoutParams as ConstraintLayout.LayoutParams).apply {
                                setMargins(
                                    if (position % 2 == 0) 0
                                    else
                                        resources
                                            .getDimension(R.dimen.margin_padding_normal)
                                            .toInt(),
                                    0,
                                    if (position % 2 == 0)
                                        resources
                                            .getDimension(R.dimen.margin_padding_normal)
                                            .toInt()
                                    else 0,
                                    resources.getDimension(R.dimen.margin_padding_normal).toInt(),
                                )
                            }
                    }
                }

                root.setOnClickListener {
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

    fun setPreSelectedAnswers() {
        selectedPositions.clear()
        items.forEachIndexed { index, item ->
            if (selectedAnswerIds.contains(item.id.toString())) {
                selectedPositions.add(index)
                onItemSelected(item.id.toString())
            }
        }
        notifyDataSetChanged()
    }
}
