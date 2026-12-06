package com.example.quicall.screens.add_contact

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.example.quicall.R
import com.example.quicall.data.DataSource
import com.example.quicall.data.FormField
import com.example.quicall.data.model.Contact
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import androidx.core.net.toUri
import com.example.quicall.data.ContactsDataSource

class ContactFormPageViewModel(
    private val contactsDataSource: ContactsDataSource
): ViewModel() {
    private val _uiState = MutableStateFlow(ContactFormPageUiState())
    val uiState = _uiState.asStateFlow()


    fun onTextFieldValueChange(newValue: String, field: FormField) {

        _uiState.update{ currentState ->
            when (field) {
                FormField.NAME -> {
                    currentState.copy(
                        name = newValue,
                        isSupportNameTextVisible = false,
                        isNameFieldEmpty = false
                    )
                }

                FormField.LAST_NAME -> { currentState.copy(lastName = newValue) }

                FormField.PHONE_NUMBER -> {
                        currentState.copy(
                        phoneNumber = newValue,
                        isSupportPhoneNumberTextVisible = false,
                        isPhoneNumberFieldEmpty = false
                    )
                }

                FormField.EMAIL -> { currentState.copy(email = newValue) }

                else -> currentState
            }
        }
    }

    fun showTextFieldError(isTextVisible: Boolean, isFieldEmpty: Boolean, field: FormField = FormField.UNSPECIFIED) {
        _uiState.update { currentState ->
            when (field) {
                FormField.NAME -> {
                    currentState.copy(
                        isSupportNameTextVisible = isTextVisible,
                        isNameFieldEmpty = isFieldEmpty
                    )
                }
                FormField.PHONE_NUMBER -> {
                    currentState.copy(
                        isSupportPhoneNumberTextVisible = isTextVisible,
                        isPhoneNumberFieldEmpty = isFieldEmpty
                    )
                }
                else -> currentState.copy(
                    isSupportNameTextVisible = false,
                    isSupportPhoneNumberTextVisible = false,
                    isNameFieldEmpty = false,
                    isPhoneNumberFieldEmpty = false
                )
            }
        }
    }

    fun fillEditContactFields(contactId: String?) {
        val contact = contactsDataSource.getContacts().find { contact -> contact.id == contactId }
        _uiState.update { currentState ->
            currentState.copy(
                name = contact?.firstName ?: "",
                lastName = contact?.lastName ?: "",
                phoneNumber = contact?.phoneNumber ?: "",
                email = contact?.email ?: "",
                selectedImageUri = contact?.imageUri?.toUri()
            )
        }
    }

    fun onSaveContact(contactId: String?, editMode: Boolean): Boolean {
        val currentState = _uiState.value
        val isNameEmpty = currentState.name.isBlank()
        val isPhoneNumberEmpty = currentState.phoneNumber.isBlank()

        when {
            isNameEmpty && isPhoneNumberEmpty -> {
                showTextFieldError(isTextVisible = true, isFieldEmpty = true, field = FormField.NAME)
                showTextFieldError(isTextVisible = true, isFieldEmpty = true, field = FormField.PHONE_NUMBER)
                return false
            }

            isNameEmpty -> {
                showTextFieldError(isTextVisible = true, isFieldEmpty = true, field = FormField.NAME)
                return false
            }

            isPhoneNumberEmpty -> {
                showTextFieldError(isTextVisible = true, isFieldEmpty = true, field = FormField.PHONE_NUMBER)
                return false
            }

            else -> {
                showTextFieldError(isTextVisible = false, isFieldEmpty = false, field = FormField.UNSPECIFIED)

                if (editMode) {
                    val contactIndex = DataSource.dummyContacts.indexOfFirst { contact ->
                        contact.id == contactId
                    }
                    if (contactIndex != -1) {// -1 is the out-of-bounds index of contactIndex
                        val updatedContact = Contact(
                            id = contactId!!,
                            firstName = currentState.name,
                            lastName = currentState.lastName,
                            phoneNumber = currentState.phoneNumber,
                            email = currentState.email,//TODO: Add image by changing imageResourse to imageUri
                            imageUri = currentState.selectedImageUri?.toString()
                        )
                        DataSource.dummyContacts[contactIndex] = updatedContact
                        println(DataSource.dummyContacts)
                    }

                } else {
                    val newContact = Contact(
                        id = (DataSource.dummyContacts.size + 1).toString(),
                        firstName = currentState.name,
                        lastName = currentState.lastName,
                        phoneNumber = currentState.phoneNumber,
                        email = currentState.email,
                        imageUri = currentState.selectedImageUri?.toString()
                    )
                    DataSource.dummyContacts.add(newContact)
                }
                println("TEST: Contact saved")
                return true
            }
        }
    }

    fun chooseContactImage(uri: Uri?) {
        _uiState.update { currentState ->
            currentState.copy(selectedImageUri = uri)
        }
    }
}