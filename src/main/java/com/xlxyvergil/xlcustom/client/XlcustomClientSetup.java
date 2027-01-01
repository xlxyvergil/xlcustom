package com.xlxyvergil.xlcustom.client;

import com.xlxyvergil.xlcustom.Xlcustom;
import com.xlxyvergil.xlvlib.attribute.LibAttributes;
import com.xlxyvergil.xlvlib.client.workbench.WeaponModStats;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * XLCustom 客户端接线：仅登记弓穿透属性的面板数值格式。
 * 普通卡与裂罅的动态模型由 XLVLib 统一扫描烘焙，本模组不再注册旧宿主模型谓词。
 */
@EventBusSubscriber(modid = Xlcustom.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class XlcustomClientSetup {

    private XlcustomClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> WeaponModStats.registerFormat(
                LibAttributes.BOW_PIERCE, WeaponModStats.ValueFormat.FLAT_DECIMAL));
    }
}
