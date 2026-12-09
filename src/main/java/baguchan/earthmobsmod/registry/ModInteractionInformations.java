package baguchan.earthmobsmod.registry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;

public class ModInteractionInformations {
	public static void init() {
		FluidInteractionRegistry.addInteraction(Fluids.LAVA, new FluidInteractionRegistry.InteractionInformation(
				ModFluids.MUD.get(),
				fluidState -> Blocks.DIRT.defaultBlockState()
		));
		FluidInteractionRegistry.addInteraction(Fluids.WATER, new FluidInteractionRegistry.InteractionInformation(
				(level, currentPos, relativePos, currentState) -> level.getFluidState(relativePos).getType() == ModFluids.MUD.get(), (level, currentPos, relativePos, currentState) ->
		{
            level.setBlockAndUpdate(currentPos, EventHooks.fireFluidPlaceBlockEvent(level, currentPos, currentPos, Blocks.MUD.defaultBlockState()));
			level.levelEvent(2001, currentPos, Block.getId(Blocks.MUD.defaultBlockState()));
		}));
	}
}
