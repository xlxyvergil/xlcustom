package com.xlxyvergil.xlcustom.items;

import com.xlxyvergil.xlvlib.modding.ModdingMetadata;
import com.xlxyvergil.xlvlib.modding.ModdingMetadataResolver;
import com.xlxyvergil.xlvlib.modding.ModdingPolarity;
import com.xlxyvergil.xlvlib.riven.RivenItem;
import com.xlxyvergil.xlvlib.weapon.api.WeaponRestriction;
import com.xlxyvergil.xlcustom.items.mods.WeaponModRestrictions;
import com.xlxyvergil.xlcustom.modding.XlcustomRivenPolarityNbt;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * xlcustom 自己的裂罅宿主物品 {@code xlcustom:riven}（只发 {@code xlcustom:riven_general} 一个变体）。
 *
 * <p>揭示 / 重 roll / 锁定 / 权重 / 词条生成 / 属性输出等全部引擎实现已在 XLVLib 的
 * {@link RivenItem}（本类直接继承）；武器类型准入由 xlcustom 在入口经 {@code WeaponModRules}
 * 注册的静态表提供（riven_general 归近战限定）。</p>
 *
 * <p>方案 B：继承 RivenItem（其构造器硬编码 8 个裂罅变体白名单），只发 {@code xlcustom:riven_general}
 * 一个 JSON，其余 7 变体因无 JSON 永远 {@code profileOf=null} 惰性禁用；同时保留
 * {@code onRivenRerolled} 极性循环钩子（引擎只在 {@code stack.getItem() instanceof RivenItem} 时调用）。</p>
 */
public class XlcustomRivenItem extends RivenItem {

    public XlcustomRivenItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    protected WeaponRestriction restrictionFor(String variantId) {
        return WeaponModRestrictions.of(variantId);
    }

    @Override
    protected void onRivenRerolled(ItemStack stack, RandomSource random) {
        ModdingPolarity current = XlcustomRivenPolarityNbt.read(stack);
        if (current == null) {
            ModdingMetadata metadata = ModdingMetadataResolver.metadataOf(stack);
            current = metadata == null ? ModdingPolarity.MADURAI : metadata.polarity();
        }
        XlcustomRivenPolarityNbt.write(stack, XlcustomRivenPolarityNbt.rollDifferent(current, random));
    }
}
