package com.example.renderdistancetoggle;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RenderDistanceToggleMod implements ModInitializer {
	public static final String MOD_ID = "renderdistancetoggle";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("RenderDistanceToggle initialized!");
	}
}
