package com.xlxyvergil.xlcustom.registries;

import com.xlxyvergil.xlcustom.Xlcustom;
import com.xlxyvergil.xlvlib.attribute.LibAttributes;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 叠层卡牌的等级专用原生状态效果：每个卡牌等级注册一个独立效果，属性模板直接携带该等级的每层数值。
 * 同一份 {@link #RANKS} 同时驱动注册、属性模板绑定与 tooltip 数值查询，数值只在此处定义一次。
 */
public final class RankStackEffects {
    public static final List<String> FAMILIES = List.of("gilded_steel_slash", "berserker_fury", "galvanized_reflex");

    private static final double[] REFLEX_INITIAL_COMBO = {2D, 4D, 6D, 7D, 9D, 11D, 13D, 15D, 17D, 19D, 20D};

    private record Rank(String path, String attributePath, int color, double perLayer) {
    }

    private static final List<Rank> RANKS = buildRanks();
    private static final Map<String, Double> PER_LAYER = indexPerLayer();
    private static final Map<String, DeferredHolder<MobEffect, MobEffect>> REGISTERED = new LinkedHashMap<>();
    private static boolean bound;

    private RankStackEffects() {
    }

    private static List<Rank> buildRanks() {
        List<Rank> ranks = new ArrayList<>();
        for (int rank = 0; rank <= 10; rank++) {
            ranks.add(new Rank("gilded_steel_slash_r" + rank, "crit_damage", 0xFF8866, 0.025D * (rank + 1)));
        }
        for (int rank = 0; rank <= 5; rank++) {
            ranks.add(new Rank("berserker_fury_r" + rank, "attack_speed", 0xD43A32, 0.05833D * (rank + 1)));
        }
        for (int rank = 0; rank <= 10; rank++) {
            ranks.add(new Rank("galvanized_reflex_r" + rank, "initial_combo", 0xD9A441, REFLEX_INITIAL_COMBO[rank]));
        }
        return List.copyOf(ranks);
    }

    private static Map<String, Double> indexPerLayer() {
        Map<String, Double> values = new LinkedHashMap<>();
        for (Rank rank : RANKS) {
            values.put(Xlcustom.MODID + ":" + rank.path(), rank.perLayer());
        }
        return Map.copyOf(values);
    }

    /** Register effect paths <family>_r<rank> under this content mod's namespace. */
    public static void register(DeferredRegister<MobEffect> effects) {
        for (Rank rank : RANKS) {
            DeferredHolder<MobEffect, MobEffect> registered = effects.register(rank.path(),
                    () -> new MobEffect(MobEffectCategory.BENEFICIAL, rank.color()) {});
            REGISTERED.put(rank.path(), registered);
        }
    }

    /** Per-layer attribute amount of a registered rank effect ID, or null when unknown. */
    public static Double perLayerValue(String effectId) {
        return effectId == null ? null : PER_LAYER.get(effectId);
    }

    /** Bind each registered effect's native per-layer attribute template at common setup. */
    public static synchronized boolean bind() {
        if (bound) {
            return true;
        }
        Attribute critAttribute = BuiltInRegistries.ATTRIBUTE.get(
                ResourceLocation.fromNamespaceAndPath("fusedcritical", "crit_damage"));
        Holder<Attribute> critDamage = critAttribute == null ? null : BuiltInRegistries.ATTRIBUTE.wrapAsHolder(critAttribute);
        Holder<Attribute> attackSpeed = Attributes.ATTACK_SPEED;
        Holder<Attribute> initialCombo = LibAttributes.INITIAL_COMBO;
        if (critDamage == null || attackSpeed == null || initialCombo == null) {
            return false;
        }
        for (Rank rank : RANKS) {
            DeferredHolder<MobEffect, MobEffect> effect = REGISTERED.get(rank.path());
            if (effect == null) {
                return false;
            }
            Holder<Attribute> attribute;
            AttributeModifier.Operation operation;
            if ("crit_damage".equals(rank.attributePath())) {
                attribute = critDamage;
                operation = AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
            } else if ("attack_speed".equals(rank.attributePath())) {
                attribute = attackSpeed;
                operation = AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
            } else {
                attribute = initialCombo;
                operation = AttributeModifier.Operation.ADD_VALUE;
            }
            effect.get().addAttributeModifier(attribute,
                    ResourceLocation.fromNamespaceAndPath(Xlcustom.MODID, rank.path()), rank.perLayer(), operation);
        }
        bound = true;
        return true;
    }
}
