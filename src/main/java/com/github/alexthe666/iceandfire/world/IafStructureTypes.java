package com.github.alexthe666.iceandfire.world;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.world.structure.GorgonTempleStructure;
import com.github.alexthe666.iceandfire.world.structure.GraveyardStructure;
import com.github.alexthe666.iceandfire.world.structure.MausoleumStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class IafStructureTypes {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, IceAndFire.MODID);

    public static final DeferredHolder<StructureType<?>, StructureType<GraveyardStructure>> GRAVEYARD = STRUCTURE_TYPES.register("graveyard", () -> () -> GraveyardStructure.CODEC);
    public static final DeferredHolder<StructureType<?>, StructureType<MausoleumStructure>> MAUSOLEUM = STRUCTURE_TYPES.register("mausoleum", () -> () -> MausoleumStructure.CODEC);
    public static final DeferredHolder<StructureType<?>, StructureType<GorgonTempleStructure>> GORGON_TEMPLE = STRUCTURE_TYPES.register("gorgon_temple", () -> () -> GorgonTempleStructure.CODEC);
}
