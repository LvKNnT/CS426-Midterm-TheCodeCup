package com.LvKNnT.thecodecup.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val name: String = "LvKNnT",
    val phone: String = "+24125033",
    val email: String = "lvkhang2430@apcs.fitus.edu.vn",
    val address: String = "227 Nguyen Van Cu St., Cho Quan Ward, Ho Chi Minh City",
    /** Persisted `content://` URI of the profile photo, or null for the initial letter avatar. */
    val avatarUri: String? = null
)
