package com.campusfix.services

import com.campusfix.utils.Constants
import com.google.firebase.storage.FirebaseStorage

/**
 * Service handling image upload / download with Firebase Storage.
 *
 * TODO: Implement image upload, compression, and URL retrieval.
 */
class ImageService {

    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
    private val storageRef = storage.reference.child(Constants.STORAGE_COMPLAINT_IMAGES)

    // TODO: Upload image and return download URL
    // TODO: Delete image by URL
}
