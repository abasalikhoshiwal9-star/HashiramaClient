
package com.hashirama.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashMap;
import java.util.Map;

public class HashiramaClient implements ClientModInitializer {

    private static KeyBinding openGui;

    @Override
    public void onInitializeClient() {
        openGui = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.hashirama.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.hashirama"
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.wasPressed()) {
                client.setScreen(new HashiramaScreen());
            }
        });
    }

    public static class HashiramaScreen extends Screen {

        private String category = "Combat";

        private final Map<String, Boolean> modules =
            new LinkedHashMap<>();

        private final String[] categories = {
            "Combat", "Crystal", "Anchor",
            "Player", "Render", "Settings"
        };

        private final String[] combat = {
            "AutoTotem", "AutoCrystal",
            "AutoArmor", "AutoEat"
        };

        private final String[] crystal = {
            "CrystalPlace", "CrystalBreak",
            "CrystalOptimizer"
        };

        private final String[] anchor = {
            "AutoAnchor", "AnchorPlace",
            "AnchorBreak"
        };

        protected HashiramaScreen() {
            super(Text.literal("HASHIRAMA CLIENT"));

            for (String name : combat)
                modules.put(name, false);

            for (String name : crystal)
                modules.put(name, false);

            for (String name : anchor)
                modules.put(name, false);
        }

        @Override
        protected void init() {
            clearChildren();

            int left = width / 2 - 150;
            int top = height / 2 - 110;

            for (int i = 0; i < categories.length; i++) {
                final String selected = categories[i];

                addDrawableChild(ButtonWidget.builder(
                    Text.literal(selected),
                    button -> {
                        category = selected;
                        clearAndInit();
                    }
                ).dimensions(
                    left + 5,
                    top + 38 + i * 29,
                    90, 24
                ).build());
            }

            String[] selectedModules = getModules();

            for (int i = 0; i < selectedModules.length; i++) {
                final String name = selectedModules[i];

                addDrawableChild(ButtonWidget.builder(
                    getModuleText(name),
                    button -> {
                        modules.put(name,
                            !modules.getOrDefault(name, false));
                        button.setMessage(getModuleText(name));
                    }

package com.hashirama.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;

public class HashiramaClient implements ClientModInitializer {

    private static KeyMapping openGui;

    private static final KeyMapping.Category CATEGORY =
        KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("hashiramaclient", "main")
        );

    @Override
    public void onInitializeClient() {
        openGui = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                "key.hashiram.open",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_G,
                CATEGORY
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.consumeClick()) {
                client.gui.setScreen(new HashiramaScreen());
            }
        });
    }

    public static class HashiramaScreen extends Screen {

        private String category = "Combat";

        private final Map<String, Boolean> modules =
            new LinkedHashMap<>();

        private final String[] categories = {
            "Combat", "Crystal", "Anchor",
            "Player", "Render", "Settings"
        };

        private final String[] combat = {
            "AutoTotem", "AutoCrystal",
            "AutoArmor", "AutoEat"
        };

        private final String[] crystal = {
            "CrystalPlace", "CrystalBreak",
            "CrystalOptimizer"
        };

        private final String[] anchor = {
            "AutoAnchor", "AnchorPlace",
            "AnchorBreak"
        };

        protected HashiramaScreen() {
            super(Component.literal("HASHIRAMA CLIENT"));

            for (String name : combat) modules.put(name, false);
            for (String name : crystal) modules.put(name, false);
            for (String name : anchor) modules.put(name, false);
        }

        @Override
        protected void init() {
            int left = width / 2 - 150;
            int top = height / 2 - 110;

            for (int i = 0; i < categories.length; i++) {
                String selected = categories[i];

                addRenderableWidget(
                    Button.builder(Component.literal(selected), button -> {
                        category = selected;
                        clearWidgets();
                        init();
                    }).bounds(left + 5, top + 38 + i * 29, 90, 24).build()
                );
            }

            String[] selectedModules = getModules();

            for (int i = 0; i < selectedModules.length; i++) {
                String name = selectedModules[i];

                addRenderableWidget(
                    Button.builder(getModuleText(name), button -> {
                        modules.put(name,
                            !modules.getOrDefault(name, false));
                        button.setMessage(getModuleText(name));
                    }).bounds(left + 105, top + 45 + i * 32, 170, 25).build()
                );
            }

            addRenderableWidget(
                Button.builder(Component.literal("Close"), button -> onClose())
                    .bounds(left + 190, top + 180, 85, 22)
                    .build()
            );
        }

        private String[] getModules() {
            switch (category) {
                case "Combat": return combat;
                case "Crystal": return crystal;
                case "Anchor": return anchor;
                default: return new String[0];
            }
        }

        private Component getModuleText(String name) {
            boolean enabled = modules.getOrDefault(name, false);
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
            int x = width / 2 - 150;
            int y = height / 2 - 110;

            graphics.fill(x, y, x + 300, y + 220, 0xEE101010);
            graphics.fill(x, y, x + 300, y + 30, 0xFFAA1111);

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
                x + 110,
                y + 32,
                0xFFFF4444
            );

            super.extractRenderState(graphics, mouseX, mouseY, delta);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}
