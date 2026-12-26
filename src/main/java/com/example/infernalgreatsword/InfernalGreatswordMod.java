package com.example.infernalgreatsword;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class InfernalGreatswordMod implements ModInitializer {
    public static final String MOD_ID = "infernalgreatsword";

    // Регистрация меча: материал Незерит, +9 урона (итого 13+ урона), медленная скорость атаки (-2.8f)
    public static final Item INFERNAL_GREATSWORD = Registry.register(
        Registries.ITEM,
        new Identifier(MOD_ID, "infernal_greatsword"),
        new InfernalGreatswordItem(
            ToolMaterials.NETHERITE,
            9,
            -2.8f,
            new FabricItemSettings().fireproof().rarity(Rarity.EPIC)
        )
    );

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(content -> {
            content.add(INFERNAL_GREATSWORD);
        });
    }
}
