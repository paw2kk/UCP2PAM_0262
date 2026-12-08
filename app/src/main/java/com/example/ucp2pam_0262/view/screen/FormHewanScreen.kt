package com.example.ucp2pam_0262.view.screen

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import com.example.ucp2pam_0262.R
import com.example.ucp2pam_0262.viewmodel.AuthViewModel
import com.example.ucp2pam_0262.viewmodel.HewanViewModel
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FormHewanScreen(
    hewanId: Int?,
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit,
    onSessionExpired: () -> Unit
) {
    val isEditMode = hewanId != null && hewanId > 0
    val uiState by hewanViewModel.uiState.collectAsState()
    val context = LocalContext.current

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var isInitialized by remember { mutableStateOf(false) }

    val jenisSuggestions = stringArrayResource(id = R.array.jenis_hewan_suggestions)

    LaunchedEffect(hewanId) {
        if (isEditMode && hewanId != null) {
            hewanViewModel.fetchHewanById(hewanId)
        }
    }

    LaunchedEffect(uiState.selectedHewan, isEditMode) {
        val selected = uiState.selectedHewan
        if (isEditMode && selected != null && selected.id == hewanId && !isInitialized) {
            nama = selected.nama
            jenis = selected.jenis
            harga = selected.harga.toString()
            tanggalLahir = selected.tanggalLahir ?: ""
            status = selected.status
            isInitialized = true
        }
    }

    LaunchedEffect(uiState.sessionExpired) {
        if (uiState.sessionExpired) {
            hewanViewModel.clearTransientMessages()
            authViewModel.logout()
            onSessionExpired()
        }
    }

    LaunchedEffect(uiState.actionSuccessMessage) {
        if (uiState.actionSuccessMessage != null) {
            onNavigateBack()
        }
    }

    val openDatePicker = {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                tanggalLahir = String.format(
                    Locale.US,
                    "%04d-%02d-%02d",
                    year,
                    month + 1,
                    dayOfMonth
                )
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            id = if (isEditMode) R.string.title_edit_hewan else R.string.title_add_hewan
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                navigationIcon = {
                    IconButton(onClick = {
                        hewanViewModel.clearTransientMessages()
                        onNavigateBack()
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(id = R.dimen.padding_lg)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_md))
        ) {
            if (uiState.errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_md))
                    )
                }
            }

            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text(stringResource(id = R.string.label_nama_hewan)) },
                placeholder = { Text(stringResource(id = R.string.placeholder_nama_hewan)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = jenis,
                onValueChange = { jenis = it },
                label = { Text(stringResource(id = R.string.label_jenis_hewan)) },
                placeholder = { Text(stringResource(id = R.string.placeholder_jenis_hewan)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_sm))
            ) {
                jenisSuggestions.forEach { item ->
                    FilterChip(
                        selected = jenis.equals(item, ignoreCase = true),
                        onClick = { jenis = item },
                        label = { Text(item) }
                    )
                }
            }

            OutlinedTextField(
                value = harga,
                onValueChange = { newVal -> harga = newVal.filter { it.isDigit() } },
                label = { Text(stringResource(id = R.string.label_harga)) },
                placeholder = { Text(stringResource(id = R.string.placeholder_harga)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = { tanggalLahir = it },
                label = { Text(stringResource(id = R.string.label_tanggal_lahir_form)) },
                placeholder = { Text(stringResource(id = R.string.placeholder_tanggal_lahir)) },
                trailingIcon = {
                    IconButton(onClick = openDatePicker) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = stringResource(id = R.string.cd_pick_date)
                        )
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = stringResource(id = R.string.label_status_katalog),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = dimensionResource(id = R.dimen.padding_xs))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_lg))
            ) {
                listOf(
                    "tersedia" to stringResource(id = R.string.status_tersedia),
                    "terjual" to stringResource(id = R.string.status_terjual)
                ).forEach { (value, label) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { status = value }
                    ) {
                        RadioButton(
                            selected = status == value,
                            onClick = { status = value }
                        )
                        Text(text = label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_md)))

            Button(
                onClick = {
                    if (isEditMode && hewanId != null) {
                        hewanViewModel.updateHewan(hewanId, nama, jenis, harga, tanggalLahir, status)
                    } else {
                        hewanViewModel.createHewan(nama, jenis, harga, tanggalLahir, status)
                    }
                },
                enabled = !uiState.isSubmitting,
                shape = RoundedCornerShape(dimensionResource(id = R.dimen.corner_md)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(id = R.dimen.button_height_lg))
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = dimensionResource(id = R.dimen.progress_stroke),
                        modifier = Modifier.size(dimensionResource(id = R.dimen.progress_size))
                    )
                } else {
                    Text(
                        text = stringResource(
                            id = if (isEditMode) R.string.btn_save_changes else R.string.btn_add_catalog
                        ),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
