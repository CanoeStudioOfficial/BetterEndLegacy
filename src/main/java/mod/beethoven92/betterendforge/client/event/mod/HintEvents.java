package mod.beethoven92.betterendforge.client.event.mod;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.client.effects.EternalHint;
import mod.beethoven92.betterendforge.client.effects.InfusionHint;
import mod.beethoven92.betterendforge.common.rituals.InfusionRitual;
import mod.beethoven92.betterendforge.common.tileentity.EternalPedestalTileEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@EventBusSubscriber(modid = BetterEnd.MOD_ID, value = Side.CLIENT)
public class HintEvents {
	@SubscribeEvent
	public static void onCameraSetup(EntityViewRenderEvent.CameraSetup event) {
		float partialTicks = (float) event.getRenderPartialTicks();
		float[] wobble = InfusionHint.wobble(partialTicks);
		if (wobble == null) {
			wobble = EternalHint.wobble(partialTicks);
		}
		if (wobble != null) {
			event.setRoll(event.getRoll() + wobble[0]);
			event.setPitch(event.getPitch() + wobble[1]);
		}
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.world == null || mc.player == null) {
			return;
		}
		BlockPos pedestal = InfusionHint.activePedestal();
		if (pedestal != null) {
			InfusionHint.spawnMist(mc.world, pedestal);
			InfusionHint.tickFlash(mc.world);
		}
		if (EternalHint.center() != null) {
			EternalHint.tickParticles(mc.world);
		}
	}

	@SubscribeEvent
	public static void onRenderWorldLast(RenderWorldLastEvent event) {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.world == null || mc.player == null) {
			return;
		}
		float partialTicks = event.getPartialTicks();
		float[] infusion = InfusionHint.outline(partialTicks);
		float eternal = EternalHint.intensity(partialTicks);
		if (infusion == null && eternal <= 0.0F) {
			return;
		}

		EntityPlayerSP player = mc.player;
		double px = player.lastTickPosX + (player.posX - player.lastTickPosX) * partialTicks;
		double py = player.lastTickPosY + (player.posY - player.lastTickPosY) * partialTicks;
		double pz = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * partialTicks;

		GlStateManager.pushMatrix();
		GlStateManager.translate(-px, -py, -pz);
		GlStateManager.disableTexture2D();
		GlStateManager.enableBlend();
		GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
		GlStateManager.depthMask(false);
		GlStateManager.disableLighting();

		if (infusion != null) {
			renderInfusion(mc, infusion);
		}
		if (eternal > 0.0F) {
			renderEternal(mc, eternal);
		}

		GlStateManager.depthMask(true);
		GlStateManager.enableLighting();
		GlStateManager.disableBlend();
		GlStateManager.enableTexture2D();
		GlStateManager.popMatrix();
	}

	private static void renderInfusion(Minecraft mc, float[] outline) {
		BlockPos center = InfusionHint.activePedestal();
		if (center == null) {
			return;
		}
		float fade = outline[0];
		float pulse = outline[1];
		boolean[] present = InfusionRitual.socketsPresent(mc.world, center);
		for (int i = 0; i < present.length; i++) {
			BlockPos pos = InfusionRitual.socketPos(center, i);
			AxisAlignedBB box = new AxisAlignedBB(pos.getX() + 0.1D, pos.getY(), pos.getZ() + 0.1D,
					pos.getX() + 0.9D, pos.getY() + 1.0D, pos.getZ() + 0.9D);
			if (!present[i]) {
				float alpha = Math.min(1.0F, fade * pulse);
				RenderGlobal.renderFilledBox(box, 0.65F, 0.25F, 0.9F, 0.12F * alpha);
				RenderGlobal.drawSelectionBoundingBox(box, 0.85F, 0.55F, 1.0F, 0.85F * alpha);
			} else {
				RenderGlobal.drawSelectionBoundingBox(box, 0.4F, 0.8F, 0.6F, 0.2F * fade);
			}
		}
	}

	private static void renderEternal(Minecraft mc, float intensity) {
		for (BlockPos pos : EternalHint.pedestalPositions()) {
			if (!(mc.world.getTileEntity(pos) instanceof EternalPedestalTileEntity)) {
				AxisAlignedBB box = new AxisAlignedBB(pos.getX() + 0.1D, pos.getY(), pos.getZ() + 0.1D,
						pos.getX() + 0.9D, pos.getY() + 1.0D, pos.getZ() + 0.9D);
				RenderGlobal.renderFilledBox(box, 0.9F, 0.25F, 0.45F, 0.12F * intensity);
				RenderGlobal.drawSelectionBoundingBox(box, 0.95F, 0.55F, 0.7F, 0.85F * intensity);
			}
		}
		for (BlockPos pos : EternalHint.missingFrame(mc.world)) {
			AxisAlignedBB box = new AxisAlignedBB(pos.getX(), pos.getY(), pos.getZ(),
					pos.getX() + 1.0D, pos.getY() + 1.0D, pos.getZ() + 1.0D);
			RenderGlobal.renderFilledBox(box, 0.25F, 0.85F, 0.9F, 0.10F * intensity);
			RenderGlobal.drawSelectionBoundingBox(box, 0.55F, 0.9F, 1.0F, 0.8F * intensity);
		}
	}
}
