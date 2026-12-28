package dev.kaity.crosshairplus;

import com.mojang.blaze3d.platform.InputConstants;
import dev.kaity.crosshairplus.compat.ScreenCompat;
import dev.kaity.crosshairplus.config.CrosshairConfig;
import dev.kaity.crosshairplus.gui.CrosshairConfigScreen;
import net.fabricmc.api.ClientModInitializer;
//? if >=26.1 {
/*import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
*///?} else {
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
//?}
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26.1 {
/*import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
*///?} else {
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//?}
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class CrosshairPlusClient implements ClientModInitializer {
	public static final String MOD_ID = "crosshairplus";

	private static KeyMapping openConfigKey;
	private static boolean openScreenNextTick = false;

	@Override
	public void onInitializeClient() {
		CrosshairConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main")
		);

		KeyMapping keyMapping = new KeyMapping(
				"key.crosshairplus.open_config",
				InputConstants.KEY_K,
				category
		);

		//? if >=26.1 {
		/*openConfigKey = KeyMappingHelper.registerKeyMapping(keyMapping);
		*///?} else {
		openConfigKey = KeyBindingHelper.registerKeyBinding(keyMapping);
		//?}

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			//? if >=26.1 {
			/*dispatcher.register(ClientCommands.literal("crosshair")
			*///?} else {
			dispatcher.register(ClientCommandManager.literal("crosshair")
			//?}
					.executes(ctx -> {
						openScreenNextTick = true;
						return 1;
					}));
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (openScreenNextTick) {
				openScreenNextTick = false;
				ScreenCompat.setScreen(client, new CrosshairConfigScreen(ScreenCompat.getScreen(client)));
				return;
			}
			while (openConfigKey.consumeClick()) {
				ScreenCompat.setScreen(client, new CrosshairConfigScreen(ScreenCompat.getScreen(client)));
			}
		});
	}
}
