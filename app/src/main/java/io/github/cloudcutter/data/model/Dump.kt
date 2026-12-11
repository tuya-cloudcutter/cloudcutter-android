/*
 * Copyright (c) Kuba Szczodrzyński 2026-12-9.
 */

package io.github.cloudcutter.data.model

import java.io.File

/**
 * A directory inside the app's external files dir, containing
 * a flash dump (dump_&lt;name&gt;.bin), logs and the profile JSON.
 */
class Dump(
	val directory: File,
	val files: List<File>,
) {

	val name: String
		get() = directory.name

	val size: Long
		get() = files.sumOf { it.length() }

	val modifiedAt: Long
		get() = files.maxOfOrNull { it.lastModified() } ?: directory.lastModified()
}
