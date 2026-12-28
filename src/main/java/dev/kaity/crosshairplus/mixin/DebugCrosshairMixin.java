package dev.kaity.crosshairplus.mixin;

import dev.kaity.crosshairplus.config.CrosshairConfig;
import dev.kaity.crosshairplus.config.CrosshairConfig.DebugCrosshairMode;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DebugScreenEntryList.class)
public class DebugCrosshairMixin {
	@Inject(method = "isCurrentlyEnabled", at = @At("HEAD"), cancellable = true)
	private void crosshairplus$overrideDebugCrosshair(Identifier entryId, CallbackInfoReturnable<Boolean> cir) {
		if (!DebugScreenEntries.THREE_DIMENSIONAL_CROSSHAIR.equals(entryId)) {
			return;
		}
		CrosshairConfig config = CrosshairConfig.get();
		if (config.disableCrosshair) {
			cir.setReturnValue(false);
			return;
		}
		if (config.debugCrosshairMode == DebugCrosshairMode.IGNORE_DEBUG) {
			cir.setReturnValue(false);
		} else if (config.debugCrosshairMode == DebugCrosshairMode.ALWAYS_DEBUG) {
			cir.setReturnValue(true);
		}
	}
}
