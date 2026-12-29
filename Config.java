package ro.supervisual;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean watermark = true, info = true, keys = true, targetHud = true;
    public boolean hitParticles = true, jumpCircle = true, trail = false;
    public int color = 0;

    public static final int[] COLORS = {0x8B5CF6, 0x22D3EE, 0xF43F5E, 0x34D399, 0xFBBF24};
    public static final String[] COLOR_NAMES = {"Mov", "Cyan", "Rosu", "Verde", "Auriu"};

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("supervisual.json");

    public int rgb() {
        return COLORS[Math.floorMod(color, COLORS.length)];
    }

    public static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            return c != null ? c : new Config();
        } catch (Exception e) {
            return new Config();
        }
    }

    public void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (Exception e) {
            System.err.println("[Super Visual] Nu pot salva configul: " + e);
        }
    }
}
