package com.ilove.pickpocket;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

import java.util.HashMap;
import java.util.Map;

public class Pickpocket implements ModInitializer {
    public double maxDist = 1.75;
    public double maxDistSq = maxDist * maxDist;

    public Map<PlayerEntity, PlayerEntity> interactingPlayers = new HashMap<>();

    @Override
    public void onInitialize() {
        UseEntityCallback.EVENT.register((player,
                                          world, hand,
                                          entity, hitResult) -> {
            if (entity instanceof ServerPlayerEntity target && player instanceof ServerPlayerEntity interacting) {
                if (interacting.squaredDistanceTo(target) <= maxDistSq) {
                    interacting.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                            (syncId, inv, p) ->
                                    GenericContainerScreenHandler.createGeneric9x4(syncId, target.getInventory()),
                            Text.literal(target.getName().getString() + "'s inventory")
                    ));
                    interactingPlayers.put(interacting, target);
                }
                return ActionResult.PASS;
            }
            return ActionResult.PASS;
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            var players = server.getPlayerManager().getPlayerList();
            for (int i = 0; i < players.size(); i++) {
                ServerPlayerEntity player = players.get(i);
                if (interactingPlayers.containsKey(player)) {
                    if (player.currentScreenHandler instanceof PlayerScreenHandler) {
                        interactingPlayers.remove(player);
                    }
                    else if (player.squaredDistanceTo(interactingPlayers.get(player)) > maxDistSq) {
                        player.closeHandledScreen();
                        interactingPlayers.remove(player);
                    }
                }
            }
        });
    }
}
