package com.xlxyvergil.xlcustom.card;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.xlxyvergil.xlvlib.card.DynamicCardValues;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDatapackSource;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.OwnerHurtContext;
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

/** Data-backed melee card; the static modifiers remain in the common card host. */
public final class MeleeCardItem extends XlcustomDataCardItem {
    private final String id;
    public MeleeCardItem(Item.Properties props, String id) { super(props, id); this.id = id; }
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
    private static JsonObject stackEffect(JsonObject raw, String effectId) {
        if (raw == null || !raw.has("xlvlib_stack_effects") || !raw.get("xlvlib_stack_effects").isJsonArray()) return null;
        for (JsonElement e : raw.getAsJsonArray("xlvlib_stack_effects")) {
            if (e == null || !e.isJsonObject()) continue;
            JsonObject o = e.getAsJsonObject();
            if (o.has("effect") && o.get("effect").isJsonPrimitive() && effectId.equals(o.get("effect").getAsString())) return o;
        }
        return null;
    }
    @Override protected void onHurt(OwnerHurtContext ctx) {
        if (ctx.amount() <= 0 || !(ctx.attacker() instanceof Player) || !com.xlxyvergil.xlvlib.util.GunTypeChecker.isHoldingMeleeWeapon(ctx.attacker())
                || ctx.event().getSource().getDirectEntity() != ctx.attacker()) return;
        if (!id.equals("healing_return") && !id.equals("melee_elementalist")) return;
        long count = ctx.victim().getActiveEffects().stream().filter(e -> e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL).count();
        if (count == 0) return;
        FusionData fusion = FusionData.from(ctx.modStack());
        if (id.equals("healing_return")) {
            double amount = DynamicCardValues.resolve(com.xlxyvergil.xlvlib.weapon.WeaponModNbt.readVariantId(ctx.modStack())).value("heal_per_harmful", fusion, 0);
            ctx.attacker().heal((float)(amount * count));
        } else {
            double amount = DynamicCardValues.resolve(com.xlxyvergil.xlvlib.weapon.WeaponModNbt.readVariantId(ctx.modStack())).value("harmful_damage", fusion, 0);
            ctx.multiplyAmount(1 + amount * count);
        }
    }
    @Override protected void appendVariantTooltip(ItemStack stack, @Nullable Level level, List<Component> out, TooltipFlag flag, ItemVariantDefinition def) {
        FusionData fusion = FusionData.from(stack);
        JsonObject raw = ItemVariantDatapackSource.findRawJson(def.id());
        JsonObject combo = object(raw, "xlvlib_combo");
        DynamicCardValues.Result dynamic = DynamicCardValues.resolve(def.id());
        out.add(Component.literal(""));
        XlcustomStaticModifiers.appendStaticLines(def.id(), fusion, out);
        switch (id) {
            case "quickening", "true_punishment" -> line(out, "extra_combo", fmt(field(combo, "extra_combo_chance") * (fusion.level() + 1) * 100));
            case "blood_rush" -> line(out, "combo_crit", fmt(rankValue(combo, "crit_chance_per_multiplier", fusion) * 100));
            case "galvanized_reflex" -> { JsonObject kill = stackEffect(raw, "xlcustom:galvanized_reflex"); line(out, "kill_combo", fmt(rankValue(kill, "per_rank", fusion)), fmt(field(kill, "duration_seconds")), fmt(field(kill, "max_stacks"))); }
            case "berserker_fury" -> line(out, "kill_speed", fmt(dynamic.value("kill_attack_speed", fusion, 0) * 100), "10", "2");
            case "healing_return" -> line(out, "heal", fmt(dynamic.value("heal_per_harmful", fusion, 0)));
            case "melee_elementalist" -> line(out, "harmful", fmt(dynamic.value("harmful_damage", fusion, 0) * 100));
            default -> { }
        }
        double setCrit = field(object(raw, "xlcustom_set"), "crit_chance_per_multiplier");
        if (setCrit > 0) line(out, "set_crit", fmt(setCrit * 100));
        if (id.equals("true_punishment") || id.equals("corrupt_charge")) {
            var duration = com.xlxyvergil.xlvlib.attribute.StaticAttributeModifiers.require(def.id(), fusion).find("combo_duration");
            if (duration != null && duration.declaration().operation() == com.xlxyvergil.xlvlib.attribute.StaticAttributeModifiers.Operation.ADD_MULTIPLIED_BASE)
                line(out, "duration_penalty", fmt(-100 * duration.amount()));
        }
        out.add(Component.literal(""));
    }
}
