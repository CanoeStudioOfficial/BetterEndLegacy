package mod.beethoven92.betterendforge.common.item;

import java.util.List;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.common.block.template.EndAnvilBlock;
import mod.beethoven92.betterendforge.common.tileentity.EndAnvilTileEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAnvilBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class EndAnvilItem extends ItemAnvilBlock {

	public EndAnvilItem(Block block) {
		super(block);
	}

	@Override
	public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, IBlockState newState) {
		if (newState == null || !(getBlock() instanceof EndAnvilBlock)) {
			return false;
		}
		EndAnvilBlock anvil = (EndAnvilBlock) getBlock();
		int destruction = 0;
		int durability = 0;
		NBTTagCompound tag = stack.getTagCompound();
		if (tag != null && tag.hasKey("durability", 99)) {
			destruction = MathHelper.clamp(tag.getInteger("destruction"), 0, 2);
			durability = MathHelper.clamp(tag.getInteger("durability"), 0, anvil.getMaxDurability());
		} else if (tag != null && tag.hasKey("destruction", 99)) {
			int combined = tag.getInteger("destruction");
			int max = anvil.getMaxDurability();
			destruction = MathHelper.clamp(combined / max, 0, 2);
			durability = MathHelper.clamp(combined - destruction * max, 0, max);
		} else if (tag != null && tag.hasKey("level", 99)) {
			destruction = MathHelper.clamp(tag.getInteger("level"), 0, 2);
		} else {
			destruction = MathHelper.clamp(stack.getMetadata(), 0, 2);
		}

		boolean placed = super.placeBlockAt(stack, player, world, pos, side, hitX, hitY, hitZ, newState.withProperty(BlockAnvil.DAMAGE, destruction));
		if (placed) {
			TileEntity tile = world.getTileEntity(pos);
			if (tile instanceof EndAnvilTileEntity) {
				((EndAnvilTileEntity) tile).setDurability(durability);
			} else if (!world.isRemote) {
				EndAnvilTileEntity created = new EndAnvilTileEntity();
				created.setWorld(world);
				created.setPos(pos);
				created.setDurability(durability);
				world.setTileEntity(pos, created);
			}
		}
		return placed;
	}

	@Override
	public void addInformation(ItemStack itemStack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
		super.addInformation(itemStack, world, tooltip, flag);
		if (!(getBlock() instanceof EndAnvilBlock)) {
			return;
		}
		EndAnvilBlock anvil = (EndAnvilBlock) getBlock();
		int destruction = 0;
		int durability = 0;
		NBTTagCompound tag = itemStack.getTagCompound();
		if (tag != null && tag.hasKey("durability", 99)) {
			destruction = MathHelper.clamp(tag.getInteger("destruction"), 0, 2);
			durability = MathHelper.clamp(tag.getInteger("durability"), 0, anvil.getMaxDurability());
		} else if (tag != null && tag.hasKey("destruction", 99)) {
			int combined = tag.getInteger("destruction");
			int max = anvil.getMaxDurability();
			destruction = MathHelper.clamp(combined / max, 0, 2);
			durability = MathHelper.clamp(combined - destruction * max, 0, max);
		} else if (tag != null && tag.hasKey("level", 99)) {
			destruction = MathHelper.clamp(tag.getInteger("level"), 0, 2);
		} else {
			destruction = MathHelper.clamp(itemStack.getMetadata(), 0, 2);
		}
		int stageLength = anvil.getMaxDurability() + 1;
		int used = destruction * stageLength + durability;
		if (used > 0) {
			int percent = Math.round(used * 100.0F / (3.0F * stageLength));
			tooltip.add(new TextComponentTranslation("message." + BetterEnd.MOD_ID + ".anvil_damage.name").appendText(": " + percent + "%").getFormattedText());
		}
	}
}
