package dev.santasleigh;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Malutki plik konfiguracyjny (config/santa-sleigh.properties) - bez zewnętrznych bibliotek. */
public final class SantaConfig {
    public final boolean enabled;
    public final long intervalMillis;
    public final long durationMillis;
    public final float scale;
    public final boolean requireSkyAccess;

    private SantaConfig(boolean enabled, int intervalMinutes, int durationSeconds, int scalePercent, boolean requireSkyAccess) {
        this.enabled = enabled;
        this.intervalMillis = clamp(intervalMinutes, 1, 24 * 60) * 60_000L;
        this.durationMillis = clamp(durationSeconds, 5, 600) * 1000L;
        this.scale = clamp(scalePercent, 25, 300) / 100f;
        this.requireSkyAccess = requireSkyAccess;
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    public static SantaConfig load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("santa-sleigh.properties");
        Properties p = new Properties();
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                p.load(r);
            } catch (IOException ignored) {
                // użyjemy wartości domyślnych
            }
        } else {
            writeDefaults(file);
        }
        return new SantaConfig(
                Boolean.parseBoolean(p.getProperty("enabled", "true")),
                parseInt(p.getProperty("intervalMinutes"), 60),
                parseInt(p.getProperty("durationSeconds"), 40),
                parseInt(p.getProperty("scalePercent"), 100),
                Boolean.parseBoolean(p.getProperty("requireSkyAccess", "true"))
        );
    }

    private static int parseInt(String s, int def) {
        if (s == null) return def;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static void writeDefaults(Path file) {
        String text = """
                # Santa Sleigh - konfiguracja (zmiany działają po restarcie gry)
                # Włącz / wyłącz mod
                enabled=true
                # Co ile minut przelatuje Mikołaj (60 = co godzinę, o pełnej godzinie). Do testów wpisz 1.
                intervalMinutes=60
                # Ile sekund trwa przelot
                durationSeconds=40
                # Wielkość sań w procentach (25-300)
                scalePercent=100
                # true = Mikołaja widać tylko gdy stoisz pod otwartym niebem (nie pod dachem / w jaskini)
                requireSkyAccess=true
                """;
        try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            w.write(text);
        } catch (IOException ignored) {
        }
    }
}
