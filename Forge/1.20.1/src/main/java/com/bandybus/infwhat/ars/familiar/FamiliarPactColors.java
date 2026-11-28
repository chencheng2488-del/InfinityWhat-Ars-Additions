package com.bandybus.infwhat.ars.familiar;

import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;

/**
 * Colour variants that Ars Nouveau familiars actually support.
 *
 * <p>These are the same strings the corresponding creatures accept from dyes; an unsupported
 * string would silently fall back to a default texture, so the GUI and the server share this
 * whitelist.
 */
public final class FamiliarPactColors {

    private static final Map<ResourceLocation, List<String>> COLORS = Map.of(
            id("starbuncle"), List.of(
                    "white", "orange", "magenta", "light_blue", "yellow", "lime",
                    "pink", "gray", "light_gray", "cyan", "purple", "blue",
                    "brown", "green", "red", "black"),
            id("bookwyrm"), List.of("purple", "green", "blue", "black", "red", "white"),
            id("drygmy"), List.of("brown", "cyan", "orange"),
            id("wixie"), List.of("white", "green", "blue", "black", "red"),
            id("whirlisprig"), List.of("summer", "autumn", "spring", "winter")
    );

    private FamiliarPactColors() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.tryBuild("ars_nouveau", "familiar_" + path);
    }

    public static List<String> colorsFor(ResourceLocation familiarId) {
        return COLORS.getOrDefault(familiarId, List.of());
    }

    public static boolean supports(ResourceLocation familiarId) {
        return COLORS.containsKey(familiarId);
    }

    public static boolean allows(ResourceLocation familiarId, String color) {
        return color == null || color.isEmpty() || colorsFor(familiarId).contains(color);
    }

    public static int swatchColor(String color) {
        return switch (color) {
            case "summer" -> 0xFF5A9E2F;
            case "autumn" -> 0xFFC96A1E;
            case "spring" -> 0xFFE0D24A;
            case "winter" -> 0xFFDFEAF2;
            default -> {
                var dye = net.minecraft.world.item.DyeColor.byName(color, null);
                yield dye == null ? 0xFF888888 : 0xFF000000 | dye.getTextColor();
            }
        };
    }
}
