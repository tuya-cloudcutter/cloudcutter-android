/*
 * Copyright (c) Kuba Szczodrzyński 2022-9-28.
 */

package io.github.cloudcutter.ui.base

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.viewbinding.ViewBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import io.github.cloudcutter.R
import io.github.cloudcutter.ui.main.MainViewModel
import io.github.cloudcutter.util.FileLogger
import kotlinx.coroutines.launch

abstract class BaseFragment<B : ViewBinding>(
	private val inflater: (inflater: LayoutInflater, parent: ViewGroup?) -> B,
) : Fragment() {

	protected lateinit var b: B
	protected abstract val vm: BaseViewModel
	protected val activity: MainViewModel by activityViewModels()
	val log = FileLogger(name = null, className = this::class.java.simpleName)

	private lateinit var permissionLauncher: ActivityResultLauncher<Array<String>>
	private var pendingPermissions: List<String> = emptyList()
	private var permissionsRunning = false
	private var permissionsHandled = false
	private var openedSettings = false

	override fun onCreateView(
		inflater: LayoutInflater,
		container: ViewGroup?,
		savedInstanceState: Bundle?,
	): View? {
		b = this.inflater(inflater, container)
		if (b is ViewDataBinding)
			(b as ViewDataBinding).lifecycleOwner = viewLifecycleOwner
		return b.root
	}

	override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
		vm.navCommand.observe(viewLifecycleOwner) {
			findNavController().navigate(it)
		}
		permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
			val remaining = pendingPermissions.filterNot(::isPermissionGranted)
			if (remaining.isEmpty()) {
				handlePermissionsGranted()
				return@registerForActivityResult
			}
			pendingPermissions = remaining
			// The user denied at least one permission. If the system still
			// allows showing a rationale, explain why it's needed; otherwise
			// it was denied permanently and only the app settings can help.
			if (remaining.any { shouldShowRequestPermissionRationale(it) }) {
				showPermissionRationaleDialog()
			} else {
				showPermissionDeniedDialog()
			}
		}
	}

	protected fun navigateUp() {
		findNavController().navigateUp()
	}

	protected open suspend fun onPermissionsGranted() {}

	override fun onResume() {
		super.onResume()
		// Coming back from the app settings screen - continue the flow if
		// the missing permissions have been granted in the meantime.
		if (!openedSettings) return
		openedSettings = false
		if (pendingPermissions.all(::isPermissionGranted)) {
			handlePermissionsGranted()
		} else {
			showPermissionDeniedDialog()
		}
	}

	protected fun requirePermissions(vararg permissions: String?) {
		pendingPermissions = permissions.filterNotNull().filterNot(::isPermissionGranted)
		if (pendingPermissions.isEmpty()) {
			handlePermissionsGranted()
			return
		}
		if (permissionsRunning) return
		permissionsRunning = true

		// Explain the request first, but only when the system tells us that
		// the user needs a rationale (i.e. the permission was denied before).
		if (pendingPermissions.any { shouldShowRequestPermissionRationale(it) }) {
			showPermissionRationaleDialog()
		} else {
			requestPermissions()
		}
	}

	private fun requestPermissions() {
		permissionLauncher.launch(pendingPermissions.toTypedArray())
	}

	private fun handlePermissionsGranted() {
		if (permissionsHandled) return
		permissionsHandled = true
		permissionsRunning = false
		lifecycleScope.launch {
			onPermissionsGranted()
		}
	}

	private fun showPermissionRationaleDialog() {
		if (!isAdded) return
		MaterialAlertDialogBuilder(requireContext())
			.setTitle(R.string.permission_rationale_title)
			.setMessage(R.string.permission_rationale_text)
			.setPositiveButton(R.string.permission_continue) { _, _ ->
				requestPermissions()
			}
			.setNegativeButton(R.string.cancel) { _, _ ->
				navigateUp()
			}
			.setOnCancelListener {
				navigateUp()
			}
			.show()
	}

	private fun showPermissionDeniedDialog() {
		if (!isAdded) return
		MaterialAlertDialogBuilder(requireContext())
			.setTitle(R.string.permission_denied_title)
			.setMessage(R.string.permission_denied_text)
			.setPositiveButton(R.string.permission_open_settings) { _, _ ->
				openAppSettings()
			}
			.setNegativeButton(R.string.cancel) { _, _ ->
				navigateUp()
			}
			.setOnCancelListener {
				navigateUp()
			}
			.show()
	}

	private fun openAppSettings() {
		openedSettings = true
		startActivity(
			Intent(
				Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
				Uri.fromParts("package", requireContext().packageName, null),
			)
		)
	}

	private fun isPermissionGranted(permission: String) = ContextCompat.checkSelfPermission(
		requireContext(),
		permission,
	) == PackageManager.PERMISSION_GRANTED
}
