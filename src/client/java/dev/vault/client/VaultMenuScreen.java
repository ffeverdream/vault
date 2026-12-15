package dev.vault.client;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Opened with M. */
public final class VaultMenuScreen extends Screen {
	private static final int BUTTON_WIDTH = 150;
	private static final int BUTTON_HEIGHT = 20;
	private static final int GAP = 6;
	private static final double[] CHAT_SIZES = {0.4, 0.5, 0.6, 0.75, 1.0};

	public VaultMenuScreen() {
		super(Component.literal("Vault Client"));
	}

	@Override
	protected void init() {
		VaultConfig c = VaultConfig.get();
		int leftX = this.width / 2 - BUTTON_WIDTH - GAP / 2;
		int rightX = this.width / 2 + GAP / 2;
		int top = this.height / 2 - 78;
		int step = BUTTON_HEIGHT + GAP;

		// Left column: HUD and chat
		toggle(leftX, top, "HUD", () -> c.hud, v -> c.hud = v);
		toggle(leftX, top + step, "Show CPS", () -> c.showCps, v -> c.showCps = v);
		toggle(leftX, top + step * 2, "Show FPS", () -> c.showFps, v -> c.showFps = v);
		toggle(leftX, top + step * 3, "Show blocks", () -> c.showBlocks, v -> c.showBlocks = v);
		toggle(leftX, top + step * 4, "Smaller chat", () -> c.smallChat, v -> c.smallChat = v);
		this.addRenderableWidget(Button.builder(chatSizeLabel(c), b -> {
			c.chatScale = nextChatSize(c.chatScale);
			b.setMessage(chatSizeLabel(c));
		}).bounds(leftX, top + step * 5, BUTTON_WIDTH, BUTTON_HEIGHT).build());

		// Right column: features and cosmetics
		toggle(rightX, top, "Double click", () -> c.doubleClick, v -> c.doubleClick = v);
		toggle(rightX, top + step, "Auto clutch (C)", () -> c.autoClutch, v -> c.autoClutch = v);
		toggle(rightX, top + step * 3, "Midnight Cloak", () -> c.cape, v -> c.cape = v);
		toggle(rightX, top + step * 4, "Starlit Bandana", () -> c.bandana, v -> c.bandana = v);
		toggle(rightX, top + step * 5, "Starfall Particles", () -> c.starfall, v -> c.starfall = v);

		this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose())
				.bounds(this.width / 2 - 60, top + step * 6 + 6, 120, BUTTON_HEIGHT).build());
	}

	private void toggle(int x, int y, String name, BooleanSupplier get, Consumer<Boolean> set) {
		Button button = Button.builder(label(name, get.getAsBoolean()), b -> {
			set.accept(!get.getAsBoolean());
			b.setMessage(label(name, get.getAsBoolean()));
		}).bounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT).build();
		this.addRenderableWidget(button);
	}

	private static Component label(String name, boolean on) {
		return Component.literal(name + ": " + (on ? "ON" : "OFF"));
	}

	private static Component chatSizeLabel(VaultConfig c) {
		return Component.literal("Chat size: " + Math.round(c.chatScale * 100) + "%");
	}

	private static double nextChatSize(double current) {
		for (double size : CHAT_SIZES) {
			if (size > current + 0.001) {
				return size;
			}
		}
		return CHAT_SIZES[0];
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		String title = "vault client";
		graphics.text(this.font, title, this.width / 2 - this.font.width(title) / 2, this.height / 2 - 108, 0xFFDCE6FF, true);
		String hint = "M opens this menu   |   C toggles auto clutch";
		graphics.text(this.font, hint, this.width / 2 - this.font.width(hint) / 2, this.height / 2 - 94, 0xFF8DA1D4, false);
	}

	@Override
	public void onClose() {
		VaultConfig.save();
		this.minecraft.gui.setScreen(null);
	}
}
