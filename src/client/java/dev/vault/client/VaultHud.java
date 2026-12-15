package dev.vault.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

/** The small stats box in the top left corner. */
public final class VaultHud {
	private static int frames;
	private static int fps;
	private static long lastSecond;

	private VaultHud() {
	}

	public static void render(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
		long now = Util.getMillis();
		frames++;
		if (now - lastSecond >= 1000) {
			fps = frames;
			frames = 0;
			lastSecond = now;
		}

		VaultConfig cfg = VaultConfig.get();
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (!cfg.hud || player == null) {
			return;
		}

		List<String> lines = new ArrayList<>();
		if (cfg.showCps) {
			lines.add("CPS  " + Cps.leftCount() + " | " + Cps.rightCount());
		}
		if (cfg.showFps) {
			lines.add("FPS  " + fps);
		}
		if (cfg.showBlocks) {
			int blocks = countBlocks(player);
			if (blocks >= 0) {
				lines.add("Blocks  " + blocks);
			}
		}
		if (cfg.autoClutch && cfg.clutchActive) {
			lines.add("CLUTCH ON");
		}
		if (lines.isEmpty()) {
			return;
		}

		int x = 6;
		int y = 6;
		int lineHeight = 10;
		int width = 0;
		for (String line : lines) {
			width = Math.max(width, mc.font.width(line));
		}
		graphics.fill(x - 3, y - 3, x + width + 3, y + lines.size() * lineHeight + 1, 0x90060A1A);
		for (int i = 0; i < lines.size(); i++) {
			graphics.text(mc.font, lines.get(i), x, y + i * lineHeight, 0xFFDCE6FF, true);
		}
	}

	/** Total of the block you are holding across your inventory, or -1 if you are not holding a block. */
	private static int countBlocks(LocalPlayer player) {
		ItemStack held = player.getMainHandItem();
		if (held.isEmpty() || !(held.getItem() instanceof BlockItem)) {
			return -1;
		}
		Inventory inventory = player.getInventory();
		int total = 0;
		for (int i = 0; i < 36; i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.getItem() == held.getItem()) {
				total += stack.getCount();
			}
		}
		return total;
	}
}
