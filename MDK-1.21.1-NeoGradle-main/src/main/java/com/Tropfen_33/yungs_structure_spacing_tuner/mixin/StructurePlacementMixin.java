package com.Tropfen_33.yungs_structure_spacing_tuner.mixin;

import com.Tropfen_33.yungs_structure_spacing_tuner.worldgen.StructureAccess;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(StructurePlacement.class)
public abstract class StructurePlacementMixin implements StructureAccess.Frequency {
	@Shadow
	@Mutable
	@Final
	private float frequency;

	@Override
	public float sst$getFrequency() {
		return this.frequency;
	}

	@Override
	public void sst$setFrequency(float frequency) {
		this.frequency = frequency;
	}
}
