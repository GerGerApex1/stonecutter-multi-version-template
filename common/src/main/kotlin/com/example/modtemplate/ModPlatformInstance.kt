package com.example.modtemplate

import com.example.modtemplate.platform.Platform

object ModPlatformInstance {
	@Volatile
	private var platform: Platform? = null

	@JvmStatic
	fun setPlatform(instance: Platform) {
		platform = instance
	}

	@JvmStatic
	fun xplat(): Platform =
		platform ?: throw IllegalStateException("Platform has not been initialized yet!")

	@JvmStatic
	fun isInitialized(): Boolean = platform != null

	@JvmStatic
	fun onInitialize() {
		ModTemplate.init()
	}

	@JvmStatic
	fun onInitializeClient() {
		ModTemplate.initClient()
	}
}
