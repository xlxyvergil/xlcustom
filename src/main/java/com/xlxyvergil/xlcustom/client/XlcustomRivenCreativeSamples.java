package com.xlxyvergil.xlcustom.client;

import com.xlxyvergil.xlvlib.riven.RivenAffix;
import com.xlxyvergil.xlvlib.riven.RivenAffixDef;
import com.xlxyvergil.xlvlib.riven.RivenData;
import com.xlxyvergil.xlvlib.riven.RivenLayout;
import com.xlxyvergil.xlvlib.riven.RivenType;
import com.xlxyvergil.xlvlib.weapon.WeaponModNbt;
import com.xlxyvergil.xlcustom.Xlcustom;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 创造模式标签页里裂罅样品的固定词条表（仅 GENERAL，即近战裂罅）。
 */
final class XlcustomRivenCreativeSamples {

    private record Spec(String id, String attr, double value) {
    }

    private static final String MULTIPLY_BASE = RivenAffixDef.COMPUTE_MULTIPLY_BASE;

    /** 通用池是原版属性，量级 0.005。 */
    private static final List<Spec> GENERAL = List.of(
            new Spec("max_health", "minecraft:max_health", 0.005D),
            new Spec("armor", "minecraft:armor", 0.005D));

    private static final Map<RivenType, List<Spec>> TABLE = Map.of(
            RivenType.GENERAL, GENERAL);

    private XlcustomRivenCreativeSamples() {
    }

    static ItemStack fill(ItemStack stack) {
        ResourceLocation variantId = WeaponModNbt.readVariantId(stack);
        if (variantId == null) {
            return stack;
        }
        RivenType type = RivenData.typeOfVariant(variantId);
        if (type == null) {
            return stack;
        }
        List<Spec> specs = TABLE.get(type);
        if (specs == null) {
            return stack;
        }
        List<RivenAffix> affixes = new ArrayList<>(specs.size());
        for (Spec spec : specs) {
            affixes.add(new RivenAffix(spec.id(), spec.attr(), spec.value(), true, MULTIPLY_BASE));
        }
        ResourceLocation poolId = new ResourceLocation(Xlcustom.MODID, type.id());
        new RivenData(type, poolId, RivenLayout.of(affixes.size(), -1), affixes, 0, 0).write(stack);
        return stack;
    }
}
