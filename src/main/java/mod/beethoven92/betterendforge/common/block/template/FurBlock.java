package mod.beethoven92.betterendforge.common.block.template;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import mod.beethoven92.betterendforge.core.waterlog.BeWaterloggable;
import com.google.common.collect.Maps;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class FurBlock extends AttachedBlock implements IShearable, BeWaterloggable {
	private static final EnumMap<EnumFacing, AxisAlignedBB> BOUNDING_SHAPES = Maps.newEnumMap(EnumFacing.class);
	private static final float[] STICK_CHANCES = {0.02F, 0.022222223F, 0.025F, 0.033333335F, 0.1F};

	static {
		BOUNDING_SHAPES.put(EnumFacing.UP, new AxisAlignedBB(0.0, 0.0, 0.0, 1.0, 0.5, 1.0));
		BOUNDING_SHAPES.put(EnumFacing.DOWN, new AxisAlignedBB(0.0, 0.5, 0.0, 1.0, 1.0, 1.0));
		BOUNDING_SHAPES.put(EnumFacing.NORTH, new AxisAlignedBB(0.0, 0.0, 0.5, 1.0, 1.0, 1.0));
		BOUNDING_SHAPES.put(EnumFacing.SOUTH, new AxisAlignedBB(0.0, 0.0, 0.0, 1.0, 1.0, 0.5));
		BOUNDING_SHAPES.put(EnumFacing.WEST, new AxisAlignedBB(0.5, 0.0, 0.0, 1.0, 1.0, 1.0));
		BOUNDING_SHAPES.put(EnumFacing.EAST, new AxisAlignedBB(0.0, 0.0, 0.0, 0.5, 1.0, 1.0));
	}

	private Supplier<Item> secondaryDrop;
	private float[] secondaryChances;

	public FurBlock(Material material) {
		super(material);
		setSoundType(SoundType.PLANT);
	}

	public FurBlock setSecondaryDrop(Supplier<Item> item, float[] chances) {
		this.secondaryDrop = item;
		this.secondaryChances = chances;
		return this;
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
		return BOUNDING_SHAPES.get(state.getValue(FACING));
	}

	public void updateTick(World worldIn, BlockPos currentPos, IBlockState stateIn, Random rand) {
		if (!worldIn.isAreaLoaded(currentPos, 1)) return;

		if (!this.canPlaceBlock(worldIn, currentPos, stateIn.getValue(FACING))) {
			worldIn.setBlockState(currentPos, Blocks.AIR.getDefaultState());
		}
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos) {
		if (!this.canPlaceBlock(worldIn, pos, state.getValue(FACING))) {
			worldIn.setBlockState(pos, Blocks.AIR.getDefaultState());
		}
	}

	public boolean canStay(World worldIn, BlockPos pos, IBlockState state) {
		return this.canPlaceBlock(worldIn, pos, state.getValue(FACING));
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new BlockStateContainer(this, FACING);
	}

	@Override
	public IBlockState getStateFromMeta(int meta) {
		EnumFacing enumfacing = EnumFacing.byIndex(meta);
		return this.getDefaultState().withProperty(FACING, enumfacing);
	}

	@Override
	public int getMetaFromState(IBlockState state) {
		return state.getValue(FACING).getIndex();
	}

	@Override public boolean isShearable(ItemStack item, IBlockAccess world, BlockPos pos) { return true; }

	@Override
	public boolean isFullCube(IBlockState state) {
		return false;
	}

	@Override
	public boolean isOpaqueCube(IBlockState p_149662_1_) {
		return false;
	}

	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getRenderLayer()
	{
		return BlockRenderLayer.CUTOUT_MIPPED;
	}

	@Override
	public int getLightOpacity(IBlockState p_getLightOpacity_1_, IBlockAccess p_getLightOpacity_2_, BlockPos p_getLightOpacity_3_) {
		return 255;
	}

	@Override
	public List<ItemStack> onSheared(ItemStack item, IBlockAccess world, BlockPos pos, int fortune) {
		return com.google.common.collect.Lists.newArrayList(new ItemStack(Item.getItemFromBlock(this)));
	}

	@Nullable
	@Override
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos) {
		return NULL_AABB;
	}

	@Override
	public void harvestBlock(World worldIn, EntityPlayer player, BlockPos pos, IBlockState state, @Nullable TileEntity te, ItemStack stack) {
		Item item = secondaryDrop != null ? secondaryDrop.get() : null;
		dropFur(this, worldIn, player, pos, state, stack, item, secondaryChances);
	}

	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
		// Handled in harvestBlock because the drop depends on the harvesting tool.
	}

	public static void dropFur(Block block, World worldIn, EntityPlayer player, BlockPos pos, IBlockState state, ItemStack stack,
			@Nullable Item secondaryDrop, @Nullable float[] secondaryChances) {
		if (worldIn.isRemote || player == null) {
			return;
		}
		player.addStat(StatList.getBlockStats(block));
		player.addExhaustion(0.005F);

		int fortune = EnchantmentHelper.getEnchantmentLevel(Enchantments.FORTUNE, stack);
		boolean silk = EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, stack) > 0;
		boolean shears = stack.getItem() instanceof ItemShears;

		List<ItemStack> drops = new ArrayList<>();
		if (silk || shears) {
			drops.add(new ItemStack(block));
		} else {
			if (secondaryDrop != null && secondaryChances != null && secondaryChances.length > 0) {
				int idx = Math.min(fortune, secondaryChances.length - 1);
				if (worldIn.rand.nextFloat() < secondaryChances[idx]) {
					drops.add(new ItemStack(secondaryDrop));
				}
			}
			int idx = Math.min(Math.max(0, fortune), STICK_CHANCES.length - 1);
			if (worldIn.rand.nextFloat() < STICK_CHANCES[idx]) {
				drops.add(new ItemStack(Items.STICK, 1 + worldIn.rand.nextInt(2)));
			}
		}

		ForgeEventFactory.fireBlockHarvesting(drops, worldIn, pos, state, fortune, 1.0F, silk || shears, player);
		for (ItemStack drop : drops) {
			spawnAsEntity(worldIn, pos, drop);
		}
	}
}
