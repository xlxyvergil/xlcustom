package com.xlxyvergil.xlcustom.registries;

import com.xlxyvergil.xlcustom.Xlcustom;
import com.xlxyvergil.xlcustom.effect.GildedSteelSlashEffect;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** XLCustom 自有状态效果注册与属性模板绑定（仅使用 Fused Critical 核心属性）。 */
public final class XlcustomEffects {

    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Xlcustom.MODID);

    public static final RegistryObject<MobEffect> GILDED_STEEL_SLASH =
            EFFECTS.register("gilded_steel_slash", GildedSteelSlashEffect::new);

    private static boolean bound;

    private XlcustomEffects() {
    }

    /** 首次施加前绑定暴击伤害修饰符；核心属性未就绪时返回 false，下次触发再试。 */
    public static boolean bind() {
        if (bound) {
            return true;
        }
        Attribute critDamage = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("fusedcritical", "crit_damage"));
        if (critDamage == null) {
            return false;
        }
        GILDED_STEEL_SLASH.get().addAttributeModifier(critDamage, GildedSteelSlashEffect.MODIFIER_UUID,
                GildedSteelSlashEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_BASE);
        bound = true;
        return true;
    }
}
