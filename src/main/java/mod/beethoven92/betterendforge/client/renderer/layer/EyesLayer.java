package mod.beethoven92.betterendforge.client.renderer.layer;

import java.util.function.Function;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class EyesLayer<T extends EntityLivingBase> implements LayerRenderer<T> {
	private static final ResourceLocation EYES_TEXTURE = new ResourceLocation("textures/entity/eyes.png");
	private final RenderLivingBase<T> renderer;
	private final ModelBase model;
	private final Function<T, ResourceLocation> textureGetter;

	public EyesLayer(RenderLivingBase<T> renderer, ModelBase model) {
		this(renderer, model, entity -> EYES_TEXTURE);
	}

	public EyesLayer(RenderLivingBase<T> renderer, ModelBase model, Function<T, ResourceLocation> textureGetter) {
		this.renderer = renderer;
		this.model = model;
		this.textureGetter = textureGetter;
	}

	@Override
	public void doRenderLayer(T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
		if (entity.isInvisible()) {
			return;
		}
		this.renderer.bindTexture(this.textureGetter.apply(entity));
		GlStateManager.enableBlend();
		GlStateManager.disableAlpha();
		GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
		GlStateManager.depthMask(true);
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

		int packedLight = 61680;
		int lightX = packedLight % 65536;
		int lightY = packedLight / 65536;
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float) lightX, (float) lightY);

		this.model.setLivingAnimations(entity, limbSwing, limbSwingAmount, partialTicks);
		this.model.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
		this.model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);

		int entityLight = entity.getBrightnessForRender();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float) (entityLight % 65536), (float) (entityLight / 65536));
		GlStateManager.depthMask(true);
		GlStateManager.disableBlend();
		GlStateManager.enableAlpha();
	}

	@Override
	public boolean shouldCombineTextures() {
		return false;
	}
}
