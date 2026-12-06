package com.automace.logic;

import com.automace.AutoMaceClient;
import com.automace.config.AutoMaceConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

import java.util.Optional;

public class MaceSwapManager {
    private int pendingRestoreSlot = -1;
    private long restoreAtMs = 0L;

    public void onBeforeAttack(MinecraftClient client) {
        AutoMaceConfig config = AutoMaceClient.getConfig();
        if (!config.enabled || client.player == null || client.world == null) {
            return;
        }
        if (client.currentScreen != null) {
            return;
        }

        ClientPlayerEntity player = client.player;
        HitResult crosshair = client.crosshairTarget;
        if (!(crosshair instanceof EntityHitResult entityHit)) {
            return;
        }

        Entity target = entityHit.getEntity();
        if (target == null || !target.isAttackable()) {
            return;
        }

        // Yield to ShieldMace Combo when the target is a player actively blocking with a shield.
        if (config.yieldToBlockingTarget && target instanceof PlayerEntity targetPlayer && targetPlayer.isBlocking()) {
            return;
        }

        int targetSlot = -1;
        if (!player.isOnGround() && player.fallDistance > config.minFallDistance) {
            targetSlot = findBestMaceSlot(client, player, Enchantments.DENSITY);
        } else if (player.isOnGround()) {
            targetSlot = findBestMaceSlot(client, player, Enchantments.BREACH);
        }

        if (targetSlot == -1) {
            return;
        }

        PlayerInventory inventory = player.getInventory();
        int currentSlot = inventory.getSelectedSlot();
        if (currentSlot == targetSlot) {
            return;
        }

        if (config.restorePreviousSlot) {
            if (pendingRestoreSlot == -1) {
                pendingRestoreSlot = currentSlot;
            }
            restoreAtMs = System.currentTimeMillis() + Math.max(0, config.restoreDelayMs);
        }

        inventory.setSelectedSlot(targetSlot);
    }

    public void onTick(MinecraftClient client) {
        if (pendingRestoreSlot == -1 || client.player == null) {
            return;
        }
        if (System.currentTimeMillis() >= restoreAtMs) {
            if (pendingRestoreSlot >= 0 && pendingRestoreSlot < 9) {
                client.player.getInventory().setSelectedSlot(pendingRestoreSlot);
            }
            pendingRestoreSlot = -1;
            restoreAtMs = 0L;
        }
    }

    private int findBestMaceSlot(MinecraftClient client, ClientPlayerEntity player, RegistryKey<Enchantment> enchantmentKey) {
        Optional<RegistryEntry.Reference<Enchantment>> enchantmentOpt = client.world.getRegistryManager()
                .getOrThrow(RegistryKeys.ENCHANTMENT)
                .getOptional(enchantmentKey);

        if (enchantmentOpt.isEmpty()) {
            return -1;
        }

        RegistryEntry<Enchantment> enchantment = enchantmentOpt.get();
        PlayerInventory inventory = player.getInventory();

        int bestSlot = -1;
        int bestLevel = 0;

        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (!stack.isOf(Items.MACE)) {
                continue;
            }
            int level = EnchantmentHelper.getLevel(enchantment, stack);
            if (level > bestLevel) {
                bestLevel = level;
                bestSlot = slot;
            }
        }

        return bestSlot;
    }
}
