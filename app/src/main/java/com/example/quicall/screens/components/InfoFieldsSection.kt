package com.example.quicall.screens.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.navigation.NavController
import com.example.quicall.R
import com.example.quicall.data.Constants
import com.example.quicall.data.FormField
import com.example.quicall.screens.add_contact.ContactFormPageUiState

@Composable
fun InfoFieldsSection(
    modifier: Modifier = Modifier,
    uiState: ContactFormPageUiState,
    navController: NavController? = null,
    contactId: String? = null,
    isEditMode: Boolean = false,
    onBackClicked: () -> Unit = {},
    onTextFieldValueChange: (String, FormField) -> Unit = { _, _ -> },
    showTextFieldError: (Boolean, Boolean, FormField) -> Unit = { _, _, _ -> },
    onSaveContact: (String?, Boolean) -> Boolean = {_, _ -> false}
) {
    val nameFieldText = stringResource(R.string.text_field_label_name)
    val lastNameFieldText = stringResource(R.string.text_field_label_lastname)
    val phoneNumberFieldText = stringResource(R.string.text_field_label_phone_number)
    val emailFieldText = stringResource(R.string.text_field_label_email)

    val textFieldModifier = Modifier
        .fillMaxWidth()
        .padding(all = dimensionResource(R.dimen.text_field_padding))
    val keyboardTextOptions = KeyboardOptions(imeAction = ImeAction.Next)
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OutlinedTextField(
            modifier = textFieldModifier,
            value = uiState.name,
            onValueChange = { newValue -> onTextFieldValueChange(newValue, FormField.NAME) },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_person),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface
                )
            },
            label = {
                Text(
                    text = nameFieldText,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            singleLine = true,
            isError = uiState.isNameFieldEmpty,
            supportingText = { if (uiState.isSupportNameTextVisible) Text(stringResource(R.string.support_text_field_empty_name)) },
            keyboardOptions = keyboardTextOptions,
            keyboardActions = KeyboardActions(
                onNext = {
                    if (uiState.name.isNotBlank()) {
                        showTextFieldError(false, false, FormField.NAME)
                        focusManager.moveFocus(FocusDirection.Next)
                    } else {
                        focusManager.moveFocus(FocusDirection.Next)
                    }
                }
            )
        )

        OutlinedTextField(
            modifier = textFieldModifier,
            value = uiState.lastName,
            onValueChange = { newValue -> onTextFieldValueChange(newValue, FormField.LAST_NAME) },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_person),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface
                )
            },
            label = {
                Text(
                    text = lastNameFieldText,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            singleLine = true,
            isError = false,
            supportingText = {},
            keyboardOptions = keyboardTextOptions
        )

        OutlinedTextField(
            modifier = textFieldModifier,
            value = uiState.phoneNumber,
            onValueChange = {
                newValue ->
                if (newValue.all { it.isDigit() } && newValue.length <= Constants.MAX_PHONE_NUMBER_LENGTH) { onTextFieldValueChange(newValue, FormField.PHONE_NUMBER) }
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_add_phone_number),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface
                )
            },
            label = {
                Text(
                    text = phoneNumberFieldText,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            singleLine = true,
            isError = uiState.isPhoneNumberFieldEmpty,
            supportingText = { if (uiState.isSupportPhoneNumberTextVisible) Text(stringResource(R.string.support_text_field_empty_phone_number)) },
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Number
            ),
            keyboardActions = KeyboardActions(
                onNext = {
                    if (uiState.phoneNumber.isNotBlank()) {
                        showTextFieldError(false, false, FormField.PHONE_NUMBER)
                        focusManager.moveFocus(FocusDirection.Next)
                    } else {
                        focusManager.moveFocus(FocusDirection.Next)
                    }
                }
            )
        )

        OutlinedTextField(
            modifier = textFieldModifier,
            value = uiState.email,
            onValueChange = { newValue -> onTextFieldValueChange(newValue, FormField.EMAIL) },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_email),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface
                )
            },
            label = {
                Text(
                    text = emailFieldText,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            singleLine = true,
            isError = false,
            supportingText = {},
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                }
            )
        )

        Row(
            modifier = textFieldModifier,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.btn_save_cancel_space))
        ) {
            Button(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(3f),
                onClick = {
                        if (onSaveContact(contactId, isEditMode)) navController?.popBackStack()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    stringResource(R.string.save_contact_btn),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Button(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(3f),
                onClick = { onBackClicked() },

            ) {
                Text(
                    stringResource(R.string.cancel_contact_btn),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}