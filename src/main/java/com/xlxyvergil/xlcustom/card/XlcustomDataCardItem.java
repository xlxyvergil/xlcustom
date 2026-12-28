package com.xlxyvergil.xlcustom.card;

import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.ModifierContext;
import com.xlxyvergil.xlvlib.weapon.api.ModifierSink;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModItem;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 泛型数据卡：零卡名、零 key、零数值、零颜色、零格式、零 note。
 * display / hidden / 顺序全部来自 {@code xlvlib_attribute_modifiers} JSON。
 */
public class XlcustomDataCardItem extends WeaponModItem {

    public XlcustomDataCardItem(Item.Properties props, String... variantIds) {
        super(props, variantIds);
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition def, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        XlcustomStaticModifiers.emit(def.id(), FusionData.from(stack), sink);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition def) {
        XlcustomStaticModifiers.appendLines(def.id(), FusionData.from(stack), tooltip);
    }
}
