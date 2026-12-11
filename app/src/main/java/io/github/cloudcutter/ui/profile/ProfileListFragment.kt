/*
 * Copyright (c) Kuba Szczodrzyński 2022-10-1.
 */

package io.github.cloudcutter.ui.profile

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.divider.MaterialDividerItemDecoration
import dagger.hilt.android.AndroidEntryPoint
import io.github.cloudcutter.databinding.ProfileListFragmentBinding
import io.github.cloudcutter.ui.base.BaseFragment
import io.github.cloudcutter.ui.dialogs.ClassicUnsupportedDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class ProfileListFragment : BaseFragment<ProfileListFragmentBinding>({ inflater, parent ->
	ProfileListFragmentBinding.inflate(inflater, parent, false)
}) {

	override val vm: ProfileListViewModel by viewModels()

	private var loadedShowClassicProfiles = false

	override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
		super.onViewCreated(view, savedInstanceState)

		b.vm = vm

		b.bruteForce.setOnClickListener {
			vm.onBruteForceClicked()
		}

		b.list.addItemDecoration(MaterialDividerItemDecoration(
			requireContext(),
			MaterialDividerItemDecoration.VERTICAL,
		).also { it.isLastItemDecorated = false })
		b.list.layoutManager = LinearLayoutManager(context)

		vm.data.observe(viewLifecycleOwner) {
			b.list.adapter = ProfileListAdapter(it, vm::onProfileClicked)
		}

		vm.classicBlocked.observe(viewLifecycleOwner) {
			if (it != true)
				return@observe
			vm.onClassicBlockedShown()
			ClassicUnsupportedDialog(requireContext()) {
				vm.hideClassicProfiles()
				loadedShowClassicProfiles = false
				loadData()
			}.show()
		}

		loadedShowClassicProfiles = vm.showClassicProfiles
		loadData()
	}

	override fun onResume() {
		super.onResume()
		// Coming back from the settings screen - the switch may have changed.
		if (loadedShowClassicProfiles != vm.showClassicProfiles) {
			loadedShowClassicProfiles = vm.showClassicProfiles
			loadData()
		}
	}

	private fun loadData() {
		lifecycleScope.launch {
			withContext(Dispatchers.IO) {
				vm.loadData()
			}
		}
	}
}
