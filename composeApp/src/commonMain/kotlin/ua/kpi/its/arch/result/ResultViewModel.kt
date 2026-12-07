package ua.kpi.its.arch.result

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ua.kpi.its.arch.data.SalaryRepository

data class ResultUiState(
    val salary: Double,
    val rank: String,
    val showSalary: Boolean = false,
)

class ResultViewModel(
    private val repository: SalaryRepository,
    val salary: Double,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ResultUiState(
            salary = salary,
            rank = repository.rankFor(salary),
        )
    )

    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()

    fun toggleResult() {
        _uiState.value = _uiState.value.copy(
            showSalary = !_uiState.value.showSalary
        )
    }
}
