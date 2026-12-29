package com.xlxyvergil.xlcustom.registries;

import com.xlxyvergil.xlvlib.registry.LibRarities;
import com.xlxyvergil.xlcustom.Xlcustom;
import com.xlxyvergil.xlcustom.card.XlcustomDataCardItem;
import com.xlxyvergil.xlcustom.items.ConditionOverload;
import com.xlxyvergil.xlcustom.items.KikakuIchijin;
import com.xlxyvergil.xlcustom.items.SacrificeOppression;
import com.xlxyvergil.xlcustom.items.SteelSlash;
import com.xlxyvergil.xlcustom.items.XlcustomRivenItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * xlcustom 物品注册表：8 个宿主物品（近战改装 + 裂罅宿主）。
 */
public final class XlcustomItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Xlcustom.MODID);

    private static final List<DeferredHolder<Item, Item>> ORDERED = new ArrayList<>();

    private XlcustomItems() {
    }

    private static Item.Properties props() {
        return new Item.Properties().stacksTo(1);
    }

    private static DeferredHolder<Item, Item> register(String id, Supplier<Item> supplier) {
        DeferredHolder<Item, Item> object = ITEMS.register(id, supplier);
        ORDERED.add(object);
        return object;
    }

    public static final DeferredHolder<Item, Item> CONDITION_OVERLOAD = register("condition_overload", () -> new ConditionOverload(props()));
    public static final DeferredHolder<Item, Item> DISMEMBERMENT = register("dismemberment", () -> new XlcustomDataCardItem(props(), "dismemberment"));
    public static final DeferredHolder<Item, Item> OPPRESSION_POINT = register("oppression_point", () -> new XlcustomDataCardItem(props(), "oppression_point", "oppression_point_prime"));
    public static final DeferredHolder<Item, Item> SACRIFICE_OPPRESSION = register("sacrifice_oppression", () -> new SacrificeOppression(props()));
    public static final DeferredHolder<Item, Item> STEEL_SLASH = register("steel_slash", () -> new SteelSlash(props()));
    public static final DeferredHolder<Item, Item> SWORD_WIND = register("sword_wind", () -> new XlcustomDataCardItem(props(), "sword_wind", "sword_wind_prime"));
    public static final DeferredHolder<Item, Item> KIKAKU_ICHIJIN = register("kikaku_ichijin", () -> new KikakuIchijin(props()));

    public static final List<DeferredHolder<Item, Item>> MELEE_CARDS = registerMeleeCards();

    private static List<DeferredHolder<Item, Item>> registerMeleeCards() {
        List<DeferredHolder<Item, Item>> cards = new ArrayList<>();
        for (String id : List.of("quickening",
                "berserker_fury", "amalgam_organ_shatter", "blood_rush", "steel_slash_expert", "body_count",
                "healing_return", "drifting_contact", "fury", "fury_prime", "martial_fury", "true_punishment",
                "dismemberment_expert", "spoiled_strike", "gladiator_might", "gladiator_rush", "gladiator_vice",
                "melee_elementalist", "corrupt_charge", "galvanized_reflex")) {
            cards.add(register(id, () -> new com.xlxyvergil.xlcustom.card.MeleeCardItem(props(), id)));
        }
        return List.copyOf(cards);
    }

    public static final List<DeferredHolder<Item, Item>> BOW_CARDS = registerBowCards();

    private static List<DeferredHolder<Item, Item>> registerBowCards() {
        List<DeferredHolder<Item, Item>> cards = new ArrayList<>();
        for (String id : List.of("vigilante_fervor", "shred", "speed_trigger", "feathered_arrows",
                "spring_loaded_broadhead", "vigilante_armaments", "vigilante_offense", "semi_rifle_cannonade",
                "spectral_serration", "primary_acuity", "rifle_elementalist", "deft_tempo", "target_acquired",
                "weakness_sense", "critical_delay")) {
            cards.add(register(id, () -> new com.xlxyvergil.xlcustom.bow.BowCardItem(props(), id)));
        }
        return List.copyOf(cards);
    }

    public static final DeferredHolder<Item, Item> RIVEN = register("riven",
            () -> new XlcustomRivenItem(new Item.Properties().stacksTo(1).rarity(LibRarities.RIFT)));

    public static List<DeferredHolder<Item, Item>> ordered() {
        return List.copyOf(ORDERED);
    }

    public static Item[] allItems() {
        return ORDERED.stream().map(DeferredHolder::get).toArray(Item[]::new);
    }
}
