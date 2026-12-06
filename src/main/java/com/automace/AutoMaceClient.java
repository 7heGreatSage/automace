package com.automace;

import com.automace.config.AutoMaceConfig;
import com.automace.logic.MaceSwapManager;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class AutoMaceClient implements ClientModInitializer {
    public static final String MOD_ID = "automace";

    private static AutoMaceConfig config;
    private static MaceSwapManager swapManager;
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        config = AutoMaceConfig.load();
        swapManager = new MaceSwapManager();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "category"));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.automace.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                config.enabled = !config.enabled;
                config.save();
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("AutoMace: " + (config.enabled ? "ON" : "OFF")),
                            true
                    );
                }
            }
            swapManager.onTick(client);
        });

        registerCommands();
    }

    private void registerCommands() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("automace")
                        .then(ClientCommandManager.literal("toggle").executes(ctx -> {
                            config.enabled = !config.enabled;
                            config.save();
                            ctx.getSource().sendFeedback(Text.literal("AutoMace: " + (config.enabled ? "ON" : "OFF")));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("fall")
                                .then(ClientCommandManager.argument("blocks", DoubleArgumentType.doubleArg(0.5, 100.0))
                                        .executes(ctx -> {
                                            config.minFallDistance = DoubleArgumentType.getDouble(ctx, "blocks");
                                            config.save();
                                            ctx.getSource().sendFeedback(Text.literal("AutoMace min fall distance: " + config.minFallDistance));
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("yield")
                                .then(ClientCommandManager.argument("enabled", BoolArgumentType.bool())
                                        .executes(ctx -> {
                                            config.yieldToBlockingTarget = BoolArgumentType.getBool(ctx, "enabled");
                                            config.save();
                                            ctx.getSource().sendFeedback(Text.literal("AutoMace yield to blocking target: " + config.yieldToBlockingTarget));
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("restore")
                                .then(ClientCommandManager.argument("enabled", BoolArgumentType.bool())
                                        .executes(ctx -> {
                                            config.restorePreviousSlot = BoolArgumentType.getBool(ctx, "enabled");
                                            config.save();
                                            ctx.getSource().sendFeedback(Text.literal("AutoMace restore previous slot: " + config.restorePreviousSlot));
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("delay")
                                .then(ClientCommandManager.argument("ms", IntegerArgumentType.integer(0, 1000))
                                        .executes(ctx -> {
                                            config.restoreDelayMs = IntegerArgumentType.getInteger(ctx, "ms");
                                            config.save();
                                            ctx.getSource().sendFeedback(Text.literal("AutoMace restore delay: " + config.restoreDelayMs + "ms"));
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("status").executes(ctx -> {
                            ctx.getSource().sendFeedback(Text.literal(
                                    "AutoMace [" + (config.enabled ? "ON" : "OFF") + "] | " +
                                            "minFall=" + config.minFallDistance + " | " +
                                            "yieldBlocking=" + config.yieldToBlockingTarget + " | " +
                                            "restore=" + config.restorePreviousSlot + " (" + config.restoreDelayMs + "ms)"
                            ));
                            return 1;
                        }))
                )
        );
    }

    public static AutoMaceConfig getConfig() {
        return config;
    }

    public static MaceSwapManager getSwapManager() {
        return swapManager;
    }
}
