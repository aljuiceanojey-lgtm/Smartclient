package dev.voidx;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import org.lwjgl.glfw.GLFW;

public class VoidX implements ClientModInitializer {

    public static boolean enabled = false;
    public static boolean autoPlace = true;
    public static boolean autoBreak = true;

    public static int delay = 100;

    private static long lastAction = 0;

    private static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {

        menuKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                "Void X Menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            while (menuKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new VoidMenu());
                }
            }

            crystalTick(client);
        });

        System.out.println("[VOID X] Client loaded!");
    }

    private static void crystalTick(Minecraft client) {

        if (!enabled) return;

        if (client.player == null ||
            client.level == null ||
            client.gameMode == null ||
            client.screen != null ||
            client.hitResult == null) {
            return;
        }

        if (!client.player.isAlive()) return;

        long now = System.nanoTime() / 1_000_000L;

        if (now - lastAction < delay) return;

        // Automatically break targeted crystals.
        if (autoBreak &&
            client.hitResult instanceof EntityHitResult hit &&
            hit.getEntity() instanceof EndCrystal crystal) {

            client.gameMode.attack(client.player, crystal);

            client.player.swing(
                InteractionHand.MAIN_HAND
            );

            lastAction = now;
            return;
        }

        // Automatically place crystals on valid blocks.
        if (autoPlace &&
            client.hitResult instanceof BlockHitResult hit &&
            hit.getType() == HitResult.Type.BLOCK) {

            var pos = hit.getBlockPos();
            var state = client.level.getBlockState(pos);

            if (!state.is(Blocks.OBSIDIAN) &&
                !state.is(Blocks.BEDROCK)) {
                return;
            }

            if (!client.level.isEmptyBlock(pos.above())) {
                return;
            }

            InteractionHand hand;

            if (client.player.getMainHandItem()
                    .is(Items.END_CRYSTAL)) {
                hand = InteractionHand.MAIN_HAND;

            } else if (client.player.getOffhandItem()
                    .is(Items.END_CRYSTAL)) {

                hand = InteractionHand.OFF_HAND;

            } else {
                return;
            }

            var result = client.gameMode.useItemOn(
                client.player,
                hand,
                hit
            );

            if (result.consumesAction()) {
                client.player.swing(hand);
                lastAction = now;
            }
        }
    }
}

