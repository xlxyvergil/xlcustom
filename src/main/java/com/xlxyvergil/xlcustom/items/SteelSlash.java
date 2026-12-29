package com.xlxyvergil.xlcustom.items;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.xlxyvergil.xlcustom.card.XlcustomStaticModifiers;
import com.xlxyvergil.xlcustom.config.XlcustomConfig;
import com.xlxyvergil.xlcustom.effect.GildedSteelSlashEffect;
import com.xlxyvergil.xlcustom.registries.XlcustomItems;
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

/**
 * 宿主物品 {@code steel_slash}（三变体：steel_slash / sacrifice_steel / gilded_steel_slash）。
 *
 * <p>{@code sacrifice_steel} 的暴击几率基础值由 JSON {@code xlvlib_attribute_modifiers} 静态提供
 * （key {@code crit_chance}、base 0.2、fusion_rank 缩放）；本类只负责套装运行时缩放
 * （同一武器装有 {@code sacrifice_oppression} 时乘 {@code sacrifice_set.setBonus}）。</p>
 *
 * <p>{@code gilded_steel_slash} 的击杀叠层 Buff 由变体 JSON 的 {@code xlvlib_stack_effects}
 * 经 XLVLib 按 {@code melee_kill} 触发施加，tooltip 从同一份条目读取数值；本类不再手写叠层。</p>
 */
public class SteelSlash extends WeaponModItem {

    private static final String VARIANT_SACRIFICE_STEEL = "sacrifice_steel";
    private static final String VARIANT_GILDED_STEEL_SLASH = "gilded_steel_slash";
    private static final String GILDED_STACK_EFFECT = "xlcustom:gilded_steel_slash";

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
     * per-stack value uses {@code per_rank[rank]} amplifier units, followed by {@code max_stacks} and
     * {@code duration_seconds}. Missing or malformed data renders the shared invalid line instead of throwing.
     */
    private static void appendStackTooltip(ItemVariantDefinition definition, FusionData fusion,
                                           List<Component> tooltip) {
        JsonObject raw = ItemVariantDatapackSource.findRawJson(definition.id());
        JsonObject entry = stackEntry(raw, GILDED_STACK_EFFECT);
        int units = entry == null ? 0 : unitsAt(entry.get("per_rank"), fusion);
        int maxStacks = entry == null ? 0 : positiveInt(entry.get("max_stacks"));
        int seconds = entry == null ? 0 : positiveInt(entry.get("duration_seconds"));
        if (seconds > Integer.MAX_VALUE / 20) seconds = 0;
        if (units <= 0 || maxStacks <= 0 || seconds <= 0) {
            tooltip.add(Component.translatable("tooltip.xlcustom.triggered_effect.invalid")
                    .withStyle(ChatFormatting.RED));
            return;
        }
        double bonus = GildedSteelSlashEffect.DEFAULT_VALUE_PER_LEVEL * units * 100.0D;
        tooltip.add(Component.translatable("item.xlcustom.gilded_steel_slash.effect_kill",
                        String.format("%+.0f", bonus),
                        maxStacks,
                        seconds)
                .withStyle(ChatFormatting.WHITE));
    }

    @Nullable
    private static JsonObject stackEntry(@Nullable JsonObject raw, String effectId) {
        if (raw == null || !raw.has("xlvlib_stack_effects") || !raw.get("xlvlib_stack_effects").isJsonArray()) {
            return null;
        }
        for (JsonElement element : raw.getAsJsonArray("xlvlib_stack_effects")) {
            if (element == null || !element.isJsonObject()) continue;
            JsonObject candidate = element.getAsJsonObject();
            JsonElement effect = candidate.get("effect");
            if (effect != null && effect.isJsonPrimitive() && effect.getAsJsonPrimitive().isString()
                    && effectId.equals(effect.getAsString())) {
                return candidate;
            }
        }
        return null;
    }

    private static int unitsAt(@Nullable JsonElement element, FusionData fusion) {
        if (element == null || !element.isJsonArray()) return 0;
        JsonArray array = element.getAsJsonArray();
        int rank = fusion.level();
        int maxLevel = fusion.maxLevel();
        if (maxLevel < 0 || rank < 0 || rank > maxLevel || array.size() != (long) maxLevel + 1 || rank >= array.size()) {
            return 0;
        }
        for (JsonElement value : array) if (!validNumber(value)) return 0;
        double units = array.get(rank).getAsDouble();
        if (!(units >= 1 && units == Math.floor(units) && units <= 1_000_000)) return 0;
        return (int) units;
    }

    private static int positiveInt(@Nullable JsonElement element) {
        if (!validNumber(element)) return 0;
        double value = element.getAsDouble();
        if (!(value >= 1 && value == Math.floor(value) && value <= Integer.MAX_VALUE)) return 0;
        return (int) value;
    }

    private static boolean validNumber(@Nullable JsonElement value) {
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()
                && Double.isFinite(value.getAsDouble()) && value.getAsDouble() >= 0;
    }
}
