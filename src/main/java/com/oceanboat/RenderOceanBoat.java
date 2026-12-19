package com.oceanboat;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderBoat;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.item.EntityBoat;

public class RenderOceanBoat extends RenderBoat {

    public RenderOceanBoat(RenderManager manager) {
        super(manager);
    }

    @Override
    public void renderMultipass(EntityBoat e, double x, double y, double z, float yaw, float pt) {
        if (WaveMath.active() && e.isInWater()) {
            return;
        }
        super.renderMultipass(e, x, y, z, yaw, pt);
    }

    @Override
    public void doRender(EntityBoat e, double x, double y, double z, float yaw, float pt) {
        if (!WaveMath.active() || !e.isInWater()) {
            super.doRender(e, x, y, z, yaw, pt);
            return;
        }
        double wx = e.lastTickPosX + (e.posX - e.lastTickPosX) * pt;
        double wz = e.lastTickPosZ + (e.posZ - e.lastTickPosZ) * pt;
        double[] s = WaveMath.sample(wx, wz, WaveMath.time());

        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0, s[0], 0.0);
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate((float) (Math.toDegrees(Math.atan(s[1])) * WaveMath.tilt), 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate((float) (-Math.toDegrees(Math.atan(s[2])) * WaveMath.tilt), 1.0F, 0.0F, 0.0F);
        GlStateManager.translate(-x, -y, -z);
        super.doRender(e, x, y, z, yaw, pt);
        GlStateManager.popMatrix();
    }
}
