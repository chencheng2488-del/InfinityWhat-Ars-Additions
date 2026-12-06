package com.bandybus.infwhat.ars.config;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Common/server configuration for the Ars Nouveau addition.
 *
 * <p>The source well is deliberately gated: a master switch, an explicit dedicated-server opt-in,
 * a per-tick rate cap and a dimension blacklist. Defaults keep the block useful on a private world
 * while requiring a server administrator to enable it deliberately.
 */
public final class ArsAdditionConfig {

    public static final ForgeConfigSpec SPEC;
    public static final Common COMMON;

    static {
        Pair<Common, ForgeConfigSpec> pair = new ForgeConfigSpec.Builder().configure(Common::new);
        COMMON = pair.getLeft();
        SPEC = pair.getRight();
    }

    public static final class Common {
        public final ForgeConfigSpec.BooleanValue enableSourceWell;
        public final ForgeConfigSpec.BooleanValue allowOnDedicatedServer;
        public final ForgeConfigSpec.IntValue sourcePerTick;
        public final ForgeConfigSpec.IntValue maxSourcePerTick;
        public final ForgeConfigSpec.IntValue radius;
        public final ForgeConfigSpec.BooleanValue enableWireless;
        public final ForgeConfigSpec.IntValue maxPerChannel;
        public final ForgeConfigSpec.IntValue lossPercent;
        public final ForgeConfigSpec.BooleanValue allowCrossDimension;
        public final ForgeConfigSpec.BooleanValue enforceUniqueStrongSource;
        public final ForgeConfigSpec.BooleanValue showAdvancedFilter;
        public final ForgeConfigSpec.IntValue maxEndpoints;
        public final ForgeConfigSpec.IntValue wirelessRate;
        public final ForgeConfigSpec.BooleanValue enableOmniscientSpellbook;
        public final ForgeConfigSpec.BooleanValue consumeOmniscientSpellbook;
        public final ForgeConfigSpec.BooleanValue enableBetterBrazier;
        public final ForgeConfigSpec.BooleanValue betterBrazierOnDedicatedServer;
        public final ForgeConfigSpec.IntValue betterBrazierMaxMultiplier;
        public final ForgeConfigSpec.BooleanValue betterBrazierAllowFreeSource;
        public final ForgeConfigSpec.BooleanValue betterBrazierAllowFreeItems;
        public final ForgeConfigSpec.BooleanValue consumeBrazierUpgrade;
        public final ForgeConfigSpec.BooleanValue enableArcaneAccelerator;
        public final ForgeConfigSpec.BooleanValue arcaneAcceleratorOnDedicatedServer;
        public final ForgeConfigSpec.IntValue arcaneAcceleratorMaxMultiplier;
        public final ForgeConfigSpec.IntValue arcaneAcceleratorRadius;
        public final ForgeConfigSpec.BooleanValue enableManaRing;
        public final ForgeConfigSpec.IntValue manaRingRegen;
        public final ForgeConfigSpec.BooleanValue enableFamiliarPact;
        public final ForgeConfigSpec.BooleanValue consumeFamiliarPact;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> allowedFamiliars;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> dimensionBlacklist;

        private Common(ForgeConfigSpec.Builder builder) {
            builder.comment("Infinity What: Ars Nouveau Additions settings.").push("source_well");
            this.enableSourceWell = builder
                    .comment("Master switch for the Source Well.",
                            "When false the block stays inert, exposes no source and stops filling jars.")
                    .define("enableSourceWell", true);
            this.allowOnDedicatedServer = builder
                    .comment("Allow the Source Well to work on a dedicated server.",
                            "Defaults to false so a server administrator must opt in explicitly.")
                    .define("allowOnDedicatedServer", false);
            this.sourcePerTick = builder
                    .comment("Source regenerated per tick by one Source Well.",
                            "The same budget is the maximum it pushes into nearby source containers.",
                            "The GUI default rate is this value; each block can override it.")
                    .defineInRange("sourcePerTick", 100, 1, 1_000_000);
            this.maxSourcePerTick = builder
                    .comment("Internal buffer capacity of the well.",
                            "Also the hard cap for the per-block GUI rate and the largest amount a",
                            "single Ars machine can pull from the well at once.")
                    .defineInRange("maxSourcePerTick", 10_000, 1, 10_000_000);
            this.radius = builder
                    .comment("Cube radius scanned by the Source Well for source jars.")
                    .defineInRange("radius", 4, 1, 8);
            builder.pop();

            builder.comment("Wireless source endpoints (beacon / anchor / channel linker).")
                    .push("source_wireless");
            this.enableWireless = builder
                    .comment("Master switch for the Source Beacon, Source Anchor and Channel Linker.")
                    .define("enableWireless", true);
            this.showAdvancedFilter = builder
                    .comment("Show the advanced Topolib filter button on source endpoint screens.",
                            "This is a technical/debug entry point; normal players should not need it.",
                            "Default false.")
                    .define("showAdvancedFilter", false);
            this.maxPerChannel = builder
                    .comment("Maximum source a single channel can buffer.",
                            "Beacons stop extracting when the channel is full, so source is never voided.")
                    .defineInRange("maxPerChannel", 10_000, 1, 10_000_000);
            this.lossPercent = builder
                    .comment("Percentage lost on each wireless deposit. 0 keeps every unit.")
                    .defineInRange("lossPercent", 0, 0, 100);
            this.enforceUniqueStrongSource = builder
                .comment("是否强制一个网络最多一个绝对强源（泉）。默认关闭，允许多个。")
                .define("enforceUniqueStrongSource", false);
        this.allowCrossDimension = builder
                    .comment("Allow one channel to link endpoints in different dimensions.")
                    .define("allowCrossDimension", false);
            this.maxEndpoints = builder
                    .comment("Maximum endpoints (beacons + anchors) on one channel.")
                    .defineInRange("maxEndpoints", 32, 2, 256);
            this.wirelessRate = builder
                    .comment("Source transferred per tick by one beacon or anchor.",
                            "The channel buffer capacity is still maxPerChannel.")
                    .defineInRange("transferPerTick", 1_000, 1, 1_000_000);
            builder.pop();

            builder.comment("Omniscient Spellbook").push("spellbook");
            this.enableOmniscientSpellbook = builder
                    .comment("Enable the Omniscient Spellbook.",
                            "When enabled, using the item unlocks every non-starter Ars Nouveau glyph",
                            "for the reader. This is a strong knowledge skip, so it is opt-in.")
                    .define("enableOmniscientSpellbook", false);
            this.consumeOmniscientSpellbook = builder
                    .comment("Consume the book when it unlocks at least one new glyph.")
                    .define("consumeOnUse", true);
            builder.pop();

            builder.comment("Enhanced Ritual Brazier").push("better_brazier");
            this.enableBetterBrazier = builder
                    .comment("Enable the Enhanced Ritual Brazier.",
                            "When disabled the block still behaves like a vanilla brazier: multiplier 1,",
                            "no free source and no free items.")
                    .define("enable", true);
            this.betterBrazierOnDedicatedServer = builder
                    .comment("Allow the Enhanced Ritual Brazier speed-up on a dedicated server.",
                            "Defaults to false so a server administrator must opt in explicitly.")
                    .define("allowOnDedicatedServer", false);
            this.betterBrazierMaxMultiplier = builder
                    .comment("Hard cap for the per-block speed multiplier.",
                            "The GUI and the saved value are clamped to this number.")
                    .defineInRange("maxSpeedMultiplier", 100, 1, 1000);
            this.betterBrazierAllowFreeSource = builder
                    .comment("Allow the per-block 'free source' option.",
                            "When false the option is ignored by the brazier.")
                    .define("allowFreeSource", false);
            this.betterBrazierAllowFreeItems = builder
                    .comment("Allow the per-block 'free items' option.",
                            "Items still have to be offered, but they are not consumed when enabled.")
                    .define("allowFreeItems", false);
            this.consumeBrazierUpgrade = builder
                    .comment("Consume one upgrade item when a vanilla brazier is upgraded in place.")
                    .define("consumeUpgrade", true);
            builder.pop();

            builder.comment("Arcane Accelerator (ritual brazier / enchanting apparatus / imbuement chamber)")
                    .push("arcane_accelerator");
            this.enableArcaneAccelerator = builder
                    .comment("Enable the Arcane Accelerator.")
                    .define("enable", true);
            this.arcaneAcceleratorOnDedicatedServer = builder
                    .comment("Allow the Arcane Accelerator on a dedicated server.",
                            "Defaults to false so a server administrator must opt in explicitly.")
                    .define("allowOnDedicatedServer", false);
            this.arcaneAcceleratorMaxMultiplier = builder
                    .comment("Hard cap for the accelerator multiplier and for the total multiplier",
                            "of a target (enhanced brazier multiplier x accelerator multiplier).")
                    .defineInRange("maxSpeedMultiplier", 20, 1, 1000);
            this.arcaneAcceleratorRadius = builder
                    .comment("Cube radius scanned for ritual braziers, enchanting apparatus and",
                            "imbuement chambers.")
                    .defineInRange("radius", 3, 1, 8);
            builder.pop();

            builder.comment("Mana Ring").push("mana_ring");
            this.enableManaRing = builder
                    .comment("Enable the Mana Ring.",
                            "When enabled and equipped in a Curios ring slot, the ring restores mana",
                            "every tick. This removes the spell mana constraint, so it is opt-in.")
                    .define("enable", false);
            this.manaRingRegen = builder
                    .comment("Mana restored per tick by one Mana Ring.")
                    .defineInRange("regenPerTick", 100, 1, 10000);
            builder.pop();

            builder.comment("Familiar Pact").push("familiar_pact");
            this.enableFamiliarPact = builder
                    .comment("Enable the Familiar Pact.",
                            "Right-click opens a GUI listing every registered Ars familiar.",
                            "Confirming a familiar unlocks it for the player; this is a strong",
                            "progression skip, so it is opt-in.")
                    .define("enable", false);
            this.consumeFamiliarPact = builder
                    .comment("Consume one Familiar Pact when it unlocks a new familiar.")
                    .define("consumeOnUse", true);
            this.allowedFamiliars = builder
                    .comment("Familiar ids allowed by the pact. Empty means all registered familiars.",
                            "Example: [\"ars_nouveau:starbuncle\", \"ars_nouveau:drygmy\"].")
                    .defineList("allowedFamiliars", List.of(),
                            obj -> obj instanceof String s && s.contains(":"));
            builder.pop();

            builder.comment("Dimensions in which the addition must not operate.").push("dimensions");
            this.dimensionBlacklist = builder
                    .comment("Dimension ids, for example \"minecraft:the_nether\".")
                    .defineList("blacklist", List.of(),
                            obj -> obj instanceof String s && s.contains(":"));
            builder.pop();
        }
    }

    public static boolean sourceWellEnabled() {
        return COMMON.enableSourceWell.get();
    }

    public static boolean allowOnDedicatedServer() {
        return COMMON.allowOnDedicatedServer.get();
    }

    public static int sourceWellRate() {
        return Math.min(COMMON.sourcePerTick.get(), COMMON.maxSourcePerTick.get());
    }

    public static int sourceWellMax() {
        return COMMON.maxSourcePerTick.get();
    }

    public static int sourceWellRadius() {
        return COMMON.radius.get();
    }

    public static boolean wirelessEnabled() {
        return COMMON.enableWireless.get();
    }

    /** 是否在节点界面显示 Topolib 高级过滤入口；默认 false。 */
    public static boolean showAdvancedFilter() {
        return COMMON.showAdvancedFilter.get();
    }

    public static int channelCapacity() {
        return COMMON.maxPerChannel.get();
    }

    public static int lossPercent() {
        return COMMON.lossPercent.get();
    }

    public static int applyLoss(int amount) {
        if (amount <= 0) {
            return 0;
        }
        return (int) ((long) amount * (100L - lossPercent()) / 100L);
    }

    public static boolean allowCrossDimension() {
        return COMMON.allowCrossDimension.get();
    }

    public static boolean enforceUniqueStrongSource() {
        return COMMON.enforceUniqueStrongSource.get();
    }

    public static int maxEndpoints() {
        return COMMON.maxEndpoints.get();
    }

    public static int wirelessRate() {
        return COMMON.wirelessRate.get();
    }

    public static boolean omniscientSpellbookEnabled() {
        return COMMON.enableOmniscientSpellbook.get();
    }

    public static boolean consumeOmniscientSpellbook() {
        return COMMON.consumeOmniscientSpellbook.get();
    }

    public static boolean betterBrazierEnabled() {
        return COMMON.enableBetterBrazier.get();
    }

    public static boolean betterBrazierAllowedOnDedicatedServer() {
        return COMMON.betterBrazierOnDedicatedServer.get();
    }

    public static int betterBrazierMaxMultiplier() {
        return Math.max(1, COMMON.betterBrazierMaxMultiplier.get());
    }

    public static boolean betterBrazierAllowFreeSource() {
        return COMMON.betterBrazierAllowFreeSource.get();
    }

    public static boolean betterBrazierAllowFreeItems() {
        return COMMON.betterBrazierAllowFreeItems.get();
    }

    public static boolean consumeBrazierUpgrade() {
        return COMMON.consumeBrazierUpgrade.get();
    }

    public static boolean arcaneAcceleratorEnabled() {
        return COMMON.enableArcaneAccelerator.get();
    }

    public static boolean arcaneAcceleratorAllowedOnDedicatedServer() {
        return COMMON.arcaneAcceleratorOnDedicatedServer.get();
    }

    public static int arcaneAcceleratorMaxMultiplier() {
        return Math.max(1, COMMON.arcaneAcceleratorMaxMultiplier.get());
    }

    public static int arcaneAcceleratorRadius() {
        return COMMON.arcaneAcceleratorRadius.get();
    }

    public static boolean manaRingEnabled() {
        return COMMON.enableManaRing.get();
    }

    public static int manaRingRegen() {
        return COMMON.manaRingRegen.get();
    }

    public static boolean familiarPactEnabled() {
        return COMMON.enableFamiliarPact.get();
    }

    public static boolean consumeFamiliarPact() {
        return COMMON.consumeFamiliarPact.get();
    }

    public static boolean familiarPactAllowed(ResourceLocation familiarId) {
        List<? extends String> allowed = COMMON.allowedFamiliars.get();
        return allowed.isEmpty() || allowed.contains(familiarId.toString());
    }

    /** Runtime gate for the Arcane Accelerator. */
    public static boolean arcaneAcceleratorCanOperate(Level level) {
        if (level.isClientSide || !arcaneAcceleratorEnabled()) {
            return false;
        }
        MinecraftServer server = level.getServer();
        if (server == null) {
            return false;
        }
        if (server.isDedicatedServer() && !arcaneAcceleratorAllowedOnDedicatedServer()) {
            return false;
        }
        return isDimensionAllowed(level.dimension().location());
    }

    /** Runtime gate for the Enhanced Ritual Brazier. */
    public static boolean betterBrazierCanOperate(Level level) {
        if (level.isClientSide || !betterBrazierEnabled()) {
            return false;
        }
        MinecraftServer server = level.getServer();
        if (server == null) {
            return false;
        }
        if (server.isDedicatedServer() && !betterBrazierAllowedOnDedicatedServer()) {
            return false;
        }
        return isDimensionAllowed(level.dimension().location());
    }

    /** Returns false when the dimension id is listed in the blacklist. */
    public static boolean isDimensionAllowed(@Nullable ResourceLocation dimensionId) {
        return dimensionId == null
                || !COMMON.dimensionBlacklist.get().contains(dimensionId.toString());
    }

    /** Central runtime gate for every block in this add-on. */
    public static boolean canOperate(Level level) {
        if (level.isClientSide) {
            return false;
        }
        MinecraftServer server = level.getServer();
        if (server == null) {
            return false;
        }
        if (server.isDedicatedServer() && !allowOnDedicatedServer()) {
            return false;
        }
        return isDimensionAllowed(level.dimension().location());
    }

    public static void register() {
        net.minecraftforge.fml.ModLoadingContext.get()
                .registerConfig(ModConfig.Type.COMMON, SPEC, "infwhat_ars.toml");
    }

    private ArsAdditionConfig() {
    }
}
