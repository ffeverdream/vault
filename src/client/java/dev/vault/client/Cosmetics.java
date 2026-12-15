package dev.vault.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.PlayerSkin;

/** The Vault Midnight Collection. Everything here is drawn on your own character only. */
public final class Cosmetics {
	public static final String MOD_ID = "vaultclient";

	/** Four frames of the cape with different stars brightest, cycled for a twinkle. */
	private static final ClientAsset.ResourceTexture[] CAPE_FRAMES = new ClientAsset.ResourceTexture[4];
	private static final int[] CAPE_SEQUENCE = {0, 1, 2, 3, 2, 1};

	static {
		for (int i = 0; i < CAPE_FRAMES.length; i++) {
			Identifier texture = Identifier.fromNamespaceAndPath(MOD_ID, "textures/cape/midnight_" + i + ".png");
			CAPE_FRAMES[i] = new ClientAsset.ResourceTexture(texture, texture);
		}
	}

	/** The render state of the local player from the current frame, set by the AvatarRenderer mixin. */
	private static AvatarRenderState localState;

	private Cosmetics() {
	}

	public static boolean isLocalPlayer(AvatarRenderState state) {
		return state == localState;
	}

	/** Swaps the cape on the local player's render state. Called from the AvatarRenderer mixin. */
	public static void applyCape(AvatarRenderState state) {
		localState = state;
		if (!VaultConfig.get().cape) {
			return;
		}
		int frame = CAPE_SEQUENCE[(int) ((Util.getMillis() / 500L) % CAPE_SEQUENCE.length)];
		PlayerSkin skin = state.skin;
		state.skin = PlayerSkin.insecure(skin.body(), CAPE_FRAMES[frame], skin.elytra(), skin.model());
		state.showCape = true;
	}

	/** Small glowing stars drifting around the player. */
	public static void tickStarfall(Minecraft mc) {
		if (!VaultConfig.get().starfall) {
			return;
		}
		LocalPlayer player = mc.player;
		ClientLevel level = mc.level;
		if (player == null || level == null) {
			return;
		}
		RandomSource random = level.getRandom();
		if (random.nextInt(2) != 0) {
			return;
		}
		double angle = random.nextDouble() * Math.PI * 2;
		double radius = 0.5 + random.nextDouble() * 0.8;
		double x = player.getX() + Math.cos(angle) * radius;
		double y = player.getY() + random.nextDouble() * 2.1;
		double z = player.getZ() + Math.sin(angle) * radius;
		// Mostly pale sparkles, with the occasional deeper blue one.
		ParticleOptions particle = random.nextInt(4) == 0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.END_ROD;
		level.addParticle(particle, x, y, z,
				(random.nextDouble() - 0.5) * 0.01,
				0.004 + random.nextDouble() * 0.01,
				(random.nextDouble() - 0.5) * 0.01);
	}
}
