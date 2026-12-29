package com.xlxyvergil.xlcustom.client;

import com.mojang.logging.LogUtils;
import com.xlxyvergil.xlvlib.registry.LibContent;
import com.xlxyvergil.xlvlib.riven.RivenData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantStacks;
import com.xlxyvergil.xlcustom.Xlcustom;
import com.xlxyvergil.xlcustom.registries.XlcustomItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

import java.util.List;

/**
 * 创造模式物品栏「xl的通用改装」。
 *
 * <p>共 8 个宿主物品、12 个变体（10 近战卡 + riven_general + kikaku_ichijin）。</p>
 */
@Mod.EventBusSubscriber(modid = Xlcustom.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class XlcustomCreativeTab {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final java.util.Set<String> WARNED_VARIANTS = java.util.concurrent.ConcurrentHashMap.newKeySet();

    private static volatile boolean SAMPLE_CHECKED;

    /** 展示条目总数（裂罅样品 1 + 未揭秘 1 + 普通 4 + 稀有 1 + 史诗 4 + 镀层 1 + 裂罅 1 = 13）。 */
    public static final int ENTRY_COUNT = 13 + XlcustomItems.MELEE_CARDS.size() + XlcustomItems.BOW_CARDS.size();

    public static final ResourceLocation TAB_ID = new ResourceLocation(Xlcustom.MODID, "melee_tab");

    public static final ResourceKey<CreativeModeTab> TAB_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, TAB_ID);

    private XlcustomCreativeTab() {
    }

    private static ItemStack iconStack() {
        Item host = XlcustomItems.STEEL_SLASH.get();
        ItemStack icon = ItemVariantStacks.of(host, new ResourceLocation(Xlcustom.MODID, "gilded_steel_slash"));
        if (!icon.isEmpty()) {
            return icon;
        }
        icon = ItemVariantStacks.of(host, new ResourceLocation(Xlcustom.MODID, "steel_slash"));
        if (!icon.isEmpty()) {
            return icon;
        }
        return new ItemStack(LibContent.RIVEN_UNIDENTIFIED.get());
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) {
            return;
        }
        event.register(Registries.CREATIVE_MODE_TAB, TAB_ID, XlcustomCreativeTab::create);
        LOGGER.info("创造模式物品栏已注册: {} ({} 个条目)", TAB_ID, ENTRY_COUNT);
    }

    private static CreativeModeTab create() {
        return CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.xlcustom.tab"))
                .icon(XlcustomCreativeTab::iconStack)
                .withTabsBefore(CreativeModeTabs.COMBAT)
                .withTabsAfter(CreativeModeTabs.FOOD_AND_DRINKS)
                .displayItems((parameters, output) -> {
                    // ---- 裂罅 (2)：一条 riven_general 样品 + 未揭秘
                    addRivenSamples(output);

                    // ---- 普通 (4)
                    put(output, XlcustomItems.OPPRESSION_POINT, "oppression_point");
                    put(output, XlcustomItems.SWORD_WIND, "sword_wind");
                    put(output, XlcustomItems.STEEL_SLASH, "steel_slash");
                    put(output, XlcustomItems.DISMEMBERMENT, "dismemberment");

                    // ---- 稀有 (1)
                    put(output, XlcustomItems.CONDITION_OVERLOAD, "condition_overload");

                    // ---- 史诗 (4)
                    put(output, XlcustomItems.OPPRESSION_POINT, "oppression_point_prime");
                    put(output, XlcustomItems.SWORD_WIND, "sword_wind_prime");
                    put(output, XlcustomItems.SACRIFICE_OPPRESSION, "sacrifice_oppression");
                    put(output, XlcustomItems.STEEL_SLASH, "sacrifice_steel");

                    // ---- 镀层 (1)
                    put(output, XlcustomItems.STEEL_SLASH, "gilded_steel_slash");

                    // ---- 裂罅改装件 (1)
                    put(output, XlcustomItems.KIKAKU_ICHIJIN, "kikaku_ichijin");
                    for (var card : XlcustomItems.MELEE_CARDS) put(output, card, card.getId().getPath());
                    for (var card : XlcustomItems.BOW_CARDS) put(output, card, card.getId().getPath());
                })
                .build();
    }

    private static void addRivenSamples(CreativeModeTab.Output output) {
        List<ItemStack> stacks = ItemVariantStacks.build(XlcustomItems.RIVEN.get(), RivenData.SERIES_ID);
        boolean any = false;
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getCount() != 1) {
                stack.setCount(1);
            }
            output.accept(withSampleAffixes(stack));
            any = true;
        }
        if (!any) {
            warnMissingVariantOnce(RivenData.SERIES_ID);
            output.accept(XlcustomItems.RIVEN.get());
        }
        output.accept(LibContent.RIVEN_UNIDENTIFIED.get());
    }

    private static ItemStack withSampleAffixes(ItemStack stack) {
        ItemStack filled = XlcustomRivenCreativeSamples.fill(stack);
        if (!SAMPLE_CHECKED && !filled.isEmpty()) {
            SAMPLE_CHECKED = true;
            RivenData data = RivenData.from(filled);
            LOGGER.debug("创造页裂罅样品自检：词条数={} 布局={} 负面下标={}",
                    data == null ? "解析失败" : String.valueOf(data.affixes().size()),
                    data == null ? "解析失败" : data.layout().id(),
                    data == null ? "解析失败" : String.valueOf(data.layout().negativeIndex()));
        }
        return filled;
    }

    private static void warnMissingVariantOnce(String variantId) {
        if (WARNED_VARIANTS.add(variantId)) {
            LOGGER.warn("创造页跳过变体 {}：本地变体定义里找不到它（检查 data/xlcustom/weapon_mods 是否被打包或数据包删除）", variantId);
        }
    }

    private static void put(CreativeModeTab.Output output, RegistryObject<Item> host, String variantId) {
        ItemStack stack = ItemVariantStacks.of(host.get(), new ResourceLocation(Xlcustom.MODID, variantId));
        if (stack.isEmpty()) {
            warnMissingVariantOnce(variantId);
            return;
        }
        if (stack.getCount() != 1) {
            stack.setCount(1);
        }
        output.accept(stack);
    }
}
