
package ua.kpi.its.arch.edit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.KoinApplicationPreview
import org.koin.compose.viewmodel.koinViewModel
import ua.kpi.its.arch.EditScreenTestTag
import ua.kpi.its.arch.data.EmployeeRole
import ua.kpi.its.arch.di.appModule
import ua.kpi.its.arch.resources.Res
import ua.kpi.its.arch.resources.base_salary
import ua.kpi.its.arch.resources.calculate_salary
import ua.kpi.its.arch.resources.developer
import ua.kpi.its.arch.resources.designer
import ua.kpi.its.arch.resources.efficiency
import ua.kpi.its.arch.resources.experience
import ua.kpi.its.arch.resources.invalid_efficiency
import ua.kpi.its.arch.resources.required_field
import ua.kpi.its.arch.resources.role


@Composable
fun EditScreen(
    onClick: (Double) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = state.baseSalary,
            onValueChange = viewModel::onBaseSalaryChange,
            label = { Text(stringResource(Res.string.base_salary)) },
            isError = state.baseSalaryError,
            supportingText = {
                if (state.baseSalaryError) {
                    Text(stringResource(Res.string.required_field))
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
                .fillMaxWidth()
                .then(Modifier.testTag(EditScreenTestTag.BaseSalaryInput.tag)),
            singleLine = true,
        )

        OutlinedTextField(
            value = state.experience,
            onValueChange = viewModel::onExperienceChange,
            label = { Text(stringResource(Res.string.experience)) },
            isError = state.experienceError,
            supportingText = {
                if (state.experienceError) {
                    Text(stringResource(Res.string.required_field))
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(EditScreenTestTag.ExperienceInput.tag),
            singleLine = true,
        )

        Text(
            text = stringResource(Res.string.role),
            style = MaterialTheme.typography.titleMedium,
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = state.role == EmployeeRole.Developer,
                onClick = { viewModel.onRoleChange(EmployeeRole.Developer) },
            )
            Text(
                text = stringResource(Res.string.developer),
                modifier = Modifier.padding(end = 16.dp),
            )

            RadioButton(
                selected = state.role == EmployeeRole.Designer,
                onClick = { viewModel.onRoleChange(EmployeeRole.Designer) },
            )
            Text(text = stringResource(Res.string.designer))
        }

        AnimatedVisibility(visible = state.role == EmployeeRole.Designer) {
            OutlinedTextField(
                value = state.efficiency,
                onValueChange = viewModel::onEfficiencyChange,
                label = { Text(stringResource(Res.string.efficiency)) },
                isError = state.efficiencyError,
                supportingText = {
                    if (state.efficiencyError) {
                        Text(stringResource(Res.string.invalid_efficiency))
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(EditScreenTestTag.EfficiencyInput.tag),
                singleLine = true,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                viewModel.calculateSalary()?.let(onClick)
            },
            enabled = state.isFormValid,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(EditScreenTestTag.GetSalaryButton.tag),
        ) {
            Text(stringResource(Res.string.calculate_salary))
        }
    }
}

@Composable
fun EditScreenPreview() {
    KoinApplicationPreview(application = { modules(appModule) }) {
        EditScreen({})
    }
}
