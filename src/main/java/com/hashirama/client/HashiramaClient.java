package com.hashirama.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

@Environment(EnvType.CLIENT)
public class HashiramaClient implements ClientModInitializer {

    private static KeyMapping openGui;

    private static final Map<String, Boolean> modules =
            new LinkedHashMap<>();

    private static final Map<String, String[]> categoryModules =
            new LinkedHashMap<>();

    private static final String[] categories = {
            "Combat", "Crystal", "Anchor",
            "Player", "Render", "Settings"
    };

    private static final String[] combat = {
            "Totem Counter", "Armor Status"
    };

    private static final String[] crystal = {
            "Crystal Counter"
    };

    private static final String[] anchor = {
            "Anchor Counter"
    };

    private static final String[] player = {
            "Coordinates", "Keystrokes"
    };

    private static final String[] render = {
            "FPS"
    };

    private static final String[] settings = {
            "HUD Enabled"
    };

    private static final Path CONFIG =
            FabricLoader.getInstance().getConfigDir()
                    .resolve("hashirama-client.properties");

    private static void setupModules() {
        categoryModules.put("Combat", combat);
        categoryModules.put("Crystal", crystal);
        categoryModules.put("Anchor", anchor);
        categoryModules.put("Player", player);
        categoryModules.put("Render", render);
        categoryModules.put("Settings", settings);

        for (String[] list : categoryModules.values()) {
            for (String name : list) {
                modules.put(name, false);
            }
        }

        modules.put("FPS", true);
        modules.put("HUD Enabled", true);
    }

    @Override
    public void onInitializeClient() {
        setupModules();
        loadSettings();

        KeyMapping.Category keyCategory =
                KeyMapping.Category.register(
                        Identifier.fromNamespaceAndPath(
                                "hashiramaclient", "main"
                        )
                );

        openGui = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(
                        "key.hashirama.open",
                        InputConstants.Type.KEYBOARD,
                        InputConstants.KEY_G,
                        keyCategory
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.consumeClick()) {
                client.gui.setScreen(new HashiramaScreen());
            }
        });

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(
                        "hashiramaclient", "main_hud"
                ),
                (graphics, deltaTracker) -> drawHud(graphics)
        );
    }

    private static void drawLine(
            GuiGraphicsExtractor graphics,
            Minecraft client,
            String message,
            int y,
            int color
    ) {
        graphics.text(client.font, message, 10, y, color);
    }

    private static void drawHud(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();

        if (client.player == null) return;
        if (!modules.getOrDefault("HUD Enabled", true)) return;

        int y = 10;

        if (modules.getOrDefault("FPS", false)) {
            drawLine(graphics, client,
                    "FPS: " + client.getFps(),
                    y, 0xFFFF5555);
            y += 13;
        }

        if (modules.getOrDefault("Coordinates", false)) {
            String coords = String.format(
                    "XYZ: %.1f / %.1f / %.1f",
                    client.player.getX(),
                    client.player.getY(),
                    client.player.getZ()
            );

            drawLine(graphics, client, coords,
                    y, 0xFFFFFFFF);
            y += 13;
        }

        if (modules.getOrDefault("Totem Counter", false)) {
            int count = client.player.getInventory()
                    .countItem(Items.TOTEM_OF_UNDYING);

            drawLine(graphics, client,
                    "Totems: " + count,
                    y, 0xFFFFFF55);
            y += 13;
        }

        if (modules.getOrDefault("Crystal Counter", false)) {
            int count = client.player.getInventory()
                    .countItem(Items.END_CRYSTAL);

            drawLine(graphics, client,
                    "Crystals: " + count,
                    y, 0xFFFF55FF);
            y += 13;
        }

        if (modules.getOrDefault("Anchor Counter", false)) {
            int count = client.player.getInventory()
                    .countItem(Items.RESPAWN_ANCHOR);

            drawLine(graphics, client,
                    "Anchors: " + count,
                    y, 0xFF55FFFF);
            y += 13;
        }

        if (modules.getOrDefault("Armor Status", false)) {
            drawLine(graphics, client,
                    "Armor: " + client.player.getArmorValue(),
                    y, 0xFF55FF55);
            y += 13;
        }

        if (modules.getOrDefault("Keystrokes", false)) {
            String keys =
                    (client.options.keyUp.isDown() ? "[W]" : " W ") +
                    (client.options.keyLeft.isDown() ? "[A]" : " A ") +
                    (client.options.keyDown.isDown() ? "[S]" : " S ") +
                    (client.options.keyRight.isDown() ? "[D]" : " D ");

            drawLine(graphics, client, keys,
                    y, 0xFFFFFFFF);
        }
    }

    private static void saveSettings() {
        Properties properties = new Properties();

        for (Map.Entry<String, Boolean> entry : modules.entrySet()) {
            properties.setProperty(
                    entry.getKey(),
                    entry.getValue().toString()
            );
        }

        try {
            Files.createDirectories(CONFIG.getParent());

            try (OutputStream output =
                         Files.newOutputStream(CONFIG)) {
                properties.store(output, "Hashirama Client");
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private static void loadSettings() {
        if (!Files.exists(CONFIG)) return;

        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(CONFIG)) {
            properties.load(input);

            for (String name : modules.keySet()) {
                String value = properties.getProperty(name);

                if (value != null) {
                    modules.put(
                            name,
                            Boolean.parseBoolean(value)
                    );
                }
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public static class HashiramaScreen extends Screen {

        private String category = "Combat";

        protected HashiramaScreen() {
            super(Component.literal("HASHIRAMA CLIENT"));
        }

        @Override
        protected void init() {
            int left = width / 2 - 165;
            int top = height / 2 - 115;

            for (int i = 0; i < categories.length; i++) {
                String selected = categories[i];

                addRenderableWidget(
                        Button.builder(
                                Component.literal(
                                        (category.equals(selected) ? "> " : "")
                                                + selected
                                ),
                                button -> {
                                    category = selected;
                                    clearWidgets();
                                    init();
                                }
                        ).bounds(
                                left + 8,
                                top + 42 + i * 29,
                                100, 24
                        ).build()
                );
            }

            String[] selectedModules =
                    categoryModules.get(category);

            if (selectedModules != null) {
                for (int i = 0; i < selectedModules.length; i++) {
                    String name = selectedModules[i];

                    addRenderableWidget(
                            Button.builder(
                                    getModuleText(name),
                                    button -> {
                                        modules.put(
                                                name,
                                                !modules.getOrDefault(
                                                        name, false
                                                )
                                        );

                                        saveSettings();
                                        button.setMessage(
                                                getModuleText(name)
                                        );
                                    }
                            ).bounds(
                                    left + 120,
                                    top + 65 + i * 35,
                                    195, 27
                            ).build()
                    );
                }
            }

            addRenderableWidget(
                    Button.builder(
                            Component.literal("Save Settings"),
                            button -> saveSettings()
                    ).bounds(
                            left + 120,
                            top + 170,
                            95, 24
                    ).build()
            );

            addRenderableWidget(
                    Button.builder(
                            Component.literal("Close"),
                            button -> onClose()
                    ).bounds(
                            left + 225,
                            top + 170,
                            90, 24
                    ).build()
            );
        }

        private Component getModuleText(String name) {
            boolean enabled =
                    modules.getOrDefault(name, false);

            return Component.literal(
                    name + " : " + (enabled ? "ON" : "OFF")
            );
        }

        @Override
        public void extractRenderState(
                GuiGraphicsExtractor graphics,
                int mouseX,
                int mouseY,
                float delta
        ) {
            int x = width / 2 - 165;
            int y = height / 2 - 115;

            graphics.fill(
                    x, y, x + 330, y + 230,
                    0xEE101010
            );

            graphics.fill(
                    x, y, x + 330, y + 32,
                    0xFFAA1111
            );

            graphics.centeredText(
                    font,
                    Component.literal("HASHIRAMA CLIENT"),
                    width / 2,
                    y + 10,
                    0xFFFFFFFF
            );

            graphics.text(
                    font,
                    category,
                    x + 125,
                    y + 40,
                    0xFFFF4444
            );

            super.extractRenderState(
                    graphics, mouseX, mouseY, delta
            );
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}
