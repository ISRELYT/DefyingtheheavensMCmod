package com.example.defyingtheheavens;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;

/**
 * Carries the owning storm's height so distant bolts and nearby observers agree on their length, and how much thicker than
 * vanilla's it is drawn (TribulationManager#boltScale: the greater the tribulation, the thicker the bolt).
 */
public class TribulationLightning extends LightningBolt {
    private static final EntityDataAccessor<Float> HEIGHT = SynchedEntityData.defineId(
            TribulationLightning.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(
            TribulationLightning.class, EntityDataSerializers.FLOAT);
    /** The Netherworld's tribulation's yin lightning (the ghost path's): drawn cyan. */
    private static final EntityDataAccessor<Boolean> GHOST = SynchedEntityData.defineId(
            TribulationLightning.class, EntityDataSerializers.BOOLEAN);
    /**
     * One of strikes in quick succession: drawn and heard, but without vanilla's flash of the whole sky (LightningBoltMixin), so a
     * storm's many bolts don't strobe it.
     */
    private static final EntityDataAccessor<Boolean> DIM = SynchedEntityData.defineId(
            TribulationLightning.class, EntityDataSerializers.BOOLEAN);
    /**
     * A spell's bolt in a colour of its own (0xRRGGBB; 0: the tribulation's blue, or the ghost's cyan): Spring Thunder of the Azure
     * Emperor's jade (WoodSpells).
     */
    private static final EntityDataAccessor<Integer> TINT = SynchedEntityData.defineId(
            TribulationLightning.class, EntityDataSerializers.INT);

    public TribulationLightning(EntityType<? extends LightningBolt> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(HEIGHT, TribulationCloud.BASE_HEIGHT_ABOVE_PLAYER);
        entityData.define(SCALE, 1.0f);
        entityData.define(GHOST, false);
        entityData.define(DIM, false);
        entityData.define(TINT, 0);
    }

    public void setTint(int rgb) { entityData.set(TINT, rgb & 0xFFFFFF); }

    public int tint() { return entityData.get(TINT); }

    public void setGhost(boolean ghost) { entityData.set(GHOST, ghost); }

    public boolean isGhost() { return entityData.get(GHOST); }

    public void setDim(boolean dim) { entityData.set(DIM, dim); }

    public boolean isDim() { return entityData.get(DIM); }

    /**
     * How many ticks its first stroke lasts (vanilla's bolt: its life 2, then 1 and 0, the sky lit on each); after them vanilla's bolt may
     * strike again from one to three times within the second (LightningBolt#tick: its flicker).
     */
    public static final int FIRST_LIFE_TICKS = 2;

    /**
     * Whether it lights the whole sky now (LightningBoltMixin): in its first stroke only, and only if it isn't dim. Its flicker's later
     * strokes are drawn and heard but never light the sky again: one did within the second in B4's review, round 3, 2026-11-23 (four
     * swings of the frame's brightness over 0.20 in one second, in first person, past the three a second the films keep to; the user:
     * "Yes, fix both"). So a storm's sky flashes at most once a second (TribulationManager#FLASH_EVERY).
     */
    public boolean flashesSky() {
        return !isDim() && tickCount <= FIRST_LIFE_TICKS;
    }

    /** Call after positioning the strike, before spawning it on the server. */
    public void setCloudBaseY(double cloudY) {
        entityData.set(HEIGHT, (float) Math.max(1.0, cloudY - getY()));
    }

    public float renderHeight() { return entityData.get(HEIGHT); }

    /** How much thicker than vanilla's bolt it is drawn (its zig-zag stays vanilla's); set before spawning it. */
    public void setScale(float scale) {
        entityData.set(SCALE, Math.max(0.1f, scale));
    }

    public float renderScale() { return entityData.get(SCALE); }
}
