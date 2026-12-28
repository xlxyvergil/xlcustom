package com.xlxyvergil.xlcustom.items;

import com.xlxyvergil.xlvlib.compat.maid.MaidCompat;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.OwnerHurtContext;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModItem;
import com.xlxyvergil.xlcustom.config.XlcustomConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;

/**
 * 宿主物品 {@code kikaku_ichijin}（祭品事件卡）。
 *
 * <p>本宿主不声明任何常驻属性，效果全部来自 {@link #onHurt} 钩子：攻击者这一击按
 * 「祭品最大生命 × healthMultiplier」倍乘，然后祭品死亡、受害者周围方块（按配置）被摧毁。</p>
 */
public class KikakuIchijin extends WeaponModItem {

    public KikakuIchijin(Item.Properties properties) {
        super(properties, "kikaku_ichijin");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        tooltip.add(Component.literal(""));

        tooltip.add(Component.translatable("item.xlcustom.kikaku_ichijin.effect")
                .withStyle(ChatFormatting.DARK_PURPLE));

        tooltip.add(Component.literal(""));
    }

    @Override
    protected void onHurt(OwnerHurtContext ctx) {
        LivingEntity victim = ctx.victim();
        if (!(victim.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        LivingEntity attacker = ctx.attacker();
        if (attacker == null) {
            return;
        }

        LivingEntity sacrifice = findSacrifice(attacker, serverLevel);

        float healthMultiplier = XlcustomConfig.KIKAKU_ICHIJIN_HEALTH_MULTIPLIER.get().floatValue();
        float damageMultiplier = sacrifice.getMaxHealth() * healthMultiplier;
        ctx.multiplyAmount(damageMultiplier);

        destroyBlocksAroundVictim(serverLevel, victim);

        sacrifice.die(sacrifice.damageSources().genericKill());
        sacrifice.kill();

        boolean isSelfSacrifice = (sacrifice == attacker);
        if (isSelfSacrifice) {
            serverLevel.getServer().getPlayerList().broadcastSystemMessage(
                    Component.translatable("message.xlcustom.kikaku_ichijin.self_sacrifice", attacker.getName()), false);
        } else {
            Component sacrificeName = MaidCompat.getDisplayName(sacrifice);
            serverLevel.getServer().getPlayerList().broadcastSystemMessage(
                    Component.translatable("message.xlcustom.kikaku_ichijin.sacrifice",
                            attacker.getName(), sacrificeName), false);
        }
    }

    private static LivingEntity findSacrifice(LivingEntity attacker, ServerLevel level) {
        AABB searchBox = attacker.getBoundingBox().inflate(64.0);

        if (MaidCompat.isMaid(attacker)) {
            List<Player> nearbyPlayers = level.getEntitiesOfClass(
                    Player.class, searchBox,
                    player -> player != attacker && player.isAlive());
            if (!nearbyPlayers.isEmpty()) {
                return nearbyPlayers.stream()
                        .min(Comparator.comparingDouble(p -> p.distanceToSqr(attacker)))
                        .get();
            }
            return attacker;
        }

        if (attacker instanceof Player) {
            List<LivingEntity> nearbyMaids = MaidCompat.getMaidsNear(level, searchBox,
                    maid -> maid != attacker && maid.isAlive());
            if (!nearbyMaids.isEmpty()) {
                return nearbyMaids.stream()
                        .min(Comparator.comparingDouble(m -> m.distanceToSqr(attacker)))
                        .get();
            }
            List<Player> nearbyPlayers = level.getEntitiesOfClass(
                    Player.class, searchBox,
                    player -> player != attacker && player.isAlive());
            if (!nearbyPlayers.isEmpty()) {
                return nearbyPlayers.stream()
                        .min(Comparator.comparingDouble(p -> p.distanceToSqr(attacker)))
                        .get();
            }
            return attacker;
        }

        return attacker;
    }

    private static void destroyBlocksAroundVictim(ServerLevel level, LivingEntity victim) {
        BlockPos center = victim.blockPosition();
        int radius = 6;
        double radiusSq = radius * radius;
        boolean destroyUnbreakable = XlcustomConfig.KIKAKU_ICHIJIN_DESTROY_UNBREAKABLE_BLOCKS.get();
        boolean destroyNormal = XlcustomConfig.KIKAKU_ICHIJIN_DESTROY_NORMAL_BLOCKS.get();

        if (!destroyUnbreakable && !destroyNormal) {
            return;
        }

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    if (x * x + y * y + z * z > radiusSq) {
                        continue;
                    }

                    BlockPos pos = center.offset(x, y, z);
                    BlockState blockState = level.getBlockState(pos);

                    if (blockState.isAir()) {
                        continue;
                    }

                    float destroySpeed = blockState.getDestroySpeed(level, pos);
                    boolean isUnbreakable = destroySpeed < 0;

                    if (isUnbreakable && !destroyUnbreakable) {
                        continue;
                    }
                    if (!isUnbreakable && !destroyNormal) {
                        continue;
                    }

                    Block.dropResources(blockState, level, pos, level.getBlockEntity(pos), victim, ItemStack.EMPTY);
                    level.removeBlock(pos, false);
                }
            }
        }
    }
}
