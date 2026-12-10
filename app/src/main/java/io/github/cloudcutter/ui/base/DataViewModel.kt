/*
 * Copyright (c) Kuba Szczodrzyński 2022-10-1.
 */

package io.github.cloudcutter.ui.base

import android.annotation.SuppressLint
import androidx.lifecycle.MutableLiveData

abstract class DataViewModel<T : Any> : BaseViewModel() {

	val data = MutableLiveData<T>()
	val isLoading = MutableLiveData(true)
	val error = MutableLiveData<Throwable>()

	protected abstract suspend fun loadDataImpl(): T

	// LiveData is a Java class, so lint cannot know that T is non-nullable here - the `T : Any`
	// bound above already guarantees that loadDataImpl() never returns null.
	@SuppressLint("NullSafeMutableLiveData")
	suspend fun loadData() {
		try {
			data.postValue(loadDataImpl())
		} catch (e: Exception) {
			error.postValue(e)
		}
		isLoading.postValue(false)
	}
}
