/*
 * Copyright (c) Kuba Szczodrzyński 2026-12-9.
 */

package io.github.cloudcutter.ui.dump

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mikepenz.iconics.IconicsDrawable
import com.mikepenz.iconics.typeface.library.community.material.CommunityMaterial
import com.mikepenz.iconics.utils.colorInt
import com.mikepenz.iconics.utils.sizeDp
import io.github.cloudcutter.R
import io.github.cloudcutter.data.model.Dump
import io.github.cloudcutter.databinding.DumpListItemBinding
import io.github.cloudcutter.ext.resolveAttr
import io.github.cloudcutter.ext.toReadableSize
import io.github.cloudcutter.util.BindingViewHolder
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class DumpListAdapter(
	private val items: List<Dump>,
	private val onClick: (dump: Dump) -> Unit,
) : RecyclerView.Adapter<BindingViewHolder<DumpListItemBinding>>() {

	private val dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

	override fun onCreateViewHolder(
		parent: ViewGroup,
		viewType: Int,
	) = BindingViewHolder(
		DumpListItemBinding.inflate(
			LayoutInflater.from(parent.context),
			parent,
			false,
		),
	)

	override fun onBindViewHolder(
		holder: BindingViewHolder<DumpListItemBinding>,
		position: Int,
	) {
		val dump = items[position]
		holder.b.dump = dump

		holder.b.icon.icon = IconicsDrawable(
			context = holder.b.root.context,
			icon = CommunityMaterial.Icon3.cmd_server,
		).apply {
			sizeDp = 32
			colorInt = android.R.attr.textColorPrimary.resolveAttr(holder.b.icon.context)
		}

		val size = dump.size.toInt().toReadableSize()
		val count = holder.b.root.resources.getQuantityString(
			R.plurals.dump_item_files,
			dump.files.size,
			dump.files.size,
		)
		val date = Instant.ofEpochMilli(dump.modifiedAt)
			.atZone(ZoneId.systemDefault())
			.format(dateFormat)
		holder.b.details.text = holder.b.root.context.getString(
			R.string.dump_item_details,
			size,
			count,
			date,
		)

		holder.b.root.setOnClickListener {
			onClick(dump)
		}
	}

	override fun getItemCount() = items.size
}
