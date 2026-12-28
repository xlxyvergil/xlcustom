package com.xlxyvergil.xlcustom.items;

import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.ModifierContext;
import com.xlxyvergil.xlvlib.weapon.api.ModifierSink;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModItem;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModProfile;
import com.xlxyvergil.xlcustom.card.XlcustomStaticModifiers;
import com.xlxyvergil.xlcustom.config.XlcustomConfig;
import com.xlxyvergil.xlcustom.registries.XlcustomItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 宿主物品 {@code sacrifice_oppression}（近战套装卡）。
 *
 * <p>近战伤害（{@code ATTACK_DAMAGE}）基础值由 JSON 的 {@code xlvlib_attribute_modifiers} 静态提供
 * （key {@code melee_damage}、base 0.1、fusion_rank 缩放）；本类只负责套装运行时缩放：
 * 同一武器装有 {@code sacrifice_steel} 时把静态 amount 乘 {@code sacrifice_set.setBonus}。</p>
 */
public class SacrificeOppression extends WeaponModItem {

    public SacrificeOppression(Item.Properties properties) {
        super(properties, "sacrifice_oppression");
    }

    private static boolean hasSacrificeSteel(ModifierContext ctx) {
        return ctx.has(XlcustomItems.STEEL_SLASH.get(), "sacrifice_steel");
    }

    private static double setBonusMultiplier() {
        return XlcustomConfig.SACRIFICE_SET_BONUS.get();
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        double multiplier = hasSacrificeSteel(ctx) ? setBonusMultiplier() : 1.0D;
        XlcustomStaticModifiers.emitScaled(definition.id(), FusionData.from(stack), sink, multiplier);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        FusionData fusion = FusionData.from(stack);
        tooltip.add(Component.literal(""));
        XlcustomStaticModifiers.appendStaticLines(definition.id(), fusion, tooltip);
        double setBonus = setBonusMultiplier() - 1.0D;
        tooltip.add(Component.translatable("item.xlcustom.sacrifice_oppression.set_bonus",
                        String.format("%+.0f", setBonus * 100))
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.literal(""));
    }
}
