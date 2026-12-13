package baguchan.earthmobsmod.registry;

import baguchan.earthmobsmod.EarthMobsMod;
import baguchan.earthmobsmod.fluid.MudFluid;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModFluids {
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, EarthMobsMod.MODID);

    public static final DeferredHolder<Fluid, MudFluid> MUD = FLUIDS.register("mud", () -> new MudFluid(Fluid.Properties.of()
            .bucketItem(ModItems.MUD_BUCKET.key())
            .soundEvent(SoundEvents.BUCKET_FILL)
            .dripParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()))
            .explosionResistance(100.0F)
            .drag(0.75F)
            .fogType(FogType.WATER)
            .useCameraPositionForFogDetection()
            .fallDistanceMultiplier(0.0F)
            .dripstoneTransferProbability(0.17578125)
            .pathfindable()
            // Neo: apply extended properties
            .canExtinguish(true)
            .supportsBoating(true)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
            .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH)
            .canHydrate(true)));
}
