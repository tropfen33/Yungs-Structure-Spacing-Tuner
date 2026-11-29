package com.Tropfen_33.yungs_structure_spacing_tuner;

import com.Tropfen_33.yungs_structure_spacing_tuner.config.StructureConfig;
import com.Tropfen_33.yungs_structure_spacing_tuner.worldgen.StructureScaler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(YungsStructureSpacingTuner.MOD_ID)
public class YungsStructureSpacingTuner {
	public static final String MOD_ID = "yungs_structure_spacing_tuner";
	public static final Logger LOGGER = LoggerFactory.getLogger("YungsStructureSpacingTuner");

	public YungsStructureSpacingTuner(IEventBus modEventBus, ModContainer container) {
		container.registerConfig(ModConfig.Type.COMMON, StructureConfig.SPEC, "yungs_structure_spacing_tuner-common.toml");
		modEventBus.addListener(StructureConfig::onConfigEvent);

		// Structure distances are applied once per server start, before any chunk is generated.
		NeoForge.EVENT_BUS.addListener(StructureScaler::onServerAboutToStart);
	}
}
