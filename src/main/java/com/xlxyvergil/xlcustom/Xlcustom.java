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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

import java.util.Set;

/**
 * XL的通用改装（xlcustom）入口：只做内容侧注册与向 TCCLib 0.5.0 扩展点登记规则/裂罅宿主。
 *
 * <p><b>不调用 {@code EngineSettings.setProvider}</b>：走 TCCLib DEFAULTS，与 TCC 共存时共享经济。</p>
 */
@Mod(Xlcustom.MODID)
public class Xlcustom {
    public static final String MODID = "xlcustom";

    public Xlcustom(IEventBus modEventBus, ModContainer modContainer) {
        // COMMON 配置（xlcustom-common.toml）
        XlcustomConfig.register(modContainer);

        // ① 资格规则：变体 → 武器类型准入（近战 + riven_general；命名空间隔离只认 xlcustom:）
        WeaponModRules.registerNamespacedRestrictionResolver(100, MODID, WeaponModRestrictions::find);

        // ② 数值：不设 EngineSettings provider，走 TCCLib DEFAULTS。

        // ②b 卡槽框架由 TCCLib 构造器统一注册；登记裂罅卡的逐实例极性钩子。
        ModdingMetadataResolver.requireMetadataFor(MODID);
        ModdingMetadataResolver.registerPolarityOverride(stack -> stack.getItem() instanceof RivenItem,
                XlcustomRivenPolarityNbt::read);

        // ③ 裂罅宿主：xlcustom:riven（继承 lib RivenItem），只支持通用型（近战）裂罅。
        RivenHosts.register(ResourceLocation.fromNamespaceAndPath(MODID, "riven"), 100, Set.of(RivenType.GENERAL));
        LibContent.registerHost(() -> XlcustomItems.RIVEN);

        // ④ 标签扩展：读 tag xlcustom:melee_weapons → WeaponKind.melee()
        EquipmentAdapters.register(new MeleeEquipmentAdapter());

        // ⑤ 内容物品：8 个宿主
        XlcustomItems.ITEMS.register(modEventBus);
    }
}
