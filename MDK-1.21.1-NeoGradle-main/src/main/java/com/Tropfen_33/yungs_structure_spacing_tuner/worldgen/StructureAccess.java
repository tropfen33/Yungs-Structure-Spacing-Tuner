package com.Tropfen_33.yungs_structure_spacing_tuner.worldgen;

/**
 * Duck interfaces implemented by mixins so {@link StructureScaler} can read and change values
 * of vanilla / Yung's structure placements, which have no public setters.
 */
public final class StructureAccess {
	private StructureAccess() {
	}

	/** Implemented on StructurePlacement (the "frequency" chance of a structure chunk actually generating). */
	public interface Frequency {
		float sst$getFrequency();

		void sst$setFrequency(float frequency);
	}

	/** Implemented on RandomSpreadStructurePlacement (spacing / separation, in chunks). */
	public interface Spread {
		void sst$setSpread(int spacing, int separation);
	}

	/** Implemented on YUNG's Better Strongholds placement (the ring distances, in chunks). */
	public interface Rings {
		int sst$getChunkDistanceToFirstRing();

		int sst$getRingChunkThickness();

		void sst$setRings(int chunkDistanceToFirstRing, int ringChunkThickness);
	}
}
