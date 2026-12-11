/*
 * Copyright (c) Kuba Szczodrzyński 2022-10-2.
 */

package io.github.cloudcutter.ui.dialogs

import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import io.github.cloudcutter.R
import io.github.cloudcutter.databinding.DialogClassicToolItemBinding
import io.github.cloudcutter.databinding.DialogClassicUnsupportedBinding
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

	private data class Tool(
		val title: Int,
		val description: Int,
		val url: String,
	)

	private val tools = listOf(
		Tool(
			R.string.classic_tool_tuya_cloudcutter_title,
			R.string.classic_tool_tuya_cloudcutter_desc,
			"https://github.com/tuya-cloudcutter/tuya-cloudcutter",
		),
		Tool(
			R.string.classic_tool_lightleak_title,
			R.string.classic_tool_lightleak_desc,
			"https://github.com/tuya-cloudcutter/lightleak",
		),
		Tool(
			R.string.classic_tool_tinytuya_title,
			R.string.classic_tool_tinytuya_desc,
			"https://github.com/jasonacox/tinytuya",
		),
	)

	fun show() {
		val inflater = LayoutInflater.from(context)
		val b = DialogClassicUnsupportedBinding.inflate(inflater)
		b.message.setText(R.string.classic_dialog_text)

		for (tool in tools) {
			val item = DialogClassicToolItemBinding.inflate(inflater, b.tools, false)
			item.title.setText(tool.title)
			item.description.setText(tool.description)
			item.root.setOnClickListener {
				openTool(tool.url)
			}
			b.tools.addView(item.root)
		}

		MaterialAlertDialogBuilder(context)
			.setTitle(R.string.classic_dialog_title)
			.setView(b.root)
			.setPositiveButton(R.string.close, null)
			.setNeutralButton(R.string.classic_dialog_hide) { _, _ -> onHide() }
			.show()
	}

	private fun openTool(url: String) {
		if (!context.openUrl(url))
			Toast.makeText(context, R.string.classic_tool_open_error, Toast.LENGTH_SHORT).show()
	}
}
