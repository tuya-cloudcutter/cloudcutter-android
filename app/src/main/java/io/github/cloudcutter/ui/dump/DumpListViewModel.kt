/*
 * Copyright (c) Kuba Szczodrzyński 2026-12-9.
 */

package io.github.cloudcutter.ui.dump

import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.cloudcutter.data.model.Dump
import io.github.cloudcutter.data.repository.DumpRepository
import io.github.cloudcutter.ui.base.DataViewModel
import javax.inject.Inject

@HiltViewModel
class DumpListViewModel @Inject constructor(
	private val dumpRepository: DumpRepository,
) : DataViewModel<List<Dump>>() {

	override suspend fun loadDataImpl(): List<Dump> {
		return dumpRepository.getDumps()
	}

	suspend fun delete(dump: Dump): Boolean {
		return dumpRepository.deleteDump(dump)
	}
}
