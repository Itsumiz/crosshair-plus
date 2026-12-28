package dev.kaity.crosshairplus.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public final class ScreenCompat {
	private ScreenCompat() {
	}

	public static Screen getScreen(Minecraft minecraft) {
		//? if >=26.3 {
		/*return minecraft.gui.screen();
		*///?} else {
		return minecraft.screen;
		//?}
	}

	public static void setScreen(Minecraft minecraft, Screen screen) {
		//? if >=26.3 {
		/*minecraft.gui.setScreen(screen);
		*///?} else {
		minecraft.setScreen(screen);
		//?}
	}

	//? if >=26.1 {
	/*public static void drawText(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, int color) {
		graphics.text(font, text, x, y, color);
	}

	public static void drawText(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int color) {
		graphics.text(font, text, x, y, color);
	}

	public static void drawText(GuiGraphicsExtractor graphics, Font font, FormattedCharSequence text, int x, int y, int color) {
		graphics.text(font, text, x, y, color);
	}

	public static void drawCenteredText(GuiGraphicsExtractor graphics, Font font, String text, int centerX, int y, int color) {
		graphics.centeredText(font, text, centerX, y, color);
	}

	public static void drawCenteredText(GuiGraphicsExtractor graphics, Font font, Component text, int centerX, int y, int color) {
		graphics.centeredText(font, text, centerX, y, color);
	}

	public static void renderWidget(Renderable widget, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		widget.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}
	*///?} else {
	public static void drawText(GuiGraphics graphics, Font font, String text, int x, int y, int color) {
		graphics.drawString(font, text, x, y, color);
	}

	public static void drawText(GuiGraphics graphics, Font font, Component text, int x, int y, int color) {
		graphics.drawString(font, text, x, y, color);
	}

	public static void drawText(GuiGraphics graphics, Font font, FormattedCharSequence text, int x, int y, int color) {
		graphics.drawString(font, text, x, y, color);
	}

	public static void drawCenteredText(GuiGraphics graphics, Font font, String text, int centerX, int y, int color) {
		graphics.drawCenteredString(font, text, centerX, y, color);
	}

	public static void drawCenteredText(GuiGraphics graphics, Font font, Component text, int centerX, int y, int color) {
		graphics.drawCenteredString(font, text, centerX, y, color);
	}

	public static void renderWidget(Renderable widget, GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		widget.render(graphics, mouseX, mouseY, partialTick);
	}
	//?}
}
