package com.example.defyingtheheavens.client.compat;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * The Sodium mixins (defying-the-heavens.sodium.mixins.json) apply only when Sodium 0.5 is installed, the line whose packed light word
 * they read and write (block light in bits 0 to 3, "full and solid" in bit 30: LightDataAccess, 0.5.13). Their targets are named, not
 * linked (Sodium isn't on the mod's own class path), and none is required: a Sodium whose code differs leaves them unapplied, never a
 * crash; one that kept the method but moved its bits is another line, which is left alone too (step L's technical review, round 1).
 */
public final class SodiumMixinPlugin implements IMixinConfigPlugin {
	@Override
	public void onLoad(String mixinPackage) {}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		return FabricLoader.getInstance().getModContainer("sodium")
				.map(c -> c.getMetadata().getVersion().getFriendlyString().startsWith("0.5."))
				.orElse(false);
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

	@Override
	public List<String> getMixins() {
		return null;
	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
