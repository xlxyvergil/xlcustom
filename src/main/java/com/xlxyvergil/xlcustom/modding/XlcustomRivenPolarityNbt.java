package com.xlxyvergil.xlcustom.modding;

import com.xlxyvergil.xlvlib.modding.ModdingPolarity;
import com.xlxyvergil.xlvlib.util.ItemNbtHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * xlcustom 裂罅卡牌的实例极性覆盖（独立于武器槽位状态与 XLVLib 通用词条数据）。
 *
 * <p>每次成功循环都会从其余常规极性（Madurai/Vazarin/Naramon/Zenurik/Unairu，永不含 Umbra）
 * 中等概率选一个写入本卡根标签 {@value #TAG_KEY}。</p>
 */
public final class XlcustomRivenPolarityNbt {

    /** 裂罅卡根标签中的极性字符串键。 */
    public static final String TAG_KEY = "xlcustom_riven_polarity";

    private XlcustomRivenPolarityNbt() {
    }

    @Nullable
    public static ModdingPolarity read(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        CompoundTag root = ItemNbtHelper.getTag(stack);
        if (!root.contains(TAG_KEY, Tag.TAG_STRING)) {
            return null;
        }
        ModdingPolarity polarity = ModdingPolarity.byId(root.getString(TAG_KEY));
        return polarity != null && polarity.isSelectable() ? polarity : null;
    }

    public static void write(ItemStack stack, ModdingPolarity polarity) {
        if (stack == null || stack.isEmpty()) {
            throw new IllegalArgumentException("cannot write Riven polarity to empty stack");
        }
        if (polarity == null || !polarity.isSelectable()) {
            throw new IllegalArgumentException("Riven polarity must be one of the six selectable polarities");
        }
        ItemNbtHelper.updateTag(stack, root -> root.putString(TAG_KEY, polarity.id()));
    }

    public static ModdingPolarity rollDifferent(@Nullable ModdingPolarity current, RandomSource random) {
        ModdingPolarity base = current != null && current.isSelectable() ? current : ModdingPolarity.MADURAI;
        ModdingPolarity[] choices = new ModdingPolarity[5];
        int count = 0;
        for (ModdingPolarity value : ModdingPolarity.values()) {
            if (value.isSelectable() && value != ModdingPolarity.UMBRA && value != base) {
                choices[count++] = value;
            }
        }
        if (count < 4) {
            throw new IllegalStateException("expected at least four alternative Riven polarities, got " + count);
        }
        return choices[random.nextInt(count)];
    }
}
