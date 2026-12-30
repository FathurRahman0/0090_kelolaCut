package com.example.kelolacut.ui.screens.barber

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import com.example.kelolacut.R
import com.example.kelolacut.ui.components.AppTextField
import com.example.kelolacut.ui.components.DateField
import com.example.kelolacut.ui.components.KelolaCutTopBar
import com.example.kelolacut.ui.components.PhotoPickerField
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
import com.example.kelolacut.utils.BusinessRules
import com.example.kelolacut.utils.CurrencyFormatter

// Tinggi kolom alamat (jumlah baris)
private const val ADDRESS_MIN_LINES = 3

// Formulir tambah dan ubah karyawan (form.id == null berarti tambah baru).
// Tidak ada field Jabatan atau Jadwal sesuai SRS v1.1.
@Composable
fun BarberFormScreen(
    state: BarberUiState,
    onBackClick: () -> Unit,
    onNamaChange: (String) -> Unit,
    onTeleponChange: (String) -> Unit,
    onAlamatChange: (String) -> Unit,
    onTanggalChange: (String) -> Unit,
    onPhotoChange: (String?) -> Unit,
    onStatusChange: (Boolean) -> Unit,
    onSaveClick: () -> Unit
) {
    val form = state.form
    val isNew = form.id == null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.screenPadding, vertical = Dimens.spaceLg)
    ) {
        KelolaCutTopBar(
            title = stringResource(if (isNew) R.string.barber_add_title else R.string.barber_edit_title),
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(Dimens.spaceLg))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimens.radiusLg),
            colors = CardDefaults.cardColors(containerColor = White),
            border = BorderStroke(Dimens.borderWidth, BorderBeige),
            elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
        ) {
            Column(modifier = Modifier.padding(Dimens.spaceLg)) {
                Text(
                    text = stringResource(R.string.barber_form_photo_card),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )
                Spacer(modifier = Modifier.height(Dimens.spaceMd))
                PhotoPickerField(
                    photoPath = form.foto,
                    onPhotoChanged = onPhotoChange
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spaceMd))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimens.radiusLg),
            colors = CardDefaults.cardColors(containerColor = White),
            border = BorderStroke(Dimens.borderWidth, BorderBeige),
            elevation = CardDefaults.cardElevation(defaultElevation = Dimens.cardElevation)
        ) {
            Column(modifier = Modifier.padding(Dimens.spaceLg)) {
                Text(
                    text = stringResource(R.string.barber_form_info),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                AppTextField(
                    label = stringResource(R.string.barber_field_name),
                    value = form.nama,
                    onValueChange = onNamaChange,
                    placeholder = stringResource(R.string.barber_hint_name),
                    errorText = form.namaErrorRes?.let { stringResource(it) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                AppTextField(
                    label = stringResource(R.string.barber_field_phone),
                    value = form.telepon,
                    onValueChange = onTeleponChange,
                    placeholder = stringResource(R.string.barber_hint_phone),
                    errorText = form.teleponErrorRes?.let { stringResource(it) },
                    keyboardType = KeyboardType.Phone,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                AppTextField(
                    label = stringResource(R.string.barber_field_address),
                    value = form.alamat,
                    onValueChange = onAlamatChange,
                    placeholder = stringResource(R.string.barber_hint_address),
                    singleLine = false,
                    minLines = ADDRESS_MIN_LINES,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(Dimens.spaceMd))

                DateField(
                    label = stringResource(R.string.barber_field_join),
                    dateApi = form.tanggalBergabung,
                    onDateChange = onTanggalChange
                )

                if (isNew) {
                    Spacer(modifier = Modifier.height(Dimens.spaceMd))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SoftPeach, RoundedCornerShape(Dimens.radiusMd))
                            .padding(Dimens.spaceMd)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.barber_initial_salary_note,
                                CurrencyFormatter.rupiah(BusinessRules.INITIAL_SALARY)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = WalnutBrown
                        )
                    }
                } else {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = Dimens.spaceLg),
                        thickness = Dimens.borderWidth,
                        color = LightBeige
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.barber_field_status),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = ForestGreen
                            )
                            Text(
                                text = stringResource(
                                    if (form.isActive) R.string.status_active else R.string.status_inactive
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = form.isActive,
                            onCheckedChange = onStatusChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = White,
                                checkedTrackColor = ForestGreen,
                                uncheckedThumbColor = White,
                                uncheckedTrackColor = BorderBeige,
                                uncheckedBorderColor = BorderBeige
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spaceXl))

        Button(
            onClick = onSaveClick,
            enabled = !state.isSaving,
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
                text = stringResource(if (isNew) R.string.barber_save_new else R.string.barber_save_changes),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(Dimens.spaceLg))
    }
}
