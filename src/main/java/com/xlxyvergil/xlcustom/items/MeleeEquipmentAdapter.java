package com.xlxyvergil.xlcustom.items;

import com.xlxyvergil.xlvlib.weapon.EquipmentAdapter;
import com.xlxyvergil.xlvlib.weapon.api.WeaponKind;
import com.xlxyvergil.xlcustom.Xlcustom;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 标签扩展适配器：读 {@code xlcustom:melee_weapons} 标签把任意主手物品归类为近战，
 * 让数据包可以不改代码就把自定义武器纳入近战改装体系。
 *
 * <p>原版剑/斧/镐/锹/锄（1.21.1 加重锤）已由 XLVLib 内置分类覆盖，本适配器是给数据包扩展用的。</p>
 */
public final class MeleeEquipmentAdapter implements EquipmentAdapter {

    private static final TagKey<Item> MELEE_TAG =
            ItemTags.create(new ResourceLocation(Xlcustom.MODID, "melee_weapons"));

    private static final ResourceLocation ID = new ResourceLocation(Xlcustom.MODID, "melee_equipment_adapter");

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
