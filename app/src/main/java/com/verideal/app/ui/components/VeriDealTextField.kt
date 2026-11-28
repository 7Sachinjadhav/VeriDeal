package com.verideal.app.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.sp
import com.verideal.app.ui.theme.PrimaryBlue

@Composable
fun veriDealTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color(0xFF172033),
    unfocusedTextColor = Color(0xFF172033),
    disabledTextColor = Color(0xFF64748B),
    errorTextColor = Color(0xFFDC2626),
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    disabledContainerColor = Color(0xFFF8FAFC),
    errorContainerColor = Color.White,
    cursorColor = PrimaryBlue,
    errorCursorColor = Color(0xFFDC2626),
    focusedBorderColor = PrimaryBlue,
    unfocusedBorderColor = Color(0xFFCBD5E1),
    errorBorderColor = Color(0xFFDC2626),
    focusedLabelColor = PrimaryBlue,
    unfocusedLabelColor = Color(0xFF64748B),
    errorLabelColor = Color(0xFFDC2626),
    focusedPlaceholderColor = Color(0xFF94A3B8),
    unfocusedPlaceholderColor = Color(0xFF94A3B8),
    focusedLeadingIconColor = PrimaryBlue,
    unfocusedLeadingIconColor = Color(0xFF64748B),
    errorLeadingIconColor = Color(0xFFDC2626),
    focusedTrailingIconColor = Color(0xFF64748B),
    unfocusedTrailingIconColor = Color(0xFF94A3B8),
    errorTrailingIconColor = Color(0xFFDC2626)
)

val veriDealTextStyle = TextStyle(
    color = Color(0xFF172033),
    fontSize = 15.sp,
    fontWeight = FontWeight.Medium
)

@Composable
fun VeriDealTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    enabled: Boolean = true,
    isError: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        singleLine = singleLine,
        maxLines = maxLines,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        enabled = enabled,
        isError = isError,
        textStyle = veriDealTextStyle,
        colors = veriDealTextFieldColors()
    )
}
