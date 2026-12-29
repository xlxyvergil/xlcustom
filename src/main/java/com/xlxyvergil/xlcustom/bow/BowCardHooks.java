package com.xlxyvergil.xlcustom.bow;

import java.util.UUID;
import com.xlxyvergil.xlvlib.bow.BowContracts;
import com.xlxyvergil.xlvlib.bow.BowEngine;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantNbt;
import com.xlxyvergil.xlvlib.weapon.WeaponMods;
import com.xlxyvergil.xlvlib.weapon.api.InstalledWeaponMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;

/** Resolves only this namespace's installed cards from the actual firing weapon. */
public final class BowCardHooks {
    private BowCardHooks() { }
    public static void register() { BowEngine.addProvider(BowCardHooks::resolve); }

    public static BowContracts.Snapshot resolve(ItemStack weapon, UUID shooter) {
        if (!(weapon.getItem() instanceof BowItem) && !(weapon.getItem() instanceof CrossbowItem)) return null;
        double damage = 0, speed = 0, draw = 0, extra = 0, pierce = 0, head = 0, crit = 0;
        double distance = 0, spectral = 0, harmful = 0, tempo = 0;
        int tempoTicks = 0;
        boolean broadhead = false, found = false;
        for (InstalledWeaponMod installed : WeaponMods.readInstalled(weapon)) {
            ItemStack card = installed.stack();
            if (!(card.getItem() instanceof BowCardItem)) continue;
            ResourceLocation id = ItemVariantNbt.readVariantId(card);
            if (id == null || !id.getNamespace().equals("xlcustom")) continue;
            BowCardValues.Contribution c = BowCardValues.of(id.getPath(), FusionData.from(card).level());
            if (c == null) continue;
            found = true;
            damage += c.damage();
            speed += c.projectileSpeed();
            draw += c.drawSpeed();
            extra += c.extraArrows();
            pierce += c.pierce();
            head += c.headshotBonus();
            crit += c.primaryCritBonus();
            if (c.broadhead()) { broadhead = true; distance = c.broadheadDistance(); }
            spectral += c.spectralDamage();
            harmful += c.harmfulDamagePerType();
            tempo += c.tempoSpeed();
            tempoTicks = Math.max(tempoTicks, c.tempoTicks());
        }
        return found ? new BowContracts.Snapshot(shooter, damage, speed, draw, extra, pierce, head, crit,
                broadhead, distance, spectral, harmful, tempo, tempoTicks) : null;
    }
}
