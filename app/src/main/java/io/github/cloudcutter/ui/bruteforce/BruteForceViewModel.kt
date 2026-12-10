/*
 * Copyright (c) Kuba Szczodrzyński 2022-12-15.
 */

package io.github.cloudcutter.ui.bruteforce

import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.cloudcutter.data.model.ProfileBase
import io.github.cloudcutter.data.repository.ProfileRepository
import io.github.cloudcutter.ui.base.DataViewModel
import javax.inject.Inject

@HiltViewModel
class BruteForceViewModel @Inject constructor(
	private val profileRepository: ProfileRepository,
) : DataViewModel<List<ProfileBase>>() {

	/**
	 * Only Lightleak profiles can dump the flash, so only they are worth
	 * trying one by one.
	 */
	override suspend fun loadDataImpl(): List<ProfileBase> {
		return profileRepository.getProfiles()
			.filter { it.type == ProfileBase.Type.LIGHTLEAK }
			.sortedBy { "${it.name} ${it.subName}" }
	}

	fun onStart(
		profileSlug: String,
		profileSlugs: List<String>,
		state: String,
		storageDir: String,
	) {
		navigate(
			BruteForceFragmentDirections.actionMenuBruteforceToMenuWork(
				profileSlug = profileSlug,
				bruteForceSlugs = profileSlugs.joinToString(","),
				bruteForceState = state,
				storageDir = storageDir,
			)
		)
	}
}
