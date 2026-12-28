package dev.kaity.crosshairplus.mixin;

import dev.kaity.crosshairplus.render.CrosshairRenderer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
//? if >=26.3 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
*///?} else if >=26.1 {
/*import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.3 {
/*@Mixin(Hud.class)
*///?} else {
@Mixin(Gui.class)
//?}
public abstract class CrosshairHudMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Shadow
	protected abstract boolean canRenderCrosshairForSpectator(HitResult hitResult);

	//? if >=26.1 {
	/*@Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
	private void crosshairplus$renderCrosshair(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		CrosshairRenderer.render(this.minecraft, graphics, this.canRenderCrosshairForSpectator(this.minecraft.hitResult));
		ci.cancel();
	}
	*///?} else {
	@Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
	private void crosshairplus$renderCrosshair(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		CrosshairRenderer.render(this.minecraft, graphics, this.canRenderCrosshairForSpectator(this.minecraft.hitResult));
		ci.cancel();
	}
	//?}
}
