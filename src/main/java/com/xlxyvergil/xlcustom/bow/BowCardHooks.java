package com.xlxyvergil.xlcustom.bow;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import com.xlxyvergil.xlvlib.bow.BowContracts;
import com.xlxyvergil.xlvlib.bow.BowEngine;
import com.xlxyvergil.xlvlib.card.DynamicCardValues;
import com.xlxyvergil.xlvlib.effect.TriggeredEffects;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantNbt;
import com.xlxyvergil.xlvlib.weapon.WeaponMods;
import com.xlxyvergil.xlvlib.weapon.WeaponModDefinitions;
import com.xlxyvergil.xlvlib.weapon.api.InstalledWeaponMod;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;

/**
 * Resolves this namespace's installed cards from the actual firing weapon.
 * Attribute-backed stats come from the item attribute modifiers (BowCardItem); dynamic values come
 * from each variant JSON's generic {@code xlvlib_dynamic_values} block and are carried in the
 * generic namespaced {@code extras} payload of the snapshot.
 * Data-driven potion effects use XLVLib's generic {@code xlvlib_triggered_effects}: this mod
 * registers the exclusive {@code xlcustom:bow_headshot} type, and the library's bow engine
 * snapshots matching definitions at shot time and applies them on successful headshot hits.
 */
public final class BowCardHooks {
    /** Exclusive bow/crossbow headshot trigger type registered with XLVLib. */
    public static final String BOW_HEADSHOT_TRIGGER = "xlcustom:bow_headshot";
    /** Registered custom effect used by deft_tempo's triggered definition. */
    public static final String BOW_DEFT_TEMPO_EFFECT = "xlcustom:bow_deft_tempo";

    private static final java.util.Set<String> BOW_CARD_IDS = java.util.Set.of(
            "vigilante_fervor", "shred", "speed_trigger", "feathered_arrows", "spring_loaded_broadhead",
            "vigilante_armaments", "vigilante_offense", "semi_rifle_cannonade", "spectral_serration",
            "primary_acuity", "rifle_elementalist", "deft_tempo", "target_acquired", "weakness_sense",
            "critical_delay");

    private BowCardHooks() { }

    public static void register() {
        TriggeredEffects.registerType(BOW_HEADSHOT_TRIGGER,
                Component.translatable("triggered_effect.xlcustom.bow_headshot"));
        BowEngine.registerHeadshotTriggerType(BOW_HEADSHOT_TRIGGER);
        BowEngine.addProvider(BowCardHooks::resolve);
        BowEngine.addDamageModifier(BowCardEffects::onDamage);
        BowEngine.addCritCallback(BowCardEffects::onCrit);
    }

    public static BowContracts.Snapshot resolve(ItemStack weapon, UUID shooter) {
        if (!(weapon.getItem() instanceof BowItem) && !(weapon.getItem() instanceof CrossbowItem)) return null;
        double damage = 0, extra = 0, crit = 0;
        double distance = 0, broadheadMultiplier = 1.0D, spectral = 0, harmful = 0;
        boolean broadhead = false, found = false;
        for (InstalledWeaponMod installed : WeaponMods.readInstalled(weapon)) {
            ItemStack card = installed.stack();
            ResourceLocation id = ItemVariantNbt.readVariantId(card);
            if (id == null || !id.getNamespace().equals("xlvlib") || !id.getPath().startsWith("xlcustom/")) continue;
            if (!BOW_CARD_IDS.contains(id.getPath().substring("xlcustom/".length()))) continue;
            found = true;
            FusionData fusion = FusionData.from(card);
            DynamicCardValues.Result values = DynamicCardValues.resolveFromJson(id, WeaponModDefinitions.source().rawJson(id));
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
        }
        if (!found) return null;
        Map<String, Double> extras = new LinkedHashMap<>();
        if (broadhead) {
            extras.put(BowCardEffects.BROADHEAD_DISTANCE, distance);
            extras.put(BowCardEffects.BROADHEAD_MULTIPLIER, broadheadMultiplier);
        }
        if (spectral != 0.0D) extras.put(BowCardEffects.SPECTRAL_BONUS, spectral);
        if (harmful != 0.0D) extras.put(BowCardEffects.HARMFUL_BONUS, harmful);
        if (crit != 0.0D) extras.put(BowCardEffects.PRIMARY_CRIT_BONUS, crit);
        return new BowContracts.Snapshot(shooter, damage, 0, 0, extra, 0, 0, extras);
    }
}
