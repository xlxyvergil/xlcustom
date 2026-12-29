package com.xlxyvergil.xlcustom.client;

import com.xlxyvergil.xlvlib.attribute.LibAttributes;
import com.xlxyvergil.xlvlib.client.ItemVariantModelProperties;
import com.xlxyvergil.xlvlib.client.workbench.WeaponModStats;
import com.xlxyvergil.xlcustom.Xlcustom;
import com.xlxyvergil.xlcustom.registries.XlcustomItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * xlcustom 内容侧客户端接线：只给 xlcustom 自己的宿主物品注册 {@code xlcustom:weapon_mod_variant} 模型谓词。
 */
@Mod.EventBusSubscriber(modid = Xlcustom.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class XlcustomClientSetup {

    private XlcustomClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            WeaponModStats.registerFormat(LibAttributes.BOW_PIERCE.get(), WeaponModStats.ValueFormat.FLAT_DECIMAL);
            ItemVariantModelProperties.registerAll(
                    new ResourceLocation(Xlcustom.MODID, "weapon_mod_variant"), XlcustomItems.allItems());
        });
    }
}
