package dev.vaultclicker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class VaultClicker implements ClientModInitializer {
    private int cooldown = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (client.player == null || client.level == null || client.gameMode == null) return;

        // Must be looking at a block within reach
        if (!(client.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;

        // It must be an active ominous vault
        if (!(client.level.getBlockEntity(hit.getBlockPos()) instanceof VaultBlockEntity vault)) return;
        BlockState state = vault.getBlockState();
        if (!state.getValue(VaultBlock.OMINOUS) || state.getValue(VaultBlock.STATE) != VaultState.ACTIVE) return;

        // It must be showing a heavy core right now
        if (!vault.getSharedData().getDisplayItem().is(Items.HEAVY_CORE)) return;

        // You must be holding an ominous trial key
        for (InteractionHand hand : InteractionHand.values()) {
            if (client.player.getItemInHand(hand).is(Items.OMINOUS_TRIAL_KEY)) {
                client.gameMode.useItemOn(client.player, hand, hit);
                client.player.swing(hand);
                cooldown = 40; // 2 seconds, so it never spams clicks
                return;
            }
        }
    }
}
