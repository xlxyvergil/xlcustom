package com.xlxyvergil.xlcustom.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * 本 mod 的 COMMON 配置（文件名 {@code xlcustom-common.toml}）。
 *
 * <p>只包含 7 个近战动态参数键，默认值与 XLCC 迁移前一致。
 * sacrifice 套装的基础属性值（sacrifice_oppression.meleeDamage / sacrifice_steel.critChance）
 * 已迁进各自 JSON 的 {@code xlvlib_attribute_modifiers}，这里只保留 {@code sacrifice_set.setBonus}
 * 这一个套装运行时缩放参数。融合/裂罅经济不复制（走 XLVLib DEFAULTS）。</p>
 */
public final class XlcustomConfig {

    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.DoubleValue CONDITION_OVERLOAD_PER_HARMFUL;

    public static final ForgeConfigSpec.DoubleValue KIKAKU_ICHIJIN_HEALTH_MULTIPLIER;
    public static final ForgeConfigSpec.BooleanValue KIKAKU_ICHIJIN_DESTROY_UNBREAKABLE_BLOCKS;
    public static final ForgeConfigSpec.BooleanValue KIKAKU_ICHIJIN_DESTROY_NORMAL_BLOCKS;

    public static final ForgeConfigSpec.IntValue GILDED_STEEL_SLASH_DURATION;
    public static final ForgeConfigSpec.IntValue GILDED_STEEL_SLASH_MAX_STACKS;

    public static final ForgeConfigSpec.DoubleValue SACRIFICE_SET_BONUS;

    static {
        final ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("ConditionOverload 家族：目标每有一种负面效果就乘算一次伤害（LivingHurtEvent 内计算，宿主无常驻属性）。");
        builder.push("condition_overload");
        CONDITION_OVERLOAD_PER_HARMFUL = builder
                .comment("每负面效果种数增伤比例 (Rank 0: 0.133 = +13.3%)")
                .defineInRange("perHarmful", 0.133D, -1.0D, 100.0D);
        builder.pop();

        builder.comment("KikakuIchijin：命中时献祭一名同伴换取本次伤害倍率，并摧毁受害者周围方块。");
        builder.push("kikaku_ichijin");
        KIKAKU_ICHIJIN_HEALTH_MULTIPLIER = builder
                .comment("祭品最大生命值转化为伤害的倍率 (默认: 0.2 = 20%)")
                .defineInRange("healthMultiplier", 0.2D, 0.2D, 1.0D);
        KIKAKU_ICHIJIN_DESTROY_UNBREAKABLE_BLOCKS = builder
                .comment("是否摧毁不可破坏方块（硬度 < 0）")
                .define("destroyUnbreakableBlocks", false);
        KIKAKU_ICHIJIN_DESTROY_NORMAL_BLOCKS = builder
                .comment("是否摧毁普通方块")
                .define("destroyNormalBlocks", false);
        builder.pop();

        builder.comment("GildedSteelSlash：镀层斩铁的暴击几率 Buff（每级数值与持续时间走这里）。");
        builder.push("gilded_steel_slash");
        GILDED_STEEL_SLASH_DURATION = builder
                .comment("Buff持续时间(秒) (基础值: 20)")
                .defineInRange("duration", 20, 1, 300);
        GILDED_STEEL_SLASH_MAX_STACKS = builder
                .comment("最大buff等级 (基础值: 48)")
                .defineInRange("maxStacks", 48, 1, 200);
        builder.pop();

        builder.comment("SacrificeSet：牺牲套装（压迫点 + 斩铁）同时安装的加成倍率（各等级统一生效）。");
        builder.push("sacrifice_set");
        SACRIFICE_SET_BONUS = builder
                .comment("套装加成倍率 (默认: 1.25，所有融合等级统一生效；同时安装时提升 25% 套装内改装件的数值)")
                .defineInRange("setBonus", 1.25D, -1.0D, 100.0D);
        builder.pop();

        SPEC = builder.build();
    }

    private XlcustomConfig() {
    }

    /** 注册 COMMON 配置。必须由主类在构造期调用。 */
    public static void register(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.COMMON, SPEC);
    }
}
