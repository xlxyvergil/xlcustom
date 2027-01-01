package com.xlxyvergil.xlcustom.card;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.xlxyvergil.xlcustom.registries.RankStackEffects;
import com.xlxyvergil.xlvlib.card.DynamicCardValues;
import com.xlxyvergil.xlvlib.effect.StackEffectDefinitions;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.weapon.WeaponModDefinitions;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.OwnerHurtContext;
import com.xlxyvergil.xlvlib.weapon.api.VariantBehavior;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;

/** Data-backed melee card; the static modifiers remain in the common card host. */
public final class MeleeCardItem implements VariantBehavior {
    private static final Set<String> STACK_TRIGGERS = Set.of("owner_kill", "melee_kill", "owner_hurt", "melee_hurt",
            "on_headshot", "on_gun_kill", "on_headshot_kill");
    private final String id;
    public MeleeCardItem(String id) { this.id = id; }
    private static String fmt(double value) { return BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString(); }
    private static void line(List<Component> out, String key, Object... args) {
        out.add(Component.translatable("tooltip.xlcustom.melee." + key, args).withStyle(ChatFormatting.WHITE));
    }
    private static double number(JsonElement e) {
        if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) return 0;
        double v = e.getAsDouble();
        return Double.isFinite(v) && v >= 0 ? v : 0;
    }
    private static JsonObject object(JsonObject o, String key) {
        return o != null && o.has(key) && o.get(key).isJsonObject() ? o.getAsJsonObject(key) : null;
    }
    private static double field(JsonObject o, String key) { return o == null ? 0 : number(o.get(key)); }
    private static double rankValue(JsonObject o, String key, FusionData fusion) {
        if (o == null || !o.has(key) || !o.get(key).isJsonArray()) return 0;
        JsonArray a = o.getAsJsonArray(key);
        int rank = fusion.level();
        if (rank < 0 || rank > fusion.maxLevel() || a.size() != fusion.maxLevel() + 1) return 0;
        for (JsonElement e : a) if (!e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber() || !Double.isFinite(e.getAsDouble()) || e.getAsDouble() < 0) return 0;
        return number(a.get(rank));
    }
    private static void appendStackLine(List<Component> out, String key, JsonObject raw, FusionData fusion,
                                        String familyEffectId, boolean percent) {
        int rank = fusion.level();
        try {
            StackEffectDefinitions.Definition match = null;
            for (StackEffectDefinitions.Definition candidate
                    : StackEffectDefinitions.parse(raw, fusion.maxLevel(), STACK_TRIGGERS::contains)) {
                if (candidate.effectsByRank().values().stream()
                        .anyMatch(value -> value.startsWith(familyEffectId + "_r"))) {
                    match = candidate;
                    break;
                }
            }
            if (match == null || rank < 0 || rank >= match.effectsByRank().size()) {
                invalidStack(out);
                return;
            }
            Double perLayer = RankStackEffects.perLayerValue(match.effectsByRank().get(rank));
            int seconds = match.durationTicks() / 20;
            if (perLayer == null || perLayer <= 0 || match.durationTicks() % 20 != 0 || seconds <= 0) {
                invalidStack(out);
                return;
            }
            double value = percent ? perLayer * 100.0D : perLayer;
            line(out, key, fmt(value), fmt(seconds), fmt(match.maxStacks()));
        } catch (IllegalArgumentException ex) {
            invalidStack(out);
        }
    }
    private static void invalidStack(List<Component> out) {
        out.add(Component.translatable("tooltip.xlcustom.triggered_effect.invalid").withStyle(ChatFormatting.RED));
    }
    @Override public void onHurt(OwnerHurtContext ctx) {
        if (ctx.amount() <= 0 || !(ctx.attacker() instanceof Player) || !com.xlxyvergil.xlvlib.util.GunTypeChecker.isHoldingMeleeWeapon(ctx.attacker())
                || ctx.event().getSource().getDirectEntity() != ctx.attacker()) return;
        if (!id.equals("healing_return") && !id.equals("melee_elementalist")) return;
        long count = ctx.victim().getActiveEffects().stream().filter(e -> e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL).count();
        if (count == 0) return;
        FusionData fusion = FusionData.from(ctx.modStack());
        if (id.equals("healing_return")) {
            double amount = DynamicCardValues.resolveFromJson(com.xlxyvergil.xlvlib.weapon.WeaponModNbt.readVariantId(ctx.modStack()), WeaponModDefinitions.source().rawJson(com.xlxyvergil.xlvlib.weapon.WeaponModNbt.readVariantId(ctx.modStack()))).value("heal_per_harmful", fusion, 0);
            ctx.attacker().heal((float)(amount * count));
        } else {
            double amount = DynamicCardValues.resolveFromJson(com.xlxyvergil.xlvlib.weapon.WeaponModNbt.readVariantId(ctx.modStack()), WeaponModDefinitions.source().rawJson(com.xlxyvergil.xlvlib.weapon.WeaponModNbt.readVariantId(ctx.modStack()))).value("harmful_damage", fusion, 0);
            ctx.multiplyAmount(1 + amount * count);
        }
    }
    @Override public void appendTooltip(ItemStack stack, @Nullable Level level, List<Component> out, TooltipFlag flag, ItemVariantDefinition def) {
        FusionData fusion = FusionData.from(stack);
        JsonObject raw = WeaponModDefinitions.source().rawJson(def.id());
        JsonObject combo = object(raw, "xlvlib_combo");
        DynamicCardValues.Result dynamic = DynamicCardValues.resolveFromJson(def.id(), raw);
        out.add(Component.literal(""));
        XlcustomStaticModifiers.appendStaticLines(def.id(), fusion, out);
        switch (id) {
            case "quickening", "true_punishment" -> line(out, "extra_combo", fmt(field(combo, "extra_combo_chance") * (fusion.level() + 1) * 100));
            case "blood_rush" -> line(out, "combo_crit", fmt(rankValue(combo, "crit_chance_per_multiplier", fusion) * 100));
            case "galvanized_reflex" -> appendStackLine(out, "kill_combo", raw, fusion, "xlcustom:galvanized_reflex", false);
            case "berserker_fury" -> appendStackLine(out, "kill_speed", raw, fusion, "xlcustom:berserker_fury", true);
            case "healing_return" -> line(out, "heal", fmt(dynamic.value("heal_per_harmful", fusion, 0)));
            case "melee_elementalist" -> line(out, "harmful", fmt(dynamic.value("harmful_damage", fusion, 0) * 100));
            default -> { }
        }
        double setCrit = field(object(raw, "xlcustom_set"), "crit_chance_per_multiplier");
        if (setCrit > 0) line(out, "set_crit", fmt(setCrit * 100));
        if (id.equals("true_punishment") || id.equals("corrupt_charge")) {
            var duration = com.xlxyvergil.xlvlib.attribute.StaticAttributeModifiers.resolveFromJson(def.id(), raw, fusion).find("combo_duration");
            if (duration != null && duration.declaration().operation() == com.xlxyvergil.xlvlib.attribute.StaticAttributeModifiers.Operation.ADD_MULTIPLIED_BASE)
                line(out, "duration_penalty", fmt(-100 * duration.amount()));
        }
        out.add(Component.literal(""));
    }
}
