package app.lifelog.nikki.presentation

sealed interface OperationState {
    data object Idle : OperationState
    data class Loading(val message: String? = null) : OperationState
    data class Success(val message: String? = null) : OperationState
    data class Error(val message: String) : OperationState
}
