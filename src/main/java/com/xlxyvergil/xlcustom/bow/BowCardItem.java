package com.xlxyvergil.xlcustom.bow;

import java.math.BigDecimal;
import java.util.List;
import javax.annotation.Nullable;
import com.xlxyvergil.xlvlib.card.DynamicCardValues;
import com.xlxyvergil.xlvlib.effect.TriggeredEffects;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.weapon.WeaponModDefinitions;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.ModifierContext;
import com.xlxyvergil.xlvlib.weapon.api.ModifierSink;
import com.xlxyvergil.xlvlib.weapon.api.VariantBehavior;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModProfile;
import com.xlxyvergil.xlcustom.card.XlcustomStaticModifiers;
import com.xlxyvergil.xlcustom.registries.XlcustomEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public final class BowCardItem implements VariantBehavior {
    private final String id;
    public BowCardItem(String id) { this.id = id; }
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
    /**
     * Data-driven attribute channel: the card's JSON {@code xlvlib_attribute_modifiers} feeds
     * XLVLib's native item attribute modifiers, which drive the workbench attribute panel,
     * vanilla item tooltips and the holder's attributes in main hand. Dynamic values stay in the
     * separate JSON {@code xlvlib_dynamic_values} block and are interpreted by the bow callbacks.
     */
    @Override
    public void collectModifiers(ItemStack self, ItemVariantDefinition def, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        XlcustomStaticModifiers.emit(def.id(), FusionData.from(self), sink);
    }
    @Override public void appendTooltip(ItemStack stack, @Nullable Level level,
            List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        FusionData fusion = FusionData.from(stack);
        ChatFormatting statColor = rarityColor(definition.rarityId().toString());
        DynamicCardValues.Result dyn = DynamicCardValues.resolveFromJson(definition.id(), WeaponModDefinitions.source().rawJson(definition.id()));
        tooltip.add(Component.literal(""));
        // Static attribute rows use XLVLib's attribute-modifier display path (attribute name + JSON display metadata);
        // only non-attribute dynamic lines use card-specific templates below.
        XlcustomStaticModifiers.appendStaticLines(definition.id(), fusion, tooltip);
        switch (id) {
            case "feathered_arrows" -> stat(tooltip, statColor, "damage", fmt(dyn.value("damage_bonus", fusion, 0.0D) * 100.0D));
            case "spring_loaded_broadhead" -> effect(tooltip, "broadhead", fmt(dyn.value("broadhead_distance", fusion, 0.0D)));
            case "vigilante_armaments" -> stat(tooltip, statColor, "extra_arrows", fmt(dyn.value("extra_arrows", fusion, 0.0D) * 100.0D));
            case "semi_rifle_cannonade" -> stat(tooltip, statColor, "damage", fmt(dyn.value("damage_bonus", fusion, 0.0D) * 100.0D));
            case "spectral_serration" -> effect(tooltip, "spectral", fmt(dyn.value("spectral_bonus", fusion, 0.0D) * 100.0D));
            case "primary_acuity" -> { int crit = (int) Math.round(dyn.value("primary_crit_bonus", fusion, 0.0D) * 100.0D); effect(tooltip, "headshot_crit", crit); }
            case "rifle_elementalist" -> effect(tooltip, "harmful", fmt(dyn.value("harmful_bonus", fusion, 0.0D) * 100.0D));
            case "deft_tempo" -> appendDeftTempoTooltip(definition, fusion, tooltip);
            default -> { }
        }
        tooltip.add(Component.literal(""));
    }

    /** Deft Tempo: level and fixed duration both come from the card's triggered-effect definition. */
    private static void appendDeftTempoTooltip(ItemVariantDefinition definition, FusionData fusion, List<Component> tooltip) {
        TriggeredEffects.Parsed parsed = TriggeredEffects.resolve(definition.id());
        if (parsed.status() == TriggeredEffects.Status.INVALID) {
            tooltip.add(Component.translatable("tooltip.xlcustom.triggered_effect.invalid").withStyle(ChatFormatting.RED));
            return;
        }
        for (TriggeredEffects.Definition entry : parsed.definitions()) {
            if (!entry.typeId().equals(BowCardHooks.BOW_HEADSHOT_TRIGGER)
                    || !entry.effectId().toString().equals(BowCardHooks.BOW_DEFT_TEMPO_EFFECT)) continue;
            int level = TriggeredEffects.displayLevel(entry, fusion.level());
            double speedPercent = XlcustomEffects.BOW_TEMPO_SPEED_PER_STEP * level * 100.0D;
            effect(tooltip, "tempo", fmt(speedPercent), fmt(entry.durationSeconds()));
            return;
        }
    }
}
