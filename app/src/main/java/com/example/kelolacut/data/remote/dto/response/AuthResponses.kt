package com.example.kelolacut.data.remote.dto.response

import com.google.gson.annotations.SerializedName

data class UserDto(
    @SerializedName("id_user") val idUser: Int = 0,
    @SerializedName("nama") val nama: String? = null,
    @SerializedName("email") val email: String? = null
)

data class LoginData(
    @SerializedName("user") val user: UserDto? = null,
    @SerializedName("accessToken") val accessToken: String? = null,
    @SerializedName("refreshToken") val refreshToken: String? = null
)

data class TokenData(
    @SerializedName("accessToken") val accessToken: String? = null,
    @SerializedName("refreshToken") val refreshToken: String? = null
)
