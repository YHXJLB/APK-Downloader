package com.yhxjlb.apkdownloader.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.yhxjlb.apkdownloader.model.CdnNode
import com.yhxjlb.apkdownloader.model.Release
import com.yhxjlb.apkdownloader.model.Repo
import com.yhxjlb.apkdownloader.util.AppPreferences
import com.yhxjlb.apkdownloader.util.DownloadUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class DownloadViewModel(application: Application) : AndroidViewModel(application) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val latencyClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()
    private val prefs = AppPreferences(application)

    private val _repos = MutableLiveData<List<Repo>>()
    val repos: LiveData<List<Repo>> = _repos

    private val _cdnNodes = MutableLiveData<List<CdnNode>>()
    val cdnNodes: LiveData<List<CdnNode>> = _cdnNodes

    private val _latency = MutableLiveData<LatencyResult>()
    val latency: LiveData<LatencyResult> = _latency

    private val _downloadState = MutableLiveData<DownloadState>()
    val downloadState: LiveData<DownloadState> = _downloadState

    private val _loadingRepos = MutableLiveData<Boolean>()
    val loadingRepos: LiveData<Boolean> = _loadingRepos

    private val _loadingCdn = MutableLiveData<Boolean>()
    val loadingCdn: LiveData<Boolean> = _loadingCdn

    private var latencyJob: Job? = null

    companion object {
        private const val REPOS_URL = "https://raw.githubusercontent.com/YHXJLB/APK-res/main/addresses/repos"
        private const val CDN_URL = "https://raw.githubusercontent.com/YHXJLB/APK-res/main/addresses/CDN"
    }

    init {
        loadRepos()
        loadCdnNodes()
    }

    fun loadRepos() {
        viewModelScope.launch {
            _loadingRepos.value = true
            try {
                val json = fetchUrl(REPOS_URL)
                val type = object : TypeToken<List<Repo>>() {}.type
                val list: List<Repo> = gson.fromJson(json, type)
                _repos.value = list
            } catch (e: Exception) {
                _repos.value = emptyList()
            } finally {
                _loadingRepos.value = false
            }
        }
    }

    fun loadCdnNodes() {
        viewModelScope.launch {
            _loadingCdn.value = true
            try {
                val json = fetchUrl(CDN_URL)
                val type = object : TypeToken<List<CdnNode>>() {}.type
                val list: List<CdnNode> = gson.fromJson(json, type)
                _cdnNodes.value = list
            } catch (e: Exception) {
                _cdnNodes.value = emptyList()
            } finally {
                _loadingCdn.value = false
            }
        }
    }

    fun testLatency(cdnNode: CdnNode) {
        latencyJob?.cancel()
        _latency.value = LatencyResult.Testing
        latencyJob = viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val url = cdnNode.address.trimEnd('/')
                val start = System.currentTimeMillis()
                try {
                    val request = Request.Builder()
                        .url(url)
                        .head()
                        .build()
                    latencyClient.newCall(request).execute().use {
                        val ms = System.currentTimeMillis() - start
                        LatencyResult.Success(ms)
                    }
                } catch (e: Exception) {
                    // Try GET if HEAD fails
                    try {
                        val start2 = System.currentTimeMillis()
                        val request = Request.Builder()
                            .url(url)
                            .get()
                            .build()
                        latencyClient.newCall(request).execute().use {
                            val ms = System.currentTimeMillis() - start2
                            LatencyResult.Success(ms)
                        }
                    } catch (e2: Exception) {
                        LatencyResult.Unavailable
                    }
                }
            }
            _latency.value = result
        }
    }

    fun downloadApk(context: Context, repo: Repo, cdnNode: CdnNode) {
        viewModelScope.launch {
            _downloadState.value = DownloadState.FetchingRelease
            try {
                val repoPath = extractGitHubPath(repo.address)
                    ?: throw IOException("Invalid GitHub URL: ${repo.address}")

                val apiUrl = "https://api.github.com/repos/$repoPath/releases/latest"
                val releaseJson = fetchUrl(apiUrl)
                val release = gson.fromJson(releaseJson, Release::class.java)

                val apkAssets = release.assets.filter { it.name.endsWith(".apk", ignoreCase = true) }
                if (apkAssets.isEmpty()) throw IOException("No APK found in latest release")

                val preferredAsset = apkAssets.firstOrNull {
                    it.name.contains("universal", ignoreCase = true) ||
                    it.name.contains("default", ignoreCase = true)
                } ?: apkAssets.first()

                val cdnBase = cdnNode.address.trimEnd('/')
                val downloadUrl = "$cdnBase/${preferredAsset.browserDownloadUrl}"
                val fileName = preferredAsset.name

                _downloadState.value = DownloadState.Downloading(0)

                if (prefs.downloadMethod == AppPreferences.METHOD_SYSTEM) {
                    DownloadUtil.downloadWithSystem(context, downloadUrl, fileName)
                    _downloadState.value = DownloadState.Complete(fileName)
                } else {
                    val autoInstall = prefs.postDownloadAction == AppPreferences.ACTION_AUTO_INSTALL
                    DownloadUtil.downloadInApp(
                        context, downloadUrl, fileName,
                        onProgress = { progress ->
                            _downloadState.postValue(DownloadState.Downloading(progress))
                        },
                        autoInstall = autoInstall
                    ).fold(
                        onSuccess = { _downloadState.value = DownloadState.Complete(fileName) },
                        onFailure = { _downloadState.value = DownloadState.Error(it.message ?: "Download failed") }
                    )
                }
            } catch (e: Exception) {
                _downloadState.value = DownloadState.Error(e.message ?: "Unknown error")
            }
        }
    }

    private fun extractGitHubPath(url: String): String? {
        val regex = Regex("github\\.com/([^/]+/[^/]+?)(?:\\.git)?$")
        return regex.find(url.trimEnd('/'))?.groupValues?.get(1)
    }

    private suspend fun fetchUrl(url: String): String = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(url).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}: $url")
            response.body?.string() ?: throw IOException("Empty response")
        }
    }

    sealed class LatencyResult {
        data object Testing : LatencyResult()
        data class Success(val ms: Long) : LatencyResult()
        data object Unavailable : LatencyResult()
    }

    sealed class DownloadState {
        data object FetchingRelease : DownloadState()
        data class Downloading(val progress: Int) : DownloadState()
        data class Complete(val fileName: String) : DownloadState()
        data class Error(val message: String) : DownloadState()
    }
}
