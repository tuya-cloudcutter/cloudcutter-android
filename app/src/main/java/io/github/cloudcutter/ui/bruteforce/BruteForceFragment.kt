/*
 * Copyright (c) Kuba Szczodrzyński 2022-12-15.
 */

package io.github.cloudcutter.ui.bruteforce

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.divider.MaterialDividerItemDecoration
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import io.github.cloudcutter.R
import io.github.cloudcutter.databinding.BruteForceFragmentBinding
import io.github.cloudcutter.ui.base.BaseFragment
import io.github.cloudcutter.ui.dialogs.LightleakStateDialog
import io.github.cloudcutter.ui.dialogs.StorageDirectoryDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class BruteForceFragment : BaseFragment<BruteForceFragmentBinding>({ inflater, parent ->
	BruteForceFragmentBinding.inflate(inflater, parent, false)
}) {

	override val vm: BruteForceViewModel by viewModels()

	private var adapter: BruteForceAdapter? = null

	override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
		super.onViewCreated(view, savedInstanceState)

		b.list.addItemDecoration(MaterialDividerItemDecoration(
			requireContext(),
			MaterialDividerItemDecoration.VERTICAL,
		).also { it.isLastItemDecorated = false })
		b.list.layoutManager = LinearLayoutManager(context)

		vm.data.observe(viewLifecycleOwner) { profiles ->
			// Keep the previous selection if the list is reloaded (e.g. rotation).
			val previous = adapter?.selectedSlugs()?.toSet()
			adapter = BruteForceAdapter(
				items = profiles,
				selectedSlugs = previous ?: profiles.map { it.slug }.toSet(),
			) { updateStartButton() }
			b.list.adapter = adapter
			updateStartButton()
		}

		b.selectAll.setOnClickListener { adapter?.setAll(true) }
		b.selectNone.setOnClickListener { adapter?.setAll(false) }
		b.start.setOnClickListener { start() }

		lifecycleScope.launch {
			withContext(Dispatchers.IO) {
				vm.loadData()
			}
		}
	}

	private fun updateStartButton() {
		b.start.isEnabled = adapter?.selectedSlugs()?.isNotEmpty() == true
	}

	private fun start() {
		val slugs = adapter?.selectedSlugs().orEmpty()
		if (slugs.isEmpty()) {
			Snackbar.make(b.root, R.string.brute_force_no_selection, Snackbar.LENGTH_SHORT).show()
			return
		}
		lifecycleScope.launch {
			// The device state and the output directory are chosen once for the
			// whole run, so that the exploit screen can repeat attempts silently.
			val state = LightleakStateDialog(requireContext()).show() ?: return@launch
			val storageDir = StorageDirectoryDialog(requireContext()).show() ?: return@launch
			if (!isAdded) return@launch
			vm.onStart(
				profileSlug = slugs.first(),
				profileSlugs = slugs,
				state = state,
				storageDir = storageDir.absolutePath,
			)
		}
	}
}
