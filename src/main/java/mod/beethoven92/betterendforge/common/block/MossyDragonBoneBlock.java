package mod.beethoven92.betterendforge.common.block;

import mod.beethoven92.betterendforge.common.integration.WaterlogCompat;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class MossyDragonBoneBlock extends BlockRotatedPillar {
	public MossyDragonBoneBlock() {
		super(Material.ROCK);
		this.setHardness(0.5f);
		this.setTickRandomly(true);
	}

	@Override
	public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
		if (random.nextInt(16) == 0 && !canSurvive(state, world, pos)) {
			world.setBlockState(pos, Blocks.BONE_BLOCK.getDefaultState().withProperty(AXIS, state.getValue(AXIS)));
		}
	}

	@Override
	public net.minecraft.item.Item getItemDropped(IBlockState state, Random rand, int fortune) {
		return net.minecraft.item.ItemBlock.getItemFromBlock(Blocks.BONE_BLOCK);
	}

	@Override
	public boolean canSilkHarvest(World world, BlockPos pos, IBlockState state, net.minecraft.entity.player.EntityPlayer player) {
		return true;
	}

	@Override
	protected net.minecraft.item.ItemStack getSilkTouchDrop(IBlockState state) {
		return new net.minecraft.item.ItemStack(this, 1, 0);
	}

	public static boolean canSurvive(IBlockState state, World world, BlockPos pos) {
		BlockPos blockPos = pos.up();
		IBlockState blockState = world.getBlockState(blockPos);
		if (blockState.getBlock() == Blocks.SNOW && blockState.getValue(BlockSnow.LAYERS) == 1) {
			return true;
		} else if (WaterlogCompat.hasWater(world, blockPos)) {
			return false;
		} else {
			int lightLevel = world.getLightFor(EnumSkyBlock.SKY, pos);
			return lightLevel < 5;
		}
	}
}
