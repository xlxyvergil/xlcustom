package com.xlxyvergil.xlcustom.melee;

import com.xlxyvergil.xlvlib.card.DynamicCardValues;
import com.xlxyvergil.xlvlib.combo.ComboCritBonusApi;
import com.xlxyvergil.xlvlib.combo.ComboGainBonusApi;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.weapon.WeaponModDefinitions;
import com.xlxyvergil.xlvlib.weapon.WeaponModNbt;
import com.xlxyvergil.xlvlib.weapon.WeaponMods;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** XLCustom 连击卡加成：读取卡牌的通用动态值，通过 Lib 扩展点提供连击与暴击加成。 */
public final class ComboCardBonus {
    private static final String CRIT_KEY = "crit_chance_per_multiplier";
    private static final String EXTRA_KEY = "extra_combo_chance";

    private ComboCardBonus() {
    }

    public static void register() {
        ComboCritBonusApi.register(ComboCardBonus::critBonus);
        ComboGainBonusApi.register(ComboCardBonus::gainBonus);
    }

    private static double critBonus(ServerPlayer player, int comboMultiplier) {
        if (player == null || comboMultiplier <= 0) return 0.0;
        double bonus = total(player, CRIT_KEY) * comboMultiplier;
        return Double.isFinite(bonus) && bonus > 0.0 ? bonus : 0.0;
    }

    private static double gainBonus(ServerPlayer player) {
        if (player == null) return 0.0;
        double bonus = total(player, EXTRA_KEY);
        return Double.isFinite(bonus) && bonus > 0.0 ? bonus : 0.0;
    }

    private static double total(ServerPlayer player, String key) {
        double total = 0.0;
        ItemStack weapon = player.getMainHandItem();
        for (var installed : WeaponMods.readInstalled(weapon)) {
            ItemStack card = installed.stack();
            ResourceLocation id = WeaponModNbt.readVariantId(card);
            if (id == null) continue;
            FusionData fusion = FusionData.from(card);
            if (fusion.level() < 0 || fusion.level() > fusion.maxLevel()) continue;
            DynamicCardValues.Result values = DynamicCardValues.resolveFromJson(
                    id, WeaponModDefinitions.source().rawJson(id));
            if (!values.isValid()) continue;
            double value = values.value(key, fusion, 0.0);
            if (Double.isFinite(value) && value > 0.0) total += value;
            if (!Double.isFinite(total)) return 0.0;
        }
        return total;
    }
}
