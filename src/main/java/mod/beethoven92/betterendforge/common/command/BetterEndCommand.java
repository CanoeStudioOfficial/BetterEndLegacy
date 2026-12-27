package mod.beethoven92.betterendforge.common.command;

import mod.beethoven92.betterendforge.common.block.RunedFlavoliteBlock;
import mod.beethoven92.betterendforge.common.init.ModBiomes;
import mod.beethoven92.betterendforge.common.init.ModBlocks;
import mod.beethoven92.betterendforge.common.world.biome.BetterEndBiome;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class BetterEndCommand extends CommandBase {
	private static final List<String> SUBCOMMANDS = Arrays.asList("locate_portal", "locate_portal_frame", "tpnext", "config");
	private static final int SEARCH_RADIUS = 128;
	private static int biomeIndex = 0;

	@Override
	public String getName() {
		return "be";
	}

	@Override
	public String getUsage(ICommandSender sender) {
		return "/be <locate_portal|locate_portal_frame|tpnext>";
	}

	@Override
	public List<String> getAliases() {
		return Collections.singletonList("betterend");
	}

	@Override
	public int getRequiredPermissionLevel() {
		return 2;
	}

	@Override
	public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, BlockPos targetPos) {
		if (args.length == 1) {
			List<String> matches = new ArrayList<>();
			for (String command : SUBCOMMANDS) {
				if (command.startsWith(args[0])) {
					matches.add(command);
				}
			}
			return matches;
		}
		return Collections.emptyList();
	}

	@Override
	public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
		if (args.length == 0) {
			throw new CommandException("Usage: " + getUsage(sender));
		}
		String sub = args[0];
		if ("locate_portal".equals(sub)) {
			BlockPos found = findBlock(sender.getEntityWorld(), sender.getPosition(), ModBlocks.END_PORTAL_BLOCK, false);
			report(sender, found, "End portal");
		} else if ("locate_portal_frame".equals(sub)) {
			BlockPos found = findBlock(sender.getEntityWorld(), sender.getPosition(), ModBlocks.FLAVOLITE_RUNED_ETERNAL, true);
			report(sender, found, "End portal frame");
		} else if ("tpnext".equals(sub)) {
			teleportToNextBiome(sender);
		} else if ("config".equals(sub)) {
			if (mod.beethoven92.betterendforge.BetterEnd.isClient()) {
				mod.beethoven92.betterendforge.client.PhysicalClientSide.openConfigScreen(null);
			} else {
				throw new CommandException("Configuration screen is only available on the client.");
			}
		} else {
			throw new CommandException("Unknown subcommand: " + sub);
		}
	}

	private void report(ICommandSender sender, BlockPos found, String name) {
		if (found == null) {
			sender.sendMessage(new TextComponentString(TextFormatting.RED + name + " not found nearby."));
		} else {
			sender.sendMessage(new TextComponentString(TextFormatting.GREEN + name + " found at "
					+ found.getX() + ", " + found.getY() + ", " + found.getZ()));
		}
	}

	private BlockPos findBlock(World world, BlockPos origin, Block targetBlock, boolean onlyInactive) {
		BlockPos best = null;
		double bestDistance = Double.MAX_VALUE;
		int minX = origin.getX() - SEARCH_RADIUS;
		int maxX = origin.getX() + SEARCH_RADIUS;
		int minZ = origin.getZ() - SEARCH_RADIUS;
		int maxZ = origin.getZ() + SEARCH_RADIUS;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				if (!world.isBlockLoaded(pos.setPos(x, origin.getY(), z))) {
					continue;
				}
				for (int y = 0; y < 256; y++) {
					pos.setPos(x, y, z);
					IBlockState state = world.getBlockState(pos);
					if (state.getBlock() != targetBlock) {
						continue;
					}
					if (onlyInactive && state.getValue(RunedFlavoliteBlock.ACTIVATED)) {
						continue;
					}
					double dx = x - origin.getX();
					double dy = y - origin.getY();
					double dz = z - origin.getZ();
					double distance = dx * dx + dy * dy + dz * dz;
					if (distance < bestDistance) {
						bestDistance = distance;
						best = pos.toImmutable();
					}
				}
			}
		}
		return best;
	}

	private void teleportToNextBiome(ICommandSender sender) throws CommandException {
		if (!(sender instanceof EntityPlayerMP)) {
			throw new CommandException("This command can only be used by a player.");
		}
		EntityPlayerMP player = (EntityPlayerMP) sender;
		World world = player.world;
		List<BetterEndBiome> biomes = ModBiomes.getModBiomes();
		if (biomes.isEmpty()) {
			sender.sendMessage(new TextComponentString(TextFormatting.RED + "Failed to find the next biome..."));
			return;
		}
		if (biomeIndex < 0 || biomeIndex >= biomes.size()) {
			biomeIndex = 0;
		}
		BetterEndBiome target = biomes.get(biomeIndex);
		biomeIndex = (biomeIndex + 1) % biomes.size();

		BlockPos found = world.getBiomeProvider().findBiomePosition(
				(int) player.posX, (int) player.posZ, 12800,
				Collections.singletonList(target.getBiome()), world.rand);
		if (found == null) {
			sender.sendMessage(new TextComponentString(TextFormatting.RED + "The next biome (" + target.getID() + ") was not found."));
			return;
		}
		int y = world.getHeight(found.getX(), found.getZ()) + 1;
		player.connection.setPlayerLocation(found.getX() + 0.5D, y, found.getZ() + 0.5D, player.rotationYaw, player.rotationPitch);
		sender.sendMessage(new TextComponentString(TextFormatting.DARK_GREEN + "Located biome " + target.getID()
				+ " at " + found.getX() + ", " + y + ", " + found.getZ()));
	}
}
