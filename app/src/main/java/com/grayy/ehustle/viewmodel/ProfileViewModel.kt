package com.grayy.ehustle.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ProfileViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val _imageUrl =
        MutableStateFlow("")

    val imageUrl:
            StateFlow<String>
            = _imageUrl

    val user =
        MutableStateFlow(auth.currentUser)

    fun uploadProfileImage(
        uri: Uri
    ) {

        val uid =
            auth.currentUser?.uid
                ?: return

        val ref =
            storage.reference
                .child("profile_images/$uid.jpg")

        ref.putFile(uri)
            .addOnSuccessListener {

                ref.downloadUrl
                    .addOnSuccessListener {

                        _imageUrl.value =
                            it.toString()
                    }
            }
    }
}