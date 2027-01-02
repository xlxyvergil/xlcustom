package com.xlxyvergil.xlcustom;

import com.xlxyvergil.xlcustom.card.XlcustomBehaviors;
import com.xlxyvergil.xlcustom.config.XlcustomConfig;
import com.xlxyvergil.xlcustom.items.MeleeEquipmentAdapter;
import com.xlxyvergil.xlcustom.melee.ComboCardBonus;
import com.xlxyvergil.xlcustom.melee.GladiatorSetBonus;
import com.xlxyvergil.xlcustom.registries.XlcustomEffects;
import com.xlxyvergil.xlvlib.modding.ModdingMetadataResolver;
import com.xlxyvergil.xlvlib.weapon.EquipmentAdapters;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * XLCustom 入口：普通改装件宿主由 XLVLib 的槽组物品提供（xlvlib:normal / xlvlib:special），
 * 本模组只提供普通卡定义数据、按完整定义 ID 注册的行为、武器类型数据与配置。
 *
 * <p><b>不调用 {@code EngineSettings.setProvider}</b>：走 XLVLib DEFAULTS，与 XLCC 共存时共享经济。</p>
 */
@Mod(Xlcustom.MODID)
public class Xlcustom {
    public static final String MODID = "xlcustom";

    public Xlcustom(IEventBus modEventBus, ModContainer modContainer) {
        // COMMON 配置（xlcustom-common.toml）
        XlcustomConfig.register(modContainer);
        com.xlxyvergil.xlcustom.bow.BowCardHooks.register();
        GladiatorSetBonus.register();
        ComboCardBonus.register();

        // 卡牌定义必须携带 xlvlib_modding 元数据
        ModdingMetadataResolver.requireMetadataFor(MODID);

        // 普通卡行为：路径前缀默认行为 + 逐完整定义 ID 的特化行为
        XlcustomBehaviors.register();

        // 标签扩展：读 tag xlcustom:melee_weapons → WeaponKind.melee()
        EquipmentAdapters.register(new MeleeEquipmentAdapter());

        // 创造页：页的注册、页内排序与页间相邻均由 XLVLib 的 LibCreativeTabs 统一接管
        com.xlxyvergil.xlcustom.client.XlcustomCreativeTab.register();

        // XLCustom 自有状态效果（镀层斩铁等）
        XlcustomEffects.EFFECTS.register(modEventBus);
        // 通用设置阶段绑定属性修饰符模板：先于首次药水效果施加（弓爆头等数据触发直接使用 lib 施加）
        modEventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(XlcustomEffects::bind));
    }
}
