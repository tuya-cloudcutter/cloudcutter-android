/*
 * Copyright (c) Kuba Szczodrzyński 2026-12-9.
 */

package io.github.cloudcutter.ui.dump

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.divider.MaterialDividerItemDecoration
import dagger.hilt.android.AndroidEntryPoint
import io.github.cloudcutter.R
import io.github.cloudcutter.data.model.Dump
import io.github.cloudcutter.databinding.DumpListFragmentBinding
import io.github.cloudcutter.ui.base.BaseFragment
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DumpListFragment : BaseFragment<DumpListFragmentBinding>({ inflater, parent ->
	DumpListFragmentBinding.inflate(inflater, parent, false)
}) {

	override val vm: DumpListViewModel by viewModels()

	override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
		super.onViewCreated(view, savedInstanceState)

		b.vm = vm

		b.list.addItemDecoration(MaterialDividerItemDecoration(
			requireContext(),
			MaterialDividerItemDecoration.VERTICAL,
		).also { it.isLastItemDecorated = false })
		b.list.layoutManager = LinearLayoutManager(context)

		vm.data.observe(viewLifecycleOwner) { dumps ->
			b.empty.isVisible = dumps.isEmpty()
			b.list.adapter = DumpListAdapter(dumps, ::onDumpClicked)
		}
		vm.error.observe(viewLifecycleOwner) { e ->
			if (e == null) return@observe
			log("Error: ${e.message}")
			Toast.makeText(requireContext(), e.message ?: e.toString(), Toast.LENGTH_LONG).show()
		}
	}

	override fun onResume() {
		super.onResume()
		reload()
	}

	private fun reload() {
		lifecycleScope.launch {
			vm.loadData()
		}
	}

	private fun onDumpClicked(dump: Dump) {
		MaterialAlertDialogBuilder(requireContext())
			.setTitle(dump.name)
			.setItems(
				arrayOf(
					getString(R.string.dump_action_share),
					getString(R.string.dump_action_delete),
				)
			) { _, which ->
				when (which) {
					0 -> shareDump(dump)
					1 -> confirmDelete(dump)
				}
			}
			.show()
	}

	private fun confirmDelete(dump: Dump) {
		MaterialAlertDialogBuilder(requireContext())
			.setTitle(R.string.dump_delete_title)
			.setMessage(getString(R.string.dump_delete_text, dump.name))
			.setPositiveButton(R.string.yes) { _, _ ->
				lifecycleScope.launch {
					val deleted = runCatching { vm.delete(dump) }.getOrDefault(false)
					if (!deleted && isAdded) {
						Toast.makeText(requireContext(), R.string.dump_delete_error, Toast.LENGTH_LONG).show()
					}
					vm.loadData()
				}
			}
			.setNegativeButton(R.string.no, null)
			.show()
	}

	private fun shareDump(dump: Dump) {
		val authority = "${requireContext().packageName}.fileprovider"
		val uris = dump.files.mapNotNull { file ->
			runCatching {
				FileProvider.getUriForFile(requireContext(), authority, file)
			}.getOrNull()
		}
		if (uris.isEmpty()) {
			Toast.makeText(requireContext(), R.string.dump_share_error, Toast.LENGTH_LONG).show()
			return
		}

		val intent = if (uris.size == 1) {
			Intent(Intent.ACTION_SEND)
				.putExtra(Intent.EXTRA_STREAM, uris.first())
		} else {
			Intent(Intent.ACTION_SEND_MULTIPLE)
				.putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList<Uri>(uris))
		}.apply {
			type = "*/*"
			addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
		}
		startActivity(Intent.createChooser(intent, getString(R.string.dump_action_share)))
	}
}
