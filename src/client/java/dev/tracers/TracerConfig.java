package dev.tracers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class TracerConfig {
    /** Enchanty, które mogą być na armorze (krótkie nazwy z namespace minecraft). */
    public static final List<String> ENCHANTS = List.of(
            "protection", "fire_protection", "blast_protection", "projectile_protection",
            "thorns", "unbreaking", "mending", "feather_falling",
            "respiration", "aqua_affinity", "depth_strider", "frost_walker",
            "soul_speed", "swift_sneak", "binding_curse", "vanishing_curse"
    );

    public static final String[] COLOR_NAMES = {
            "Czerwony", "Zielony", "Niebieski", "Żółty", "Cyjan", "Magenta", "Biały", "Pomarańczowy"
    };
    public static final int[] COLORS = {
            0xFF5555, 0x55FF55, 0x5555FF, 0xFFFF55, 0x55FFFF, 0xFF55FF, 0xFFFFFF, 0xFFAA00
    };
    /** 0 = bez limitu */
    public static final int[] DISTANCES = {0, 32, 64, 128, 256};

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static TracerConfig instance = new TracerConfig();

    public boolean enabled = true;
    public boolean requireAll = false;   // false = dowolny z wybranych, true = wszystkie wybrane
    public int minLevel = 1;             // 1..100
    public int distanceIndex = 0;        // indeks w DISTANCES
    public int lineWidth = 2;            // 1..5
    public int colorIndex = 0;           // indeks w COLORS
    public Set<String> selected = new LinkedHashSet<>(List.of("protection"));

    public static TracerConfig get() {
        return instance;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("enchanttracers.json");
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) {
            save();
            return;
        }
        try (Reader r = Files.newBufferedReader(f)) {
            TracerConfig c = GSON.fromJson(r, TracerConfig.class);
            if (c != null) {
                c.sanitize();
                instance = c;
            }
        } catch (Exception e) {
            System.err.println("[EnchantTracers] Nie udało się wczytać configu: " + e);
        }
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(file())) {
            GSON.toJson(instance, w);
        } catch (Exception e) {
            System.err.println("[EnchantTracers] Nie udało się zapisać configu: " + e);
        }
    }

    private void sanitize() {
        minLevel = Math.max(1, Math.min(100, minLevel));
        lineWidth = Math.max(1, Math.min(5, lineWidth));
        distanceIndex = Math.max(0, Math.min(DISTANCES.length - 1, distanceIndex));
        colorIndex = Math.max(0, Math.min(COLORS.length - 1, colorIndex));
        if (selected == null) selected = new LinkedHashSet<>();
    }
}
