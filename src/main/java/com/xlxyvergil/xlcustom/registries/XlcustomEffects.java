package com.xlxyvergil.xlcustom.registries;

import com.xlxyvergil.xlcustom.Xlcustom;
import com.xlxyvergil.xlcustom.effect.GildedSteelSlashEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** XLCustom 自有状态效果注册与属性模板绑定（仅使用 Fused Critical 核心属性）。 */
public final class XlcustomEffects {

    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, Xlcustom.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> GILDED_STEEL_SLASH =
            EFFECTS.register("gilded_steel_slash", GildedSteelSlashEffect::new);

    private static boolean bound;

    private XlcustomEffects() {
    }

    /** 首次施加前绑定暴击伤害修饰符；核心属性未就绪时返回 false，下次触发再试。 */
    public static boolean bind() {
        if (bound) {
            return true;
        }
        Attribute attribute = BuiltInRegistries.ATTRIBUTE.get(ResourceLocation.fromNamespaceAndPath("fusedcritical", "crit_damage"));
        if (attribute == null) {
            return false;
        }
        Holder<Attribute> critDamage = BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute);
        GILDED_STEEL_SLASH.get().addAttributeModifier(critDamage, ResourceLocation.fromNamespaceAndPath(Xlcustom.MODID, "gilded_steel_slash"),
                GildedSteelSlashEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        bound = true;
        return true;
    }
}
