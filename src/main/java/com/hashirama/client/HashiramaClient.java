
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
                ).dimensions(
                    left + 105,
                    top + 45 + i * 32,
                    170, 25
                ).build());
            }

            addDrawableChild(ButtonWidget.builder(
                Text.literal("Close"),
                button -> close()
            ).dimensions(
                left + 190, top + 180, 85, 22
            ).build());
        }

        private String[] getModules() {
            switch (category) {
                case "Combat": return combat;
                case "Crystal": return crystal;
                case "Anchor": return anchor;
                default: return new String[0];
            }
        }

        private Text getModuleText(String name) {
            boolean enabled = modules.getOrDefault(name, false);

            return Text.literal(
                name + " : " + (enabled ? "ON" : "OFF")
            );
        }

        @Override
        public void render(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
        ) {
            renderBackground(context, mouseX, mouseY, delta);

            int x = width / 2 - 150;
            int y = height / 2 - 110;

            context.fill(
                x, y, x + 300, y + 220, 0xEE101010
            );

            context.fill(
                x, y, x + 300, y + 30, 0xFFAA1111
            );

            context.drawCenteredTextWithShadow(
                textRenderer,
                "HASHIRAMA CLIENT",
                width / 2, y + 10,
                0xFFFFFFFF
            );

            context.drawTextWithShadow(
                textRenderer,
                category,
                x + 110, y + 32,
                0xFFFF4444
            );

            super.render(context, mouseX, mouseY, delta);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }
    }
}
