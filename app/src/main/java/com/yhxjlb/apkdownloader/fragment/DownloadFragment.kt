package com.yhxjlb.apkdownloader.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.yhxjlb.apkdownloader.R
import com.yhxjlb.apkdownloader.adapter.CdnAdapter
import com.yhxjlb.apkdownloader.databinding.FragmentDownloadBinding
import com.yhxjlb.apkdownloader.model.CdnNode
import com.yhxjlb.apkdownloader.model.Repo
import com.yhxjlb.apkdownloader.viewmodel.DownloadViewModel

class DownloadFragment : Fragment() {

    private var _binding: FragmentDownloadBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DownloadViewModel by viewModels()
    private lateinit var cdnAdapter: CdnAdapter

    private var selectedRepo: Repo? = null
    private var selectedCdn: CdnNode? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDownloadBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupCdnList()
        observeViewModel()
        setupDownloadButton()
    }

    private fun setupCdnList() {
        cdnAdapter = CdnAdapter { node, _ ->
            selectedCdn = node
            viewModel.testLatency(node)
            updateDownloadButton()
        }
        binding.rvCdnNodes.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = cdnAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun observeViewModel() {
        viewModel.repos.observe(viewLifecycleOwner) { repos ->
            val names = mutableListOf(getString(R.string.select_software))
            names.addAll(repos.map { it.name })
            val adapter = ArrayAdapter(requireContext(), R.layout.item_spinner, names)
            adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)
            binding.spinnerSoftware.adapter = adapter
            binding.spinnerSoftware.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                    if (position == 0) {
                        selectedRepo = null
                        binding.tvIntro.text = ""
                    } else {
                        val repo = repos[position - 1]
                        selectedRepo = repo
                        binding.tvIntro.text = repo.view
                    }
                    updateDownloadButton()
                }
                override fun onNothingSelected(parent: AdapterView<*>) {
                    selectedRepo = null
                    binding.tvIntro.text = ""
                    updateDownloadButton()
                }
            }
        }

        viewModel.cdnNodes.observe(viewLifecycleOwner) { nodes ->
            cdnAdapter.setItems(nodes)
        }

        viewModel.latency.observe(viewLifecycleOwner) { result ->
            when (result) {
                is DownloadViewModel.LatencyResult.Testing -> {
                    binding.tvLatency.text = getString(R.string.testing_latency)
                    binding.tvLatency.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary))
                }
                is DownloadViewModel.LatencyResult.Success -> {
                    binding.tvLatency.text = "${result.ms}ms"
                    val color = if (result.ms < 1000) {
                        ContextCompat.getColor(requireContext(), R.color.latency_good)
                    } else {
                        ContextCompat.getColor(requireContext(), R.color.latency_medium)
                    }
                    binding.tvLatency.setTextColor(color)
                }
                is DownloadViewModel.LatencyResult.Unavailable -> {
                    binding.tvLatency.text = getString(R.string.unavailable)
                    binding.tvLatency.setTextColor(ContextCompat.getColor(requireContext(), R.color.latency_bad))
                }
            }
        }

        viewModel.downloadState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DownloadViewModel.DownloadState.FetchingRelease -> {
                    binding.btnDownload.isEnabled = false
                    binding.btnDownload.text = getString(R.string.fetching_release)
                    binding.downloadProgress.visibility = View.VISIBLE
                    binding.downloadProgress.isIndeterminate = true
                }
                is DownloadViewModel.DownloadState.Downloading -> {
                    binding.btnDownload.isEnabled = false
                    if (state.progress > 0) {
                        binding.btnDownload.text = "${state.progress}%"
                        binding.downloadProgress.isIndeterminate = false
                        binding.downloadProgress.progress = state.progress
                    } else {
                        binding.btnDownload.text = getString(R.string.downloading)
                        binding.downloadProgress.isIndeterminate = true
                    }
                    binding.downloadProgress.visibility = View.VISIBLE
                }
                is DownloadViewModel.DownloadState.Complete -> {
                    binding.downloadProgress.visibility = View.GONE
                    binding.btnDownload.text = getString(R.string.download)
                    updateDownloadButton()
                    Toast.makeText(requireContext(), getString(R.string.download_complete, state.fileName), Toast.LENGTH_SHORT).show()
                }
                is DownloadViewModel.DownloadState.Error -> {
                    binding.downloadProgress.visibility = View.GONE
                    binding.btnDownload.text = getString(R.string.download)
                    updateDownloadButton()
                    Toast.makeText(requireContext(), getString(R.string.download_error, state.message), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setupDownloadButton() {
        binding.btnDownload.setOnClickListener {
            val repo = selectedRepo ?: return@setOnClickListener
            val cdn = selectedCdn ?: return@setOnClickListener
            viewModel.downloadApk(requireContext(), repo, cdn)
        }
        updateDownloadButton()
    }

    private fun updateDownloadButton() {
        val enabled = selectedRepo != null && selectedCdn != null
        binding.btnDownload.isEnabled = enabled
        binding.btnDownload.setBackgroundResource(
            if (enabled) R.drawable.btn_download_enabled else R.drawable.btn_download_disabled
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
