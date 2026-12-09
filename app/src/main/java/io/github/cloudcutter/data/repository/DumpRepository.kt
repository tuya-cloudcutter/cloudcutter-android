/*
 * Copyright (c) Kuba Szczodrzyński 2026-12-9.
 */

package io.github.cloudcutter.data.repository

import android.content.Context
import io.github.cloudcutter.data.model.Dump
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DumpRepository @Inject constructor(
	private val context: Context,
) {

	/**
	 * List all dump directories, newest first.
	 * Dumps are stored in getExternalFilesDir(null)/<device name>/.
	 */
	suspend fun getDumps(): List<Dump> = withContext(Dispatchers.IO) {
		val filesDir = context.getExternalFilesDir(null) ?: context.filesDir
		filesDir.listFiles()
			.orEmpty()
			.filter { it.isDirectory }
			.map { directory ->
				Dump(
					directory = directory,
					files = directory.listFiles().orEmpty().filter { it.isFile },
				)
			}
			.filter { it.files.isNotEmpty() }
			.sortedByDescending { it.modifiedAt }
	}

	suspend fun deleteDump(dump: Dump): Boolean = withContext(Dispatchers.IO) {
		dump.directory.deleteRecursively()
	}
}
