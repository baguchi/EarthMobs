package baguchan.earthmobsmod.fluid;

import baguchan.earthmobsmod.EarthMobsMod;
import baguchan.earthmobsmod.registry.ModBlocks;
import baguchan.earthmobsmod.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.WaterFluid;
import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions;

public abstract class MudFluid extends WaterFluid {

	protected MudFluid(Fluid.Properties properties) {
		super(properties);
	}
	@Override
	public ResourceKey<Item> getBucket() {
		return ModItems.MUD_BUCKET.key();
	}

	@Override
	public int getTickDelay(LevelReader level) {
		return 20;
	}

	@Override
	protected boolean isRandomlyTicking() {
		return true;
	}


	@Override
	protected boolean canConvertToSource(ServerLevel p_376722_) {
		return false;
	}

	public BlockState createLegacyBlock(FluidState p_204527_1_) {
		return ModBlocks.MUD.get().defaultBlockState().setValue(LiquidBlock.LEVEL, Integer.valueOf(getLegacyLevel(p_204527_1_)));
	}

	public int getDropOff(LevelReader p_76252_) {
        return isFastLava(p_76252_) ? 2 : 3;
    }

    private static boolean isFastLava(LevelReader p_458135_) {
        return (Boolean) p_458135_.environmentAttributes().getDimensionValue(EnvironmentAttributes.FAST_LAVA);
    }


	@Override
	protected int getSlopeDistance(LevelReader p_76027_, BlockPos p_76028_, int p_76029_, Direction p_76030_, BlockState p_76031_, SpreadContext p_364491_) {
		return 2;
	}

	private void fizz(LevelAccessor p_76213_, BlockPos p_76214_) {
		p_76213_.levelEvent(1501, p_76214_, 0);
	}

	private void fizzWithWater(LevelAccessor p_76213_, BlockPos p_76214_) {
		p_76213_.levelEvent(2001, p_76214_, Block.getId(Blocks.MUD.defaultBlockState()));
	}

	protected void spreadTo(LevelAccessor p_76220_, BlockPos p_76221_, BlockState p_76222_, Direction p_76223_, FluidState p_76224_) {
		FluidState fluidstate = p_76220_.getFluidState(p_76221_);
		if (fluidstate.is(FluidTags.WATER)) {
			if (p_76222_.getBlock() instanceof LiquidBlock) {
				p_76220_.setBlock(p_76221_, Blocks.MUD.defaultBlockState(), 3);
			}

			this.fizzWithWater(p_76220_, p_76221_);
			return;
		}

		if (fluidstate.is(FluidTags.LAVA)) {
			if (p_76222_.getBlock() instanceof LiquidBlock) {
				p_76220_.setBlock(p_76221_, Blocks.DIRT.defaultBlockState(), 3);
			}

			this.fizz(p_76220_, p_76221_);
			return;
		}

		super.spreadTo(p_76220_, p_76221_, p_76222_, p_76223_, p_76224_);
	}

	public static class MudRender implements IClientFluidExtensions {
		private static final Identifier TEXTURE_STILL = Identifier.fromNamespaceAndPath(EarthMobsMod.MODID, "block/mud");
		private static final Identifier TEXTURE_FLOW = Identifier.fromNamespaceAndPath(EarthMobsMod.MODID, "block/flowing_mud");
		private static final Identifier TEXTURE_OVERLAY = Identifier.fromNamespaceAndPath(EarthMobsMod.MODID, "textures/block/mud.png");

		@Override
		public Identifier getRenderOverlayTexture(Minecraft mc) {
			return TEXTURE_OVERLAY;
		}
	}
}