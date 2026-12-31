package com.xlxyvergil.xlcustom.melee;

import com.xlxyvergil.xlvlib.combo.ComboCritBonusApi;
import com.xlxyvergil.xlvlib.sets.SetEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * XLCustom 自有角斗士套装效果：每件角斗士卡按近战连击倍率提供 +10% 暴击率。
 *
 * <p>套装成员由 XLVLib 管理：本模组只声明套装归属（{@code xlcustom:gladiator}），
 * {@code data/xlcustom/xlvlib_set_effects/gladiator.json} 列出成员卡与来源槽位
 * （武器侧 {@code xlvlib:main_hand}、战甲侧 {@code xlverswarframe:equipped}）。
 * Lib 在数据加载时按 {@code ModList} 过滤未安装模组的成员；暴击事件触发时通过
 * {@link SetEffects#live} 实时读取件数，本类不再扫描物品 NBT，也不依赖战甲模组存在。</p>
 */
public final class GladiatorSetBonus {
    public static final ResourceLocation SET_ID = new ResourceLocation("xlcustom", "gladiator");
    private static final double CRIT_CHANCE_PER_PIECE = 0.1D;

    private GladiatorSetBonus() { }

    public static void register() {
        SetEffects.registerSet(SET_ID);
        ComboCritBonusApi.register(GladiatorSetBonus::bonus);
    }

    static double bonus(ServerPlayer player, int comboMultiplier) {
        if (player == null || comboMultiplier <= 0) return 0.0;
        int pieces = SetEffects.live(player, SET_ID).count();
        double bonus = pieces * CRIT_CHANCE_PER_PIECE * comboMultiplier;
        return Double.isFinite(bonus) && bonus > 0.0 ? bonus : 0.0;
    }
}
