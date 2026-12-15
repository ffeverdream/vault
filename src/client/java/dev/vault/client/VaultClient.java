package dev.vault.client;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

public final class VaultClient implements ClientModInitializer {
	private static final ModelLayerLocation BANDANA_LAYER =
			new ModelLayerLocation(Identifier.fromNamespaceAndPath(Cosmetics.MOD_ID, "bandana"), "main");

	private final KeyMapping.Category category = KeyMapping.Category.register(
			Identifier.fromNamespaceAndPath(Cosmetics.MOD_ID, "main"));

	private final KeyMapping menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.vaultclient.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_M, this.category));

	private final KeyMapping clutchKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.vaultclient.clutch", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, this.category));

	/** Stops the extra attack from triggering another extra attack. */
	private static boolean insideDoubleClick;

	// Chat size: remember what it was so turning the option off puts it back.
	private static boolean chatChanged;
	private static double originalChatScale;

	@Override
	public void onInitializeClient() {
		VaultConfig.load();

		// HUD
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath(Cosmetics.MOD_ID, "stats"), VaultHud::render);

		// Clicks per second
		ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
			if (clickCount != 0) {
				Cps.left();
			}
			return false;
		});
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (player == Minecraft.getInstance().player) {
				Cps.right();
			}
			return InteractionResult.PASS;
		});

		// Double click: every hit on an entity is sent twice.
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			Minecraft mc = Minecraft.getInstance();
			if (insideDoubleClick || !VaultConfig.get().doubleClick
					|| player != mc.player || mc.gameMode == null) {
				return InteractionResult.PASS;
			}
			insideDoubleClick = true;
			try {
				mc.gameMode.attack(player, entity);
			} finally {
				insideDoubleClick = false;
			}
			return InteractionResult.PASS;
		});

		// Bandana
		ModelLayerRegistry.registerModelLayer(BANDANA_LAYER, BandanaModel::layer);
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, helper, context) -> {
			if (entityRenderer instanceof AvatarRenderer avatarRenderer) {
				helper.register(new BandanaLayer(avatarRenderer, new BandanaModel(context.bakeLayer(BANDANA_LAYER))));
			}
		});

		// Keys and per-tick work
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (this.menuKey.consumeClick()) {
				if (client.gui.screen() == null) {
					client.gui.setScreen(new VaultMenuScreen());
				}
			}
			while (this.clutchKey.consumeClick()) {
				// Ignored while any screen (including chat) is open.
				if (client.gui.screen() == null && VaultConfig.get().autoClutch) {
					VaultConfig.get().clutchActive = !VaultConfig.get().clutchActive;
					VaultConfig.save();
				}
			}
			applyChatSize(client);
			AutoClutch.tick(client);
			Cosmetics.tickStarfall(client);
		});
	}

	private static void applyChatSize(Minecraft client) {
		VaultConfig cfg = VaultConfig.get();
		if (cfg.smallChat) {
			if (!chatChanged) {
				originalChatScale = client.options.chatScale().get();
				chatChanged = true;
			}
			if (Math.abs(client.options.chatScale().get() - cfg.chatScale) > 0.0001) {
				client.options.chatScale().set(cfg.chatScale);
			}
		} else if (chatChanged) {
			client.options.chatScale().set(originalChatScale);
			chatChanged = false;
		}
	}
}
