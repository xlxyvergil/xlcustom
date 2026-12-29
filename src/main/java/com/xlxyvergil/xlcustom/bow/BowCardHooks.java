package com.xlxyvergil.xlcustom.bow;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import com.xlxyvergil.xlvlib.bow.BowContracts;
import com.xlxyvergil.xlvlib.bow.BowEngine;
import com.xlxyvergil.xlvlib.card.DynamicCardValues;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantNbt;
import com.xlxyvergil.xlvlib.weapon.WeaponMods;
import com.xlxyvergil.xlvlib.weapon.api.InstalledWeaponMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;

/**
 * Resolves this namespace's installed cards from the actual firing weapon.
 * Attribute-backed stats come from the item attribute modifiers (BowCardItem); dynamic values come
 * from each variant JSON's generic {@code xlvlib_dynamic_values} block and are carried in the
 * generic namespaced {@code extras} payload of the snapshot.
 */
public final class BowCardHooks {
    private BowCardHooks() { }

    public static void register() {
        BowEngine.addProvider(BowCardHooks::resolve);
        BowEngine.addDamageModifier(BowCardEffects::onDamage);
        BowEngine.addHitCallback(BowCardEffects::onHit);
        BowEngine.addCritCallback(BowCardEffects::onCrit);
    }

    public static BowContracts.Snapshot resolve(ItemStack weapon, UUID shooter) {
        if (!(weapon.getItem() instanceof BowItem) && !(weapon.getItem() instanceof CrossbowItem)) return null;
        double damage = 0, extra = 0, crit = 0;
        double distance = 0, broadheadMultiplier = 1.0D, spectral = 0, harmful = 0, tempo = 0;
        int tempoTicks = 0;
        boolean broadhead = false, found = false;
        for (InstalledWeaponMod installed : WeaponMods.readInstalled(weapon)) {
            ItemStack card = installed.stack();
            if (!(card.getItem() instanceof BowCardItem)) continue;
            ResourceLocation id = ItemVariantNbt.readVariantId(card);
            if (id == null || !id.getNamespace().equals("xlcustom")) continue;
            found = true;
            FusionData fusion = FusionData.from(card);
            DynamicCardValues.Result values = DynamicCardValues.resolve(id);
            damage += values.value("damage_bonus", fusion, 0.0D);
            extra += values.value("extra_arrows", fusion, 0.0D);
            crit += values.value("primary_crit_bonus", fusion, 0.0D);
            spectral += values.value("spectral_bonus", fusion, 0.0D);
            harmful += values.value("harmful_bonus", fusion, 0.0D);
            double threshold = values.value("broadhead_distance", fusion, 0.0D);
            if (threshold > 0.0D) {
                broadhead = true;
                distance = threshold;
                broadheadMultiplier = values.value("broadhead_multiplier", fusion, 1.8D);
            }
            tempo += values.value("tempo_speed", fusion, 0.0D);
            tempoTicks = Math.max(tempoTicks, (int) Math.round(values.value("tempo_ticks", fusion, 0.0D)));
        }
        if (!found) return null;
        Map<String, Double> extras = new LinkedHashMap<>();
        if (broadhead) {
            extras.put(BowCardEffects.BROADHEAD_DISTANCE, distance);
            extras.put(BowCardEffects.BROADHEAD_MULTIPLIER, broadheadMultiplier);
        }
        if (spectral != 0.0D) extras.put(BowCardEffects.SPECTRAL_BONUS, spectral);
        if (harmful != 0.0D) extras.put(BowCardEffects.HARMFUL_BONUS, harmful);
        if (tempo > 0.0D && tempoTicks > 0) {
            extras.put(BowCardEffects.TEMPO_SPEED, tempo);
            extras.put(BowCardEffects.TEMPO_TICKS, (double) tempoTicks);
        }
        if (crit != 0.0D) extras.put(BowCardEffects.PRIMARY_CRIT_BONUS, crit);
        return new BowContracts.Snapshot(shooter, damage, 0, 0, extra, 0, 0, extras);
    }
}
