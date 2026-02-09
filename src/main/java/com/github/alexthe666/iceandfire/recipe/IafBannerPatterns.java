package com.github.alexthe666.iceandfire.recipe;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BannerPattern;

public class IafBannerPatterns {

    public static final ResourceKey<BannerPattern> PATTERN_FIRE = register("fire");
    public static final ResourceKey<BannerPattern> PATTERN_ICE = register("ice");
    public static final ResourceKey<BannerPattern> PATTERN_LIGHTNING = register("lightning");
    public static final ResourceKey<BannerPattern> PATTERN_FIRE_HEAD = register("fire_head");
    public static final ResourceKey<BannerPattern> PATTERN_ICE_HEAD = register("ice_head");
    public static final ResourceKey<BannerPattern> PATTERN_LIGHTNING_HEAD = register("lightning_head");
    public static final ResourceKey<BannerPattern> PATTERN_AMPHITHERE = register("amphithere");
    public static final ResourceKey<BannerPattern> PATTERN_BIRD = register("bird");
    public static final ResourceKey<BannerPattern> PATTERN_EYE = register("eye");
    public static final ResourceKey<BannerPattern> PATTERN_FAE = register("fae");
    public static final ResourceKey<BannerPattern> PATTERN_FEATHER = register("feather");
    public static final ResourceKey<BannerPattern> PATTERN_GORGON = register("gorgon");
    public static final ResourceKey<BannerPattern> PATTERN_HIPPOCAMPUS = register("hippocampus");
    public static final ResourceKey<BannerPattern> PATTERN_HIPPOGRYPH_HEAD = register("hippogryph_head");
    public static final ResourceKey<BannerPattern> PATTERN_MERMAID = register("mermaid");
    public static final ResourceKey<BannerPattern> PATTERN_SEA_SERPENT = register("sea_serpent");
    public static final ResourceKey<BannerPattern> PATTERN_TROLL = register("troll");
    public static final ResourceKey<BannerPattern> PATTERN_WEEZER = register("weezer");
    public static final ResourceKey<BannerPattern> PATTERN_DREAD = register("dread");

    private static ResourceKey<BannerPattern> register(String name) {
        return ResourceKey.create(Registries.BANNER_PATTERN, ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, name));
    }

    public static void bootstrap(BootstrapContext<BannerPattern> context) {
        context.register(PATTERN_FIRE, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "fire"), "block.minecraft.banner.iceandfire.iaf_fire"));
        context.register(PATTERN_ICE, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "ice"), "block.minecraft.banner.iceandfire.iaf_ice"));
        context.register(PATTERN_LIGHTNING, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "lightning"), "block.minecraft.banner.iceandfire.iaf_lightning"));
        context.register(PATTERN_FIRE_HEAD, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "fire_head"), "block.minecraft.banner.iceandfire.iaf_fire_head"));
        context.register(PATTERN_ICE_HEAD, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "ice_head"), "block.minecraft.banner.iceandfire.iaf_ice_head"));
        context.register(PATTERN_LIGHTNING_HEAD, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "lightning_head"), "block.minecraft.banner.iceandfire.iaf_lightning_head"));
        context.register(PATTERN_AMPHITHERE, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "amphithere"), "block.minecraft.banner.iceandfire.iaf_amphithere"));
        context.register(PATTERN_BIRD, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "bird"), "block.minecraft.banner.iceandfire.iaf_bird"));
        context.register(PATTERN_EYE, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "eye"), "block.minecraft.banner.iceandfire.iaf_eye"));
        context.register(PATTERN_FAE, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "fae"), "block.minecraft.banner.iceandfire.iaf_fae"));
        context.register(PATTERN_FEATHER, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "feather"), "block.minecraft.banner.iceandfire.iaf_feather"));
        context.register(PATTERN_GORGON, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "gorgon"), "block.minecraft.banner.iceandfire.iaf_gorgon"));
        context.register(PATTERN_HIPPOCAMPUS, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "hippocampus"), "block.minecraft.banner.iceandfire.iaf_hippocampus"));
        context.register(PATTERN_HIPPOGRYPH_HEAD, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "hippogryph_head"), "block.minecraft.banner.iceandfire.iaf_hippogryph_head"));
        context.register(PATTERN_MERMAID, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "mermaid"), "block.minecraft.banner.iceandfire.iaf_mermaid"));
        context.register(PATTERN_SEA_SERPENT, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "sea_serpent"), "block.minecraft.banner.iceandfire.iaf_sea_serpent"));
        context.register(PATTERN_TROLL, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "troll"), "block.minecraft.banner.iceandfire.iaf_troll"));
        context.register(PATTERN_WEEZER, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "weezer"), "block.minecraft.banner.iceandfire.iaf_weezer"));
        context.register(PATTERN_DREAD, new BannerPattern(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "dread"), "block.minecraft.banner.iceandfire.iaf_dread"));
    }

}
