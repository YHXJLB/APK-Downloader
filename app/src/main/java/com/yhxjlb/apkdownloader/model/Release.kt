package com.yhxjlb.apkdownloader.model

import com.google.gson.annotations.SerializedName

data class Release(
    @SerializedName("tag_name") val tagName: String,
    @SerializedName("assets") val assets: List<ReleaseAsset>
)

data class ReleaseAsset(
    @SerializedName("name") val name: String,
    @SerializedName("browser_download_url") val browserDownloadUrl: String,
    @SerializedName("size") val size: Long
)
