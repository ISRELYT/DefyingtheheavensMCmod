package com.example.defyingtheheavens.client;

import com.example.defyingtheheavens.ModLang;
import com.example.defyingtheheavens.PlayerCultivation;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class ModKeybinds {
	public static KeyMapping OPEN_MENU;
	public static KeyMapping MEDITATE;
	public static KeyMapping CIRCULATE;
	/** Held down to show the ability wheel ({@link AbilityWheelScreen}); letting go closes it. */
	public static KeyMapping ABILITY_WHEEL;
	/** Held down to show the spell wheel ({@link SpellWheelScreen}); letting go closes it. */
	public static KeyMapping SPELL_WHEEL;
	/** Casts the spell readied on the spell wheel. */
	public static KeyMapping CAST_SPELL;
	/** Switches the ability in the ability wheel's top slot on or off, without opening the wheel ({@link QuickAbilities}). */
	public static KeyMapping QUICK_ABILITY;
	/** One for each wheel slot, unbound until the player binds them: each switches its slot's ability ({@link QuickAbilities}). */
	public static final KeyMapping[] ABILITY_SLOTS = new KeyMapping[PlayerCultivation.WHEEL_SLOTS];
	/** Opens the Dao Codex, the mod's guide ({@link CodexScreen}). */
	public static KeyMapping CODEX;
	/** Riding one's bound beast: it strikes what one looks at with its own move (SaddleStrikes). */
	public static KeyMapping SADDLE_STRIKE;
	/** In space, sets the star or planet under the crosshair as one's course, or clears it (StarSight; the Astral brief's Part B). */
	public static KeyMapping COURSE;

	public static void register() {
		OPEN_MENU = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				ModLang.KEY_MENU, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, ModLang.KEY_CATEGORY));
		MEDITATE = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				ModLang.KEY_MEDITATE, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, ModLang.KEY_CATEGORY));
		CIRCULATE = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				ModLang.KEY_CIRCULATE, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, ModLang.KEY_CATEGORY));
		ABILITY_WHEEL = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				ModLang.KEY_ABILITY_WHEEL, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, ModLang.KEY_CATEGORY));
		SPELL_WHEEL = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				ModLang.KEY_SPELL_WHEEL, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, ModLang.KEY_CATEGORY));
		CAST_SPELL = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				ModLang.KEY_CAST_SPELL, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, ModLang.KEY_CATEGORY));
		QUICK_ABILITY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				ModLang.KEY_QUICK_ABILITY, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, ModLang.KEY_CATEGORY));
		for (int slot = 0; slot < ABILITY_SLOTS.length; slot++) {
			ABILITY_SLOTS[slot] = KeyBindingHelper.registerKeyBinding(new KeyMapping(
					ModLang.KEY_ABILITY_SLOT_PREFIX + (slot + 1), InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), ModLang.KEY_CATEGORY));
		}
		CODEX = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				ModLang.KEY_CODEX, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, ModLang.KEY_CATEGORY));
		SADDLE_STRIKE = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				ModLang.KEY_SADDLE_STRIKE, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, ModLang.KEY_CATEGORY));
		// N: free in vanilla, and in the user's own pack (Iris has K, O and R; JEI's keys work only in its screens; Essential has I).
		COURSE = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				ModLang.KEY_COURSE, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, ModLang.KEY_CATEGORY));
	}

	private static final java.util.List<KeyMapping> ALL = new java.util.ArrayList<>();

	/** Every binding of the mod's, once registered (KeyMappingMixin gives them presses on keys they share with others). */
	public static java.util.List<KeyMapping> all() {
		if (ALL.isEmpty() && OPEN_MENU != null) {
			ALL.addAll(java.util.List.of(OPEN_MENU, MEDITATE, CIRCULATE, ABILITY_WHEEL, SPELL_WHEEL, CAST_SPELL, QUICK_ABILITY));
			ALL.addAll(java.util.Arrays.asList(ABILITY_SLOTS));
			ALL.add(CODEX);
			ALL.add(SADDLE_STRIKE);
			ALL.add(COURSE);
		}
		return ALL;
	}

	private ModKeybinds() {}
}
