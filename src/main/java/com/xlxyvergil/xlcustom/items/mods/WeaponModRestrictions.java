package com.xlxyvergil.xlcustom.items.mods;

import com.xlxyvergil.xlvlib.weapon.api.WeaponRestriction;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * xlcustom 内置变体 id → 武器类型准入限制的静态表。
 *
 * <p>只登记 11 条近战变体 + 1 条全通用（kikaku_ichijin）：10 张近战卡 + riven_general 归近战限定，
 * kikaku_ichijin 不设限制（任何主手武器类型）。重复登记在静态初始化时抛 {@link IllegalStateException}。</p>
 */
public final class WeaponModRestrictions {

    private static final Map<String, WeaponRestriction> RESTRICTIONS = new LinkedHashMap<>();
    private static final WeaponRestriction MELEE_RULE = WeaponRestriction.meleeOnly();

    static {
        put(WeaponRestriction.any(), "kikaku_ichijin");
        put(WeaponRestriction.bowOnly(), "vigilante_fervor", "shred", "speed_trigger", "feathered_arrows",
                "spring_loaded_broadhead", "vigilante_armaments", "vigilante_offense", "semi_rifle_cannonade",
                "spectral_serration", "primary_acuity", "rifle_elementalist", "deft_tempo", "target_acquired",
                "weakness_sense", "critical_delay");
        put(MELEE_RULE,
                "condition_overload",
                "dismemberment",
                "oppression_point", "oppression_point_prime",
                "sacrifice_oppression",
                "steel_slash", "sacrifice_steel", "gilded_steel_slash",
                "sword_wind", "sword_wind_prime",
                "riven_general", "quickening",
                "berserker_fury", "amalgam_organ_shatter", "blood_rush", "steel_slash_expert", "body_count",
                "healing_return", "drifting_contact", "fury", "fury_prime", "martial_fury", "true_punishment",
                "dismemberment_expert", "spoiled_strike", "gladiator_might", "gladiator_rush", "gladiator_vice",
                "melee_elementalist", "corrupt_charge", "galvanized_reflex");
    }

    private WeaponModRestrictions() {
    }

    private static void put(WeaponRestriction restriction, String... variantIds) {
        for (String variantId : variantIds) {
            WeaponRestriction previous = RESTRICTIONS.put(variantId, restriction);
            if (previous != null) {
                throw new IllegalStateException("变体武器类型限制重复登记：" + variantId);
            }
        }
    }

    /** 取该变体的武器类型限制；{@code null} 或未登记 id 回退 {@link WeaponRestriction#any()}。 */
    public static WeaponRestriction of(@Nullable String variantId) {
        if (variantId == null) {
            return WeaponRestriction.any();
        }
        WeaponRestriction restriction = RESTRICTIONS.get(variantId);
        return restriction == null ? WeaponRestriction.any() : restriction;
    }

    /** 查登记表：仅登记过的变体返回非 null（供 XLVLib 规则解析器认领自己的变体）。 */
    @Nullable
    public static WeaponRestriction find(@Nullable String variantId) {
        return variantId == null ? null : RESTRICTIONS.get(variantId);
    }
}
