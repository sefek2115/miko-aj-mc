package dev.santasleigh;

import com.mojang.blaze3d.platform.Window;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

import java.util.TimeZone;

/**
 * Święty Mikołaj lecący po niebie - tylko jedna mała tekstura rysowana na ekranie,
 * "przyklejona" do kierunku na niebie (zmieniasz kierunek patrzenia - sanie zostają na swoim miejscu).
 * Brak encji, brak ticków serwera, brak alokacji w pętli renderowania.
 */
public final class SantaSleighClient implements ClientModInitializer {
    public static final String MOD_ID = "santasleigh";

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(MOD_ID, "textures/gui/santa_sleigh.png");
    private static final int TEX_W = 192;
    private static final int TEX_H = 64;

    /** Łuk, który pokonuje Mikołaj na niebie (stopnie azymutu). */
    private static final float SWEEP_DEGREES = 200f;

    private static SantaConfig config;
    private static volatile boolean canShow;
    private static int tickCounter;

    @Override
    public void onInitializeClient() {
        config = SantaConfig.load();
        if (!config.enabled) {
            return;
        }
        ClientTickEvents.END_CLIENT_TICK.register(SantaSleighClient::onTick);
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MOD_ID, "sky_santa"),
                SantaSleighClient::extract);
    }

    /** Co 10 ticków (0,5 s) sprawdzamy czy gracz jest pod otwartym niebem w Overworldzie. */
    private static void onTick(Minecraft mc) {
        if (++tickCounter < 10) {
            return;
        }
        tickCounter = 0;
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        if (level == null || player == null || level.dimension() != Level.OVERWORLD) {
            canShow = false;
            return;
        }
        canShow = !config.requireSkyAccess || level.canSeeSky(player.blockPosition());
    }

    private static void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!canShow) {
            return;
        }

        // --- Czy właśnie trwa przelot? (zegar systemowy, więc wszyscy gracze widzą go w tym samym czasie) ---
        long now = System.currentTimeMillis();
        long local = now + TimeZone.getDefault().getOffset(now);
        long sinceStart = Math.floorMod(local, config.intervalMillis);
        if (sinceStart >= config.durationMillis) {
            return;
        }
        long cycle = Math.floorDiv(local, config.intervalMillis);
        float progress = sinceStart / (float) config.durationMillis;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }

        // --- Trasa (inna co godzinę, ale ta sama u wszystkich graczy) ---
        long h = cycle * 0x9E3779B97F4A7C15L;
        h ^= (h >>> 29);
        float startYaw = (h & 0x1FF) * (360f / 512f);
        float elevation = 22f + ((h >>> 9) & 0x3F) / 63f * 26f;      // 22..48 stopni nad horyzontem
        float sleighYaw = startYaw - SWEEP_DEGREES / 2f + progress * SWEEP_DEGREES;

        // --- Rzut kierunku na ekran ---
        float partial = deltaTracker.getGameTimeDeltaPartialTick(false);
        float camYaw = player.getViewYRot(partial);
        float camPitch = player.getViewXRot(partial);

        float dYaw = Mth.wrapDegrees(sleighYaw - camYaw);
        if (Math.abs(dYaw) > 85f) {
            return;
        }
        float dPitch = elevation + camPitch;   // xRot > 0 = patrzysz w dół
        if (Math.abs(dPitch) > 85f) {
            return;
        }

        Window window = mc.getWindow();
        int w = window.getGuiScaledWidth();
        int hgt = window.getGuiScaledHeight();

        double vfov = Math.toRadians(mc.options.fov().get());
        double tanV = Math.tan(vfov / 2.0);
        double tanH = tanV * w / (double) hgt;

        double nx = Math.tan(Math.toRadians(dYaw)) / tanH;     // -1..1 = widoczny zakres
        double ny = Math.tan(Math.toRadians(dPitch)) / tanV;

        int spriteW = Math.max(24, Math.round(w * 0.20f * config.scale));
        int spriteH = Math.round(spriteW * (TEX_H / (float) TEX_W));

        int cx = (int) (w / 2.0 + nx * w / 2.0);
        int cy = (int) (hgt / 2.0 - ny * hgt / 2.0);
        // delikatne unoszenie się w górę i w dół
        cy += Math.round(Mth.sin((now % 3000L) / 3000f * Mth.TWO_PI) * spriteH * 0.06f);

        int x = cx - spriteW / 2;
        int y = cy - spriteH / 2;
        if (x > w || x + spriteW < 0 || y > hgt || y + spriteH < 0) {
            return;
        }

        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE,
                x, y, 0f, 0f, spriteW, spriteH, TEX_W, TEX_H, TEX_W, TEX_H);
    }
}
