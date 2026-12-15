package dev.vault.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * When you are falling fast with nothing close below you, switches to a block in your hotbar
 * and places it under you against the nearest solid block (the side of the bridge you fell off).
 */
public final class AutoClutch {
	private static final double MIN_FALL_SPEED = -0.45;
	private static final double REACH = 4.5;
	private static int cooldown;

	private AutoClutch() {
	}

	public static void tick(Minecraft mc) {
		VaultConfig cfg = VaultConfig.get();
		if (!cfg.autoClutch || !cfg.clutchActive) {
			return;
		}
		LocalPlayer player = mc.player;
		ClientLevel level = mc.level;
		MultiPlayerGameMode gameMode = mc.gameMode;
		if (player == null || level == null || gameMode == null || mc.gui.screen() != null) {
			return;
		}
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		if (player.isSpectator()) {
			return;
		}
		if (player.getDeltaMovement().y > MIN_FALL_SPEED) {
			return; // not falling fast enough to need saving
		}

		BlockPos feet = player.blockPosition();
		for (int i = 1; i <= 2; i++) {
			if (!level.getBlockState(feet.below(i)).isAir()) {
				return; // ground is right there
			}
		}

		int slot = findBlockSlot(player);
		if (slot < 0) {
			return;
		}
		BlockHitResult hit = findPlacement(level, player, feet);
		if (hit == null) {
			return;
		}

		Inventory inventory = player.getInventory();
		if (inventory.getSelectedSlot() != slot) {
			inventory.setSelectedSlot(slot);
		}
		InteractionResult result = gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
		if (result.consumesAction()) {
			player.swing(InteractionHand.MAIN_HAND);
			cooldown = 3;
		}
	}

	/** Prefers the block you are already holding, then the first block in the hotbar. */
	private static int findBlockSlot(LocalPlayer player) {
		Inventory inventory = player.getInventory();
		int selected = inventory.getSelectedSlot();
		if (isBlock(inventory.getItem(selected))) {
			return selected;
		}
		for (int i = 0; i < 9; i++) {
			if (isBlock(inventory.getItem(i))) {
				return i;
			}
		}
		return -1;
	}

	private static boolean isBlock(ItemStack stack) {
		return !stack.isEmpty() && stack.getItem() instanceof BlockItem;
	}

	/** Looks for an empty spot just under you that touches a solid block we can click on. */
	private static BlockHitResult findPlacement(ClientLevel level, LocalPlayer player, BlockPos feet) {
		Vec3 eye = player.getEyePosition();
		BlockHitResult best = null;
		double bestDistance = Double.MAX_VALUE;
		for (int dy = 1; dy <= 2; dy++) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					BlockPos target = feet.offset(dx, -dy, dz);
					if (!level.getBlockState(target).isAir()) {
						continue;
					}
					for (Direction side : Direction.values()) {
						BlockPos neighbor = target.relative(side);
						BlockState state = level.getBlockState(neighbor);
						if (state.isAir() || state.getCollisionShape(level, neighbor).isEmpty()) {
							continue;
						}
						Direction face = side.getOpposite();
						// Middle of the neighbor's face that points at the empty spot.
						Vec3 point = Vec3.atCenterOf(neighbor).add(
								(target.getX() - neighbor.getX()) * 0.5,
								(target.getY() - neighbor.getY()) * 0.5,
								(target.getZ() - neighbor.getZ()) * 0.5);
						double distance = eye.distanceTo(point);
						if (distance <= REACH && distance < bestDistance) {
							bestDistance = distance;
							best = new BlockHitResult(point, face, neighbor, false);
						}
					}
				}
			}
		}
		return best;
	}
}
