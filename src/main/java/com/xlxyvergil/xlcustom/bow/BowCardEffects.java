package com.xlxyvergil.xlcustom.bow;

import com.xlxyvergil.xlvlib.bow.BowContracts;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;

/** Card-specific bow behaviors implemented on top of XLVLib's neutral bow callbacks. */
public final class BowCardEffects {
    public static final String BROADHEAD_DISTANCE = "xlcustom:broadhead_distance";
    public static final String BROADHEAD_MULTIPLIER = "xlcustom:broadhead_multiplier";
    public static final String SPECTRAL_BONUS = "xlcustom:spectral_bonus";
    public static final String HARMFUL_BONUS = "xlcustom:harmful_bonus";
    public static final String TEMPO_SPEED = "xlcustom:tempo_speed";
    public static final String TEMPO_TICKS = "xlcustom:tempo_ticks";
    public static final String PRIMARY_CRIT_BONUS = "xlcustom:primary_crit_bonus";

    private BowCardEffects() { }

    /** Spectral Serration (invisible attacker), Rifle Elementalist (harmful types) and Spring-Loaded Broadhead (distance). */
    public static double onDamage(BowContracts.Snapshot snapshot, BowContracts.Hit hit, AbstractArrow arrow,
                                  LivingEntity shooter, Entity target, double factor) {
        double result = factor;
        double spectral = snapshot.extra(SPECTRAL_BONUS, 0.0D);
        if (shooter != null && spectral > 0.0D && shooter.isInvisible()) result += spectral;
        double harmful = snapshot.extra(HARMFUL_BONUS, 0.0D);
        if (harmful > 0.0D && target instanceof LivingEntity living) {
            long types = living.getActiveEffects().stream()
                    .filter(e -> e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL).count();
            result += harmful * types;
        }
        double broadheadDistance = snapshot.extra(BROADHEAD_DISTANCE, 0.0D);
        double broadheadMultiplier = snapshot.extra(BROADHEAD_MULTIPLIER, 1.8D);
        if (shooter != null && broadheadDistance > 0.0D && shooter.distanceTo(target) >= broadheadDistance) {
            result *= broadheadMultiplier;
        }
        return result;
    }

    /** Deft Tempo: matching headshot grants the snapped movement-speed buff to the actual shooter. */
    public static void onHit(BowContracts.Snapshot snapshot, BowContracts.Hit hit, LivingEntity shooter) {
        if (shooter == null || !hit.headshot() || shooter.level().isClientSide) return;
        double speed = snapshot.extra(TEMPO_SPEED, 0.0D);
        int ticks = (int) Math.round(snapshot.extra(TEMPO_TICKS, 0.0D));
        if (speed > 0.0D && ticks > 0) XlcustomTempo.apply(shooter, speed, ticks);
    }

    /** Primary Acuity: add baseCritChance * snapped bonus on a matching headshot. */
    public static double onCrit(BowContracts.Snapshot snapshot, BowContracts.Hit hit, double baseChance, double currentChance) {
        double bonus = snapshot.extra(PRIMARY_CRIT_BONUS, 0.0D);
        return hit.headshot() && bonus > 0.0D ? currentChance + baseChance * bonus : currentChance;
    }
}
