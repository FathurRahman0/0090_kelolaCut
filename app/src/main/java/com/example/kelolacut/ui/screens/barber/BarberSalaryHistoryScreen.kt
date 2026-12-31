package com.example.kelolacut.ui.screens.barber

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.kelolacut.R
import com.example.kelolacut.domain.model.BarberSalaryHistory
import com.example.kelolacut.ui.components.AppTextField
import com.example.kelolacut.ui.components.EmptyView
import com.example.kelolacut.ui.components.ErrorView
import com.example.kelolacut.ui.components.KelolaCutTopBar
import com.example.kelolacut.ui.components.LoadingView
import com.example.kelolacut.ui.components.RupiahVisualTransformation
import com.example.kelolacut.ui.theme.BorderBeige
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.ForestGreen
import com.example.kelolacut.ui.theme.LightBeige
import com.example.kelolacut.ui.theme.SoftPeach
import com.example.kelolacut.ui.theme.TextSecondary
import com.example.kelolacut.ui.theme.WalnutBrown
import com.example.kelolacut.ui.theme.WarmCream
import com.example.kelolacut.ui.theme.White
import com.example.kelolacut.ui.viewmodel.barber.BarberUiState
import com.example.kelolacut.utils.CurrencyFormatter
import com.example.kelolacut.utils.DateFormatter
import java.time.LocalDate

// Tanggal 1 pada bulan berikutnya, saat gaji baru mulai berlaku
private const val FIRST_DAY_OF_MONTH = 1

@Composable
fun BarberSalaryHistoryScreen(
    state: BarberUiState,
    onBackClick: () -> Unit,
    onChangeSalaryClick: () -> Unit,
    onSalaryInputChange: (String) -> Unit,
    onSubmitSalary: (() -> Unit) -> Unit,
    onRetry: () -> Unit
) {
    val barber = state.selected
    val errorMessage = state.errorMessage
    var showDialog by remember { mutableStateOf(false) }

    if (barber == null) {
        when {
            state.isLoading -> LoadingView()
            errorMessage != null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WarmCream)
                    .padding(Dimens.screenPadding),
                contentAlignment = Alignment.Center
            ) {
                ErrorView(message = errorMessage, onRetry = onRetry)
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .padding(horizontal = Dimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
        contentPadding = PaddingValues(vertical = Dimens.spaceLg)
    ) {
        item {
            KelolaCutTopBar(
                title = stringResource(R.string.salaryhist_title),
                onBackClick = onBackClick
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Dimens.radiusXl),
                colors = CardDefaults.cardColors(containerColor = ForestGreen),
                elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = barber.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                    Spacer(modifier = Modifier.height(Dimens.spaceSm))
                    Text(
                        text = stringResource(R.string.salaryhist_current),
                        style = MaterialTheme.typography.bodySmall,
                        color = White.copy(alpha = Dimens.mutedAlpha)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = CurrencyFormatter.rupiah(barber.currentSalary),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = White,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    onChangeSalaryClick()
                    showDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.primaryButtonHeight),
                shape = RoundedCornerShape(Dimens.radiusMd),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen,
                    contentColor = White
                )
            ) {
                Text(
                    text = stringResource(R.string.salaryhist_change_btn),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(Dimens.spaceXs))
            Text(
                text = stringResource(R.string.salaryhist_list_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )
        }

        if (state.salaryHistory.isEmpty()) {
            item { EmptyView(text = stringResource(R.string.salaryhist_empty)) }
        } else {
            items(items = state.salaryHistory, key = { it.id }) { change ->
                ChangeCard(change = change)
            }
        }
    }

    if (showDialog) {
        val effectiveDate = LocalDate.now().plusMonths(1).withDayOfMonth(FIRST_DAY_OF_MONTH).toString()

        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = White,
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.imePadding(),
            title = {
                Text(
                    text = stringResource(R.string.salaryhist_dialog_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )
            },
            text = {
                Column {
                    AppTextField(
                        label = stringResource(R.string.salaryhist_dialog_field),
                        value = state.salaryInput,
                        onValueChange = onSalaryInputChange,
                        placeholder = stringResource(R.string.salaryhist_hint_amount),
                        errorText = state.salaryErrorRes?.let { stringResource(it) },
                        keyboardType = KeyboardType.Number,
                        prefix = stringResource(R.string.currency_prefix),
                        visualTransformation = remember { RupiahVisualTransformation() },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(Dimens.spaceMd))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SoftPeach, RoundedCornerShape(Dimens.radiusMd))
                            .padding(Dimens.spaceMd)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.salaryhist_dialog_note,
                                DateFormatter.toDisplayLong(effectiveDate)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = WalnutBrown
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { onSubmitSalary { showDialog = false } },
                    enabled = !state.isSaving
                ) {
                    Text(
                        text = stringResource(R.string.action_apply),
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        color = TextSecondary
                    )
                }
            }
        )
    }
}

@Composable
private fun ChangeCard(change: BarberSalaryHistory) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(Dimens.borderWidth, BorderBeige),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
    ) {
        Column(modifier = Modifier.padding(Dimens.spaceLg)) {
            Text(
                text = stringResource(R.string.salaryhist_item_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(
                    R.string.salaryhist_arrow_change,
                    CurrencyFormatter.rupiah(change.previousSalary),
                    CurrencyFormatter.rupiah(change.newSalary)
                ),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = WalnutBrown,
                maxLines = 1,
                softWrap = false
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = Dimens.spaceSm),
                thickness = Dimens.borderWidth,
                color = LightBeige
            )
            Text(
                text = stringResource(
                    R.string.salaryhist_effective,
                    DateFormatter.toDisplayLong(change.effectiveDate)
                ),
                style = MaterialTheme.typography.bodySmall,
                color = ForestGreen
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(
                    R.string.salaryhist_changed_on,
                    DateFormatter.toDisplayLong(change.changeDate)
                ),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
