package com.ilove.pickpocket;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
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
                    Inventory targetInv = new TargetPlayerInventory(target.getInventory());
                    interacting.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                            (syncId, inv, p) ->
                                    new GenericContainerScreenHandler(
                                            ScreenHandlerType.GENERIC_9X4,
                                            syncId,
                                            inv,
                                            targetInv,
                                            4
                                    ),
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
                    if (!player.isAlive() || player.currentScreenHandler instanceof PlayerScreenHandler) {
                        interactingPlayers.remove(player);
                    }
                    else if (server.getPlayerManager().getPlayer(interactingPlayers.get(player).getUuid()) == null ||
                            !(interactingPlayers.get(player).isAlive()) ||
                            player.squaredDistanceTo(interactingPlayers.get(player)) > maxDistSq) {
                        player.closeHandledScreen();
                        interactingPlayers.remove(player);
                    }
                }
            }
        });
    }
}
