package com.example.quicall.data

import android.content.Context
import android.provider.ContactsContract

data class DeviceContact(
    val id: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val email: String = "",
    val imageUri: String? = null
)

class ContactsDataSource(
    private val context: Context
) {

    fun getContacts(): List<DeviceContact> {
        val contacts = mutableListOf<DeviceContact>()
        try {
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone._ID,
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.PHOTO_URI
            )

            val cursor = context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
            )

            cursor?.use {
                val idColumn = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone._ID)
                val nameColumn = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val phoneColumn = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val photoColumn = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_URI)

                while (it.moveToNext()) {
                    val id = it.getString(idColumn) ?: ""
                    val displayName = it.getString(nameColumn) ?: ""
                    val phone = it.getString(phoneColumn) ?: ""
                    val photoUri = if (photoColumn != -1) it.getString(photoColumn) else null

                    val nameParts = displayName.split(" ", limit = 2)
                    val firstName = nameParts.getOrNull(0) ?: ""
                    val lastName = nameParts.getOrNull(1) ?: ""

                    contacts.add(
                        DeviceContact(
                            id = id,
                            firstName = firstName,
                            lastName = lastName,
                            phoneNumber = phone,
                            imageUri = photoUri
                        )
                    )
                }
            }
        } catch (_: SecurityException) {
            // Permission READ_CONTACTS not yet granted
        }

        return contacts
    }
}
