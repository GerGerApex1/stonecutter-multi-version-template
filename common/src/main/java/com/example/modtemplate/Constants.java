package com.example.modtemplate;

import com.example.modtemplate.util.ModLogger;

public final class Constants {
	public static final String MOD_ID = BuildConstants.MOD_ID;
	public static final String MOD_FRIENDLY_NAME = BuildConstants.MOD_FRIENDLY_NAME;
	public static final String MOD_VERSION = BuildConstants.MOD_VERSION;
	public static final String MOD_AUTHOR = BuildConstants.MOD_AUTHOR;
	public static final String MOD_DESCRIPTION = BuildConstants.MOD_DESCRIPTION;
	public static final String MOD_URL = BuildConstants.MOD_URL;

	public static final ModLogger LOG = ModLogger.getLogger(MOD_FRIENDLY_NAME);

	public static final String CONFIG_DIR = MOD_ID;
	public static final String CONFIG_FILE_NAME = "config.yml";

	private Constants() {
	}
}
