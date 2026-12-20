package com.ultimatearcane.magic.registry;

import com.ultimatearcane.magic.UltimateArcaneMagic;
import com.ultimatearcane.magic.item.SpellFocusItem;
import com.ultimatearcane.magic.magic.SpellType;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModItems {
    public static final Item ARCANE_FOCUS = register("arcane_focus", new SpellFocusItem(new Item.Settings().maxCount(1), SpellType.FIREBOLT));
    public static final Item FROST_TOME = register("frost_tome", new SpellFocusItem(new Item.Settings().maxCount(1), SpellType.FROST_NOVA));
    public static final Item VOID_CATALYST = register("void_catalyst", new SpellFocusItem(new Item.Settings().maxCount(1), SpellType.VOID_LANCE));

    private ModItems() {}

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(UltimateArcaneMagic.MOD_ID, name), item);
    }

    public static void register() {
        UltimateArcaneMagic.LOGGER.info("Registered arcane focuses and spell catalysts.");
    }
}
