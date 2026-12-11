/*
 * Copyright (c) Kuba Szczodrzyński 2022-12-15.
 */

package io.github.cloudcutter.ui.bruteforce

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mikepenz.iconics.IconicsDrawable
import com.mikepenz.iconics.typeface.library.community.material.CommunityMaterial
import com.mikepenz.iconics.utils.colorInt
import com.mikepenz.iconics.utils.sizeDp
import io.github.cloudcutter.R
import io.github.cloudcutter.data.model.ProfileBase
import io.github.cloudcutter.databinding.BruteForceItemBinding
import io.github.cloudcutter.ext.resolveAttr
import io.github.cloudcutter.util.BindingViewHolder

class BruteForceAdapter(
	private val items: List<ProfileBase>,
	selectedSlugs: Set<String>,
	private val onSelectionChanged: () -> Unit,
) : RecyclerView.Adapter<BindingViewHolder<BruteForceItemBinding>>() {

	private val selected = selectedSlugs.toMutableSet()

	override fun onCreateViewHolder(
		parent: ViewGroup,
		viewType: Int,
	) = BindingViewHolder(
		BruteForceItemBinding.inflate(
			LayoutInflater.from(parent.context),
			parent,
			false,
		),
	)

	override fun onBindViewHolder(
		holder: BindingViewHolder<BruteForceItemBinding>,
		position: Int,
	) {
		val profile = items[position]
		val binding = holder.b
		binding.profile = profile
		binding.icon.icon = IconicsDrawable(
			context = binding.root.context,
			icon = profile.icon ?: CommunityMaterial.Icon.cmd_code_tags,
		).apply {
			sizeDp = 24
			colorInt = android.R.attr.textColorPrimary.resolveAttr(binding.icon.context)
		}

		// Rebind the listener after setting the state, so that the recycled
		// view doesn't report a selection change for its previous item.
		binding.selected.setOnCheckedChangeListener(null)
		binding.selected.isChecked = profile.slug in selected
		binding.selected.setOnCheckedChangeListener { _, checked ->
			if (checked) selected += profile.slug else selected -= profile.slug
			onSelectionChanged()
		}
		binding.root.setOnClickListener {
			binding.selected.isChecked = !binding.selected.isChecked
		}
	}

	override fun getItemCount() = items.size

	fun selectedSlugs(): List<String> = items
		.map { it.slug }
		.filter { it in selected }

	fun setAll(selected: Boolean) {
		this.selected.clear()
		if (selected) this.selected += items.map { it.slug }
		notifyDataSetChanged()
		onSelectionChanged()
	}
}
