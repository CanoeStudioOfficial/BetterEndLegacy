package mod.beethoven92.betterendforge.common.integration;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import vazkii.patchouli.api.PatchouliAPI;

public final class PatchouliCompat {
	public static final String MOD_ID = "patchouli";
	public static final ResourceLocation BOOK_ID = new ResourceLocation("betterendforge", "guidebook");

	private PatchouliCompat() {
	}

	public static void openBook(EntityPlayer player) {
		if (player instanceof EntityPlayerMP) {
			PatchouliAPI.instance.openBookGUI((EntityPlayerMP) player, BOOK_ID);
		}
	}
}
