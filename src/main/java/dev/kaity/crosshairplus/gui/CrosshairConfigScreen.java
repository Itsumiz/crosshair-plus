package dev.kaity.crosshairplus.gui;

import dev.kaity.crosshairplus.compat.ScreenCompat;
import dev.kaity.crosshairplus.config.CrosshairConfig;
import dev.kaity.crosshairplus.config.CrosshairConfig.BlendMode;
import dev.kaity.crosshairplus.config.CrosshairConfig.CrosshairState;
import dev.kaity.crosshairplus.config.CrosshairConfig.OverlayStyle;
import dev.kaity.crosshairplus.config.CrosshairConfig.StateStyle;
import dev.kaity.crosshairplus.render.CrosshairRenderer;
//? if >=26.3 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
*///?} else {
import com.mojang.blaze3d.pipeline.RenderPipeline;
//?}
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class CrosshairConfigScreen extends Screen {
	private static final int COL_BACKDROP = 0xB80E1118;
	private static final int COL_CARD = 0xD8151A24;
	private static final int COL_CARD_BORDER = 0xFF2B3346;
	private static final int COL_ACCENT = 0xFF4DABF7;
	private static final int COL_TEXT = 0xFFF1F5F9;
	private static final int COL_MUTED = 0xFF94A3B8;
	private static final int COL_WARN = 0xFFFFD166;
	private static final int COL_DIVIDER = 0xFF262E40;

	private record NamedSwatch(int color, String name) {
	}

	private static final NamedSwatch[] COLOR_SWATCHES = {
			new NamedSwatch(0xFFFFFF, "White"),
			new NamedSwatch(0xFF4757, "Crimson Red"),
			new NamedSwatch(0x2ED573, "Lime Green"),
			new NamedSwatch(0x00E5FF, "Neon Cyan"),
			new NamedSwatch(0xFFD32A, "Gold"),
			new NamedSwatch(0xFFA502, "Orange"),
			new NamedSwatch(0xFF6B81, "Coral Pink"),
			new NamedSwatch(0x5352ED, "Royal Blue"),
			new NamedSwatch(0xC56CF0, "Violet"),
			new NamedSwatch(0x1E272E, "Charcoal")
	};

	private enum Tab {
		STATES("States", "Set crosshair colors and shapes for Not Hittable, Hittable, and Recharging."),
		TARGETING("Targeting", "Choose which players, mobs, or entities count as Hittable."),
		DISPLAY("Display", "Control crosshair visibility, F3 mode, and the vanilla attack bar."),
		PRESETS("Presets", "Apply ready-made crosshair setups with one click.");

		final String label;
		final String tooltip;

		Tab(String label, String tooltip) {
			this.label = label;
			this.tooltip = tooltip;
		}
	}

	private enum PreviewBg {
		SPLIT("4-Way"),
		DARK("Dark"),
		LIGHT("Bright"),
		SKY("Sky");

		final String label;

		PreviewBg(String label) {
			this.label = label;
		}

		PreviewBg next() {
			PreviewBg[] vals = values();
			return vals[(ordinal() + 1) % vals.length];
		}
	}

	private final Screen parent;
	private Tab activeTab = Tab.STATES;
	private CrosshairState selectedState = CrosshairState.NOT_HITTABLE;
	private CrosshairState previewState = CrosshairState.NOT_HITTABLE;
	private PreviewBg previewBg = PreviewBg.SPLIT;
	private boolean previewZoom2x = true;
	private boolean previewAttackReady = false;

	private boolean editingOverlayColor = false;
	private boolean editAttackReadyColor = false;
	private String statusNotice = null;

	// Layout metrics
	private int totalWidth;
	private int startX;
	private int panelLeft;
	private int panelWidth;
	private int previewLeft;
	private int previewWidth;
	private int contentTop;
	private int contentBottom;

	// Scroll state for left panel
	private int scrollOffset = 0;
	private int maxScroll = 0;

	// Widget tracking
	private final List<AbstractWidget> fixedWidgets = new ArrayList<>();
	private final List<ScrolledWidget> scrollWidgets = new ArrayList<>();

	// Custom drawn interactive elements
	private final List<TabButtonRect> tabRects = new ArrayList<>();
	private final List<PreviewStateChip> previewChips = new ArrayList<>();
	private final List<StateCardRect> stateCards = new ArrayList<>();
	private final List<ColorChipRect> colorChips = new ArrayList<>();
	private final List<SwatchRect> swatchRects = new ArrayList<>();
	private final List<PresetCardRect> presetCards = new ArrayList<>();
	private final List<TextEntry> scrollTexts = new ArrayList<>();
	private final List<SectionHeader> scrollHeaders = new ArrayList<>();
	private final List<InfoBox> scrollInfoBoxes = new ArrayList<>();

	// Live-synced color controls
	private EditBox hexBox;
	private ChannelSlider redSlider;
	private ChannelSlider greenSlider;
	private ChannelSlider blueSlider;
	private IntSupplier activeColorGetter;
	private IntConsumer activeColorSetter;
	private int colorPreviewBoxX = -1;
	private int colorPreviewBoxY = -1;
	private boolean suppressHexCallback = false;

	private record ScrolledWidget(AbstractWidget widget, int baseY) {
	}

	private record TabButtonRect(int x, int y, int w, int h, Tab tab) {
		boolean contains(double mx, double my) {
			return mx >= x && mx < x + w && my >= y && my < y + h;
		}
	}

	private record PreviewStateChip(int x, int y, int w, int h, CrosshairState state) {
		boolean contains(double mx, double my) {
			return mx >= x && mx < x + w && my >= y && my < y + h;
		}
	}

	private record StateCardRect(int x, int y, int w, int h, CrosshairState state) {
		boolean contains(double mx, double my, int scroll) {
			int sy = y - scroll;
			return mx >= x && mx < x + w && my >= sy && my < sy + h;
		}
	}

	private record ColorChipRect(int x, int y, int w, int h, String label, IntSupplier colorSupplier, boolean selected, Runnable onClick, String tooltip) {
		boolean contains(double mx, double my, int scroll) {
			int sy = y - scroll;
			return mx >= x && mx < x + w && my >= sy && my < sy + h;
		}
	}

	private record SwatchRect(int x, int y, int size, int color, String name) {
		boolean contains(double mx, double my, int scroll) {
			int sy = y - scroll;
			return mx >= x && mx < x + size && my >= sy && my < sy + size;
		}
	}

	private record PresetCardRect(int x, int y, int w, int h, String title, String subtitle, int[] dotColors, Runnable action) {
		boolean contains(double mx, double my, int scroll) {
			int sy = y - scroll;
			return mx >= x && mx < x + w && my >= sy && my < sy + h;
		}
	}

	private record TextEntry(int x, int y, FormattedCharSequence text, int color) {
	}

	private record SectionHeader(int x, int y, int w, String title) {
	}

	private record InfoBox(int x, int y, int w, int h, String line1, String line2) {
	}

	public CrosshairConfigScreen(Screen parent) {
		super(Component.literal("Crosshair+ Settings"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		clearWidgets();
		fixedWidgets.clear();
		scrollWidgets.clear();
		tabRects.clear();
		previewChips.clear();
		stateCards.clear();
		colorChips.clear();
		swatchRects.clear();
		presetCards.clear();
		scrollTexts.clear();
		scrollHeaders.clear();
		scrollInfoBoxes.clear();

		hexBox = null;
		redSlider = null;
		greenSlider = null;
		blueSlider = null;
		activeColorGetter = null;
		activeColorSetter = null;
		colorPreviewBoxX = -1;
		colorPreviewBoxY = -1;

		totalWidth = Math.min(this.width - 20, 580);
		startX = (this.width - totalWidth) / 2;
		int gap = 10;

		previewWidth = Math.max(146, Math.min(186, totalWidth / 3));
		panelWidth = totalWidth - previewWidth - gap;
		panelLeft = startX;
		previewLeft = panelLeft + panelWidth + gap;

		// Top Tabs
		int tabY = 22;
		int tabH = 20;
		int tabGap = 4;
		int tabCount = Tab.values().length;
		int tabW = (totalWidth - tabGap * (tabCount - 1)) / tabCount;
		for (int i = 0; i < tabCount; i++) {
			Tab tab = Tab.values()[i];
			int tx = startX + i * (tabW + tabGap);
			tabRects.add(new TabButtonRect(tx, tabY, tabW, tabH, tab));
		}

		contentTop = 48;
		contentBottom = this.height - 30;

		CrosshairConfig cfg = CrosshairConfig.get();

		int contentEndY = switch (activeTab) {
			case STATES -> buildStatesTab(cfg);
			case TARGETING -> buildTargetingTab(cfg);
			case DISPLAY -> buildDisplayTab(cfg);
			case PRESETS -> buildPresetsTab(cfg);
		};

		int viewportHeight = Math.max(40, contentBottom - contentTop);
		int contentHeight = contentEndY - contentTop;
		maxScroll = Math.max(0, contentHeight - viewportHeight);
		scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));
		applyScrollPositions();

		buildPreviewControls(cfg);

		// Footer buttons
		int footerY = this.height - 24;
		int btnW = 106;
		addFixedWidget(Button.builder(Component.literal("Reset Defaults"), b -> {
			CrosshairConfig.get().resetToDefaults();
			CrosshairConfig.save();
			statusNotice = "Reset to defaults";
			rebuildWidgets();
		}).bounds(startX, footerY, btnW, 19)
				.tooltip(Tooltip.create(Component.literal("Reset all Crosshair+ settings back to defaults.")))
				.build());

		addFixedWidget(Button.builder(Component.literal("Save & Close"), b -> onClose())
				.bounds(startX + totalWidth - btnW, footerY, btnW, 19)
				.build());
	}

	private void buildPreviewControls(CrosshairConfig cfg) {
		int boxSize = computePreviewBoxSize();
		int controlsY = contentTop + 20 + boxSize + 6;
		int px = previewLeft + 7;
		int pw = previewWidth - 14;

		// Row 1: 3 state preview chips (Idle / Hittable / Cooldown)
		int chipGap = 3;
		int chipW = (pw - chipGap * 2) / 3;
		CrosshairState[] states = CrosshairState.values();
		for (int i = 0; i < states.length; i++) {
			previewChips.add(new PreviewStateChip(px + i * (chipW + chipGap), controlsY, chipW, 18, states[i]));
		}

		// Row 2: Background + Zoom side by side
		int row2Y = controlsY + 21;
		int zoomW = 46;
		int bgW = pw - zoomW - 3;
		addFixedWidget(Button.builder(
				Component.literal("BG: " + previewBg.label),
				b -> {
					previewBg = previewBg.next();
					rebuildWidgets();
				}
		).bounds(px, row2Y, bgW, 18)
				.tooltip(Tooltip.create(Component.literal("Switch preview background to test visibility on dark or bright surfaces.")))
				.build());

		addFixedWidget(Button.builder(
				Component.literal(previewZoom2x ? "2x" : "1x"),
				b -> {
					previewZoom2x = !previewZoom2x;
					rebuildWidgets();
				}
		).bounds(px + bgW + 3, row2Y, zoomW, 18)
				.tooltip(Tooltip.create(Component.literal("Toggle between 2x zoomed view and 1x actual HUD size.")))
				.build());

		// Row 3: Attack bar preview toggle
		int row3Y = row2Y + 21;
		Button barBtn = Button.builder(
				Component.literal("Bar: " + (previewAttackReady ? "Ready" : "Charging")),
				b -> {
					previewAttackReady = !previewAttackReady;
					rebuildWidgets();
				}
		).bounds(px, row3Y, pw, 18)
				.tooltip(Tooltip.create(Component.literal("Preview the vanilla attack cooldown bar while charging or ready.")))
				.build();
		barBtn.active = !cfg.hideAttackIndicator;
		addFixedWidget(barBtn);
	}

	private int computePreviewBoxSize() {
		int availH = Math.max(80, contentBottom - contentTop);
		// 20px top header + 6px gap + 18 + 3 + 18 + 3 + 18 + 6px bottom = 92px
		int maxH = Math.max(56, availH - 92);
		return Math.min(previewWidth - 16, Math.min(134, maxH));
	}

	private int buildStatesTab(CrosshairConfig cfg) {
		int x = panelLeft + 8;
		int w = panelWidth - 20; // leave room for scrollbar
		int y = contentTop + 8;

		// Step 1: 3 State Selector Cards
		int cardGap = 4;
		int cardW = (w - cardGap * 2) / 3;
		int cardH = 26;
		CrosshairState[] states = CrosshairState.values();
		for (int i = 0; i < states.length; i++) {
			stateCards.add(new StateCardRect(x + i * (cardW + cardGap), y, cardW, cardH, states[i]));
		}
		y += cardH + 6;

		// Plain-English description of selected state
		y = addWrappedText(x, y, w, selectedState.description(), COL_MUTED) + 3;

		StateStyle style = cfg.styleFor(selectedState);

		// Enable toggle for Hittable / Recharging
		if (selectedState != CrosshairState.NOT_HITTABLE) {
			String enableLabel = "Enable " + selectedState.label() + " State";
			String enableTip = selectedState == CrosshairState.HITTABLE
					? "Turn ON to change your crosshair when aiming at a valid hittable target."
					: "Turn ON to show a different crosshair look while your attack cooldown is recharging.";
			addScrollToggle(x, y, w, enableLabel, style.enabled, () -> {
				style.enabled = !style.enabled;
				if (!style.enabled) editingOverlayColor = false;
			}, enableTip);
			y += 22;

			if (!style.enabled) {
				String hint1 = selectedState.label() + " state is currently OFF.";
				String hint2 = "Turn it ON above to customize its color and shape.";
				scrollInfoBoxes.add(new InfoBox(x, y + 4, w, 34, hint1, hint2));
				return y + 48;
			}

			if (selectedState == CrosshairState.COOLDOWN) {
				addScrollWidget(Button.builder(
						Component.literal("Trigger: " + cfg.cooldownTrigger.label()),
						b -> {
							cfg.cooldownTrigger = cfg.cooldownTrigger.next();
							rebuildWidgets();
						}
				).bounds(x, y, w, 19)
						.tooltip(Tooltip.create(Component.literal(cfg.cooldownTrigger.description())))
						.build(), y);
				y += 21;
				y = addWrappedText(x + 2, y, w - 4, cfg.cooldownTrigger.description(), COL_MUTED) + 3;
			}
		}

		// Ensure editingOverlayColor is only true if custom overlay color is actually active
		boolean hasCustomOverlay = style.overlayStyle != OverlayStyle.NONE && !style.overlayUseCrosshairColor;
		if (!hasCustomOverlay) {
			editingOverlayColor = false;
		}

		// Section: Crosshair Color & Style
		scrollHeaders.add(new SectionHeader(x, y, w, hasCustomOverlay ? "Colors & Style" : "Crosshair Color & Style"));
		y += 15;

		if (hasCustomOverlay) {
			int chipGap = 6;
			int chipW = (w - chipGap) / 2;
			colorChips.add(new ColorChipRect(
					x, y, chipW, 20,
					"Crosshair Color",
					() -> style.crosshairColor,
					!editingOverlayColor,
					() -> {
						editingOverlayColor = false;
						rebuildWidgets();
					},
					"Edit the main crosshair color for this state."
			));
			colorChips.add(new ColorChipRect(
					x + chipW + chipGap, y, chipW, 20,
					"Overlay Color",
					() -> style.overlayColor,
					editingOverlayColor,
					() -> {
						editingOverlayColor = true;
						rebuildWidgets();
					},
					"Edit the extra shape (overlay) color for this state."
			));
			y += 25;
		}

		if (editingOverlayColor) {
			y = buildColorPicker(x, y, w, () -> style.overlayColor, c -> style.overlayColor = c);
		} else {
			y = buildColorPicker(x, y, w, () -> style.crosshairColor, c -> style.crosshairColor = c);
		}

		// Color Mode (Solid vs Vanilla Invert) + Opacity
		BlendMode currentBlend = editingOverlayColor ? style.overlayBlend : style.crosshairBlend;
		String modePrefix = hasCustomOverlay ? (editingOverlayColor ? "Overlay Mode: " : "Crosshair Mode: ") : "Color Mode: ";
		addScrollWidget(Button.builder(
				Component.literal(modePrefix + currentBlend.label()),
				b -> {
					if (editingOverlayColor) {
						style.overlayBlend = style.overlayBlend.next();
					} else {
						style.crosshairBlend = style.crosshairBlend.next();
					}
					rebuildWidgets();
				}
		).bounds(x, y, w, 19)
				.tooltip(Tooltip.create(Component.literal(currentBlend.description())))
				.build(), y);
		y += 21;

		if (currentBlend == BlendMode.INVERTED) {
			y = addWrappedText(x + 2, y, w - 4, "Invert flips colors behind the crosshair (Solid = exact color).", COL_WARN) + 2;
		}

		int currentOpacity = editingOverlayColor ? style.overlayOpacity : style.crosshairOpacity;
		String opacityLabel = hasCustomOverlay ? (editingOverlayColor ? "Overlay Opacity" : "Crosshair Opacity") : "Opacity";
		PercentSlider opacitySlider = new PercentSlider(x, y, w, 18, opacityLabel, currentOpacity, v -> {
			if (editingOverlayColor) {
				style.overlayOpacity = v;
			} else {
				style.crosshairOpacity = v;
			}
		});
		opacitySlider.setTooltip(Tooltip.create(Component.literal("Adjust how visible or transparent this element is (0% - 100%).")));
		addScrollWidget(opacitySlider, y);
		y += 24;

		// Section: Extra Shape (Overlay)
		scrollHeaders.add(new SectionHeader(x, y, w, "Extra Shape (Overlay)"));
		y += 15;

		addScrollWidget(Button.builder(
				Component.literal("Shape: " + style.overlayStyle.label()),
				b -> {
					style.overlayStyle = style.overlayStyle.next();
					if (style.overlayStyle == OverlayStyle.NONE) {
						editingOverlayColor = false;
					}
					rebuildWidgets();
				}
		).bounds(x, y, w, 19)
				.tooltip(Tooltip.create(Component.literal("Optional indicator shape drawn around your crosshair in this state.")))
				.build(), y);
		y += 22;

		if (style.overlayStyle != OverlayStyle.NONE) {
			String overlayColorMode = style.overlayUseCrosshairColor ? "Same as Crosshair" : "Custom Color";
			addScrollWidget(Button.builder(
					Component.literal("Overlay Color: " + overlayColorMode),
					b -> {
						style.overlayUseCrosshairColor = !style.overlayUseCrosshairColor;
						if (!style.overlayUseCrosshairColor) {
							style.overlayColor = style.crosshairColor;
							style.overlayBlend = BlendMode.SOLID;
							editingOverlayColor = true;
						} else {
							editingOverlayColor = false;
						}
						rebuildWidgets();
					}
			).bounds(x, y, w, 19)
					.tooltip(Tooltip.create(Component.literal("Match the crosshair color automatically, or set a separate color for the overlay shape.")))
					.build(), y);
			y += 22;
		}

		return y + 6;
	}

	private int buildTargetingTab(CrosshairConfig cfg) {
		int x = panelLeft + 8;
		int w = panelWidth - 20;
		int y = contentTop + 8;

		scrollHeaders.add(new SectionHeader(x, y, w, "What Counts as Hittable?"));
		y += 15;

		addScrollWidget(Button.builder(
				Component.literal("Valid Targets: " + cfg.targetFilter.label()),
				b -> {
					cfg.targetFilter = cfg.targetFilter.next();
					rebuildWidgets();
				}
		).bounds(x, y, w, 20)
				.tooltip(Tooltip.create(Component.literal("Choose which entities trigger the Hittable state.")))
				.build(), y);
		y += 22;
		y = addWrappedText(x + 2, y, w - 4, cfg.targetFilter.description(), COL_MUTED) + 6;

		addScrollToggle(x, y, w, "Ignore Dead Entities", cfg.checkAlive,
				() -> cfg.checkAlive = !cfg.checkAlive,
				"Skip dying mobs and entities that are no longer alive.");
		y += 21;
		y = addWrappedText(x + 2, y, w - 4, "Skip dying mobs and entities with 0 HP.", COL_MUTED) + 5;

		addScrollToggle(x, y, w, "Check Weapon Reach", cfg.checkRange,
				() -> cfg.checkRange = !cfg.checkRange,
				"Respect held weapon min/max attack reach when checking if a target is hittable.");
		y += 21;
		y = addWrappedText(x + 2, y, w - 4, "Only count as Hittable when target is inside weapon reach.", COL_MUTED) + 5;

		addScrollToggle(x, y, w, "Require Full Attack Charge", cfg.requireFullCharge,
				() -> cfg.requireFullCharge = !cfg.requireFullCharge,
				"Wait until your attack cooldown reaches 100% before switching to Hittable.");
		y += 21;
		String chargeNote = cfg.cooldown.enabled
				? "Note: Recharging state is ON, so it will show while charging."
				: "Wait until attack cooldown is 100% before showing Hittable.";
		y = addWrappedText(x + 2, y, w - 4, chargeNote, cfg.cooldown.enabled ? COL_WARN : COL_MUTED) + 6;

		return y + 6;
	}

	private int buildDisplayTab(CrosshairConfig cfg) {
		int x = panelLeft + 8;
		int w = panelWidth - 20;
		int halfW = (w - 4) / 2;
		int y = contentTop + 8;

		scrollHeaders.add(new SectionHeader(x, y, w, "Crosshair Visibility"));
		y += 15;

		addScrollToggle(x, y, halfW, "Show Crosshair", !cfg.disableCrosshair,
				() -> cfg.disableCrosshair = !cfg.disableCrosshair,
				"Master switch to show or completely hide the crosshair.");
		addScrollToggle(x + halfW + 4, y, halfW, "Hide in Menus", cfg.hideInContainers,
				() -> cfg.hideInContainers = !cfg.hideInContainers,
				"Hide the crosshair while an inventory or chest screen is open.");
		y += 22;

		addScrollToggle(x, y, halfW, "Third Person", cfg.showInThirdPerson,
				() -> cfg.showInThirdPerson = !cfg.showInThirdPerson,
				"Keep the crosshair visible in third-person (F5) camera view.");
		addScrollToggle(x + halfW + 4, y, halfW, "Spectator Mode", cfg.alwaysShowInSpectator,
				() -> cfg.alwaysShowInSpectator = !cfg.alwaysShowInSpectator,
				"Always show the crosshair while in Spectator mode.");
		y += 22;

		addScrollWidget(Button.builder(
				Component.literal("F3 Debug Crosshair: " + cfg.debugCrosshairMode.label()),
				b -> {
					cfg.debugCrosshairMode = cfg.debugCrosshairMode.next();
					rebuildWidgets();
				}
		).bounds(x, y, w, 19)
				.tooltip(Tooltip.create(Component.literal("Control whether F3 switches to the 3D axis crosshair or stays 2D.")))
				.build(), y);
		y += 26;

		scrollHeaders.add(new SectionHeader(x, y, w, "Vanilla Attack Cooldown Bar"));
		y += 15;

		addScrollToggle(x, y, halfW, "Show Attack Bar", !cfg.hideAttackIndicator,
				() -> cfg.hideAttackIndicator = !cfg.hideAttackIndicator,
				"Show or hide Minecraft's attack cooldown bar underneath the crosshair.");
		if (!cfg.hideAttackIndicator) {
			addScrollWidget(Button.builder(
					Component.literal("Mode: " + cfg.attackIndicatorBlend.label()),
					b -> {
						cfg.attackIndicatorBlend = cfg.attackIndicatorBlend.next();
						rebuildWidgets();
					}
			).bounds(x + halfW + 4, y, halfW, 19)
					.tooltip(Tooltip.create(Component.literal(cfg.attackIndicatorBlend.description())))
					.build(), y);
			y += 22;

			PercentSlider barOpacity = new PercentSlider(x, y, w, 18, "Attack Bar Opacity", cfg.attackIndicatorOpacity,
					v -> cfg.attackIndicatorOpacity = v);
			barOpacity.setTooltip(Tooltip.create(Component.literal("Transparency of the attack cooldown bar and ready sword icon.")));
			addScrollWidget(barOpacity, y);
			y += 23;

			int chipGap = 6;
			int chipW = (w - chipGap) / 2;
			colorChips.add(new ColorChipRect(
					x, y, chipW, 20,
					"Charging Bar",
					() -> cfg.attackIndicatorColor,
					!editAttackReadyColor,
					() -> {
						editAttackReadyColor = false;
						previewAttackReady = false;
						rebuildWidgets();
					},
					"Color of the recharging progress bar."
			));
			colorChips.add(new ColorChipRect(
					x + chipW + chipGap, y, chipW, 20,
					"Ready Sword",
					() -> cfg.attackIndicatorReadyColor,
					editAttackReadyColor,
					() -> {
						editAttackReadyColor = true;
						previewAttackReady = true;
						rebuildWidgets();
					},
					"Color of the full-charge sword icon when aiming at a mob."
			));
			y += 25;

			if (editAttackReadyColor) {
				y = buildColorPicker(x, y, w, () -> cfg.attackIndicatorReadyColor, c -> cfg.attackIndicatorReadyColor = c);
			} else {
				y = buildColorPicker(x, y, w, () -> cfg.attackIndicatorColor, c -> cfg.attackIndicatorColor = c);
			}
		} else {
			y += 22;
		}

		return y + 6;
	}

	private int buildPresetsTab(CrosshairConfig cfg) {
		int x = panelLeft + 8;
		int w = panelWidth - 20;
		int y = contentTop + 8;

		y = addWrappedText(x, y, w, "Click any preset to apply it. Customize further in States.", COL_MUTED) + 4;

		int cardH = 34;
		int gap = 5;

		addPresetCard(x, y, w, cardH,
				"Red on Target (Default)",
				"White idle  ->  Solid Red + Corner Brackets when hittable",
				new int[]{0xFFFFFF, 0xFF4757},
				() -> {
					cfg.applyPresetRedOnTarget();
					previewState = CrosshairState.HITTABLE;
					statusNotice = "Applied: Red on Target";
				});
		y += cardH + gap;

		addPresetCard(x, y, w, cardH,
				"Clean Color Swap",
				"White idle  ->  Solid Lime Green when hittable (no extra shape)",
				new int[]{0xFFFFFF, 0x2ED573},
				() -> {
					cfg.applyPresetColorSwapOnly();
					previewState = CrosshairState.HITTABLE;
					statusNotice = "Applied: Clean Color Swap";
				});
		y += cardH + gap;

		addPresetCard(x, y, w, cardH,
				"3-State Traffic Light",
				"White idle  ->  Yellow recharging  ->  Green + Brackets ready",
				new int[]{0xFFFFFF, 0xFFD32A, 0x2ED573},
				() -> {
					cfg.applyPresetTrafficLight();
					previewState = CrosshairState.HITTABLE;
					statusNotice = "Applied: 3-State Traffic Light";
				});
		y += cardH + gap;

		addPresetCard(x, y, w, cardH,
				"Vanilla+ Red Brackets",
				"Vanilla inverted crosshair + Solid Red Brackets on target",
				new int[]{0xD2DAE2, 0xFF4757},
				() -> {
					cfg.applyPresetVanillaRedBrackets();
					previewState = CrosshairState.HITTABLE;
					statusNotice = "Applied: Vanilla+ Red Brackets";
				});
		y += cardH + gap;

		addPresetCard(x, y, w, cardH,
				"PvP High-Contrast",
				"Players only: White idle  ->  Neon Cyan + Brackets, Gold Ready",
				new int[]{0xFFFFFF, 0x00E5FF, 0xFFD32A},
				() -> {
					cfg.applyPresetPvpContrast();
					previewState = CrosshairState.HITTABLE;
					statusNotice = "Applied: PvP High-Contrast";
				});
		y += cardH + gap;

		addPresetCard(x, y, w, cardH,
				"Stealth Minimal",
				"Translucent White (65%)  ->  Coral Hitmarker X when hittable",
				new int[]{0xCBD5E1, 0xFF6B81},
				() -> {
					cfg.applyPresetStealth();
					previewState = CrosshairState.HITTABLE;
					statusNotice = "Applied: Stealth Minimal";
				});
		y += cardH + gap;

		return y + 4;
	}

	private void addPresetCard(int x, int y, int w, int h, String title, String subtitle, int[] dotColors, Runnable action) {
		presetCards.add(new PresetCardRect(x, y, w, h, title, subtitle, dotColors, () -> {
			action.run();
			CrosshairConfig.save();
			rebuildWidgets();
		}));
	}

	private int buildColorPicker(int x, int y, int w, IntSupplier getter, IntConsumer setter) {
		this.activeColorGetter = getter;
		this.activeColorSetter = setter;

		int current = getter.getAsInt() & 0xFFFFFF;
		int r = (current >> 16) & 0xFF;
		int g = (current >> 8) & 0xFF;
		int b = current & 0xFF;

		// Row 1: Live color preview box + Hex box + quick palette swatches
		colorPreviewBoxX = x;
		colorPreviewBoxY = y;
		int previewBoxW = 18;
		int hexX = x + previewBoxW + 4;
		int hexW = 62;

		hexBox = new EditBox(this.font, hexX, y, hexW, 18, Component.literal("Hex Color"));
		hexBox.setMaxLength(7);
		hexBox.setValue(CrosshairConfig.toHex(current));
		hexBox.setTooltip(Tooltip.create(Component.literal("Type any hex color code (example: #FF4757).")));
		hexBox.setResponder(text -> {
			if (suppressHexCallback) return;
			Integer parsed = CrosshairConfig.parseHex(text);
			if (parsed != null) {
				setter.accept(parsed);
				syncSlidersFromColor(parsed);
			}
		});
		addScrollWidget(hexBox, y);

		int swatchStartX = hexX + hexW + 6;
		int availW = w - (swatchStartX - x);
		int swatchGap = 3;
		int swatchSize = Math.min(16, Math.max(10, (availW - swatchGap * (COLOR_SWATCHES.length - 1)) / COLOR_SWATCHES.length));
		int swatchY = y + (18 - swatchSize) / 2;
		for (int i = 0; i < COLOR_SWATCHES.length; i++) {
			int sx = swatchStartX + i * (swatchSize + swatchGap);
			swatchRects.add(new SwatchRect(sx, swatchY, swatchSize, COLOR_SWATCHES[i].color(), COLOR_SWATCHES[i].name()));
		}

		// Row 2: R / G / B sliders
		int sliderY = y + 22;
		int sliderGap = 4;
		int sliderW = (w - sliderGap * 2) / 3;

		redSlider = new ChannelSlider(x, sliderY, sliderW, 18, "R", r, v -> updateChannel(16, v));
		greenSlider = new ChannelSlider(x + sliderW + sliderGap, sliderY, sliderW, 18, "G", g, v -> updateChannel(8, v));
		blueSlider = new ChannelSlider(x + (sliderW + sliderGap) * 2, sliderY, sliderW, 18, "B", b, v -> updateChannel(0, v));

		addScrollWidget(redSlider, sliderY);
		addScrollWidget(greenSlider, sliderY);
		addScrollWidget(blueSlider, sliderY);

		return sliderY + 23;
	}

	private int addWrappedText(int x, int y, int maxWidth, String text, int color) {
		List<FormattedCharSequence> lines = this.font.split(Component.literal(text), Math.max(40, maxWidth));
		for (FormattedCharSequence line : lines) {
			scrollTexts.add(new TextEntry(x, y, line, color));
			y += 10;
		}
		return y;
	}

	private void addScrollToggle(int x, int y, int w, String label, boolean state, Runnable toggle, String tooltip) {
		Component msg = Component.literal(label + ": ")
				.append(Component.literal(state ? "ON" : "OFF")
						.withStyle(state ? ChatFormatting.GREEN : ChatFormatting.RED));
		Button btn = Button.builder(msg, b -> {
			toggle.run();
			rebuildWidgets();
		}).bounds(x, y, w, 19)
				.tooltip(Tooltip.create(Component.literal(tooltip)))
				.build();
		addScrollWidget(btn, y);
	}

	private <T extends AbstractWidget> void addFixedWidget(T widget) {
		fixedWidgets.add(widget);
		addWidget(widget);
	}

	private <T extends AbstractWidget> void addScrollWidget(T widget, int baseY) {
		scrollWidgets.add(new ScrolledWidget(widget, baseY));
		addWidget(widget);
	}

	private void applyScrollPositions() {
		for (ScrolledWidget sw : scrollWidgets) {
			sw.widget.setY(sw.baseY - scrollOffset);
		}
	}

	private void updateChannel(int shift, int channelVal) {
		if (activeColorGetter == null || activeColorSetter == null) return;
		int current = activeColorGetter.getAsInt() & 0xFFFFFF;
		int mask = ~(0xFF << shift);
		int updated = (current & mask) | ((channelVal & 0xFF) << shift);
		activeColorSetter.accept(updated);
		syncHexFromColor(updated);
	}

	private void syncHexFromColor(int rgb) {
		if (hexBox == null) return;
		suppressHexCallback = true;
		hexBox.setValue(CrosshairConfig.toHex(rgb));
		suppressHexCallback = false;
	}

	private void syncSlidersFromColor(int rgb) {
		if (redSlider != null) redSlider.setChannelValue((rgb >> 16) & 0xFF);
		if (greenSlider != null) greenSlider.setChannelValue((rgb >> 8) & 0xFF);
		if (blueSlider != null) blueSlider.setChannelValue(rgb & 0xFF);
	}

	private boolean isInScrollViewport(double mx, double my) {
		return mx >= panelLeft + 1 && mx < panelLeft + panelWidth - 1
				&& my >= contentTop + 1 && my < contentBottom - 1;
	}

	private void playClickSound() {
		if (this.minecraft != null) {
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (maxScroll > 0 && isInScrollViewport(mouseX, mouseY)) {
			int next = Math.max(0, Math.min(maxScroll, scrollOffset - (int) Math.round(scrollY * 18)));
			if (next != scrollOffset) {
				scrollOffset = next;
				applyScrollPositions();
				return true;
			}
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
		if (event.button() == 0) {
			double mx = event.x();
			double my = event.y();

			// 1. Top Tabs
			for (TabButtonRect tr : tabRects) {
				if (tr.contains(mx, my)) {
					if (activeTab != tr.tab) {
						activeTab = tr.tab;
						scrollOffset = 0;
						statusNotice = null;
						playClickSound();
						rebuildWidgets();
					}
					return true;
				}
			}

			// 2. Preview State Switcher Chips
			for (PreviewStateChip chip : previewChips) {
				if (chip.contains(mx, my)) {
					previewState = chip.state;
					if (activeTab == Tab.STATES) {
						selectedState = chip.state;
						editingOverlayColor = false;
						scrollOffset = 0;
					}
					playClickSound();
					rebuildWidgets();
					return true;
				}
			}

			// 3. Scroll viewport custom controls
			if (isInScrollViewport(mx, my)) {
				for (StateCardRect card : stateCards) {
					if (card.contains(mx, my, scrollOffset)) {
						if (selectedState != card.state) {
							selectedState = card.state;
							previewState = card.state;
							editingOverlayColor = false;
							scrollOffset = 0;
							playClickSound();
							rebuildWidgets();
						}
						return true;
					}
				}

				for (ColorChipRect chip : colorChips) {
					if (chip.contains(mx, my, scrollOffset)) {
						playClickSound();
						chip.onClick.run();
						return true;
					}
				}

				if (activeColorSetter != null) {
					for (SwatchRect swatch : swatchRects) {
						if (swatch.contains(mx, my, scrollOffset)) {
							activeColorSetter.accept(swatch.color);
							syncHexFromColor(swatch.color);
							syncSlidersFromColor(swatch.color);
							playClickSound();
							return true;
						}
					}
				}

				for (PresetCardRect card : presetCards) {
					if (card.contains(mx, my, scrollOffset)) {
						playClickSound();
						card.action.run();
						return true;
					}
				}
			} else {
				// Click outside scroll viewport: only let fixed widgets receive clicks
				setFocused(null);
				for (AbstractWidget w : fixedWidgets) {
					if (w.mouseClicked(event, isDoubleClick)) {
						setFocused(w);
						return true;
					}
				}
				return false;
			}
		}
		return super.mouseClicked(event, isDoubleClick);
	}

	@Override
	public void onClose() {
		CrosshairConfig.save();
		ScreenCompat.setScreen(this.minecraft, this.parent);
	}

	//? if >=26.1 {
	/*@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		renderAll(graphics, mouseX, mouseY, partialTick);
	}
	*///?} else {
	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderAll(graphics, mouseX, mouseY, partialTick);
	}
	//?}

	//? if >=26.1 {
	/*private void renderAll(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
	*///?} else {
	private void renderAll(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
	//?}
		// Dark translucent backdrop
		graphics.fill(0, 0, this.width, this.height, COL_BACKDROP);

		// Header
		ScreenCompat.drawText(graphics, this.font, "Crosshair+", startX, 8, COL_TEXT);
		String headerRight = statusNotice != null ? statusNotice : "Hover options for tips";
		int rightColor = statusNotice != null ? 0xFF5CE68A : COL_MUTED;
		int rightW = this.font.width(headerRight);
		if (totalWidth > rightW + 100) {
			ScreenCompat.drawText(graphics, this.font, headerRight, startX + totalWidth - rightW, 8, rightColor);
		}

		// Top Tab Bar
		for (TabButtonRect tr : tabRects) {
			boolean active = tr.tab == activeTab;
			boolean hovered = tr.contains(mouseX, mouseY);
			int bg = active ? 0xFF1F283A : (hovered ? 0xFF1A2232 : 0xFF131822);
			int border = active ? COL_ACCENT : (hovered ? 0xFF3C4760 : COL_CARD_BORDER);
			graphics.fill(tr.x, tr.y, tr.x + tr.w, tr.y + tr.h, bg);
			drawBorder(graphics, tr.x, tr.y, tr.w, tr.h, border);
			if (active) {
				graphics.fill(tr.x + 1, tr.y + tr.h - 2, tr.x + tr.w - 1, tr.y + tr.h, COL_ACCENT);
			}
			int textCol = active ? COL_TEXT : (hovered ? 0xFFDCE3F0 : COL_MUTED);
			ScreenCompat.drawCenteredText(graphics, this.font, tr.tab.label, tr.x + tr.w / 2, tr.y + (tr.h - 8) / 2, textCol);
			if (hovered) {
				graphics.setTooltipForNextFrame(this.font, Component.literal(tr.tab.tooltip), mouseX, mouseY);
			}
		}

		// Cards
		drawCard(graphics, panelLeft, contentTop, panelWidth, contentBottom - contentTop);
		drawCard(graphics, previewLeft, contentTop, previewWidth, contentBottom - contentTop);

		// Render Scrollable Left Panel inside Scissor
		graphics.enableScissor(panelLeft + 1, contentTop + 1, panelLeft + panelWidth - 1, contentBottom - 1);
		boolean inViewport = isInScrollViewport(mouseX, mouseY);
		int sMouseX = inViewport ? mouseX : -1000;
		int sMouseY = inViewport ? mouseY : -1000;

		renderScrollCustomContent(graphics, sMouseX, sMouseY, inViewport);
		for (ScrolledWidget sw : scrollWidgets) {
			ScreenCompat.renderWidget(sw.widget, graphics, sMouseX, sMouseY, partialTick);
		}
		graphics.disableScissor();

		// Scrollbar on right edge of left card
		if (maxScroll > 0) {
			int trackX = panelLeft + panelWidth - 6;
			int trackTop = contentTop + 4;
			int trackH = Math.max(20, (contentBottom - contentTop) - 8);
			graphics.fill(trackX, trackTop, trackX + 3, trackTop + trackH, 0xFF1F2636);
			int viewH = contentBottom - contentTop;
			int thumbH = Math.max(18, (int) ((float) viewH / (viewH + maxScroll) * trackH));
			int thumbY = trackTop + (int) ((float) scrollOffset / maxScroll * (trackH - thumbH));
			graphics.fill(trackX, thumbY, trackX + 3, thumbY + thumbH, COL_ACCENT);
		}

		// Render Live Preview Card
		renderPreviewPanel(graphics, mouseX, mouseY);

		// Render Fixed Widgets (Preview Buttons & Footer)
		for (AbstractWidget w : fixedWidgets) {
			ScreenCompat.renderWidget(w, graphics, mouseX, mouseY, partialTick);
		}
	}

	//? if >=26.1 {
	/*private void renderScrollCustomContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean allowTooltip) {
	*///?} else {
	private void renderScrollCustomContent(GuiGraphics graphics, int mouseX, int mouseY, boolean allowTooltip) {
	//?}
		CrosshairConfig cfg = CrosshairConfig.get();

		// State selector cards (States tab)
		for (StateCardRect card : stateCards) {
			int sy = card.y - scrollOffset;
			boolean selected = card.state == selectedState;
			boolean hovered = card.contains(mouseX, mouseY, scrollOffset);
			StateStyle st = cfg.styleFor(card.state);

			int bg = selected ? 0xFF202B40 : (hovered ? 0xFF1B2334 : 0xFF121722);
			int border = selected ? COL_ACCENT : (hovered ? 0xFF475569 : COL_CARD_BORDER);
			graphics.fill(card.x, sy, card.x + card.w, sy + card.h, bg);
			drawBorder(graphics, card.x, sy, card.w, card.h, border);
			if (selected) {
				graphics.fill(card.x + 1, sy + card.h - 2, card.x + card.w - 1, sy + card.h, COL_ACCENT);
			}

			// Color dot representing this state
			int dotSize = 8;
			int dotX = card.x + 6;
			int dotY = sy + (card.h - dotSize) / 2;
			int dotCol = st.enabled ? (0xFF000000 | (st.crosshairColor & 0xFFFFFF)) : 0xFF475569;
			graphics.fill(dotX - 1, dotY - 1, dotX + dotSize + 1, dotY + dotSize + 1, 0xFF0B0E14);
			graphics.fill(dotX, dotY, dotX + dotSize, dotY + dotSize, dotCol);

			String label = card.state.label();
			int labelX = dotX + dotSize + 5;
			int maxTextW = card.w - (labelX - card.x) - 4;
			if (this.font.width(label) > maxTextW) {
				label = card.state.shortLabel();
			}
			int textCol = !st.enabled ? 0xFF64748B : (selected ? COL_TEXT : 0xFFCBD5E1);
			if (st.enabled) {
				ScreenCompat.drawText(graphics, this.font, label, labelX, sy + (card.h - 8) / 2, textCol);
			} else {
				ScreenCompat.drawText(graphics, this.font, label, labelX, sy + 4, textCol);
				ScreenCompat.drawText(graphics, this.font, "OFF", labelX, sy + 14, 0xFFE05A6D);
			}

			if (allowTooltip && hovered) {
				graphics.setTooltipForNextFrame(this.font, Component.literal(card.state.description()), mouseX, mouseY);
			}
		}

		// Section headers
		for (SectionHeader h : scrollHeaders) {
			int sy = h.y - scrollOffset;
			ScreenCompat.drawText(graphics, this.font, h.title, h.x, sy, 0xFFE2E8F0);
			int lineX = h.x + this.font.width(h.title) + 6;
			if (lineX < h.x + h.w) {
				graphics.fill(lineX, sy + 4, h.x + h.w, sy + 5, COL_DIVIDER);
			}
		}

		// Helper / description texts
		for (TextEntry t : scrollTexts) {
			ScreenCompat.drawText(graphics, this.font, t.text, t.x, t.y - scrollOffset, t.color);
		}

		// Info boxes
		for (InfoBox box : scrollInfoBoxes) {
			int sy = box.y - scrollOffset;
			graphics.fill(box.x, sy, box.x + box.w, sy + box.h, 0xFF1A2130);
			drawBorder(graphics, box.x, sy, box.w, box.h, COL_CARD_BORDER);
			ScreenCompat.drawCenteredText(graphics, this.font, box.line1, box.x + box.w / 2, sy + 7, COL_TEXT);
			ScreenCompat.drawCenteredText(graphics, this.font, box.line2, box.x + box.w / 2, sy + 19, COL_MUTED);
		}

		// Color slot chips (Crosshair Color vs Overlay Color / Charging Bar vs Ready Sword)
		for (ColorChipRect chip : colorChips) {
			int sy = chip.y - scrollOffset;
			boolean hovered = chip.contains(mouseX, mouseY, scrollOffset);
			int bg = chip.selected ? 0xFF222E44 : (hovered ? 0xFF1A2232 : 0xFF121722);
			int border = chip.selected ? COL_ACCENT : (hovered ? 0xFF475569 : COL_CARD_BORDER);
			graphics.fill(chip.x, sy, chip.x + chip.w, sy + chip.h, bg);
			drawBorder(graphics, chip.x, sy, chip.w, chip.h, border);

			int swX = chip.x + 6;
			int swY = sy + 5;
			graphics.fill(swX - 1, swY - 1, swX + 11, swY + 11, 0xFFFFFFFF);
			graphics.fill(swX, swY, swX + 10, swY + 10, 0xFF000000 | (chip.colorSupplier.getAsInt() & 0xFFFFFF));

			ScreenCompat.drawText(graphics, this.font, chip.label, swX + 15, sy + 6, chip.selected ? COL_TEXT : COL_MUTED);
			if (allowTooltip && hovered) {
				graphics.setTooltipForNextFrame(this.font, Component.literal(chip.tooltip), mouseX, mouseY);
			}
		}

		// Live color preview square next to Hex input
		if (activeColorGetter != null && colorPreviewBoxX >= 0) {
			int currentColor = activeColorGetter.getAsInt() & 0xFFFFFF;
			int py = colorPreviewBoxY - scrollOffset;
			graphics.fill(colorPreviewBoxX, py, colorPreviewBoxX + 18, py + 18, 0xFF0B0E14);
			drawBorder(graphics, colorPreviewBoxX, py, 18, 18, 0xFF94A3B8);
			graphics.fill(colorPreviewBoxX + 2, py + 2, colorPreviewBoxX + 16, py + 16, 0xFF000000 | currentColor);

			for (SwatchRect swatch : swatchRects) {
				int sy = swatch.y - scrollOffset;
				boolean hovered = swatch.contains(mouseX, mouseY, scrollOffset);
				boolean selected = swatch.color == currentColor;
				int border = selected ? 0xFFFFFFFF : (hovered ? 0xFFCBD5E1 : 0xFF2B3346);
				graphics.fill(swatch.x - 1, sy - 1, swatch.x + swatch.size + 1, sy + swatch.size + 1, border);
				graphics.fill(swatch.x, sy, swatch.x + swatch.size, sy + swatch.size, 0xFF000000 | swatch.color);
				if (allowTooltip && hovered) {
					graphics.setTooltipForNextFrame(this.font, Component.literal(swatch.name + " (" + CrosshairConfig.toHex(swatch.color) + ")"), mouseX, mouseY);
				}
			}
		}

		// Preset cards
		for (PresetCardRect card : presetCards) {
			int sy = card.y - scrollOffset;
			boolean hovered = card.contains(mouseX, mouseY, scrollOffset);
			int bg = hovered ? 0xFF1E283C : 0xFF131926;
			int border = hovered ? COL_ACCENT : COL_CARD_BORDER;
			graphics.fill(card.x, sy, card.x + card.w, sy + card.h, bg);
			drawBorder(graphics, card.x, sy, card.w, card.h, border);

			// State transition color dots
			int dotX = card.x + 8;
			int dotY = sy + 6;
			for (int i = 0; i < card.dotColors.length; i++) {
				int dx = dotX + i * 12;
				graphics.fill(dx - 1, dotY - 1, dx + 8, dotY + 8, 0xFF0B0E14);
				graphics.fill(dx, dotY, dx + 7, dotY + 7, 0xFF000000 | (card.dotColors[i] & 0xFFFFFF));
			}

			int titleX = dotX + card.dotColors.length * 12 + 4;
			ScreenCompat.drawText(graphics, this.font, card.title, titleX, sy + 5, COL_TEXT);

			String sub = card.subtitle;
			int maxSubW = card.w - 16;
			if (this.font.width(sub) > maxSubW) {
				sub = this.font.plainSubstrByWidth(sub, maxSubW - 8) + "...";
			}
			ScreenCompat.drawText(graphics, this.font, sub, card.x + 8, sy + 19, COL_MUTED);
		}
	}

	//? if >=26.1 {
	/*private void renderPreviewPanel(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
	*///?} else {
	private void renderPreviewPanel(GuiGraphics graphics, int mouseX, int mouseY) {
	//?}
		CrosshairConfig cfg = CrosshairConfig.get();
		StateStyle previewStyle = cfg.styleFor(previewState);
		boolean stateActive = previewStyle.enabled;

		// Preview header with colored dot + state label
		String headerLabel = "Preview: " + previewState.shortLabel();
		if (!stateActive) {
			headerLabel += " (OFF)";
		}
		int headerColor = stateActive ? COL_TEXT : COL_MUTED;
		ScreenCompat.drawCenteredText(graphics, this.font, headerLabel, previewLeft + previewWidth / 2, contentTop + 6, headerColor);

		int boxSize = computePreviewBoxSize();
		int bx = previewLeft + (previewWidth - boxSize) / 2;
		int by = contentTop + 20;

		// Frame
		graphics.fill(bx - 1, by - 1, bx + boxSize + 1, by + boxSize + 1, 0xFF475569);

		int half = boxSize / 2;
		switch (previewBg) {
			case SPLIT -> {
				graphics.fill(bx, by, bx + half, by + half, 0xFF1E222B);
				graphics.fill(bx + half, by, bx + boxSize, by + half, 0xFFE8EEF5);
				graphics.fill(bx, by + half, bx + half, by + boxSize, 0xFF4E8A3E);
				graphics.fill(bx + half, by + half, bx + boxSize, by + boxSize, 0xFF9E3422);
			}
			case DARK -> graphics.fill(bx, by, bx + boxSize, by + boxSize, 0xFF181B22);
			case LIGHT -> graphics.fill(bx, by, bx + boxSize, by + boxSize, 0xFFF1F5F9);
			case SKY -> graphics.fill(bx, by, bx + boxSize, by + boxSize, 0xFF78A7FF);
		}

		if (cfg.disableCrosshair) {
			ScreenCompat.drawCenteredText(graphics, this.font, "Hidden", bx + half, by + half - 4, 0xFFCBD5E1);
		} else {
			// If previewing a disabled state, show what the game will actually draw (Not Hittable fallback)
			StateStyle effectiveStyle = stateActive ? previewStyle : cfg.notHittable;
			float scale = previewZoom2x ? 2.0f : 1.0f;

			graphics.enableScissor(bx, by, bx + boxSize, by + boxSize);
			graphics.pose().pushMatrix();
			graphics.pose().translate(bx + half, by + half);
			graphics.pose().scale(scale, scale);

			CrosshairRenderer.renderStateCrosshair(graphics, -7, -7, effectiveStyle);

			if (!cfg.hideAttackIndicator && cfg.attackIndicatorOpacity > 0) {
				RenderPipeline pipe = CrosshairRenderer.pipelineFor(cfg.attackIndicatorBlend);
				if (previewAttackReady) {
					int readyColor = CrosshairConfig.toRenderColor(cfg.attackIndicatorReadyColor, cfg.attackIndicatorOpacity, cfg.attackIndicatorBlend);
					graphics.blitSprite(pipe, CrosshairRenderer.ATTACK_INDICATOR_FULL, -8, 9, 16, 16, readyColor);
				} else {
					int barColor = CrosshairConfig.toRenderColor(cfg.attackIndicatorColor, cfg.attackIndicatorOpacity, cfg.attackIndicatorBlend);
					graphics.blitSprite(pipe, CrosshairRenderer.ATTACK_INDICATOR_BACKGROUND, -8, 9, 16, 4, barColor);
					graphics.blitSprite(pipe, CrosshairRenderer.ATTACK_INDICATOR_PROGRESS, 16, 4, 0, 0, -8, 9, 11, 4, barColor);
				}
			}

			graphics.pose().popMatrix();
			graphics.disableScissor();
		}

		// Render Preview State Switcher Chips
		for (PreviewStateChip chip : previewChips) {
			boolean selected = chip.state == previewState;
			boolean hovered = chip.contains(mouseX, mouseY);
			StateStyle st = cfg.styleFor(chip.state);
			int bg = selected ? 0xFF202B40 : (hovered ? 0xFF1A2232 : 0xFF121722);
			int border = selected ? COL_ACCENT : (hovered ? 0xFF475569 : COL_CARD_BORDER);
			graphics.fill(chip.x, chip.y, chip.x + chip.w, chip.y + chip.h, bg);
			drawBorder(graphics, chip.x, chip.y, chip.w, chip.h, border);

			String lbl = switch (chip.state) {
				case NOT_HITTABLE -> "Idle";
				case HITTABLE -> "Hit";
				case COOLDOWN -> "CD";
			};
			int dotCol = st.enabled ? (0xFF000000 | (st.crosshairColor & 0xFFFFFF)) : 0xFF475569;
			int textW = this.font.width(lbl);
			int totalW = 6 + 3 + textW;
			int start = chip.x + (chip.w - totalW) / 2;
			int dotY = chip.y + (chip.h - 6) / 2;
			graphics.fill(start, dotY, start + 6, dotY + 6, dotCol);
			ScreenCompat.drawText(graphics, this.font, lbl, start + 9, chip.y + (chip.h - 8) / 2,
					st.enabled ? (selected ? COL_TEXT : 0xFFCBD5E1) : 0xFF64748B);

			if (hovered) {
				String tip = "Preview " + chip.state.label() + (st.enabled ? "" : " (currently OFF)");
				graphics.setTooltipForNextFrame(this.font, Component.literal(tip), mouseX, mouseY);
			}
		}
	}

	//? if >=26.1 {
	/*private void drawCard(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
	*///?} else {
	private void drawCard(GuiGraphics graphics, int x, int y, int w, int h) {
	//?}
		graphics.fill(x, y, x + w, y + h, COL_CARD);
		drawBorder(graphics, x, y, w, h, COL_CARD_BORDER);
	}

	//? if >=26.1 {
	/*private void drawBorder(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int color) {
	*///?} else {
	private void drawBorder(GuiGraphics graphics, int x, int y, int w, int h, int color) {
	//?}
		graphics.fill(x, y, x + w, y + 1, color);
		graphics.fill(x, y + h - 1, x + w, y + h, color);
		graphics.fill(x, y, x + 1, y + h, color);
		graphics.fill(x + w - 1, y, x + w, y + h, color);
	}

	private static class PercentSlider extends AbstractSliderButton {
		private final String label;
		private final IntConsumer onChange;

		PercentSlider(int x, int y, int w, int h, String label, int initialPercent, IntConsumer onChange) {
			super(x, y, w, h, Component.empty(), CrosshairConfig.clampPercent(initialPercent) / 100.0);
			this.label = label;
			this.onChange = onChange;
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			int pct = (int) Math.round(this.value * 100.0);
			setMessage(Component.literal(label + ": " + pct + "%"));
		}

		@Override
		protected void applyValue() {
			onChange.accept((int) Math.round(this.value * 100.0));
		}
	}

	private static class ChannelSlider extends AbstractSliderButton {
		private final String channel;
		private final IntConsumer onChange;

		ChannelSlider(int x, int y, int w, int h, String channel, int initialValue, IntConsumer onChange) {
			super(x, y, w, h, Component.empty(), (initialValue & 0xFF) / 255.0);
			this.channel = channel;
			this.onChange = onChange;
			updateMessage();
		}

		void setChannelValue(int v) {
			this.value = Math.max(0, Math.min(255, v)) / 255.0;
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			int val = (int) Math.round(this.value * 255.0);
			setMessage(Component.literal(channel + ": " + val));
		}

		@Override
		protected void applyValue() {
			onChange.accept((int) Math.round(this.value * 255.0));
		}
	}
}
