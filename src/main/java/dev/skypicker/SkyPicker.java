package dev.skypicker;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class SkyPicker implements ClientModInitializer {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("skypicker.txt");
    public static Sky current = Sky.VANILLA;
    static KeyMapping openKey;

    @Override
    public void onInitializeClient() {
        try {
            current = Sky.valueOf(Files.readString(FILE).trim());
        } catch (Exception ignored) {
            // first launch or bad file: keep vanilla
        }
        Aurora.register();
        openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skypicker.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new SkyScreen());
            }
        });
    }

    public static void select(Sky sky) {
        current = sky;
        try {
            Files.writeString(FILE, sky.name());
        } catch (Exception e) {
            System.err.println("[Sky Picker] Could not save: " + e);
        }
    }
}
