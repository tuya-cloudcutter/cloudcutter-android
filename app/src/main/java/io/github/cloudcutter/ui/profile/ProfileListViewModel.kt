/*
 * Copyright (c) Kuba Szczodrzyński 2022-10-1.
 */

package io.github.cloudcutter.ui.profile

import androidx.lifecycle.MutableLiveData
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.cloudcutter.data.model.ProfileBase
import io.github.cloudcutter.data.repository.ProfileRepository
import io.github.cloudcutter.data.settings.SettingsRepository
import io.github.cloudcutter.ui.base.DataViewModel
import javax.inject.Inject

@HiltViewModel
class ProfileListViewModel @Inject constructor(
	private val profileRepository: ProfileRepository,
	private val settings: SettingsRepository,
) : DataViewModel<List<ProfileBase>>() {

	val classicBlocked = MutableLiveData<Boolean>()

	val showClassicProfiles: Boolean
		get() = settings.showClassicProfiles

	override suspend fun loadDataImpl(): List<ProfileBase> {
		val showClassic = settings.showClassicProfiles
		return profileRepository.getProfiles()
			// Classic profiles can't be run by this app, so they are hidden
			// unless the user asks to see them in the settings.
			.filter { showClassic || it.type != ProfileBase.Type.CLASSIC }
			// Lightleak profiles can dump the flash, so they are listed first.
			.sortedWith(
				compareBy(
					{ it.type != ProfileBase.Type.LIGHTLEAK },
					{ it.name },
					{ it.subName },
				)
			)
	}

	fun onProfileClicked(profile: ProfileBase) {
		if (profile.type == ProfileBase.Type.CLASSIC) {
			// Never run Classic profiles: the app can't finish them and they
			// can't dump the flash. Explain that and point at the desktop tools.
			classicBlocked.value = true
			return
		}
		navigate(ProfileListFragmentDirections.actionMenuProfilesToMenuWork(profile.slug))
	}

	fun onClassicBlockedShown() {
		// Only explain once - the dialog must not come back when the fragment
		// is created again after returning from the settings screen.
		classicBlocked.value = false
	}

	fun hideClassicProfiles() {
		settings.showClassicProfiles = false
	}

	fun onBruteForceClicked() {
		navigate(ProfileListFragmentDirections.actionMenuProfilesToMenuBruteforce())
	}
}
