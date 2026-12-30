package com.xlxyvergil.xlcustom.registries;

import com.xlxyvergil.xlcustom.Xlcustom;
import com.xlxyvergil.xlcustom.effect.GildedSteelSlashEffect;
import com.xlxyvergil.xlvlib.attribute.LibAttributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** XLCustom 自有状态效果注册与属性模板绑定。 */
public final class XlcustomEffects {

    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Xlcustom.MODID);

    static {
        RankStackEffects.register(EFFECTS);
    }

    public static final RegistryObject<MobEffect> GILDED_STEEL_SLASH =
            EFFECTS.register("gilded_steel_slash", GildedSteelSlashEffect::new);

    /** 隐藏的灵快节拍移速增益：每层 +5% 移动速度，由 MobEffect amplifier 驱动。 */
    public static final RegistryObject<MobEffect> BOW_DEFT_TEMPO =
            EFFECTS.register("bow_deft_tempo", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0x8EE8A1) {});

    public static final RegistryObject<MobEffect> BERSERKER_FURY =
            EFFECTS.register("berserker_fury", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xD43A32) {});

    /** 连击击杀初始连击叠层效果（状态栏显示）：模板 amount 1.0，由 amplifier+1 承载总加成。 */
    public static final RegistryObject<MobEffect> GALVANIZED_REFLEX =
            EFFECTS.register("galvanized_reflex", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xD9A441) {});

    public static final double BOW_TEMPO_SPEED_PER_STEP = 0.05D;
    private static final String BOW_TEMPO_UUID = "70fe306b-82f2-4cb7-91bc-7369d1f9d6e8";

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
            BOW_DEFT_TEMPO.get().addAttributeModifier(Attributes.MOVEMENT_SPEED, BOW_TEMPO_UUID,
                    BOW_TEMPO_SPEED_PER_STEP, AttributeModifier.Operation.MULTIPLY_BASE);
            BERSERKER_FURY.get().addAttributeModifier(Attributes.ATTACK_SPEED, "6f61bf7e-19a9-4b3d-aab5-6b78857a934c",
                    0.05833D, AttributeModifier.Operation.MULTIPLY_BASE);
            GALVANIZED_REFLEX.get().addAttributeModifier(LibAttributes.INITIAL_COMBO.get(),
                    "c0b0b1a5-0a1d-4a11-b7a1-1f6e98f4d2b3", 1.0D, AttributeModifier.Operation.ADDITION);
            bowBound = true;
        }
        if (gildedBound) {
            return RankStackEffects.bind();
        }
        Attribute critDamage = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("fusedcritical", "crit_damage"));
        if (critDamage == null) {
            return false;
        }
        GILDED_STEEL_SLASH.get().addAttributeModifier(critDamage, GildedSteelSlashEffect.MODIFIER_UUID,
                GildedSteelSlashEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_BASE);
        gildedBound = true;
        return RankStackEffects.bind();
    }
}
