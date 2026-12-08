package com.example.ucp2pam_0262.view.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.ucp2pam_0262.R
import java.text.NumberFormat
import java.util.Locale

@Composable
fun formatRupiah(amount: Int): String {
    val formattedNumber = NumberFormat.getNumberInstance(Locale("in", "ID")).format(amount)
    return stringResource(id = R.string.currency_format, formattedNumber)
}
