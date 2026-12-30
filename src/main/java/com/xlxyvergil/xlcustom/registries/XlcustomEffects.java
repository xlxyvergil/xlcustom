package com.xlxyvergil.xlcustom.registries;

import com.xlxyvergil.xlcustom.Xlcustom;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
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

    /** 隐藏的灵快节拍移速增益：每层 +5% 移动速度，由 MobEffect amplifier 驱动。 */
    public static final RegistryObject<MobEffect> BOW_DEFT_TEMPO =
            EFFECTS.register("bow_deft_tempo", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0x8EE8A1) {});

    public static final double BOW_TEMPO_SPEED_PER_STEP = 0.05D;
    private static final String BOW_TEMPO_UUID = "70fe306b-82f2-4cb7-91bc-7369d1f9d6e8";

    private static boolean bowBound;

    private XlcustomEffects() {
    }

    /**
     * Binds attribute modifier templates before first application (common setup). The bow tempo
     * template only needs the vanilla movement-speed attribute; rank-stack templates are owned by
     * {@link RankStackEffects}.
     */
    public static synchronized boolean bind() {
        if (!bowBound) {
            BOW_DEFT_TEMPO.get().addAttributeModifier(Attributes.MOVEMENT_SPEED, BOW_TEMPO_UUID,
                    BOW_TEMPO_SPEED_PER_STEP, AttributeModifier.Operation.MULTIPLY_BASE);
            bowBound = true;
        }
        return RankStackEffects.bind();
    }
}
