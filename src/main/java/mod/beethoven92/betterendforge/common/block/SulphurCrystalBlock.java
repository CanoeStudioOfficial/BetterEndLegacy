package mod.beethoven92.betterendforge.common.block;

import java.util.EnumMap;
import java.util.Random;

import com.google.common.collect.Maps;

import mod.beethoven92.betterendforge.common.block.template.AttachedBlock;
import mod.beethoven92.betterendforge.common.integration.WaterlogCompat;
import mod.beethoven92.betterendforge.core.waterlog.BeWaterloggable;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.init.ModItems;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class SulphurCrystalBlock extends AttachedBlock implements BeWaterloggable {
	private static final EnumMap<EnumFacing, AxisAlignedBB> BOUNDING_SHAPES = Maps.newEnumMap(EnumFacing.class);
	public static final int MAX_AGE = 2;
	public static final PropertyInteger AGE = PropertyInteger.create("age", 0, MAX_AGE);

	static {
		BOUNDING_SHAPES.put(EnumFacing.UP, new AxisAlignedBB(0.125, 0.0, 0.125, 0.875, 0.5, 0.875));
		BOUNDING_SHAPES.put(EnumFacing.DOWN, new AxisAlignedBB(0.125, 0.5, 0.125, 0.875, 1.0, 0.875));
		BOUNDING_SHAPES.put(EnumFacing.NORTH, new AxisAlignedBB(0.125, 0.125, 0.5, 0.875, 0.875, 1.0));
		BOUNDING_SHAPES.put(EnumFacing.SOUTH, new AxisAlignedBB(0.125, 0.125, 0.0, 0.875, 0.875, 0.5));
		BOUNDING_SHAPES.put(EnumFacing.WEST, new AxisAlignedBB(0.5, 0.125, 0.125, 1.0, 0.875, 0.875));
		BOUNDING_SHAPES.put(EnumFacing.EAST, new AxisAlignedBB(0.0, 0.125, 0.125, 0.5, 0.875, 0.875));
	}

	public SulphurCrystalBlock() {
		super(Material.ROCK);
		this.setTickRandomly(true);
	}

	/**
	 * 1.12 的方块 metadata 只有 4 位，装不下 facing(6) × age(3) = 18 种组合。
	 * 这里把 age(0..2) 存进 metadata，朝向在读取世界时从相邻的硫磺岩重新解析出来
	 * （晶体只能贴在硫磺岩上），这样三个生长阶段都能正确保存/同步，不会再丢失 age=1。
	 */
	@Override
	public int getMetaFromState(IBlockState state) {
		return state.getValue(AGE);
	}

	@Override
	public IBlockState getStateFromMeta(int meta) {
		return this.getDefaultState().withProperty(AGE, MathHelper.clamp(meta & 3, 0, MAX_AGE));
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new BlockStateContainer(this, FACING, AGE);
	}

	private static EnumFacing findFacing(IBlockState state, IBlockAccess world, BlockPos pos) {
		EnumFacing stored = state.getValue(FACING);
		if (world == null || pos == null) {
			return stored;
		}
		if (world.getBlockState(pos.offset(stored.getOpposite())).getBlock() == ModBlocks.BRIMSTONE) {
			return stored;
		}
		for (EnumFacing dir : EnumFacing.values()) {
			if (world.getBlockState(pos.offset(dir.getOpposite())).getBlock() == ModBlocks.BRIMSTONE) {
				return dir;
			}
		}
		return stored;
	}

	private static boolean hasBrimstone(World world, BlockPos pos) {
		for (EnumFacing dir : EnumFacing.values()) {
			if (world.getBlockState(pos.offset(dir)).getBlock() == ModBlocks.BRIMSTONE) {
				return true;
			}
		}
		return false;
	}

	@Override
	public IBlockState getActualState(IBlockState state, IBlockAccess worldIn, BlockPos pos) {
		return state.withProperty(FACING, findFacing(state, worldIn, pos));
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
		return BOUNDING_SHAPES.get(findFacing(state, source, pos));
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
		return getBoundingBox(state, source, pos);
	}

	@Override
	protected boolean canPlaceBlock(World worldIn, BlockPos pos, EnumFacing direction) {
		BlockPos blockPos = pos.offset(direction.getOpposite());
		return worldIn.getBlockState(blockPos).getBlock() == ModBlocks.BRIMSTONE;
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, net.minecraft.block.Block blockIn, BlockPos fromPos) {
		if (!hasBrimstone(worldIn, pos)) {
			if (!worldIn.isRemote) {
				this.dropBlockAsItem(worldIn, pos, state, 0);
			}
			worldIn.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
		}
	}

	public static IBlockState naturalState(EnumFacing facing, int age) {
		return ModBlocks.SULPHUR_CRYSTAL.getDefaultState()
				.withProperty(FACING, facing)
				.withProperty(AGE, MathHelper.clamp(age, 0, MAX_AGE));
	}

	/**
	 * 生成/生长晶体时使用：替换水源时显式保留含水，和 26.3 的 naturalState 一致。
	 */
	public static void placeNatural(World world, BlockPos pos, EnumFacing facing, int age, int flags) {
		IBlockState state = naturalState(facing, age);
		IBlockState replaced = world.getBlockState(pos);
		if (replaced.getMaterial() == Material.WATER || WaterlogCompat.hasWater(world, pos)) {
			WaterlogCompat.placeWithWater(world, pos, state, flags);
			if (!WaterlogCompat.hasWater(world, pos)) {
				WaterlogCompat.setWater(world, pos, true, flags & ~1);
			}
		} else {
			WaterlogCompat.placeKeepingWater(world, pos, state, flags);
		}
	}

	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
		if (state.getValue(AGE) == MAX_AGE) {
			drops.add(new ItemStack(ModItems.CRYSTALLINE_SULPHUR, 1 + RANDOM.nextInt(3)));
		} else {
			drops.add(new ItemStack(this, 1, 0));
		}
	}

	@Override
	protected ItemStack getSilkTouchDrop(IBlockState state) {
		int count = state.getValue(AGE) == MAX_AGE ? 1 + RANDOM.nextInt(3) : 1;
		return new ItemStack(this, count, 0);
	}

	@Override
	public Item getItemDropped(IBlockState state, Random rand, int fortune) {
		return state.getValue(AGE) == MAX_AGE ? ModItems.CRYSTALLINE_SULPHUR : Item.getItemFromBlock(this);
	}

	@Override
	public int quantityDropped(IBlockState state, int fortune, Random random) {
		if (state.getValue(AGE) == MAX_AGE) {
			return 1 + random.nextInt(3);
		}
		return 1;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public BlockRenderLayer getRenderLayer() {
		return BlockRenderLayer.CUTOUT_MIPPED;
	}

	@Override
	public boolean isOpaqueCube(IBlockState state) {
		return false;
	}

	@Override
	public boolean isFullCube(IBlockState state) {
		return false;
	}
}
