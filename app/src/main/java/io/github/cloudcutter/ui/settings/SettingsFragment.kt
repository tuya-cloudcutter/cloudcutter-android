/*
 * Copyright (c) Kuba Szczodrzyński 2022-10-2.
 */

package io.github.cloudcutter.ui.settings

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import io.github.cloudcutter.databinding.SettingsFragmentBinding
import io.github.cloudcutter.ui.base.BaseFragment

@AndroidEntryPoint
class SettingsFragment : BaseFragment<SettingsFragmentBinding>({ inflater, parent ->
	SettingsFragmentBinding.inflate(inflater, parent, false)
}) {

	override val vm: SettingsViewModel by viewModels()

	override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
		super.onViewCreated(view, savedInstanceState)

		b.showClassic.setOnCheckedChangeListener { _, isChecked ->
			vm.setShowClassicProfiles(isChecked)
		}

		vm.showClassicProfiles.observe(viewLifecycleOwner) {
			if (b.showClassic.isChecked != it)
				b.showClassic.isChecked = it
		}
	}
}
