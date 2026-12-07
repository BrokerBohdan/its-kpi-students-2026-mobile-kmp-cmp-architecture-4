
package ua.kpi.its.arch.edit

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ua.kpi.its.arch.data.EmployeeRole
import ua.kpi.its.arch.data.SalaryRepository

data class EditUiState(
    val baseSalary: String = "",
    val experience: String = "",
    val efficiency: String = "1.0",
    val role: EmployeeRole = EmployeeRole.Developer,
    val baseSalaryError: Boolean = false,
    val experienceError: Boolean = false,
    val efficiencyError: Boolean = false,
    val isFormValid: Boolean = false,
)

class EditViewModel(
    private val repository: SalaryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditUiState())
    val uiState: StateFlow<EditUiState> = _uiState.asStateFlow()

    fun onBaseSalaryChange(value: String) {
        if (value.isEmpty() || value.all { it.isDigit() || it == '.' }) {
            updateState { copy(baseSalary = value) }
        }
    }

    fun onExperienceChange(value: String) {
        if (value.isEmpty() || value.all { it.isDigit() }) {
            updateState { copy(experience = value) }
        }
    }

    fun onEfficiencyChange(value: String) {
        if (value.isEmpty() || value.all { it.isDigit() || it == '.' }) {
            updateState { copy(efficiency = value) }
        }
    }

    fun onRoleChange(role: EmployeeRole) {
        updateState { copy(role = role) }
    }

    private fun updateState(
        transform: EditUiState.() -> EditUiState,
    ) {
        val updated = _uiState.value.transform()

        val baseSalary = updated.baseSalary.toDoubleOrNull()
        val experience = updated.experience.toIntOrNull()
        val efficiency = updated.efficiency.toDoubleOrNull()

        val baseSalaryError = baseSalary == null || baseSalary <= 0.0
        val experienceError = experience == null || experience < 0
        val efficiencyError = updated.role == EmployeeRole.Designer &&
            (efficiency == null || efficiency !in 0.0..1.0)

        _uiState.value = updated.copy(
            baseSalaryError = baseSalaryError,
            experienceError = experienceError,
            efficiencyError = efficiencyError,
            isFormValid = !baseSalaryError &&
                !experienceError &&
                !efficiencyError,
        )
    }

    fun calculateSalary(): Double? {
        val state = _uiState.value

        val baseSalary = state.baseSalary.toDoubleOrNull()
        val experience = state.experience.toIntOrNull()
        val efficiency = state.efficiency.toDoubleOrNull()

        if (baseSalary == null || experience == null || efficiency == null) {
            return null
        }

        if (baseSalary <= 0.0 || experience < 0) {
            return null
        }

        if (state.role == EmployeeRole.Designer && efficiency !in 0.0..1.0) {
            return null
        }

        return repository.calculateSalary(
            baseSalary = baseSalary,
            experience = experience,
            role = state.role,
            efficiency = efficiency,
        )
    }
}
