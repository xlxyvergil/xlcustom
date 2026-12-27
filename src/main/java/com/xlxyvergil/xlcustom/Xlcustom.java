package com.xlxyvergil.xlcustom;

import com.xlxyvergil.tcclib.modding.ModdingMetadataResolver;
import com.xlxyvergil.tcclib.registry.LibContent;
import com.xlxyvergil.tcclib.riven.RivenHosts;
import com.xlxyvergil.tcclib.riven.RivenItem;
import com.xlxyvergil.tcclib.riven.RivenType;
import com.xlxyvergil.tcclib.weapon.EquipmentAdapters;
import com.xlxyvergil.tcclib.weapon.WeaponModRules;
import com.xlxyvergil.xlcustom.config.XlcustomConfig;
import com.xlxyvergil.xlcustom.items.MeleeEquipmentAdapter;
import com.xlxyvergil.xlcustom.items.mods.WeaponModRestrictions;
import com.xlxyvergil.xlcustom.modding.XlcustomRivenPolarityNbt;
import com.xlxyvergil.xlcustom.registries.XlcustomItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.util.Set;

/**
 * XL的通用改装（xlcustom）入口：只做内容侧注册与向 TCCLib 0.5.0 扩展点登记规则/裂罅宿主。
 *
 * <p>引擎（改装核心、动态槽组、融合升级、裂罅引擎、泰辛/裂罅工作台、商店）全部在 TCCLib；
 * 本模组只注册 8 个近战宿主物品（含裂罅宿主）与近战数据/配置，通过公共 API 挂入。</p>
 *
 * <p><b>不调用 {@code EngineSettings.setProvider}</b>：该全局单槽若被本模组与 TCC 同时设置会互相覆盖。
 * 本模组走 TCCLib {@code DEFAULTS}（数值与 TCC 默认一致），与 TCC 共存时共享同一经济。</p>
 */
@Mod(Xlcustom.MODID)
public class Xlcustom {
    public static final String MODID = "xlcustom";

    public Xlcustom(FMLJavaModLoadingContext context) {
        // COMMON 配置（xlcustom-common.toml）
        XlcustomConfig.register(context);

        // ① 资格规则：变体 → 武器类型准入（近战 + riven_general；命名空间隔离只认 xlcustom:）
        WeaponModRules.registerNamespacedRestrictionResolver(100, MODID, WeaponModRestrictions::find);

        // ② 数值：不设 EngineSettings provider，走 TCCLib DEFAULTS（见类 javadoc）。

        // ②b 卡槽框架由 TCCLib 构造器统一注册；本模组声明卡牌定义必须携带 tcclib_modding 元数据，
        // 并登记裂罅卡的逐实例极性钩子。
        ModdingMetadataResolver.requireMetadataFor(MODID);
        ModdingMetadataResolver.registerPolarityOverride(stack -> stack.getItem() instanceof RivenItem,
                XlcustomRivenPolarityNbt::read);

        // ③ 裂罅宿主：xlcustom:riven（继承 lib RivenItem），只支持通用型（近战）裂罅。
        RivenHosts.register(new ResourceLocation(MODID, "riven"), 100, Set.of(RivenType.GENERAL));
        LibContent.registerHost(() -> XlcustomItems.RIVEN);

        // ④ 标签扩展：读 tag xlcustom:melee_weapons → WeaponKind.melee()
        EquipmentAdapters.register(new MeleeEquipmentAdapter());

        // ⑤ 内容物品：8 个宿主（4 数据卡宿主 + 3 特殊宿主 + 裂罅宿主）
        XlcustomItems.ITEMS.register(context.getModEventBus());
    }
}
