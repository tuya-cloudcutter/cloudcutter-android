/*
 * Copyright (c) Kuba Szczodrzyński 2022-10-4.
 */

package io.github.cloudcutter.data.model

import com.mikepenz.iconics.typeface.IIcon
import com.squareup.moshi.Json

class ProfileClassic(
	slug: String,
	name: String,
	@Json(name = "sub_name") subName: String?,
	type: Type,
	icon: IIcon?,
	@Json(name = "github_issues") githubIssues: List<Int>,
	devices: List<DeviceBase>,
	firmware: Firmware?,
	data: Data,
) : Profile<ProfileClassic.Data>(
	slug,
	name,
	subName,
	type,
	icon,
	githubIssues,
	devices,
	firmware,
	data,
) {

	/**
	 * Addresses are stored as hexadecimal strings ("0x1B2EF") in the profile JSON.
	 * The `*_padding` fields are the number of filler bytes to send before the
	 * address bytes, and they only apply when the matching address is present.
	 */
	data class Data(
		@Json(name = "address_finish") val addressFinish: String,
		@Json(name = "address_token") val addressToken: String?,
		@Json(name = "address_token_padding") val addressTokenPadding: Int?,
		@Json(name = "address_ssid") val addressSsid: String?,
		@Json(name = "address_ssid_padding") val addressSsidPadding: Int?,
		@Json(name = "address_passwd") val addressPasswd: String?,
		@Json(name = "address_passwd_padding") val addressPasswdPadding: Int?,
		@Json(name = "address_datagram") val addressDatagram: String?,
	)
}
