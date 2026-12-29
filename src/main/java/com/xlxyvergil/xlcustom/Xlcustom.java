package com.xlxyvergil.xlcustom;

import com.xlxyvergil.xlvlib.modding.ModdingMetadataResolver;
import com.xlxyvergil.xlvlib.registry.LibContent;
import com.xlxyvergil.xlvlib.riven.RivenHosts;
import com.xlxyvergil.xlvlib.riven.RivenItem;
import com.xlxyvergil.xlvlib.riven.RivenType;
import com.xlxyvergil.xlvlib.weapon.EquipmentAdapters;
import com.xlxyvergil.xlvlib.weapon.WeaponModRules;
import com.xlxyvergil.xlcustom.config.XlcustomConfig;
import com.xlxyvergil.xlcustom.items.MeleeEquipmentAdapter;
import com.xlxyvergil.xlcustom.items.mods.WeaponModRestrictions;
import com.xlxyvergil.xlcustom.melee.GladiatorSetBonus;
import com.xlxyvergil.xlcustom.modding.XlcustomRivenPolarityNbt;
import com.xlxyvergil.xlcustom.registries.XlcustomEffects;
import com.xlxyvergil.xlcustom.registries.XlcustomItems;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

import java.util.Set;

/**
 * XL的通用改装（xlcustom）入口：只做内容侧注册与向 XLVLib 0.5.1 扩展点登记规则/裂罅宿主。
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

        // ① 资格规则：变体 → 武器类型准入（近战 + riven_general；命名空间隔离只认 xlcustom:）
        WeaponModRules.registerNamespacedRestrictionResolver(100, MODID, WeaponModRestrictions::find);

        // ② 数值：不设 EngineSettings provider，走 XLVLib DEFAULTS。

        // ②b 卡槽框架由 XLVLib 构造器统一注册；登记裂罅卡的逐实例极性钩子。
        ModdingMetadataResolver.requireMetadataFor(MODID);
        ModdingMetadataResolver.registerPolarityOverride(stack -> stack.getItem() instanceof RivenItem,
                XlcustomRivenPolarityNbt::read);

        // ③ 裂罅宿主：xlcustom:riven（继承 lib RivenItem），只支持通用型（近战）裂罅。
        RivenHosts.register(ResourceLocation.fromNamespaceAndPath(MODID, "riven"), 100, Set.of(RivenType.GENERAL));
        LibContent.registerHost(() -> XlcustomItems.RIVEN);

        // ④ 标签扩展：读 tag xlcustom:melee_weapons → WeaponKind.melee()
        EquipmentAdapters.register(new MeleeEquipmentAdapter());

        // ⑤ XLCustom 自有状态效果（镀层斩铁等）
        XlcustomEffects.EFFECTS.register(modEventBus);
        // 通用设置阶段绑定属性修饰符模板：先于首次药水效果施加（弓爆头等数据触发直接使用 lib 施加）
        modEventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(XlcustomEffects::bind));

        // ⑥ 内容物品：8 个宿主
        XlcustomItems.ITEMS.register(modEventBus);
    }
}
