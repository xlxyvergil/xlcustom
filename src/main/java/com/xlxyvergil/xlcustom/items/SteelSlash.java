package com.xlxyvergil.xlcustom.items;

import com.google.gson.JsonObject;
import com.xlxyvergil.xlcustom.card.XlcustomStaticModifiers;
import com.xlxyvergil.xlcustom.config.XlcustomConfig;
import com.xlxyvergil.xlcustom.registries.RankStackEffects;
import com.xlxyvergil.xlcustom.registries.XlcustomItems;
import com.xlxyvergil.xlvlib.effect.StackEffectDefinitions;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDatapackSource;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.WeaponModNbt;
import com.xlxyvergil.xlvlib.weapon.api.ModifierContext;
import com.xlxyvergil.xlvlib.weapon.api.ModifierSink;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModItem;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModProfile;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Set;

/**
 * 宿主物品 {@code steel_slash}（三变体：steel_slash / sacrifice_steel / gilded_steel_slash）。
 *
 * <p>{@code sacrifice_steel} 的暴击几率基础值由 JSON {@code xlvlib_attribute_modifiers} 静态提供
 * （key {@code crit_chance}、base 0.2、fusion_rank 缩放）；本类只负责套装运行时缩放
 * （同一武器装有 {@code sacrifice_oppression} 时乘 {@code sacrifice_set.setBonus}）。</p>
 *
 * <p>{@code gilded_steel_slash} 的击杀叠层 Buff 由变体 JSON 的 {@code xlvlib_stack_effects}
 * 经 XLVLib 按 {@code melee_kill} 触发施加，tooltip 按当前等级映射到的原生效果读取注册定义数值。</p>
 */
public class SteelSlash extends WeaponModItem {

    private static final String VARIANT_SACRIFICE_STEEL = "sacrifice_steel";
    private static final String VARIANT_GILDED_STEEL_SLASH = "gilded_steel_slash";
    private static final String GILDED_STACK_EFFECT = "xlcustom:gilded_steel_slash";
    private static final Set<String> STACK_TRIGGERS = Set.of("owner_kill", "melee_kill", "owner_hurt", "melee_hurt",
            "on_headshot", "on_gun_kill", "on_headshot_kill");

    public SteelSlash(Item.Properties properties) {
        super(properties, "steel_slash", "sacrifice_steel", "gilded_steel_slash");
    }

    public static boolean isSacrificeSteel(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof SteelSlash)) {
            return false;
        }
        net.minecraft.resources.ResourceLocation id = WeaponModNbt.readVariantId(stack);
        return id != null && VARIANT_SACRIFICE_STEEL.equals(id.getPath());
    }

    private static boolean hasSacrificeOppression(ModifierContext ctx) {
        return ctx.has(XlcustomItems.SACRIFICE_OPPRESSION.get());
    }

    private static double setBonusMultiplier() {
        return XlcustomConfig.SACRIFICE_SET_BONUS.get();
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        if (VARIANT_SACRIFICE_STEEL.equals(variantId)) {
            double multiplier = hasSacrificeOppression(ctx) ? setBonusMultiplier() : 1.0D;
            XlcustomStaticModifiers.emitScaled(definition.id(), FusionData.from(stack), sink, multiplier);
        } else {
            XlcustomStaticModifiers.emit(definition.id(), FusionData.from(stack), sink);
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();
        FusionData fusion = FusionData.from(stack);

        tooltip.add(Component.literal(""));

        if (VARIANT_SACRIFICE_STEEL.equals(variantId)) {
            XlcustomStaticModifiers.appendStaticLines(definition.id(), fusion, tooltip);
            double setBonus = setBonusMultiplier() - 1.0D;
            tooltip.add(Component.translatable("item.xlcustom.sacrifice_steel.set_bonus",
                            String.format("%+.0f", setBonus * 100))
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        } else {
            XlcustomStaticModifiers.appendStaticLines(definition.id(), fusion, tooltip);
            if (VARIANT_GILDED_STEEL_SLASH.equals(variantId)) {
                appendStackTooltip(definition, fusion, tooltip);
            }
        }

        tooltip.add(Component.literal(""));
    }

    /**
     * Renders the gilded kill-stack line from the variant JSON's {@code xlvlib_stack_effects} entry:
     * resolves the mapped native effect id at this fusion rank, reads its per-layer crit-damage amount
     * from the content-owned rank registration, and shows {@code max_stacks} and the fixed duration.
     * Missing, malformed or unmapped data renders the shared invalid line instead of throwing.
     */
    private static void appendStackTooltip(ItemVariantDefinition definition, FusionData fusion,
                                           List<Component> tooltip) {
        JsonObject raw = ItemVariantDatapackSource.findRawJson(definition.id());
        int rank = fusion.level();
        try {
            StackEffectDefinitions.Definition match = null;
            for (StackEffectDefinitions.Definition candidate
                    : StackEffectDefinitions.parse(raw, fusion.maxLevel(), STACK_TRIGGERS::contains)) {
                if (candidate.legacyEffects().contains(GILDED_STACK_EFFECT)
                        || candidate.effectsByRank().containsValue(GILDED_STACK_EFFECT)) {
                    match = candidate;
                    break;
                }
            }
            if (match == null || rank < 0 || rank >= match.effectsByRank().size()) {
                invalid(tooltip);
                return;
            }
            Double perLayer = RankStackEffects.perLayerValue(match.effectsByRank().get(rank));
            int seconds = match.durationTicks() / 20;
            if (perLayer == null || perLayer <= 0 || match.durationTicks() % 20 != 0 || seconds <= 0) {
                invalid(tooltip);
                return;
            }
            double bonus = perLayer * 100.0D;
            tooltip.add(Component.translatable("item.xlcustom.gilded_steel_slash.effect_kill",
                            String.format("%+.0f", bonus),
                            Integer.toString(match.maxStacks()),
                            Integer.toString(seconds))
                    .withStyle(ChatFormatting.WHITE));
        } catch (IllegalArgumentException ex) {
            invalid(tooltip);
        }
    }

    private static void invalid(List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.xlcustom.triggered_effect.invalid")
                .withStyle(ChatFormatting.RED));
    }
}
