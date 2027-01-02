package com.xlxyvergil.xlcustom.client;

import com.mojang.logging.LogUtils;
import com.xlxyvergil.xlcustom.Xlcustom;
import com.xlxyvergil.xlvlib.client.CreativeTabWeaponMods;
import com.xlxyvergil.xlvlib.client.LibCreativeTabs;
import com.xlxyvergil.xlvlib.registry.LibContent;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModHosts;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

import java.util.List;

/**
 * 创造模式物品栏「xl的通用改装」：只列出定义路径前缀为 {@code xlcustom/} 的普通改装件，
 * 宿主统一使用 XLVLib 的 {@code xlvlib:normal} / {@code xlvlib:special} 物品。
 * 裂罅展示样品、未揭示裂罅及核心材料位于 XLVLib 核心页。
 *
 * <p>页本身、页内条目排序与页间相邻位置全部交给 {@link LibCreativeTabs}：
 * 本类只在模组构造期登记「页 id + 标题/图标 + 条目收集器」，不写排序也不写
 * {@code withTabsBefore/withTabsAfter}。</p>
 */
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

    /** 在 {@link Xlcustom} 构造期调用：把本页登记进 XLVLib 的统一创造页表。 */
    public static void register() {
        LibCreativeTabs.register(TAB_ID,
                builder -> builder
                        .title(Component.translatable("itemGroup.xlcustom.tab"))
                        .icon(XlcustomCreativeTab::iconStack),
                XlcustomCreativeTab::entries);
        LOGGER.info("创造模式物品栏已登记到 XLVLib: {} ({} 个条目)", TAB_ID, ENTRY_COUNT);
    }

    private static List<ItemStack> entries() {
        return CreativeTabWeaponMods.cardStacks("xlcustom/",
                new Item[]{LibContent.NORMAL.get(), LibContent.SPECIAL.get()});
    }
}
