package com.xlxyvergil.xlcustom.client;

import com.xlxyvergil.xlcustom.Xlcustom;
import com.xlxyvergil.xlvlib.attribute.LibAttributes;
import com.xlxyvergil.xlvlib.client.workbench.WeaponModStats;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * XLCustom 客户端接线：仅登记弓穿透属性的面板数值格式。
 * 普通卡与裂罅的动态模型由 XLVLib 统一扫描烘焙，本模组不再注册旧宿主模型谓词。
 */
@Mod.EventBusSubscriber(modid = Xlcustom.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class XlcustomClientSetup {

    private XlcustomClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> WeaponModStats.registerFormat(
                LibAttributes.BOW_PIERCE.get(), WeaponModStats.ValueFormat.FLAT_DECIMAL));
    }
}
