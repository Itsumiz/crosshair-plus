package dev.kaity.crosshairplus.render;

import dev.kaity.crosshairplus.CrosshairPlusClient;
import dev.kaity.crosshairplus.compat.ScreenCompat;
import dev.kaity.crosshairplus.config.CrosshairConfig;
import dev.kaity.crosshairplus.config.CrosshairConfig.BlendMode;
import dev.kaity.crosshairplus.config.CrosshairConfig.CooldownTrigger;
import dev.kaity.crosshairplus.config.CrosshairConfig.CrosshairState;
import dev.kaity.crosshairplus.config.CrosshairConfig.OverlayStyle;
import dev.kaity.crosshairplus.config.CrosshairConfig.StateStyle;
//? if >=26.3 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
*///?} else {
import com.mojang.blaze3d.pipeline.RenderPipeline;
//?}
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.level.GameType;

import java.util.EnumMap;
import java.util.Map;

public final class CrosshairRenderer {
	public static final Identifier VANILLA_CROSSHAIR = Identifier.withDefaultNamespace("hud/crosshair");
	public static final Identifier ATTACK_INDICATOR_FULL = Identifier.withDefaultNamespace("hud/crosshair_attack_indicator_full");
	public static final Identifier ATTACK_INDICATOR_BACKGROUND = Identifier.withDefaultNamespace("hud/crosshair_attack_indicator_background");
	public static final Identifier ATTACK_INDICATOR_PROGRESS = Identifier.withDefaultNamespace("hud/crosshair_attack_indicator_progress");

	private static final Map<OverlayStyle, Identifier> OVERLAY_SPRITES = new EnumMap<>(OverlayStyle.class);

	static {
		for (OverlayStyle style : OverlayStyle.values()) {
			if (style.spritePath() != null) {
				OVERLAY_SPRITES.put(style, Identifier.fromNamespaceAndPath(CrosshairPlusClient.MOD_ID, style.spritePath()));
			}
		}
	}

	private CrosshairRenderer() {
	}

	public static RenderPipeline pipelineFor(BlendMode blend) {
		return blend == BlendMode.SOLID ? RenderPipelines.GUI_TEXTURED : RenderPipelines.CROSSHAIR;
	}

	public static Identifier spriteFor(OverlayStyle style) {
		return OVERLAY_SPRITES.get(style);
	}

	public static boolean isAimingAtValidTarget(Minecraft minecraft, CrosshairConfig config) {
		if (minecraft.player == null) {
			return false;
		}
		Entity target = minecraft.crosshairPickEntity;
		if (target == null) {
			return false;
		}
		boolean matchesType = switch (config.targetFilter) {
			case PLAYERS -> target instanceof Player;
			case HOSTILE_MOBS -> target instanceof Player || target instanceof Enemy;
			case LIVING_ENTITIES -> target instanceof LivingEntity;
			case ALL_ENTITIES -> true;
		};
		if (!matchesType) {
			return false;
		}
		if (config.checkAlive && !target.isAlive()) {
			return false;
		}
		if (config.checkRange && minecraft.hitResult != null) {
			AttackRange activeRange = minecraft.player.getActiveItem().get(DataComponents.ATTACK_RANGE);
			if (activeRange != null && !activeRange.isInRange(minecraft.player, minecraft.hitResult.getLocation())) {
				return false;
			}
			AttackRange heldRange = minecraft.player.getMainHandItem().get(DataComponents.ATTACK_RANGE);
			if (heldRange != null && !heldRange.isInRange(minecraft.player, minecraft.hitResult.getLocation())) {
				return false;
			}
		}
		return true;
	}

	public static CrosshairState resolveState(Minecraft minecraft, CrosshairConfig config) {
		if (minecraft.player == null) {
			return CrosshairState.NOT_HITTABLE;
		}
		boolean aimingAtTarget = isAimingAtValidTarget(minecraft, config);
		boolean fullyCharged = minecraft.player.getAttackStrengthScale(0.0F) >= 1.0F;

		if (aimingAtTarget) {
			if (!fullyCharged) {
				if (config.cooldown.enabled) {
					return CrosshairState.COOLDOWN;
				}
				if (config.requireFullCharge) {
					return CrosshairState.NOT_HITTABLE;
				}
			}
			return config.hittable.enabled ? CrosshairState.HITTABLE : CrosshairState.NOT_HITTABLE;
		}

		if (!fullyCharged && config.cooldown.enabled && config.cooldownTrigger == CooldownTrigger.ALWAYS_CHARGING) {
			return CrosshairState.COOLDOWN;
		}

		return CrosshairState.NOT_HITTABLE;
	}

	//? if >=26.1 {
	/*public static void renderStateCrosshair(GuiGraphicsExtractor graphics, int centerX, int centerY, StateStyle style) {
	*///?} else {
	public static void renderStateCrosshair(GuiGraphics graphics, int centerX, int centerY, StateStyle style) {
	//?}
		// 1. Main Crosshair
		if (style.crosshairOpacity > 0) {
			int color = CrosshairConfig.toRenderColor(style.crosshairColor, style.crosshairOpacity, style.crosshairBlend);
			graphics.blitSprite(pipelineFor(style.crosshairBlend), VANILLA_CROSSHAIR, centerX, centerY, 15, 15, color);
		}

		// 2. Optional Overlay Shape
		int overlayOpacity = style.effectiveOverlayOpacity();
		if (style.overlayStyle != OverlayStyle.NONE && overlayOpacity > 0) {
			Identifier sprite = spriteFor(style.overlayStyle);
			if (sprite != null) {
				BlendMode overlayBlend = style.effectiveOverlayBlend();
				int overlayColor = CrosshairConfig.toRenderColor(style.effectiveOverlayColor(), overlayOpacity, overlayBlend);
				graphics.blitSprite(pipelineFor(overlayBlend), sprite, centerX, centerY, 15, 15, overlayColor);
			}
		}
	}

	//? if >=26.1 {
	/*public static void render(
			Minecraft minecraft,
			GuiGraphicsExtractor graphics,
			boolean canRenderForSpectator
	) {
	*///?} else {
	public static void render(
			Minecraft minecraft,
			GuiGraphics graphics,
			boolean canRenderForSpectator
	) {
	//?}
		CrosshairConfig config = CrosshairConfig.get();
		if (config.disableCrosshair) {
			return;
		}
		if (config.hideInContainers && ScreenCompat.getScreen(minecraft) instanceof AbstractContainerScreen<?>) {
			return;
		}
		Options options = minecraft.options;
		if (!options.getCameraType().isFirstPerson() && !config.showInThirdPerson) {
			return;
		}
		if (minecraft.gameMode != null
				&& minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR
				&& !config.alwaysShowInSpectator
				&& !canRenderForSpectator) {
			return;
		}
		if (minecraft.debugEntries.isCurrentlyEnabled(DebugScreenEntries.THREE_DIMENSIONAL_CROSSHAIR)) {
			return;
		}

		graphics.nextStratum();

		int centerX = (graphics.guiWidth() - 15) / 2;
		int centerY = (graphics.guiHeight() - 15) / 2;

		CrosshairState activeState = resolveState(minecraft, config);
		StateStyle style = config.styleFor(activeState);
		renderStateCrosshair(graphics, centerX, centerY, style);

		// 3. Vanilla Attack Cooldown Indicator
		if (!config.hideAttackIndicator
				&& config.attackIndicatorOpacity > 0
				&& minecraft.player != null
				&& options.attackIndicator().get() == AttackIndicatorStatus.CROSSHAIR) {
			float attackStrength = minecraft.player.getAttackStrengthScale(0.0F);
			boolean fullReady = false;
			if (minecraft.crosshairPickEntity instanceof LivingEntity && attackStrength >= 1.0F) {
				fullReady = minecraft.player.getCurrentItemAttackStrengthDelay() > 5.0F
						&& minecraft.crosshairPickEntity.isAlive();
				AttackRange range = minecraft.player.getActiveItem().get(DataComponents.ATTACK_RANGE);
				if (range != null && minecraft.hitResult != null) {
					fullReady &= range.isInRange(minecraft.player, minecraft.hitResult.getLocation());
				}
			}

			int barY = graphics.guiHeight() / 2 - 7 + 16;
			int barX = graphics.guiWidth() / 2 - 8;
			RenderPipeline pipeline = pipelineFor(config.attackIndicatorBlend);

			if (fullReady) {
				int readyColor = CrosshairConfig.toRenderColor(
						config.attackIndicatorReadyColor,
						config.attackIndicatorOpacity,
						config.attackIndicatorBlend
				);
				graphics.blitSprite(pipeline, ATTACK_INDICATOR_FULL, barX, barY, 16, 16, readyColor);
			} else if (attackStrength < 1.0F) {
				int progressWidth = (int) (attackStrength * 17.0F);
				int barColor = CrosshairConfig.toRenderColor(
						config.attackIndicatorColor,
						config.attackIndicatorOpacity,
						config.attackIndicatorBlend
				);
				graphics.blitSprite(pipeline, ATTACK_INDICATOR_BACKGROUND, barX, barY, 16, 4, barColor);
				graphics.blitSprite(pipeline, ATTACK_INDICATOR_PROGRESS, 16, 4, 0, 0, barX, barY, progressWidth, 4, barColor);
			}
		}
	}
}
