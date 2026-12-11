/*
 * Copyright (c) Kuba Szczodrzyński 2022-10-2.
 */

package io.github.cloudcutter.ui.settings

import androidx.lifecycle.MutableLiveData
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.cloudcutter.data.settings.SettingsRepository
import io.github.cloudcutter.ui.base.BaseViewModel
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
	private val settings: SettingsRepository,
) : BaseViewModel() {

	val showClassicProfiles = MutableLiveData(settings.showClassicProfiles)

	fun setShowClassicProfiles(value: Boolean) {
		settings.showClassicProfiles = value
		showClassicProfiles.value = value
	}
}
