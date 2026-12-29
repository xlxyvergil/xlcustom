package com.xlxyvergil.xlcustom.items;

import com.xlxyvergil.xlcustom.effect.GildedSteelSlashEffect;
import com.xlxyvergil.xlcustom.registries.XlcustomEffects;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.WeaponModNbt;
import com.xlxyvergil.xlvlib.weapon.api.ModifierContext;
import com.xlxyvergil.xlvlib.weapon.api.ModifierSink;
import com.xlxyvergil.xlvlib.weapon.api.OwnerKillContext;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModItem;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModProfile;
import com.xlxyvergil.xlcustom.card.XlcustomStaticModifiers;
import com.xlxyvergil.xlcustom.config.XlcustomConfig;
import com.xlxyvergil.xlcustom.registries.XlcustomItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 宿主物品 {@code steel_slash}（三变体：steel_slash / sacrifice_steel / gilded_steel_slash）。
 *
 * <p>{@code sacrifice_steel} 的暴击几率基础值由 JSON {@code xlvlib_attribute_modifiers} 静态提供
 * （key {@code crit_chance}、base 0.2、fusion_rank 缩放）；本类只负责套装运行时缩放
 * （同一武器装有 {@code sacrifice_oppression} 时乘 {@code sacrifice_set.setBonus}）。</p>
 */
public class SteelSlash extends WeaponModItem {

    private static final String VARIANT_SACRIFICE_STEEL = "sacrifice_steel";
    private static final String VARIANT_GILDED_STEEL_SLASH = "gilded_steel_slash";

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
    protected void onLivingDeath(OwnerKillContext ctx) {
        if (!(ctx.attacker() instanceof Player player)) {
            return;
        }
        if (!VARIANT_GILDED_STEEL_SLASH.equals(ctx.profile().variantId())) {
            return;
        }
        if (!XlcustomEffects.bind()) {
            return;
        }
        applyGildedStackingBuff(player, ctx.modStack(), XlcustomEffects.GILDED_STEEL_SLASH,
                XlcustomConfig.GILDED_STEEL_SLASH_DURATION.get(), XlcustomConfig.GILDED_STEEL_SLASH_MAX_STACKS.get());
    }

    private static void applyStackingBuff(Player player, Holder<MobEffect> effect, int durationSeconds,
                                          int maxStackCount, int addAmount) {
        int ticks = durationSeconds * 20;
        MobEffectInstance existing = player.getEffect(effect);
        if (existing != null) {
            int maxAmplifier = maxStackCount * addAmount;
            int newAmplifier = Math.min(existing.getAmplifier() + addAmount, maxAmplifier);
            player.addEffect(new MobEffectInstance(effect, ticks, newAmplifier, false, false, true));
        } else {
            player.addEffect(new MobEffectInstance(effect, ticks, addAmount, false, false, true));
        }
    }

    private static void applyGildedStackingBuff(Player player, ItemStack modStack, Holder<MobEffect> effect,
                                                int durationSeconds, int maxStacks) {
        int level = Math.max(1, FusionData.from(modStack).level());
        int maxLevel = FusionData.from(modStack).maxLevel();
        int maxStackCount = maxLevel > 0 ? maxStacks / maxLevel : maxStacks;
        applyStackingBuff(player, effect, durationSeconds, maxStackCount, level);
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
                double perLevel = GildedSteelSlashEffect.DEFAULT_VALUE_PER_LEVEL * 100;
                double bonus = perLevel * (fusion.level() + 1);
                int maxStacks = maxStacks(fusion);
                tooltip.add(Component.translatable("item.xlcustom.gilded_steel_slash.effect_kill",
                                String.format("%+.0f", bonus),
                                maxStacks,
                                XlcustomConfig.GILDED_STEEL_SLASH_DURATION.get())
                        .withStyle(ChatFormatting.WHITE));
            }
        }

        tooltip.add(Component.literal(""));
    }

    private static int maxStacks(FusionData data) {
        int maxLevel = data.maxLevel();
        int stacks = XlcustomConfig.GILDED_STEEL_SLASH_MAX_STACKS.get();
        return maxLevel > 0 ? stacks / maxLevel : stacks;
    }
}
