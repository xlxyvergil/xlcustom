package com.xlxyvergil.xlcustom.client;

import com.xlxyvergil.tcclib.client.ItemVariantModelProperties;
import com.xlxyvergil.xlcustom.Xlcustom;
import com.xlxyvergil.xlcustom.registries.XlcustomItems;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * xlcustom 内容侧客户端接线：只给 xlcustom 自己的宿主物品注册 {@code xlcustom:weapon_mod_variant} 模型谓词。
 */
@EventBusSubscriber(modid = Xlcustom.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class XlcustomClientSetup {

    private XlcustomClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemVariantModelProperties.registerAll(
                ResourceLocation.fromNamespaceAndPath(Xlcustom.MODID, "weapon_mod_variant"), XlcustomItems.allItems()));
    }
}
