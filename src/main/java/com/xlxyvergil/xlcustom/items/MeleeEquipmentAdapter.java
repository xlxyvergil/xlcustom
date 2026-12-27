package com.xlxyvergil.xlcustom.items;

import com.xlxyvergil.tcclib.weapon.EquipmentAdapter;
import com.xlxyvergil.tcclib.weapon.api.WeaponKind;
import com.xlxyvergil.xlcustom.Xlcustom;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 标签扩展适配器：读 {@code xlcustom:melee_weapons} 标签把任意主手物品归类为近战。
 */
public final class MeleeEquipmentAdapter implements EquipmentAdapter {

    private static final TagKey<Item> MELEE_TAG =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath(Xlcustom.MODID, "melee_weapons"));

    private static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(Xlcustom.MODID, "melee_equipment_adapter");

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public int priority() {
        return 1000;
    }

    @Override
    public boolean supports(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(MELEE_TAG);
    }

    @Override
    public WeaponKind classify(ItemStack stack) {
        return WeaponKind.melee();
    }
}
