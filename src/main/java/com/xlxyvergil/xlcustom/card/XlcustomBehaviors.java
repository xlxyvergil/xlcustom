package com.xlxyvergil.xlcustom.card;

import com.xlxyvergil.xlcustom.bow.BowCardItem;
import com.xlxyvergil.xlcustom.items.ConditionOverload;
import com.xlxyvergil.xlcustom.items.KikakuIchijin;
import com.xlxyvergil.xlcustom.items.SacrificeOppression;
import com.xlxyvergil.xlcustom.items.SteelSlash;
import com.xlxyvergil.xlvlib.weapon.WeaponModNbt;
import com.xlxyvergil.xlvlib.weapon.api.InstalledWeaponMod;
import com.xlxyvergil.xlvlib.weapon.api.ModifierContext;
import com.xlxyvergil.xlvlib.weapon.api.VariantBehavior;
import com.xlxyvergil.xlvlib.weapon.api.VariantBehaviors;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModHosts;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** 按完整定义 ID 注册 XLCustom 普通卡行为；定义统一位于 {@code xlvlib:xlcustom/<path>}。 */
public final class XlcustomBehaviors {

    public static final String PREFIX = "xlcustom/";

    private static final String[] MELEE_IDS = {
            "quickening", "berserker_fury", "amalgam_organ_shatter", "blood_rush", "body_count",
            "healing_return", "drifting_contact", "fury", "fury_prime", "martial_fury",
            "true_punishment", "spoiled_strike", "gladiator_might", "gladiator_rush", "gladiator_vice",
            "melee_elementalist", "corrupt_charge", "galvanized_reflex"
    };

    private static final String[] BOW_IDS = {
            "vigilante_fervor", "shred", "speed_trigger", "feathered_arrows", "spring_loaded_broadhead",
            "vigilante_armaments", "vigilante_offense", "semi_rifle_cannonade", "spectral_serration",
            "primary_acuity", "rifle_elementalist", "deft_tempo", "target_acquired", "weakness_sense",
            "critical_delay"
    };

    private XlcustomBehaviors() {
    }

    public static void register() {
        VariantBehaviors.registerDefaultPrefix(PREFIX, new XlcustomCardBehavior());
        registerExact(new ConditionOverload(), "condition_overload");
        registerExact(new SacrificeOppression(), "sacrifice_oppression");
        registerExact(new SteelSlash(), "steel_slash", "sacrifice_steel", "gilded_steel_slash");
        registerExact(new KikakuIchijin(), "kikaku_ichijin");
        for (String id : MELEE_IDS) {
            registerExact(new MeleeCardItem(id), id);
        }
        for (String id : BOW_IDS) {
            registerExact(new BowCardItem(id), id);
        }
    }

    /** 同一把武器上是否安装了指定 xlcustom 定义的普通卡。 */
    public static boolean installed(ModifierContext ctx, String path) {
        if (ctx == null) {
            return false;
        }
        ResourceLocation wanted = fullId(path);
        if (wanted == null) {
            return false;
        }
        for (InstalledWeaponMod entry : ctx.installedOnSameWeapon()) {
            ItemStack stack = entry.stack();
            if (!stack.isEmpty() && stack.getItem() instanceof WeaponModItem
                    && wanted.equals(WeaponModNbt.readVariantId(stack))
                    && WeaponModHosts.matches(stack, WeaponModHosts.header(wanted))) {
                return true;
            }
        }
        return false;
    }

    public static ResourceLocation fullId(String path) {
        return ResourceLocation.tryParse("xlvlib:" + PREFIX + path);
    }

    /** 完整定义 ID → 去掉 {@code xlcustom/} 前缀的裸变体名。 */
    public static String barePath(ResourceLocation definitionId) {
        return definitionId == null ? null : barePath(definitionId.getPath());
    }

    /** 变体 id 的 path 部分 → 去掉 {@code xlcustom/} 前缀的裸变体名。 */
    public static String barePath(String variantPath) {
        if (variantPath == null) {
            return null;
        }
        return variantPath.startsWith(PREFIX) ? variantPath.substring(PREFIX.length()) : variantPath;
    }

    private static void registerExact(VariantBehavior behavior, String... paths) {
        for (String path : paths) {
            ResourceLocation id = fullId(path);
            if (id == null) {
                throw new IllegalStateException("Invalid xlcustom variant path: " + path);
            }
            VariantBehaviors.register(id, behavior);
        }
    }
}
