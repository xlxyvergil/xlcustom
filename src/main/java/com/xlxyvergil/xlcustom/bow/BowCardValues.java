package com.xlxyvergil.xlcustom.bow;

/**
 * Pure, loader-independent per-card rank values for the bow/crossbow cards.
 * Fractions are additive; penetration fractions are summed by the caller and floored once by the engine.
 */
public final class BowCardValues {
    private static final double[] OFFENSE = {0.6, 1.0, 1.6, 2.0, 2.6, 3.0};
    private static final double[] ACUITY = {0.64, 1.28, 1.90, 2.54, 3.18, 3.82, 4.46, 5.08, 5.72, 6.36, 7.00};

    private BowCardValues() { }

    /** One installed card's contribution at its current rank. */
    public record Contribution(double damage, double projectileSpeed, double drawSpeed, double extraArrows,
                               double pierce, double headshotBonus, double primaryCritBonus,
                               boolean broadhead, double broadheadDistance, double spectralDamage,
                               double harmfulDamagePerType, double tempoSpeed, int tempoTicks) { }

    /** Returns null when the path is not one of the thirteen bow cards. */
    public static Contribution of(String path, int rawRank) {
        if (path == null) return null;
        int rank = Math.max(0, rawRank);
        int r5 = Math.min(rank, 5);
        int r3 = Math.min(rank, 3);
        int r10 = Math.min(rank, 10);
        return switch (path) {
            case "vigilante_fervor" -> new Contribution(0, 0, 0.15 * (r5 + 1), 0, 0, 0, 0,
                    false, 0, 0, 0, 0, 0);
            case "shred" -> new Contribution(0, 0, 0.10 * (r5 + 1), 0, 0.4 * (r5 + 1), 0, 0,
                    false, 0, 0, 0, 0, 0);
            case "speed_trigger" -> new Contribution(0, 0, 0.20 * (r5 + 1), 0, 0, 0, 0,
                    false, 0, 0, 0, 0, 0);
            case "feathered_arrows" -> new Contribution(-0.10 * (r3 + 1), 0.30 * (r3 + 1), 0, 0, 0, 0, 0,
                    false, 0, 0, 0, 0, 0);
            case "spring_loaded_broadhead" -> new Contribution(0, 0, 0, 0, 0, 0, 0,
                    true, 90 - 12 * r5, 0, 0, 0, 0);
            case "vigilante_armaments" -> new Contribution(0, 0, 0, 0.20 * (r5 + 1), 0, 0, 0,
                    false, 0, 0, 0, 0, 0);
            case "vigilante_offense" -> new Contribution(0, 0, 0, 0, OFFENSE[r5], 0, 0,
                    false, 0, 0, 0, 0, 0);
            case "semi_rifle_cannonade" -> new Contribution(0.80 * (r5 + 1), 0, 0, 0, 0.5 * (r5 + 1), 0, 0,
                    false, 0, 0, 0, 0, 0);
            case "spectral_serration" -> new Contribution(0, 0, 0, 0, 0, 0, 0,
                    false, 0, 0.60 * (r10 + 1), 0, 0, 0);
            case "primary_acuity" -> new Contribution(0, 0, 0, 0, 0, ACUITY[r10], ACUITY[r10],
                    false, 0, 0, 0, 0, 0);
            case "rifle_elementalist" -> new Contribution(0, 0, 0, 0, 0.2 * (r5 + 1), 0, 0,
                    false, 0, 0, 0.30 * (r5 + 1), 0, 0);
            case "deft_tempo" -> new Contribution(0, 0, 0, 0, 0, 0, 0,
                    false, 0, 0, 0, 0.05 * (r3 + 1), 40 * (r3 + 1));
            case "target_acquired" -> new Contribution(0, 0, 0, 0, 0, 0.20 * (r5 + 1), 0,
                    false, 0, 0, 0, 0, 0);
            default -> null;
        };
    }
}
