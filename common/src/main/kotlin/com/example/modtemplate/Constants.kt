package com.example.modtemplate

import com.example.modtemplate.util.ModLogger

object Constants {
	const val MOD_ID: String = BuildConstants.MOD_ID
	const val MOD_FRIENDLY_NAME: String = BuildConstants.MOD_FRIENDLY_NAME
	const val MOD_VERSION: String = BuildConstants.MOD_VERSION
	const val MOD_AUTHOR: String = BuildConstants.MOD_AUTHOR
	const val MOD_DESCRIPTION: String = BuildConstants.MOD_DESCRIPTION
	const val MOD_URL: String = BuildConstants.MOD_URL

	@JvmField
	val LOG: ModLogger = ModLogger.getLogger(MOD_FRIENDLY_NAME)

	const val CONFIG_DIR: String = MOD_ID
	const val CONFIG_FILE_NAME: String = "config.yml"
}
