package mod.beethoven92.betterendforge.client.renderer;

import mod.beethoven92.betterendforge.BetterEnd;
import mod.beethoven92.betterendforge.client.model.EndSlimeEntityModel;
import mod.beethoven92.betterendforge.common.entity.EndSlimeEntity;
import mod.beethoven92.betterendforge.common.util.AdvMathHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class EndSlimeEntityRenderer extends RenderLiving<EndSlimeEntity> {
	private static final ResourceLocation[] TEXTURE = new ResourceLocation[4];
	private static final ResourceLocation[] GLOW = new ResourceLocation[4];

	public EndSlimeEntityRenderer(RenderManager renderManager) {
		super(renderManager, new EndSlimeEntityModel(false), 0.25F);
		this.addLayer(new OverlayFeatureRenderer<EndSlimeEntity>());
		this.addLayer(new EyesLayer<EndSlimeEntity>());
	}

	@Override
	protected ResourceLocation getEntityTexture(EndSlimeEntity entity) {
		return TEXTURE[MathHelper.clamp(entity.getSlimeType(), 0, TEXTURE.length - 1)];
	}

	@Override
	protected void preRenderCallback(EndSlimeEntity entity, float partialTickTime) {
		GlStateManager.scale(0.999F, 0.999F, 0.999F);
		GlStateManager.translate(0.0D, 0.0010000000474974513D, 0.0D);
		float h = (float) entity.getSlimeSize();
		float i = AdvMathHelper.lerp(partialTickTime, entity.prevSquishFactor, entity.squishFactor) / (h * 0.5F + 1.0F);
		float j = 1.0F / (i + 1.0F);
		GlStateManager.scale(j * h, 1.0F / j * h, j * h);
	}

	@Override
	public void doRender(EndSlimeEntity entity, double x, double y, double z, float entityYaw, float partialTicks) {
		this.shadowSize = 0.25F * (float) entity.getSlimeSize();
		super.doRender(entity, x, y, z, entityYaw, partialTicks);
	}

	private final class OverlayFeatureRenderer<T extends EndSlimeEntity> implements LayerRenderer<T> {
		private final EndSlimeEntityModel modelOrdinal = new EndSlimeEntityModel(true);
		private final EndSlimeEntityModel modelLake = new EndSlimeEntityModel(true);

		public OverlayFeatureRenderer() {
			super();
		}

		@Override
		public void doRenderLayer(T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
			if (!entity.isInvisible()) {
				Minecraft.getMinecraft().getTextureManager().bindTexture(getEntityTexture(entity));
				GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
				EndSlimeEntityModel mainModel = (EndSlimeEntityModel) EndSlimeEntityRenderer.this.getMainModel();
				if (entity.isLake()) {
					mainModel.renderFlower(scale);
				} else if (entity.isAmber() || entity.isChorus()) {
					mainModel.renderCrop(scale);
				}

				GlStateManager.enableBlend();
				GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
				GlStateManager.color(1.0F, 1.0F, 1.0F, entity.isChorus() ? 0.627F : 1.0F);
				if (entity.isLake()) {
					this.modelLake.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
				} else {
					this.modelOrdinal.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
				}
				GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
				GlStateManager.disableBlend();
			}
		}

		@Override
		public boolean shouldCombineTextures() {
			return false;
		}
	}

	private final class EyesLayer<T extends EndSlimeEntity> implements LayerRenderer<T> {
		@Override
		public void doRenderLayer(T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
			if (entity.isInvisible()) {
				return;
			}
			Minecraft.getMinecraft().getTextureManager().bindTexture(GLOW[MathHelper.clamp(entity.getSlimeType(), 0, GLOW.length - 1)]);
			GlStateManager.enableBlend();
			GlStateManager.disableAlpha();
			GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
			GlStateManager.depthMask(true);
			GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

			int packedLight = 61680;
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float) (packedLight % 65536), (float) (packedLight / 65536));
			EndSlimeEntityModel mainModel = (EndSlimeEntityModel) EndSlimeEntityRenderer.this.getMainModel();
			mainModel.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
			if (entity.isLake()) {
				mainModel.renderFlower(scale);
			}

			int entityLight = entity.getBrightnessForRender();
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float) (entityLight % 65536), (float) (entityLight / 65536));
			GlStateManager.depthMask(true);
			GlStateManager.disableBlend();
			GlStateManager.enableAlpha();
			GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		}

		@Override
		public boolean shouldCombineTextures() {
			return false;
		}
	}

	static {
		TEXTURE[0] = new ResourceLocation(BetterEnd.MOD_ID, "textures/entity/end_slime/end_slime.png");
		TEXTURE[1] = new ResourceLocation(BetterEnd.MOD_ID, "textures/entity/end_slime/end_slime_mossy.png");
		TEXTURE[2] = new ResourceLocation(BetterEnd.MOD_ID, "textures/entity/end_slime/end_slime_lake.png");
		TEXTURE[3] = new ResourceLocation(BetterEnd.MOD_ID, "textures/entity/end_slime/end_slime_amber.png");
		GLOW[0] = new ResourceLocation(BetterEnd.MOD_ID, "textures/entity/end_slime/end_slime_glow.png");
		GLOW[1] = GLOW[0];
		GLOW[2] = new ResourceLocation(BetterEnd.MOD_ID, "textures/entity/end_slime/end_slime_lake_glow.png");
		GLOW[3] = new ResourceLocation(BetterEnd.MOD_ID, "textures/entity/end_slime/end_slime_amber_glow.png");
	}
}
