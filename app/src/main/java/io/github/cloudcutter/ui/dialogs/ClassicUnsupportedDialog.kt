/*
 * Copyright (c) Kuba Szczodrzyński 2022-10-2.
 */

package io.github.cloudcutter.ui.dialogs

import android.content.Context
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import io.github.cloudcutter.R
import io.github.cloudcutter.ext.openUrl

/**
 * Shown when the user taps a Classic profile. This app cannot run Classic
 * profiles (they need the desktop fake cloud over TLS-PSK and they cannot
 * dump the flash), so the dialog explains that and points at the tools that
 * can do it instead.
 */
class ClassicUnsupportedDialog(
	private val context: Context,
	private val onHide: () -> Unit,
) {

	private val tools = listOf(
		context.getString(R.string.classic_tool_tuya_cloudcutter) to
			"https://github.com/tuya-cloudcutter/tuya-cloudcutter",
		context.getString(R.string.classic_tool_lightleak) to
			"https://github.com/tuya-cloudcutter/lightleak",
		context.getString(R.string.classic_tool_tinytuya) to
			"https://github.com/jasonacox/tinytuya",
	)

	fun show() {
		MaterialAlertDialogBuilder(context)
			.setTitle(R.string.classic_dialog_title)
			.setMessage(R.string.classic_dialog_text)
			.setItems(tools.map { it.first }.toTypedArray()) { _, which ->
				openTool(tools[which].second)
			}
			.setPositiveButton(R.string.close, null)
			.setNeutralButton(R.string.classic_dialog_hide) { _, _ -> onHide() }
			.show()
	}

	private fun openTool(url: String) {
		if (!context.openUrl(url))
			Toast.makeText(context, R.string.classic_tool_open_error, Toast.LENGTH_SHORT).show()
	}
}
