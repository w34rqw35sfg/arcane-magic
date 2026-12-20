package com.ultimatearcane.magic.item;

import com.ultimatearcane.magic.magic.SpellCastService;
import com.ultimatearcane.magic.magic.SpellType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class SpellFocusItem extends Item {
    private final SpellType spell;

    public SpellFocusItem(Settings settings, SpellType spell) {
        super(settings);
        this.spell = spell;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity serverPlayer) {
            SpellCastService.cast(serverPlayer, spell);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
