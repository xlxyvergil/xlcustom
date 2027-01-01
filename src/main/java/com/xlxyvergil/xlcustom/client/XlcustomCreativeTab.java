package com.xlxyvergil.xlcustom.client;

import com.mojang.logging.LogUtils;
import com.xlxyvergil.xlcustom.Xlcustom;
import com.xlxyvergil.xlvlib.client.CreativeTabWeaponMods;
import com.xlxyvergil.xlvlib.registry.LibContent;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModHosts;
// WeaponModHosts lives in the public weapon API package.
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;

/**
 * 创造模式物品栏「xl的通用改装」：只列出定义路径前缀为 {@code xlcustom/} 的普通改装件，
 * 宿主统一使用 XLVLib 的 {@code xlvlib:normal} / {@code xlvlib:special} 物品。
 * 裂罅展示样品、未揭示裂罅及核心材料位于 XLVLib 核心页。
 */
@EventBusSubscriber(modid = Xlcustom.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class XlcustomCreativeTab {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static final int ENTRY_COUNT = 44;

    public static final ResourceLocation TAB_ID = ResourceLocation.fromNamespaceAndPath(Xlcustom.MODID, "melee_tab");

    public static final ResourceKey<CreativeModeTab> TAB_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, TAB_ID);

    private XlcustomCreativeTab() {
    }

    private static ItemStack iconStack() {
        ItemStack icon = WeaponModHosts.create(ResourceLocation.tryParse("xlvlib:xlcustom/gilded_steel_slash"));
        if (!icon.isEmpty()) {
            return icon;
        }
        icon = WeaponModHosts.create(ResourceLocation.tryParse("xlvlib:xlcustom/steel_slash"));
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
                .displayItems((parameters, output) -> CreativeTabWeaponMods.addSorted(output, "xlcustom/",
                        new Item[]{LibContent.NORMAL.get(), LibContent.SPECIAL.get()}))
                .build();
    }
}
