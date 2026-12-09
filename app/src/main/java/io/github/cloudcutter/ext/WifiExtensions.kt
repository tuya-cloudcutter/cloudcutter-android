/*
 * Copyright (c) Kuba Szczodrzyński 2022-10-4.
 */

package io.github.cloudcutter.ext

import android.content.Context
import android.net.wifi.ScanResult
import android.net.wifi.WifiManager
import android.os.SystemClock
import android.util.Log
import com.thanosfisherman.wifiutils.WifiUtils
import com.thanosfisherman.wifiutils.wifiConnect.ConnectionErrorCode
import com.thanosfisherman.wifiutils.wifiConnect.ConnectionSuccessListener
import io.github.cloudcutter.work.exploit.event.WiFiScanResponse
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

private const val TAG = "WifiExtensions"

/**
 * Android only allows a few foreground Wi-Fi scans per 2 minutes. Requesting a
 * scan on every loop iteration (as the exploit state machine does) results in
 * "Scan request ... throttled" and a tight loop of empty results.
 *
 * Space real scans out and serve cached results in between, so callers still
 * get updated results quickly without spamming the scanner.
 */
private const val SCAN_INTERVAL_MS = 30_000L
private const val CACHED_SCAN_POLL_MS = 1_000L

private var lastScanRequestAt = -SCAN_INTERVAL_MS

suspend fun Context.wifiScan(): List<ScanResult> {
	if (SystemClock.elapsedRealtime() - lastScanRequestAt >= SCAN_INTERVAL_MS) {
		lastScanRequestAt = SystemClock.elapsedRealtime()
		val results = wifiScanNow()
		if (results.isNotEmpty()) {
			Log.d(TAG, "Scan found ${results.size} networks")
			return results
		}
		Log.w(TAG, "Scan returned no networks, using cached results")
	}

	val results = wifiScanCached()
	// Avoid a tight loop when serving cached results.
	delay(CACHED_SCAN_POLL_MS)
	return results
}

private suspend fun Context.wifiScanNow(): List<ScanResult> = suspendCancellableCoroutine { continuation ->
	Log.d(TAG, "Requesting Wi-Fi scan")
	WifiUtils.withContext(this).scanWifi(continuation::resume).start()
}

private fun Context.wifiScanCached(): List<ScanResult> = runCatching {
	(getSystemService(Context.WIFI_SERVICE) as? WifiManager)?.scanResults.orEmpty()
}.getOrDefault(emptyList())

suspend fun Context.wifiConnect(ssid: String, password: String?) =
	suspendCancellableCoroutine { continuation ->
		val builder = WifiUtils.withContext(this)
		continuation.invokeOnCancellation {
			builder.cancelAutoConnect()
		}
		Log.d(TAG, "Connecting to $ssid / $password")
		builder.connectWith(ssid, password ?: "")
			.onConnectionResult(object : ConnectionSuccessListener {
				override fun success() {
					Log.d(TAG, "Connected")
					continuation.resume(null)
				}

				override fun failed(errorCode: ConnectionErrorCode) {
					Log.d(TAG, "Connection failed: $errorCode")
					continuation.resume(errorCode.toString())
				}
			}).start()
	}

fun ScanResult.hasEncryption(): Boolean {
	if (capabilities.contains("WEP")) {
		return true
	} else if (capabilities.contains("PSK")) {
		return true
	} else if (capabilities.contains("EAP")) {
		return true
	}
	return false
}

fun List<ScanResult>.toEvent() = WiFiScanResponse(this.map {
	WiFiScanResponse.Network(
		ssid = it.SSID,
		bssid = it.BSSID,
		isEncrypted = it.hasEncryption(),
	)
})
