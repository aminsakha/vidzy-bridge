package ir.kidzyland.story.model

enum class EmptyStateCauseUiModel {
    Internet, // no internet connection
    Server, // server errors
    Data, // there is no data
    None, // for disabling the emptyStateView
}
