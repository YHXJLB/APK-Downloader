package com.yhxjlb.apkdownloader.model

import com.google.gson.annotations.SerializedName

data class Repo(
    @SerializedName("name") val name: String,
    @SerializedName("address") val address: String,
    @SerializedName("view") val view: String
)
