package com.xlxyvergil.xlcustom.melee;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.xlxyvergil.xlvlib.combo.ComboCritBonusApi;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDatapackSource;
import com.xlxyvergil.xlvlib.weapon.WeaponModNbt;
import com.xlxyvergil.xlvlib.weapon.WeaponMods;
import com.xlxyvergil.xlvlib.weapon.api.InstalledWeaponMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import java.util.HashSet;
import java.util.Set;

/**
 * XLCustom 自有角斗士套装效果：每件角斗士卡按近战连击倍率提供 +10% 暴击率。
 * 数据来自卡牌 JSON 顶层 {@code xlcustom_set}，通过 XLVLib 通用暴击扩展点即时加算到本次暴击判定。
 */
public final class GladiatorSetBonus {
    private static final String SET_ID = "gladiator";

    private GladiatorSetBonus() { }

    public static void register() {
        ComboCritBonusApi.register(GladiatorSetBonus::bonus);
    }

    static double bonus(ServerPlayer player, int comboMultiplier) {
        if (comboMultiplier <= 0) return 0.0;
        double perMultiplier = 0.0;
        Set<String> counted = new HashSet<>();
        ItemStack weapon = player.getMainHandItem();
        for (InstalledWeaponMod installed : WeaponMods.readInstalled(weapon)) {
            ItemStack card = installed.stack();
            ResourceLocation variant = WeaponModNbt.readVariantId(card);
            if (variant == null || !counted.add(variant.toString())) continue;
            JsonObject raw = ItemVariantDatapackSource.findRawJson(variant);
            if (raw == null || !raw.has("xlcustom_set") || !raw.get("xlcustom_set").isJsonObject()) continue;
            JsonObject set = raw.getAsJsonObject("xlcustom_set");
            JsonElement id = set.get("id");
            if (id == null || !id.isJsonPrimitive() || !id.getAsJsonPrimitive().isString() || !SET_ID.equals(id.getAsString())) continue;
            JsonElement valueElement = set.get("crit_chance_per_multiplier");
            if (valueElement == null || !valueElement.isJsonPrimitive() || !valueElement.getAsJsonPrimitive().isNumber()) continue;
            double value = valueElement.getAsDouble();
            if (Double.isFinite(value) && value > 0.0) perMultiplier += value;
        }
        double bonus = perMultiplier * comboMultiplier;
        return Double.isFinite(bonus) && bonus > 0.0 ? bonus : 0.0;
    }
}
