/*
 * Copyright (c) Kuba Szczodrzyński 2022-10-2.
 */

package io.github.cloudcutter.data.settings

import android.content.Context
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
	context: Context,
) {

	private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

	/**
	 * Classic profiles cannot be run by this app, so they are hidden unless
	 * the user explicitly asks to see them (to read what to use instead).
	 */
	var showClassicProfiles: Boolean
		get() = prefs.getBoolean(KEY_SHOW_CLASSIC_PROFILES, false)
		set(value) = prefs.edit()
			.putBoolean(KEY_SHOW_CLASSIC_PROFILES, value)
			.apply()

	private companion object {
		private const val KEY_SHOW_CLASSIC_PROFILES = "show_classic_profiles"
	}
}
