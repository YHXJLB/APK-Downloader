package com.yhxjlb.apkdownloader.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.yhxjlb.apkdownloader.MainActivity
import com.yhxjlb.apkdownloader.databinding.FragmentSettingsBinding
import com.yhxjlb.apkdownloader.util.AppPreferences

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: AppPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = AppPreferences(requireContext())
        loadPreferences()
        setupListeners()
    }

    private fun loadPreferences() {
        when (prefs.downloadMethod) {
            AppPreferences.METHOD_SYSTEM -> binding.rbSystemDownload.isChecked = true
            AppPreferences.METHOD_IN_APP -> binding.rbInAppDownload.isChecked = true
        }
        when (prefs.postDownloadAction) {
            AppPreferences.ACTION_AUTO_INSTALL -> binding.rbAutoInstall.isChecked = true
            AppPreferences.ACTION_MANUAL_INSTALL -> binding.rbManualInstall.isChecked = true
        }
        when (prefs.backgroundTheme) {
            AppPreferences.THEME_SKY_BLUE -> binding.rbSkyBlue.isChecked = true
            AppPreferences.THEME_SAKURA_PINK -> binding.rbSakuraPink.isChecked = true
        }
    }

    private fun setupListeners() {
        binding.rgDownloadMethod.setOnCheckedChangeListener { _, checkedId ->
            prefs.downloadMethod = when (checkedId) {
                binding.rbSystemDownload.id -> AppPreferences.METHOD_SYSTEM
                binding.rbInAppDownload.id -> AppPreferences.METHOD_IN_APP
                else -> AppPreferences.METHOD_SYSTEM
            }
        }
        binding.rgPostDownload.setOnCheckedChangeListener { _, checkedId ->
            prefs.postDownloadAction = when (checkedId) {
                binding.rbAutoInstall.id -> AppPreferences.ACTION_AUTO_INSTALL
                binding.rbManualInstall.id -> AppPreferences.ACTION_MANUAL_INSTALL
                else -> AppPreferences.ACTION_AUTO_INSTALL
            }
        }
        binding.rgBackground.setOnCheckedChangeListener { _, checkedId ->
            prefs.backgroundTheme = when (checkedId) {
                binding.rbSkyBlue.id -> AppPreferences.THEME_SKY_BLUE
                binding.rbSakuraPink.id -> AppPreferences.THEME_SAKURA_PINK
                else -> AppPreferences.THEME_SKY_BLUE
            }
            (activity as? MainActivity)?.applyTheme()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
