
package ua.kpi.its.arch.result

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.KoinApplicationPreview
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ua.kpi.its.arch.ResultScreenTestTag
import ua.kpi.its.arch.di.appModule
import ua.kpi.its.arch.resources.Res
import ua.kpi.its.arch.resources.compose_multiplatform
import ua.kpi.its.arch.resources.result_image_description
import ua.kpi.its.arch.resources.return_to_form

@Composable
fun ResultScreen(
    value: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ResultViewModel = koinViewModel { parametersOf(value) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text(
            text = if (state.showSalary) {
                state.salary.toString()
            } else {
                state.rank
            },
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.testTag(ResultScreenTestTag.ResultText.tag),
        )

        Image(
            painter = painterResource(Res.drawable.compose_multiplatform),
            contentDescription = stringResource(Res.string.result_image_description),
            modifier = Modifier
                .size(180.dp)
                .clickable { viewModel.toggleResult() }
                .testTag(ResultScreenTestTag.ResultImage.tag),
        )

        Button(
            onClick = onClick,
            modifier = Modifier.testTag(ResultScreenTestTag.ReturnButton.tag),
        ) {
            Text(stringResource(Res.string.return_to_form))
        }
    }
}

@Composable
fun FinalScreenPreview() {
    KoinApplicationPreview(application = { modules(appModule) }) {
        ResultScreen(value = 1000.0, onClick = {})
    }
}
