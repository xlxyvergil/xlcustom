package com.xlxyvergil.xlcustom.items;

import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.ModifierContext;
import com.xlxyvergil.xlvlib.weapon.api.ModifierSink;
import com.xlxyvergil.xlvlib.weapon.api.OwnerHurtContext;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModItem;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModProfile;
import com.xlxyvergil.xlcustom.config.XlcustomConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 宿主物品 {@code condition_overload}（近战事件卡）。
 *
 * <p>无安装常驻属性——伤害乘算发生在 {@code LivingHurtEvent} 里
 * （目标每有一种 HARMFUL 效果就乘 {@code 1 + n * perHarmful}）。</p>
 */
public class ConditionOverload extends WeaponModItem {

    public ConditionOverload(Item.Properties properties) {
        super(properties, "condition_overload");
    }

    @Override
    protected void onHurt(OwnerHurtContext ctx) {
        if (!(ctx.attacker() instanceof Player)) {
            return;
        }
        LivingEntity victim = ctx.victim();
        long harmfulCount = victim.getActiveEffects().stream()
                .filter(instance -> instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
                .count();
        if (harmfulCount == 0) {
            return;
        }
        double perHarmful = FusionData.from(ctx.modStack()).getActualValue(XlcustomConfig.CONDITION_OVERLOAD_PER_HARMFUL.get());
        float multiplier = (float) (Math.round((1.0D + harmfulCount * perHarmful) * 10000.0D) / 10000.0D);
        ctx.multiplyAmount(multiplier);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        double perHarmful = FusionData.from(stack).getActualValue(XlcustomConfig.CONDITION_OVERLOAD_PER_HARMFUL.get()) * 100;

        tooltip.add(Component.literal(""));

        tooltip.add(Component.translatable("item.xlcustom.condition_overload.effect",
                        String.format("%+.0f", perHarmful))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }
}
