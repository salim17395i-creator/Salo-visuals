package com.salo.visuals.client;

import com.google.gson.Gson;
import com.salo.visuals.KillEffectPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    public boolean killEffects = true;
    public int killEffect = 0; // 0 = Blue Angel, 1 = Salo
    public boolean bike = false;

    private static final Gson GSON = new Gson();
    private static ModConfig instance = new ModConfig();

    public static ModConfig get() {
        if (instance == null) instance = new ModConfig();
        return instance;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("salo_visuals.json");
    }

    public static void load() {
        if (Files.exists(path())) {
            try {
                ModConfig loaded = GSON.fromJson(Files.readString(path()), ModConfig.class);
                if (loaded != null) instance = loaded;
            } catch (Exception ignored) {}
        }
    }

    public static void save() {
        try {
            Files.createDirectories(path().getParent());
            Files.writeString(path(), GSON.toJson(instance));
        } catch (IOException ignored) {}
    }

    public static void sendKillEffects() {
        ClientPlayNetworking.send(new KillEffectPayload(get().killEffects, get().killEffect));
    }
}
