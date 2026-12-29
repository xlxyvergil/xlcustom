package com.xlxyvergil.xlcustom.bow;

import java.math.BigDecimal;
import java.util.List;
import javax.annotation.Nullable;
import com.xlxyvergil.xlvlib.attribute.StaticAttributeModifiers;
import com.xlxyvergil.xlvlib.card.DynamicCardValues;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.ModifierContext;
import com.xlxyvergil.xlvlib.weapon.api.ModifierSink;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModItem;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModProfile;
import com.xlxyvergil.xlcustom.card.XlcustomStaticModifiers;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public final class BowCardItem extends WeaponModItem {
    private final String id;
    public BowCardItem(Item.Properties properties, String id) { super(properties, id); this.id = id; }
    private static String fmt(double value) { return BigDecimal.valueOf(value).setScale(1, java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString(); }
    private static ChatFormatting rarityColor(String rarityId) {
        String path = rarityId == null ? "" : (rarityId.indexOf(':') >= 0 ? rarityId.substring(rarityId.indexOf(':') + 1) : rarityId);
        return switch (path) {
            case "common" -> ChatFormatting.BLUE;      // §9
            case "uncommon" -> ChatFormatting.AQUA;    // §b
            case "rare" -> ChatFormatting.GOLD;        // §6
            case "epic", "legendary" -> ChatFormatting.WHITE; // §f
            default -> ChatFormatting.WHITE;
        };
    }
    private static void stat(List<Component> out, ChatFormatting color, String key, Object... values) {
        out.add(Component.translatable("tooltip.xlcustom.bow." + key, values).withStyle(color));
    }
    private static void effect(List<Component> out, String key, Object... values) {
        out.add(Component.translatable("tooltip.xlcustom.bow." + key, values).withStyle(ChatFormatting.WHITE));
    }
    private static double amount(StaticAttributeModifiers.Result result, String key) {
        StaticAttributeModifiers.Resolved resolved = result.find(key);
        return resolved == null ? 0.0D : resolved.amount();
    }
    /**
     * Same data-driven channel as melee stat cards: the card's JSON {@code xlvlib_attribute_modifiers}
     * feeds XLVLib's native item attribute modifiers, which drive the workbench attribute panel,
     * vanilla item tooltips and the holder's attributes in main hand. Dynamic values stay in the
     * separate JSON {@code xlvlib_dynamic_values} block and are interpreted by the bow callbacks.
     */
    @Override
    protected void collectModifiers(ItemStack self, ItemVariantDefinition def, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        XlcustomStaticModifiers.emit(def.id(), FusionData.from(self), sink);
    }
    @Override protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
            List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        FusionData fusion = FusionData.from(stack);
        ChatFormatting statColor = rarityColor(definition.rarityId().toString());
        StaticAttributeModifiers.Result attrs = StaticAttributeModifiers.resolve(definition.id(), fusion);
        DynamicCardValues.Result dyn = DynamicCardValues.resolve(definition.id());
        tooltip.add(Component.literal(""));
        switch (id) {
            case "vigilante_fervor" -> stat(tooltip, statColor, "draw", fmt(amount(attrs, "draw_speed") * 100.0D));
            case "shred" -> { stat(tooltip, statColor, "draw", fmt(amount(attrs, "draw_speed") * 100.0D)); stat(tooltip, statColor, "pierce", fmt(amount(attrs, "pierce"))); }
            case "speed_trigger" -> stat(tooltip, statColor, "draw", fmt(amount(attrs, "draw_speed") * 100.0D));
            case "feathered_arrows" -> { stat(tooltip, statColor, "projectile_speed", fmt(amount(attrs, "projectile_speed") * 100.0D)); stat(tooltip, statColor, "damage", fmt(dyn.value("damage_bonus", fusion, 0.0D) * 100.0D)); }
            case "spring_loaded_broadhead" -> effect(tooltip, "broadhead", fmt(dyn.value("broadhead_distance", fusion, 0.0D)));
            case "vigilante_armaments" -> stat(tooltip, statColor, "extra_arrows", fmt(dyn.value("extra_arrows", fusion, 0.0D) * 100.0D));
            case "vigilante_offense" -> stat(tooltip, statColor, "pierce", fmt(amount(attrs, "pierce")));
            case "semi_rifle_cannonade" -> { stat(tooltip, statColor, "damage", fmt(dyn.value("damage_bonus", fusion, 0.0D) * 100.0D)); stat(tooltip, statColor, "pierce", fmt(amount(attrs, "pierce"))); }
            case "spectral_serration" -> effect(tooltip, "spectral", fmt(dyn.value("spectral_bonus", fusion, 0.0D) * 100.0D));
            case "primary_acuity" -> { int v = (int) Math.round(amount(attrs, "headshot_damage") * 100.0D); int crit = (int) Math.round(dyn.value("primary_crit_bonus", fusion, 0.0D) * 100.0D); stat(tooltip, statColor, "weakspot_damage", v); effect(tooltip, "headshot_crit", crit); }
            case "rifle_elementalist" -> { effect(tooltip, "harmful", fmt(dyn.value("harmful_bonus", fusion, 0.0D) * 100.0D)); stat(tooltip, statColor, "pierce", fmt(amount(attrs, "pierce"))); }
            case "deft_tempo" -> effect(tooltip, "tempo", fmt(dyn.value("tempo_speed", fusion, 0.0D) * 100.0D), fmt(dyn.value("tempo_ticks", fusion, 0.0D) / 20.0D));
            case "target_acquired" -> stat(tooltip, statColor, "headshot", (int) Math.round(amount(attrs, "headshot_damage") * 100.0D));
            default -> { }
        }
        tooltip.add(Component.literal(""));
    }
}
