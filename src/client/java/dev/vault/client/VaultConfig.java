package dev.vault.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.loader.api.FabricLoader;

/** Everything the menu can change. Saved to config/vaultclient.json. */
public final class VaultConfig {
	private static final Logger LOG = LoggerFactory.getLogger("vaultclient");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	// HUD
	public boolean hud = true;
	public boolean showCps = true;
	public boolean showFps = true;
	public boolean showBlocks = true;

	// Chat
	public boolean smallChat = true;
	public double chatScale = 0.6;

	// Features
	public boolean doubleClick = false;
	/** Whether the auto clutch feature is available. The C key switches it on and off in game. */
	public boolean autoClutch = true;
	public boolean clutchActive = false;

	// Vault Midnight Collection
	public boolean cape = true;
	public boolean bandana = true;
	public boolean starfall = true;

	private static VaultConfig instance = new VaultConfig();

	public static VaultConfig get() {
		return instance;
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("vaultclient.json");
	}

	public static void load() {
		try {
			Path p = file();
			if (Files.exists(p)) {
				VaultConfig loaded = GSON.fromJson(Files.readString(p), VaultConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			}
		} catch (Exception e) {
			LOG.warn("Could not read vaultclient.json, using defaults", e);
		}
	}

	public static void save() {
		try {
			Files.writeString(file(), GSON.toJson(instance));
		} catch (IOException e) {
			LOG.warn("Could not save vaultclient.json", e);
		}
	}
}
