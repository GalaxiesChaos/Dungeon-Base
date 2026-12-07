package me.chaos.dun_base;

import me.chaos.dun_base.effect.EffectDispatcher;
import me.chaos.dun_base.event.DungeonEventHooks;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DungeonBase implements ModInitializer {
	public static final String MOD_ID = "dungeon-base";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		DungeonEventHooks.register();
		EffectDispatcher.init();
		LOGGER.info("Dungeon-Base initialized");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
