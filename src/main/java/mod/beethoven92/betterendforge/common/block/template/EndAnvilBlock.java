package mod.beethoven92.betterendforge.common.block.template;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.tileentity.EndAnvilTileEntity;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class EndAnvilBlock extends BlockAnvil {
	public static final int DEFAULT_MAX_DURABILITY = 5;

	protected final int level;

	public EndAnvilBlock(int level) {
		super();
		this.level = level;
	}

	public int getLevel() {
		return level;
	}

	public int getMaxDurability() {
		return DEFAULT_MAX_DURABILITY;
	}

	@Override
	public boolean hasTileEntity(IBlockState state) {
		return true;
	}

	@Nullable
	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return new EndAnvilTileEntity();
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		if (!worldIn.isRemote) {
			getOrCreateTileEntity(worldIn, pos);
			player.openGui(BetterEnd.instance, 1, worldIn, pos.getX(), pos.getY(), pos.getZ());
		}
		return true;
	}

	@Override
	public List<ItemStack> getDrops(IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
		List<ItemStack> drops = new ArrayList<>();
		int destruction = state.getValue(BlockAnvil.DAMAGE);
		int durability = 0;
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof EndAnvilTileEntity) {
			durability = ((EndAnvilTileEntity) tile).getDurability();
		}
		ItemStack stack = new ItemStack(this, 1, destruction);
		if (destruction > 0 || durability > 0) {
			NBTTagCompound tag = new NBTTagCompound();
			tag.setInteger("destruction", destruction);
			tag.setInteger("durability", durability);
			stack.setTagCompound(tag);
		}
		drops.add(stack);
		return drops;
	}

	public void damageAnvilUse(World world, BlockPos pos, IBlockState state) {
		if (world.isRemote) {
			return;
		}
		int destruction = state.getValue(BlockAnvil.DAMAGE);
		EndAnvilTileEntity tile = getOrCreateTileEntity(world, pos);
		int durability = tile != null ? tile.getDurability() : 0;
		int maxDurability = getMaxDurability();

		if (durability < maxDurability) {
			if (tile != null) {
				tile.setDurability(durability + 1);
				tile.sync();
			}
			world.playEvent(1030, pos, 0);
		} else if (destruction < 2) {
			if (tile != null) {
				tile.setDurability(0);
			}
			world.setBlockState(pos, state.withProperty(BlockAnvil.DAMAGE, destruction + 1), 3);
			TileEntity newTile = world.getTileEntity(pos);
			if (newTile instanceof EndAnvilTileEntity) {
				((EndAnvilTileEntity) newTile).setDurability(0);
				((EndAnvilTileEntity) newTile).sync();
			} else {
				EndAnvilTileEntity created = new EndAnvilTileEntity();
				created.setWorld(world);
				created.setPos(pos);
				created.setDurability(0);
				world.setTileEntity(pos, created);
			}
			world.playEvent(1030, pos, 0);
		} else {
			world.setBlockToAir(pos);
			world.playEvent(1029, pos, 0);
		}
	}

	@Nullable
	private EndAnvilTileEntity getOrCreateTileEntity(World world, BlockPos pos) {
		TileEntity tile = world.getTileEntity(pos);
		if (tile instanceof EndAnvilTileEntity) {
			return (EndAnvilTileEntity) tile;
		}
		if (world.isRemote) {
			return null;
		}
		EndAnvilTileEntity created = new EndAnvilTileEntity();
		created.setWorld(world);
		created.setPos(pos);
		world.setTileEntity(pos, created);
		return created;
	}

	@Override
	protected void onStartFalling(EntityFallingBlock fallingEntity) {
		super.onStartFalling(fallingEntity);
		TileEntity tile = fallingEntity.world.getTileEntity(fallingEntity.getPosition());
		if (tile instanceof EndAnvilTileEntity) {
			fallingEntity.tileEntityData = tile.writeToNBT(new NBTTagCompound());
		}
	}

	@Override
	public void onEndFalling(World worldIn, BlockPos pos, IBlockState fallingState, IBlockState hitState) {
		int destructionLevel = fallingState.getValue(BlockAnvil.DAMAGE);
		if (destructionLevel < 2) {
			worldIn.setBlockState(pos, fallingState.withProperty(BlockAnvil.DAMAGE, destructionLevel + 1), 3);
		} else {
			worldIn.setBlockState(pos, Blocks.END_STONE.getDefaultState());
		}
	}
}
