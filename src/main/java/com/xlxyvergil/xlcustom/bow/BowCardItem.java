package com.xlxyvergil.xlcustom.bow;

import java.math.BigDecimal;
import java.util.List;
import javax.annotation.Nullable;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public final class BowCardItem extends WeaponModItem {
    private static final int[] ACUITY = {64, 128, 190, 254, 318, 382, 446, 508, 572, 636, 700};
    private static final double[] OFFENSE = {.6, 1, 1.6, 2, 2.6, 3};
    private final String id;
    public BowCardItem(Item.Properties properties, String id) { super(properties, id); this.id = id; }
    private static String fmt(double value) { return BigDecimal.valueOf(value).setScale(1, java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString(); }
    private static void line(List<Component> out, String key, Object... values) {
        out.add(Component.translatable("tooltip.xlcustom.bow." + key, values).withStyle(ChatFormatting.WHITE));
    }
    @Override protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
            List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        int r = Math.max(0, Math.min(FusionData.from(stack).level(), definition.maxLevel()));
        int n = r + 1;
        tooltip.add(Component.literal(""));
        switch (id) {
            case "vigilante_fervor" -> line(tooltip, "draw", 15 * n);
            case "shred" -> { line(tooltip, "draw", 10 * n); line(tooltip, "pierce", fmt(.4 * n)); }
            case "speed_trigger" -> line(tooltip, "draw", 20 * n);
            case "feathered_arrows" -> { line(tooltip, "projectile_speed", 30 * n); line(tooltip, "damage", -10 * n); }
            case "spring_loaded_broadhead" -> line(tooltip, "broadhead", 90 - 12 * r);
            case "vigilante_armaments" -> line(tooltip, "extra_arrows", 20 * n);
            case "vigilante_offense" -> line(tooltip, "pierce", fmt(OFFENSE[Math.min(r, 5)]));
            case "semi_rifle_cannonade" -> { line(tooltip, "damage", 80 * n); line(tooltip, "pierce", fmt(.5 * n)); }
            case "spectral_serration" -> line(tooltip, "spectral", 60 * n);
            case "primary_acuity" -> { int v = ACUITY[Math.min(r, 10)]; line(tooltip, "weakspot_damage", v); line(tooltip, "headshot_crit", v); }
            case "rifle_elementalist" -> { line(tooltip, "harmful", 30 * n); line(tooltip, "pierce", fmt(.2 * n)); }
            case "deft_tempo" -> line(tooltip, "tempo", 5 * n, 2 * n);
            case "target_acquired" -> line(tooltip, "headshot", 20 * n);
            default -> { }
        }
        tooltip.add(Component.literal(""));
    }
}
