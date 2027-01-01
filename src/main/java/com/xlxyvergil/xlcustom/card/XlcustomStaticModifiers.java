package com.xlxyvergil.xlcustom.card;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.logging.LogUtils;
import com.xlxyvergil.xlvlib.attribute.StaticAttributeModifiers;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.util.AttributeHelper;
import com.xlxyvergil.xlvlib.weapon.WeaponModDefinitions;
import com.xlxyvergil.xlvlib.weapon.api.ModifierSink;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModTooltips;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 通用静态修饰符入口：{@link #emit} 直接委托 XLVLib；
 * {@link #appendLines}/{@link #appendStaticLines} 用同一条 XLVLib {@code Result} 渲染 tooltip。
 *
 * <p>{@code xlcustom_static_hints} 非法时整卡 fail-closed：emit 返回 0，tooltip 只出红字。</p>
 */
public final class XlcustomStaticModifiers {

    /** xlcustom 侧可选顶层灰色提示字段，不进 XLVLib 公共 schema。 */
    public static final String HINTS_FIELD = "xlcustom_static_hints";

    private static final Logger LOGGER = LogUtils.getLogger();

    private record Hint(String translate, ChatFormatting color) { }

    private record Hints(boolean absent, boolean valid, @Nullable List<Hint> hints) { }

    private record HintsCacheEntry(WeakReference<JsonObject> raw, Map<ResourceLocation, Hints> variants) { }

    private static final List<HintsCacheEntry> HINTS_CACHE = new ArrayList<>();
    private static final Map<String, Boolean> WARNED = new LinkedHashMap<>(128, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) { return size() > 1024; }
    };

    private XlcustomStaticModifiers() { }

    /** 对迁移变体调用 XLVLib.require，并委托 XLVLib.emit；返回实际输出条数。hints 非法时整卡 fail-closed，返回 0。 */
    public static int emit(ResourceLocation variantId, FusionData fusion, ModifierSink sink) {
        if (!resolveHints(variantId).valid()) {
            return 0;
        }
        return StaticAttributeModifiers.emit(StaticAttributeModifiers.resolveFromJson(variantId, WeaponModDefinitions.source().rawJson(variantId), fusion), sink);
    }

    /**
     * Resolve 静态修饰符并按倍率放大所有 amount 后 emit；{@code multiplier == 1.0} 时等价
     * {@link StaticAttributeModifiers#emit}。JSON 无效时 fail-closed（返回 0）。
     * 用于 sacrifice 套装：基础值在 JSON 静态属性里，套装倍率只做运行时缩放（不改变 key/操作/顺序）。
     */
    public static int emitScaled(ResourceLocation variantId, FusionData fusion, ModifierSink sink, double multiplier) {
        if (!resolveHints(variantId).valid()) {
            return 0;
        }
        StaticAttributeModifiers.Result result = StaticAttributeModifiers.resolveFromJson(variantId, WeaponModDefinitions.source().rawJson(variantId), fusion);
        if (!result.isValid()) {
            return 0;
        }
        if (multiplier == 1.0D) {
            return StaticAttributeModifiers.emit(result, sink);
        }
        List<StaticAttributeModifiers.Resolved> adjusted = new ArrayList<>(result.modifiers().size());
        for (StaticAttributeModifiers.Resolved resolved : result.modifiers()) {
            adjusted.add(new StaticAttributeModifiers.Resolved(resolved.declaration(), resolved.amount() * multiplier));
        }
        return StaticAttributeModifiers.emit(new StaticAttributeModifiers.Result(result.status(), adjusted, result.error()), sink);
    }

    /** 首空行 + [modifier 行（同序，display 驱动）] + [hints 行] + 尾空行；INVALID 时只红字替代 modifier 行。 */
    public static void appendLines(ResourceLocation variantId, FusionData fusion, List<Component> tooltip) {
        tooltip.add(Component.literal(""));
        appendStaticLines(variantId, fusion, tooltip);
        tooltip.add(Component.literal(""));
    }

    /** 仅 modifier 行 + hints 行（无首尾空行），供混合宿主在动态行之间插值。 */
    public static void appendStaticLines(ResourceLocation variantId, FusionData fusion, List<Component> tooltip) {
        StaticAttributeModifiers.Result result = StaticAttributeModifiers.resolveFromJson(variantId, WeaponModDefinitions.source().rawJson(variantId), fusion);
        Hints hints = resolveHints(variantId);

        // 字段省略（ABSENT）按规划等同空数组：合法且无静态属性行，不显示红字。
        if ((result.isValid() || result.isAbsent()) && hints.valid()) {
            for (StaticAttributeModifiers.Resolved resolved : result.modifiers()) {
                StaticAttributeModifiers.Declaration declaration = resolved.declaration();
                StaticAttributeModifiers.Display display = declaration.display();
                if (display == null || display.hidden()) {
                    continue;
                }
                Holder<Attribute> attribute = AttributeHelper.resolveAttribute(declaration.attributeId().toString());
                if (attribute == null) {
                    continue;
                }
                double value = resolved.amount() * display.scale();
                if (display.absolute()) {
                    value = Math.abs(value);
                }
                tooltip.add(WeaponModTooltips.formatModifierTooltip(value, display.format(),
                                Component.translatable(attribute.value().getDescriptionId()))
                        .withStyle(style(display.color())));
            }
        } else {
            tooltip.add(Component.translatable("tooltip.xlcustom.card_data_invalid").withStyle(ChatFormatting.RED));
        }

        if (hints.hints() != null) {
            for (Hint hint : hints.hints()) {
                tooltip.add(Component.translatable(hint.translate()).withStyle(hint.color()));
            }
        }
    }

    private static ChatFormatting style(@Nullable StaticAttributeModifiers.Color color) {
        if (color == null) {
            return ChatFormatting.WHITE;
        }
        return switch (color) {
            case GOLD -> ChatFormatting.GOLD;
            case WHITE -> ChatFormatting.WHITE;
            case GRAY -> ChatFormatting.GRAY;
            case BLUE -> ChatFormatting.BLUE;
            case AQUA -> ChatFormatting.AQUA;
            case LIGHT_PURPLE -> ChatFormatting.LIGHT_PURPLE;
            case DARK_PURPLE -> ChatFormatting.DARK_PURPLE;
        };
    }

    private static Hints resolveHints(ResourceLocation variantId) {
        JsonObject raw = WeaponModDefinitions.source().rawJson(variantId);
        if (raw == null || !raw.has(HINTS_FIELD)) {
            return new Hints(true, true, null);
        }
        return cachedHints(raw, variantId);
    }

    private static synchronized Hints cachedHints(JsonObject raw, ResourceLocation variant) {
        HintsCacheEntry found = null;
        for (Iterator<HintsCacheEntry> it = HINTS_CACHE.iterator(); it.hasNext();) {
            HintsCacheEntry entry = it.next();
            JsonObject existing = entry.raw().get();
            if (existing == null) {
                it.remove();
            } else if (existing == raw) {
                found = entry;
            }
        }
        if (found == null) {
            found = new HintsCacheEntry(new WeakReference<>(raw), new HashMap<>());
            HINTS_CACHE.add(found);
        }
        return found.variants().computeIfAbsent(variant, id -> parseHints(id, raw));
    }

    private static Hints parseHints(ResourceLocation variant, JsonObject raw) {
        JsonElement field = raw.get(HINTS_FIELD);
        if (!field.isJsonArray()) {
            return invalid(variant, "xlcustom_static_hints must be an array");
        }
        try {
            JsonArray array = field.getAsJsonArray();
            List<Hint> hints = new ArrayList<>(array.size());
            for (int i = 0; i < array.size(); i++) {
                JsonElement entry = array.get(i);
                if (!entry.isJsonObject()) {
                    throw new IllegalArgumentException("hint " + i + " must be an object");
                }
                JsonObject obj = entry.getAsJsonObject();
                if (obj.size() != 2 || !obj.has("translate") || !obj.has("color")) {
                    throw new IllegalArgumentException("hint " + i + " must have exactly translate and color");
                }
                String translate = string(obj, "translate");
                if (translate.isEmpty()) {
                    throw new IllegalArgumentException("hint " + i + " translate must be non-empty");
                }
                hints.add(new Hint(translate, hintColor(string(obj, "color"))));
            }
            return new Hints(false, true, List.copyOf(hints));
        } catch (IllegalArgumentException ex) {
            return invalid(variant, ex.getMessage());
        }
    }

    private static Hints invalid(ResourceLocation variant, String reason) {
        warn("hints " + variant + " " + reason, "Invalid {} for variant {}: {}", HINTS_FIELD, variant, reason);
        return new Hints(false, false, null);
    }

    private static synchronized void warn(String key, String message, Object... args) {
        if (WARNED.putIfAbsent(key, Boolean.TRUE) == null) {
            LOGGER.warn(message, args);
        }
    }

    private static ChatFormatting hintColor(String name) {
        return switch (name) {
            case "gold" -> ChatFormatting.GOLD;
            case "white" -> ChatFormatting.WHITE;
            case "gray" -> ChatFormatting.GRAY;
            case "blue" -> ChatFormatting.BLUE;
            case "aqua" -> ChatFormatting.AQUA;
            case "light_purple" -> ChatFormatting.LIGHT_PURPLE;
            case "dark_purple" -> ChatFormatting.DARK_PURPLE;
            default -> throw new IllegalArgumentException("invalid hint color: " + name);
        };
    }

    private static String string(JsonObject obj, String name) {
        JsonElement value = obj.get(name);
        if (!(value instanceof JsonPrimitive primitive) || !primitive.isString()) {
            throw new IllegalArgumentException(name + " must be a string");
        }
        return primitive.getAsString();
    }
}
