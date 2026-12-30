package com.example.kelolacut.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import com.example.kelolacut.R
import com.example.kelolacut.data.local.storage.PhotoStorage
import com.example.kelolacut.ui.theme.Dimens
import com.example.kelolacut.ui.theme.SoftTan

// Pemilih foto karyawan. Foto dipilih dari galeri, disimpan ke penyimpanan lokal aplikasi,
// lalu alamat filenya dikirim lewat onPhotoChanged (null = foto dihapus).
@Composable
fun PhotoPickerField(
    photoPath: String?,
    onPhotoChanged: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val storage = remember { PhotoStorage(context) }
    val scope = rememberCoroutineScope()

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val saved = storage.savePhoto(uri)
                if (saved == null) {
                    Toast.makeText(context, context.getString(R.string.photo_save_failed), Toast.LENGTH_LONG).show()
                } else {
                    // Foto lama dihapus supaya tidak menumpuk di penyimpanan
                    storage.deletePhoto(photoPath)
                    onPhotoChanged(saved)
                }
            }
        }
    }

    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.photo_label),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(modifier = Modifier.height(Dimens.spaceXs))

        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceLg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(Dimens.photoSize)
                    .clip(RoundedCornerShape(Dimens.radiusMd))
                    .background(SoftTan),
                contentAlignment = Alignment.Center
            ) {
                if (photoPath.isNullOrBlank()) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = stringResource(R.string.cd_photo),
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(Dimens.iconLg)
                    )
                } else {
                    AsyncImage(
                        model = photoPath,
                        contentDescription = stringResource(R.string.cd_photo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(Dimens.photoSize)
                    )
                }
            }

            Column {
                OutlinedButton(
                    onClick = {
                        launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                ) {
                    Text(
                        text = stringResource(
                            if (photoPath.isNullOrBlank()) R.string.photo_pick else R.string.photo_change
                        )
                    )
                }
                if (!photoPath.isNullOrBlank()) {
                    TextButton(
                        onClick = {
                            scope.launch {
                                storage.deletePhoto(photoPath)
                                onPhotoChanged(null)
                            }
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.photo_remove),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
