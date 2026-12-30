package com.xlxyvergil.xlcustom.registries;

import com.xlxyvergil.xlcustom.Xlcustom;
import com.xlxyvergil.xlcustom.effect.GildedSteelSlashEffect;
import com.xlxyvergil.xlvlib.attribute.LibAttributes;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** XLCustom 自有状态效果注册与属性模板绑定。 */
public final class XlcustomEffects {

    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, Xlcustom.MODID);

    static {
        RankStackEffects.register(EFFECTS);
    }

    public static final DeferredHolder<MobEffect, MobEffect> GILDED_STEEL_SLASH =
            EFFECTS.register("gilded_steel_slash", GildedSteelSlashEffect::new);

    /** 隐藏的灵快节拍移速增益：每层 +5% 移动速度，由 MobEffect amplifier 驱动。 */
    public static final DeferredHolder<MobEffect, MobEffect> BOW_DEFT_TEMPO =
            EFFECTS.register("bow_deft_tempo", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0x8EE8A1) {});

    public static final DeferredHolder<MobEffect, MobEffect> BERSERKER_FURY =
            EFFECTS.register("berserker_fury", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xD43A32) {});

    /** 连击击杀初始连击叠层效果（状态栏显示）：模板 amount 1.0，由 amplifier+1 承载总加成。 */
    public static final DeferredHolder<MobEffect, MobEffect> GALVANIZED_REFLEX =
            EFFECTS.register("galvanized_reflex", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xD9A441) {});

    public static final double BOW_TEMPO_SPEED_PER_STEP = 0.05D;
    private static final ResourceLocation BOW_TEMPO_ID =
            ResourceLocation.fromNamespaceAndPath(Xlcustom.MODID, "bow_deft_tempo");

    private static boolean bowBound;
    private static boolean gildedBound;

    private XlcustomEffects() {
    }

    /**
     * Binds attribute modifier templates before first application (common setup). The bow tempo
     * template only needs the vanilla movement-speed attribute, so it is bound independently of the
     * optional Fused Critical crit attribute.
     */
    public static synchronized boolean bind() {
        if (!bowBound) {
            BOW_DEFT_TEMPO.get().addAttributeModifier(Attributes.MOVEMENT_SPEED, BOW_TEMPO_ID,
                    BOW_TEMPO_SPEED_PER_STEP, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            BERSERKER_FURY.get().addAttributeModifier(Attributes.ATTACK_SPEED,
                    ResourceLocation.fromNamespaceAndPath(Xlcustom.MODID, "berserker_fury"),
                    0.05833D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            GALVANIZED_REFLEX.get().addAttributeModifier(LibAttributes.INITIAL_COMBO,
                    ResourceLocation.fromNamespaceAndPath(Xlcustom.MODID, "galvanized_reflex"),
                    1.0D, AttributeModifier.Operation.ADD_VALUE);
            bowBound = true;
        }
        if (gildedBound) {
            return RankStackEffects.bind();
        }
        Attribute attribute = BuiltInRegistries.ATTRIBUTE.get(ResourceLocation.fromNamespaceAndPath("fusedcritical", "crit_damage"));
        if (attribute == null) {
            return false;
        }
        Holder<Attribute> critDamage = BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute);
        GILDED_STEEL_SLASH.get().addAttributeModifier(critDamage, ResourceLocation.fromNamespaceAndPath(Xlcustom.MODID, "gilded_steel_slash"),
                GildedSteelSlashEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        gildedBound = true;
        return RankStackEffects.bind();
    }
}
