package com.xlxyvergil.xlcustom.card;

import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.ModifierContext;
import com.xlxyvergil.xlvlib.weapon.api.ModifierSink;
import com.xlxyvergil.xlvlib.weapon.api.VariantBehavior;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** XLCustom 普通卡通用行为（按定义路径前缀回退）；精确完整 ID 注册的行为优先。 */
public final class XlcustomCardBehavior implements VariantBehavior {

    @Override
    public void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                 ModifierContext ctx, ModifierSink sink) {
        XlcustomStaticModifiers.emit(definition.id(), FusionData.from(stack), sink);
    }

    @Override
    public void appendTooltip(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag,
                              ItemVariantDefinition definition) {
        XlcustomStaticModifiers.appendLines(definition.id(), FusionData.from(stack), tooltip);
    }
}
