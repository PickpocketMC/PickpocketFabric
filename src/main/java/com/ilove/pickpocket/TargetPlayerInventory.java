package com.ilove.pickpocket;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;

public class TargetPlayerInventory implements Inventory {
    private final PlayerInventory targetInv;

    public TargetPlayerInventory(PlayerInventory targetInv) {
        this.targetInv = targetInv;
    }

    @Override
    public int size() {
        return 36;
    }

    @Override
    public boolean isEmpty() {
        return targetInv.isEmpty();
    }

    @Override
    public ItemStack getStack(int slot) {
        return targetInv.getStack(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        return targetInv.removeStack(slot, amount);
    }

    @Override
    public ItemStack removeStack(int slot) {
        return targetInv.removeStack(slot);
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        targetInv.setStack(slot, stack);
    }

    @Override
    public void markDirty() {
        targetInv.markDirty();
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return true;
    }

    @Override
    public void clear() {
        targetInv.clear();
    }

    @Override
    public void onOpen(PlayerEntity player) {
        targetInv.onOpen(player);
    }

    @Override
    public void onClose(PlayerEntity player) {
        targetInv.onClose(player);
    }
}
