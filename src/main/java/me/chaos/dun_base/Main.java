package me.chaos.dun_base;

import me.chaos.dun_base.Effects.EffectRegistry;
import me.chaos.dun_base.Events.ModEvents;
import me.chaos.dun_base.attribute.CustomAttributes;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main implements ModInitializer {
	public static final String MOD_ID = "dungeon_base";
	private EffectRegistry EffectRegistry = new EffectRegistry();

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.
		CustomAttributes.init();
		EffectRegistry.init();
		ModEvents.init();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private void registerEffect(){

	}
}
