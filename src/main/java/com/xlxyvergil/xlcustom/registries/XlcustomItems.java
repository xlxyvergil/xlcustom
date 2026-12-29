package com.xlxyvergil.xlcustom.registries;

import com.xlxyvergil.xlvlib.registry.LibRarities;
import com.xlxyvergil.xlcustom.Xlcustom;
import com.xlxyvergil.xlcustom.card.XlcustomDataCardItem;
import com.xlxyvergil.xlcustom.items.ConditionOverload;
import com.xlxyvergil.xlcustom.items.KikakuIchijin;
import com.xlxyvergil.xlcustom.items.SacrificeOppression;
import com.xlxyvergil.xlcustom.items.SteelSlash;
import com.xlxyvergil.xlcustom.items.XlcustomRivenItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * xlcustom 物品注册表：8 个宿主物品（近战改装 + 裂罅宿主）。
 *
 * <p>物品 id 使用「基础变体」的 id，lang 键与贴图保持同名。
 * 每个宿主只保留一个注册项，组内其它变体靠 NBT {@code xlcc_variant} 区分。</p>
 */
public final class XlcustomItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Xlcustom.MODID);

    /** 注册顺序（创造页/客户端谓词注册用），元素与下面的字段一一对应。 */
    private static final List<RegistryObject<Item>> ORDERED = new ArrayList<>();

    private XlcustomItems() {
    }

    private static Item.Properties props() {
        return new Item.Properties().stacksTo(1);
    }

    private static RegistryObject<Item> register(String id, Supplier<Item> supplier) {
        RegistryObject<Item> object = ITEMS.register(id, supplier);
        ORDERED.add(object);
        return object;
    }

    public static final RegistryObject<Item> CONDITION_OVERLOAD = register("condition_overload", () -> new ConditionOverload(props()));
    public static final RegistryObject<Item> DISMEMBERMENT = register("dismemberment", () -> new XlcustomDataCardItem(props(), "dismemberment"));
    public static final RegistryObject<Item> OPPRESSION_POINT = register("oppression_point", () -> new XlcustomDataCardItem(props(), "oppression_point", "oppression_point_prime"));
    public static final RegistryObject<Item> SACRIFICE_OPPRESSION = register("sacrifice_oppression", () -> new SacrificeOppression(props()));
    public static final RegistryObject<Item> STEEL_SLASH = register("steel_slash", () -> new SteelSlash(props()));
    public static final RegistryObject<Item> SWORD_WIND = register("sword_wind", () -> new XlcustomDataCardItem(props(), "sword_wind", "sword_wind_prime"));
    public static final RegistryObject<Item> KIKAKU_ICHIJIN = register("kikaku_ichijin", () -> new KikakuIchijin(props()));

    public static final List<RegistryObject<Item>> MELEE_CARDS = registerMeleeCards();

    private static List<RegistryObject<Item>> registerMeleeCards() {
        List<RegistryObject<Item>> cards = new ArrayList<>();
        for (String id : List.of("quickening",
                "berserker_fury", "amalgam_organ_shatter", "blood_rush", "steel_slash_expert", "body_count",
                "healing_return", "drifting_contact", "fury", "fury_prime", "martial_fury", "true_punishment",
                "dismemberment_expert", "spoiled_strike", "gladiator_might", "gladiator_rush", "gladiator_vice",
                "melee_elementalist", "corrupt_charge", "galvanized_reflex")) {
            cards.add(register(id, () -> new com.xlxyvergil.xlcustom.card.MeleeCardItem(props(), id)));
        }
        return List.copyOf(cards);
    }

    public static final List<RegistryObject<Item>> BOW_CARDS = registerBowCards();

    private static List<RegistryObject<Item>> registerBowCards() {
        List<RegistryObject<Item>> cards = new ArrayList<>();
        for (String id : List.of("vigilante_fervor", "shred", "speed_trigger", "feathered_arrows",
                "spring_loaded_broadhead", "vigilante_armaments", "vigilante_offense", "semi_rifle_cannonade",
                "spectral_serration", "primary_acuity", "rifle_elementalist", "deft_tempo", "target_acquired",
                "weakness_sense", "critical_delay")) {
            cards.add(register(id, () -> new com.xlxyvergil.xlcustom.bow.BowCardItem(props(), id)));
        }
        return List.copyOf(cards);
    }

    /** 已揭示的裂罅宿主（xlcustom:riven，继承 XLVLib 通用 RivenItem；只发 xlcustom:riven_general 一个变体）。 */
    public static final RegistryObject<Item> RIVEN = register("riven",
            () -> new XlcustomRivenItem(new Item.Properties().stacksTo(1).rarity(LibRarities.RIFT)));

    /** 全部宿主物品，按注册顺序。 */
    public static List<RegistryObject<Item>> ordered() {
        return List.copyOf(ORDERED);
    }

    /** 全部宿主物品实例（客户端谓词注册用）。 */
    public static Item[] allItems() {
        return ORDERED.stream().map(RegistryObject::get).toArray(Item[]::new);
    }
}
