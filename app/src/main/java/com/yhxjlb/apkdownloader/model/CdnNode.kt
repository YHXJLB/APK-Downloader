package com.yhxjlb.apkdownloader.model

import com.google.gson.annotations.SerializedName

data class CdnNode(
    @SerializedName("name") val name: String,
    @SerializedName("address") val address: String
)
