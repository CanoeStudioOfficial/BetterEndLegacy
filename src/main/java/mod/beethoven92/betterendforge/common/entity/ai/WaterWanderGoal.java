package mod.beethoven92.betterendforge.common.entity.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class WaterWanderGoal extends EntityAIBase
{
	private final EntityLiving entity;
	private final float forwardSpeed;
	private float targetYaw;
	private float targetPitch;
	private double targetY;
	private int timer;

	public WaterWanderGoal(EntityLiving entity, float forwardSpeed)
	{
		this.entity = entity;
		this.forwardSpeed = forwardSpeed;
		this.setMutexBits(7);
	}

	@Override
	public boolean shouldExecute()
	{
		return this.entity.isInWater();
	}

	@Override
	public boolean shouldContinueExecuting()
	{
		return this.entity.isInWater();
	}

	@Override
	public void startExecuting()
	{
		this.timer = 0;
		this.targetY = this.entity.posY;
		this.targetYaw = this.entity.rotationYaw;
	}

	@Override
	public void resetTask()
	{
		this.entity.moveForward = 0.0F;
		this.entity.moveStrafing = 0.0F;
	}

	@Override
	public void updateTask()
	{
		if (--this.timer <= 0)
		{
			this.timer = 40 + this.entity.getRNG().nextInt(60);
			if (this.entity.collidedHorizontally)
			{
				this.targetYaw = this.entity.rotationYaw + 180.0F + (this.entity.getRNG().nextFloat() - 0.5F) * 90.0F;
			}
			else
			{
				this.targetYaw = this.entity.rotationYaw + (this.entity.getRNG().nextFloat() - 0.5F) * 160.0F;
			}
			this.targetPitch = (this.entity.getRNG().nextFloat() - 0.5F) * 30.0F;

			BlockPos above = new BlockPos(this.entity.posX, this.entity.posY + 1.0D, this.entity.posZ);
			double dy;
			if (!this.entity.world.getBlockState(above).getMaterial().isLiquid())
			{
				dy = -1.5D - this.entity.getRNG().nextDouble() * 1.5D;
			}
			else
			{
				dy = (this.entity.getRNG().nextDouble() - 0.5D) * 4.0D;
			}
			this.targetY = MathHelper.clamp(this.entity.posY + dy, 1.0D, this.entity.world.getActualHeight() - 2.0D);
		}

		this.entity.rotationYaw = approach(this.entity.rotationYaw, this.targetYaw, 8.0F);
		this.entity.rotationYawHead = this.entity.rotationYaw;
		this.entity.renderYawOffset = this.entity.rotationYaw;
		this.entity.rotationPitch = approach(this.entity.rotationPitch, this.targetPitch, 4.0F);
		this.entity.moveForward = this.forwardSpeed;
		this.entity.moveStrafing = 0.0F;

		double vertical = MathHelper.clamp((this.targetY - this.entity.posY) * 0.04D, -0.03D, 0.03D);
		this.entity.motionY = MathHelper.clamp(this.entity.motionY + vertical, -0.1D, 0.1D);

		if (this.entity.collidedHorizontally)
		{
			this.entity.motionX -= MathHelper.sin(this.entity.rotationYaw * 0.017453292F) * 0.01D;
			this.entity.motionZ += MathHelper.cos(this.entity.rotationYaw * 0.017453292F) * 0.01D;
		}
	}

	private static float approach(float current, float target, float maxDelta)
	{
		float delta = MathHelper.wrapDegrees(target - current);
		if (delta > maxDelta)
		{
			delta = maxDelta;
		}
		if (delta < -maxDelta)
		{
			delta = -maxDelta;
		}
		return current + delta;
	}
}
