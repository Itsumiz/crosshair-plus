package dev.kaity.crosshairplus.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class CrosshairConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("Crosshair+");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("crosshairplus.json");
	private static final int CURRENT_VERSION = 2;

	private static CrosshairConfig instance;

	public int configVersion = CURRENT_VERSION;

	// === State Styles ===
	public StateStyle notHittable = StateStyle.defaultNotHittable();
	public StateStyle hittable = StateStyle.defaultHittable();
	public StateStyle cooldown = StateStyle.defaultCooldown();
	public CooldownTrigger cooldownTrigger = CooldownTrigger.ON_TARGET_ONLY;

	// === Targeting Rules ===
	public TargetFilter targetFilter = TargetFilter.LIVING_ENTITIES;
	public boolean checkAlive = true;
	public boolean checkRange = true;
	public boolean requireFullCharge = false;

	// === Crosshair Visibility & Debug ===
	public boolean disableCrosshair = false;
	public boolean hideInContainers = false;
	public boolean showInThirdPerson = false;
	public boolean alwaysShowInSpectator = false;
	public DebugCrosshairMode debugCrosshairMode = DebugCrosshairMode.VANILLA;

	// === Vanilla Attack Cooldown Bar ===
	public boolean hideAttackIndicator = false;
	public BlendMode attackIndicatorBlend = BlendMode.INVERTED;
	public int attackIndicatorColor = 0xFFFFFF;
	public int attackIndicatorReadyColor = 0xFFFFFF;
	public int attackIndicatorOpacity = 100;

	public enum CrosshairState {
		NOT_HITTABLE("Not Hittable", "Idle", "Default look when not aiming at a hittable target."),
		HITTABLE("Hittable", "Hittable", "Shown when aiming at a valid target within range."),
		COOLDOWN("Recharging", "Cooldown", "Optional state while your weapon attack is recharging.");

		private final String label;
		private final String shortLabel;
		private final String description;

		CrosshairState(String label, String shortLabel, String description) {
			this.label = label;
			this.shortLabel = shortLabel;
			this.description = description;
		}

		public String label() {
			return label;
		}

		public String shortLabel() {
			return shortLabel;
		}

		public String description() {
			return description;
		}
	}

	public static class StateStyle {
		public boolean enabled = true;
		public int crosshairColor = 0xFFFFFF;
		public BlendMode crosshairBlend = BlendMode.SOLID;
		public int crosshairOpacity = 100;

		public OverlayStyle overlayStyle = OverlayStyle.NONE;
		public boolean overlayUseCrosshairColor = true;
		public int overlayColor = 0xFF4757;
		public BlendMode overlayBlend = BlendMode.SOLID;
		public int overlayOpacity = 100;

		public static StateStyle defaultNotHittable() {
			StateStyle s = new StateStyle();
			s.enabled = true;
			s.crosshairColor = 0xFFFFFF;
			s.crosshairBlend = BlendMode.SOLID;
			s.crosshairOpacity = 100;
			s.overlayStyle = OverlayStyle.NONE;
			s.overlayUseCrosshairColor = true;
			s.overlayColor = 0xFFFFFF;
			s.overlayBlend = BlendMode.SOLID;
			s.overlayOpacity = 100;
			return s;
		}

		public static StateStyle defaultHittable() {
			StateStyle s = new StateStyle();
			s.enabled = true;
			s.crosshairColor = 0xFF4757;
			s.crosshairBlend = BlendMode.SOLID;
			s.crosshairOpacity = 100;
			s.overlayStyle = OverlayStyle.CORNER_BRACKETS;
			s.overlayUseCrosshairColor = true;
			s.overlayColor = 0xFF4757;
			s.overlayBlend = BlendMode.SOLID;
			s.overlayOpacity = 100;
			return s;
		}

		public static StateStyle defaultCooldown() {
			StateStyle s = new StateStyle();
			s.enabled = false;
			s.crosshairColor = 0xFFD32A;
			s.crosshairBlend = BlendMode.SOLID;
			s.crosshairOpacity = 100;
			s.overlayStyle = OverlayStyle.NONE;
			s.overlayUseCrosshairColor = true;
			s.overlayColor = 0xFFD32A;
			s.overlayBlend = BlendMode.SOLID;
			s.overlayOpacity = 100;
			return s;
		}

		public int effectiveOverlayColor() {
			return (overlayUseCrosshairColor ? crosshairColor : overlayColor) & 0xFFFFFF;
		}

		public BlendMode effectiveOverlayBlend() {
			return overlayUseCrosshairColor ? crosshairBlend : overlayBlend;
		}

		public int effectiveOverlayOpacity() {
			return clampPercent(overlayUseCrosshairColor ? crosshairOpacity : overlayOpacity);
		}

		public void sanitize(boolean alwaysEnabled) {
			if (alwaysEnabled) enabled = true;
			if (crosshairBlend == null) crosshairBlend = BlendMode.SOLID;
			if (overlayStyle == null) overlayStyle = OverlayStyle.NONE;
			if (overlayBlend == null) overlayBlend = BlendMode.SOLID;
			crosshairColor &= 0xFFFFFF;
			overlayColor &= 0xFFFFFF;
			crosshairOpacity = clampPercent(crosshairOpacity);
			overlayOpacity = clampPercent(overlayOpacity);
		}

		public void copyFrom(StateStyle other) {
			this.enabled = other.enabled;
			this.crosshairColor = other.crosshairColor;
			this.crosshairBlend = other.crosshairBlend;
			this.crosshairOpacity = other.crosshairOpacity;
			this.overlayStyle = other.overlayStyle;
			this.overlayUseCrosshairColor = other.overlayUseCrosshairColor;
			this.overlayColor = other.overlayColor;
			this.overlayBlend = other.overlayBlend;
			this.overlayOpacity = other.overlayOpacity;
		}
	}

	public enum BlendMode {
		SOLID("Solid Color", "Shows your exact chosen color clearly on screen."),
		INVERTED("Vanilla Invert", "Inverts background colors behind the crosshair (best with White).");

		private final String label;
		private final String description;

		BlendMode(String label, String description) {
			this.label = label;
			this.description = description;
		}

		public String label() {
			return label;
		}

		public String description() {
			return description;
		}

		public BlendMode next() {
			BlendMode[] values = values();
			return values[(ordinal() + 1) % values.length];
		}
	}

	public enum CooldownTrigger {
		ON_TARGET_ONLY("Aiming at Target", "Shows while aiming at a target before attack is charged."),
		ALWAYS_CHARGING("Whenever Recharging", "Shows anytime your weapon attack cooldown is recharging.");

		private final String label;
		private final String description;

		CooldownTrigger(String label, String description) {
			this.label = label;
			this.description = description;
		}

		public String label() {
			return label;
		}

		public String description() {
			return description;
		}

		public CooldownTrigger next() {
			CooldownTrigger[] values = values();
			return values[(ordinal() + 1) % values.length];
		}
	}

	public enum TargetFilter {
		LIVING_ENTITIES("Players & Mobs", "Triggers on all players and living mobs (passive & hostile)."),
		HOSTILE_MOBS("Players & Hostiles", "Triggers on players and hostile monsters only."),
		PLAYERS("Players Only", "Triggers only when aiming at other players (best for PvP)."),
		ALL_ENTITIES("All Entities", "Triggers on any entity (mobs, boats, armor stands, crystals).");

		private final String label;
		private final String description;

		TargetFilter(String label, String description) {
			this.label = label;
			this.description = description;
		}

		public String label() {
			return label;
		}

		public String description() {
			return description;
		}

		public TargetFilter next() {
			TargetFilter[] values = values();
			return values[(ordinal() + 1) % values.length];
		}
	}

	public enum OverlayStyle {
		NONE("None", null),
		CORNER_BRACKETS("Corner Brackets", "indicator_brackets"),
		HITMARKER_X("Hitmarker X", "indicator_hitmarker"),
		OUTER_BOX("Outer Box", "indicator_box"),
		CENTER_DOT("Center Dot", "indicator_dot");

		private final String label;
		private final String spritePath;

		OverlayStyle(String label, String spritePath) {
			this.label = label;
			this.spritePath = spritePath;
		}

		public String label() {
			return label;
		}

		public String spritePath() {
			return spritePath;
		}

		public OverlayStyle next() {
			OverlayStyle[] values = values();
			return values[(ordinal() + 1) % values.length];
		}
	}

	public enum DebugCrosshairMode {
		VANILLA("Normal (Vanilla)"),
		IGNORE_DEBUG("Always 2D Crosshair"),
		ALWAYS_DEBUG("Always 3D F3 Axes");

		private final String label;

		DebugCrosshairMode(String label) {
			this.label = label;
		}

		public String label() {
			return label;
		}

		public DebugCrosshairMode next() {
			DebugCrosshairMode[] values = values();
			return values[(ordinal() + 1) % values.length];
		}
	}

	public StateStyle styleFor(CrosshairState state) {
		return switch (state) {
			case NOT_HITTABLE -> notHittable;
			case HITTABLE -> hittable;
			case COOLDOWN -> cooldown;
		};
	}

	public static CrosshairConfig get() {
		if (instance == null) {
			load();
		}
		return instance;
	}

	public static void load() {
		if (Files.exists(CONFIG_PATH)) {
			try {
				String json = Files.readString(CONFIG_PATH);
				JsonElement parsed = JsonParser.parseString(json);
				if (parsed != null && parsed.isJsonObject()) {
					JsonObject obj = parsed.getAsJsonObject();
					int ver = obj.has("configVersion") && obj.get("configVersion").isJsonPrimitive()
							? obj.get("configVersion").getAsInt()
							: 1;
					if (ver < CURRENT_VERSION) {
						CrosshairConfig migrated = migrateFromV1(obj);
						migrated.sanitize();
						instance = migrated;
						save();
						return;
					}
					CrosshairConfig loaded = GSON.fromJson(obj, CrosshairConfig.class);
					if (loaded != null) {
						loaded.sanitize();
						instance = loaded;
						return;
					}
				}
			} catch (Exception e) {
				LOGGER.warn("Failed to read crosshairplus.json, falling back to defaults", e);
			}
		}
		instance = new CrosshairConfig();
		save();
	}

	private static CrosshairConfig migrateFromV1(JsonObject obj) {
		CrosshairConfig cfg = new CrosshairConfig();
		cfg.configVersion = CURRENT_VERSION;

		// General visibility
		cfg.disableCrosshair = getBool(obj, "disableCrosshair", false);
		cfg.hideInContainers = getBool(obj, "hideInContainers", false);
		cfg.showInThirdPerson = getBool(obj, "showInThirdPerson", false);
		cfg.alwaysShowInSpectator = getBool(obj, "alwaysShowInSpectator", false);
		cfg.debugCrosshairMode = getEnum(obj, "debugCrosshairMode", DebugCrosshairMode.class, DebugCrosshairMode.VANILLA);

		// Not Hittable (old base crosshair)
		cfg.notHittable.crosshairBlend = getEnum(obj, "crosshairBlend", BlendMode.class, BlendMode.INVERTED);
		cfg.notHittable.crosshairColor = getInt(obj, "crosshairColor", 0xFFFFFF);
		cfg.notHittable.crosshairOpacity = getInt(obj, "crosshairOpacity", 100);
		cfg.notHittable.overlayStyle = OverlayStyle.NONE;

		// Targeting
		cfg.targetFilter = getEnum(obj, "indicatorTarget", TargetFilter.class, TargetFilter.PLAYERS);
		cfg.checkAlive = getBool(obj, "indicatorCheckAlive", true);
		cfg.checkRange = getBool(obj, "indicatorCheckRange", true);
		cfg.requireFullCharge = getBool(obj, "indicatorOnlyWhenCharged", false);

		// Hittable (old indicator + target recolor)
		cfg.hittable.enabled = getBool(obj, "indicatorEnabled", true);
		boolean recolor = getBool(obj, "recolorCrosshairOnTarget", false);
		String oldStyle = getString(obj, "indicatorStyle", "CORNER_BRACKETS");
		boolean recolorOnly = "RECOLOR_ONLY".equals(oldStyle);
		int indColor = getInt(obj, "indicatorColor", 0xFF4757);
		BlendMode indBlend = getEnum(obj, "indicatorBlend", BlendMode.class, BlendMode.SOLID);
		int indOpacity = getInt(obj, "indicatorOpacity", 100);
		int targetColor = getInt(obj, "targetCrosshairColor", 0xFF4757);

		if (recolor || recolorOnly) {
			cfg.hittable.crosshairColor = recolor ? targetColor : indColor;
			cfg.hittable.crosshairBlend = recolorOnly ? indBlend : cfg.notHittable.crosshairBlend;
		} else {
			cfg.hittable.crosshairColor = cfg.notHittable.crosshairColor;
			cfg.hittable.crosshairBlend = cfg.notHittable.crosshairBlend;
		}
		cfg.hittable.crosshairOpacity = cfg.notHittable.crosshairOpacity;

		cfg.hittable.overlayStyle = recolorOnly
				? OverlayStyle.NONE
				: parseEnum(oldStyle, OverlayStyle.class, OverlayStyle.CORNER_BRACKETS);
		cfg.hittable.overlayColor = indColor;
		cfg.hittable.overlayBlend = indBlend;
		cfg.hittable.overlayOpacity = indOpacity;
		cfg.hittable.overlayUseCrosshairColor = (cfg.hittable.overlayColor == cfg.hittable.crosshairColor
				&& cfg.hittable.overlayBlend == cfg.hittable.crosshairBlend
				&& cfg.hittable.overlayOpacity == cfg.hittable.crosshairOpacity);

		// Attack bar
		cfg.hideAttackIndicator = getBool(obj, "hideAttackIndicator", false);
		cfg.attackIndicatorBlend = getEnum(obj, "attackIndicatorBlend", BlendMode.class, BlendMode.INVERTED);
		cfg.attackIndicatorColor = getInt(obj, "attackIndicatorColor", 0xFFFFFF);
		cfg.attackIndicatorReadyColor = getInt(obj, "attackIndicatorReadyColor", 0xFFFFFF);
		cfg.attackIndicatorOpacity = getInt(obj, "attackIndicatorOpacity", 100);

		return cfg;
	}

	private static boolean getBool(JsonObject obj, String key, boolean def) {
		return obj.has(key) && obj.get(key).isJsonPrimitive() ? obj.get(key).getAsBoolean() : def;
	}

	private static int getInt(JsonObject obj, String key, int def) {
		return obj.has(key) && obj.get(key).isJsonPrimitive() ? obj.get(key).getAsInt() : def;
	}

	private static String getString(JsonObject obj, String key, String def) {
		return obj.has(key) && obj.get(key).isJsonPrimitive() ? obj.get(key).getAsString() : def;
	}

	private static <E extends Enum<E>> E getEnum(JsonObject obj, String key, Class<E> cls, E def) {
		return parseEnum(getString(obj, key, null), cls, def);
	}

	private static <E extends Enum<E>> E parseEnum(String val, Class<E> cls, E def) {
		if (val == null) return def;
		try {
			return Enum.valueOf(cls, val);
		} catch (IllegalArgumentException e) {
			return def;
		}
	}

	public static void save() {
		if (instance == null) {
			instance = new CrosshairConfig();
		}
		instance.sanitize();
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			Files.writeString(CONFIG_PATH, GSON.toJson(instance));
		} catch (IOException e) {
			LOGGER.error("Failed to save crosshairplus.json", e);
		}
	}

	public void sanitize() {
		configVersion = CURRENT_VERSION;
		if (notHittable == null) notHittable = StateStyle.defaultNotHittable();
		if (hittable == null) hittable = StateStyle.defaultHittable();
		if (cooldown == null) cooldown = StateStyle.defaultCooldown();
		notHittable.sanitize(true);
		hittable.sanitize(false);
		cooldown.sanitize(false);

		if (cooldownTrigger == null) cooldownTrigger = CooldownTrigger.ON_TARGET_ONLY;
		if (targetFilter == null) targetFilter = TargetFilter.LIVING_ENTITIES;
		if (debugCrosshairMode == null) debugCrosshairMode = DebugCrosshairMode.VANILLA;
		if (attackIndicatorBlend == null) attackIndicatorBlend = BlendMode.INVERTED;

		attackIndicatorColor &= 0xFFFFFF;
		attackIndicatorReadyColor &= 0xFFFFFF;
		attackIndicatorOpacity = clampPercent(attackIndicatorOpacity);
	}

	public void resetToDefaults() {
		copyFrom(new CrosshairConfig());
	}

	// === Presets ===

	public void applyPresetRedOnTarget() {
		resetToDefaults();
	}

	public void applyPresetColorSwapOnly() {
		resetToDefaults();
		notHittable.crosshairBlend = BlendMode.SOLID;
		notHittable.crosshairColor = 0xFFFFFF;
		notHittable.overlayStyle = OverlayStyle.NONE;

		hittable.enabled = true;
		hittable.crosshairBlend = BlendMode.SOLID;
		hittable.crosshairColor = 0x2ED573;
		hittable.overlayStyle = OverlayStyle.NONE;
	}

	public void applyPresetTrafficLight() {
		resetToDefaults();
		notHittable.crosshairBlend = BlendMode.SOLID;
		notHittable.crosshairColor = 0xFFFFFF;
		notHittable.overlayStyle = OverlayStyle.NONE;

		hittable.enabled = true;
		hittable.crosshairBlend = BlendMode.SOLID;
		hittable.crosshairColor = 0x2ED573;
		hittable.overlayStyle = OverlayStyle.CORNER_BRACKETS;
		hittable.overlayUseCrosshairColor = true;

		cooldown.enabled = true;
		cooldown.crosshairBlend = BlendMode.SOLID;
		cooldown.crosshairColor = 0xFFD32A;
		cooldown.overlayStyle = OverlayStyle.NONE;
		cooldownTrigger = CooldownTrigger.ON_TARGET_ONLY;
	}

	public void applyPresetVanillaRedBrackets() {
		resetToDefaults();
		notHittable.crosshairBlend = BlendMode.INVERTED;
		notHittable.crosshairColor = 0xFFFFFF;
		notHittable.overlayStyle = OverlayStyle.NONE;

		hittable.enabled = true;
		hittable.crosshairBlend = BlendMode.INVERTED;
		hittable.crosshairColor = 0xFFFFFF;
		hittable.overlayStyle = OverlayStyle.CORNER_BRACKETS;
		hittable.overlayUseCrosshairColor = false;
		hittable.overlayBlend = BlendMode.SOLID;
		hittable.overlayColor = 0xFF4757;
		hittable.overlayOpacity = 100;
	}

	public void applyPresetPvpContrast() {
		resetToDefaults();
		hideInContainers = true;
		targetFilter = TargetFilter.PLAYERS;

		notHittable.crosshairBlend = BlendMode.SOLID;
		notHittable.crosshairColor = 0xFFFFFF;
		notHittable.overlayStyle = OverlayStyle.NONE;

		hittable.enabled = true;
		hittable.crosshairBlend = BlendMode.SOLID;
		hittable.crosshairColor = 0x00E5FF;
		hittable.overlayStyle = OverlayStyle.CORNER_BRACKETS;
		hittable.overlayUseCrosshairColor = true;

		attackIndicatorBlend = BlendMode.SOLID;
		attackIndicatorColor = 0xFFFFFF;
		attackIndicatorReadyColor = 0xFFD32A;
		attackIndicatorOpacity = 95;
	}

	public void applyPresetStealth() {
		resetToDefaults();
		hideInContainers = true;

		notHittable.crosshairBlend = BlendMode.SOLID;
		notHittable.crosshairColor = 0xF1F2F6;
		notHittable.crosshairOpacity = 65;
		notHittable.overlayStyle = OverlayStyle.NONE;

		hittable.enabled = true;
		hittable.crosshairBlend = BlendMode.SOLID;
		hittable.crosshairColor = 0xFF6B81;
		hittable.crosshairOpacity = 90;
		hittable.overlayStyle = OverlayStyle.HITMARKER_X;
		hittable.overlayUseCrosshairColor = true;

		attackIndicatorBlend = BlendMode.SOLID;
		attackIndicatorOpacity = 70;
	}

	private void copyFrom(CrosshairConfig other) {
		this.configVersion = other.configVersion;
		this.notHittable.copyFrom(other.notHittable);
		this.hittable.copyFrom(other.hittable);
		this.cooldown.copyFrom(other.cooldown);
		this.cooldownTrigger = other.cooldownTrigger;

		this.targetFilter = other.targetFilter;
		this.checkAlive = other.checkAlive;
		this.checkRange = other.checkRange;
		this.requireFullCharge = other.requireFullCharge;

		this.disableCrosshair = other.disableCrosshair;
		this.hideInContainers = other.hideInContainers;
		this.showInThirdPerson = other.showInThirdPerson;
		this.alwaysShowInSpectator = other.alwaysShowInSpectator;
		this.debugCrosshairMode = other.debugCrosshairMode;

		this.hideAttackIndicator = other.hideAttackIndicator;
		this.attackIndicatorBlend = other.attackIndicatorBlend;
		this.attackIndicatorColor = other.attackIndicatorColor;
		this.attackIndicatorReadyColor = other.attackIndicatorReadyColor;
		this.attackIndicatorOpacity = other.attackIndicatorOpacity;
	}

	public static int toArgb(int rgb, int opacityPercent) {
		int alpha = Math.round(clampPercent(opacityPercent) * 2.55f);
		return ((alpha & 0xFF) << 24) | (rgb & 0xFFFFFF);
	}

	/**
	 * Produces an ARGB color suited for the chosen blend mode.
	 * In INVERTED mode (ONE_MINUS_DST_COLOR / ONE_MINUS_SRC_COLOR), GPU blending
	 * scales by src.rgb rather than src.a, so RGB channels are premultiplied by opacity.
	 */
	public static int toRenderColor(int rgb, int opacityPercent, BlendMode blend) {
		int clamped = clampPercent(opacityPercent);
		if (blend == BlendMode.INVERTED) {
			float factor = clamped / 100.0f;
			int r = Math.round(((rgb >> 16) & 0xFF) * factor);
			int g = Math.round(((rgb >> 8) & 0xFF) * factor);
			int b = Math.round((rgb & 0xFF) * factor);
			return 0xFF000000 | (r << 16) | (g << 8) | b;
		}
		return toArgb(rgb, clamped);
	}

	public static String toHex(int rgb) {
		return String.format("#%06X", rgb & 0xFFFFFF);
	}

	public static Integer parseHex(String text) {
		if (text == null) return null;
		String cleaned = text.trim();
		if (cleaned.startsWith("#")) {
			cleaned = cleaned.substring(1);
		}
		if (cleaned.length() != 6) return null;
		try {
			return Integer.parseInt(cleaned, 16) & 0xFFFFFF;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	public static int clampPercent(int value) {
		return Math.max(0, Math.min(100, value));
	}
}
