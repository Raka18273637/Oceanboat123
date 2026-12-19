package com.oceanboat;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Penumpang (pemain/mob) ikut bergoyang bersama kapalnya. */
public class RiderHandler {
    private final Set<Integer> pushed = new HashSet<Integer>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    @SuppressWarnings("rawtypes")
    public void onPre(RenderLivingEvent.Pre e) {
        Entity rider = e.getEntity();
        Entity boat = rider.getRidingEntity();
        if (!(boat instanceof EntityBoat) || !WaveMath.active() || !boat.isInWater()) return;

        float pt = Minecraft.getMinecraft().getRenderPartialTicks();
        double bwx = boat.lastTickPosX + (boat.posX - boat.lastTickPosX) * pt;
        double bwy = boat.lastTickPosY + (boat.posY - boat.lastTickPosY) * pt;
        double bwz = boat.lastTickPosZ + (boat.posZ - boat.lastTickPosZ) * pt;
        double rwx = rider.lastTickPosX + (rider.posX - rider.lastTickPosX) * pt;
        double rwy = rider.lastTickPosY + (rider.posY - rider.lastTickPosY) * pt;
        double rwz = rider.lastTickPosZ + (rider.posZ - rider.lastTickPosZ) * pt;

        // posisi kapal relatif terhadap kamera (sama kerangka dengan e.getX/Y/Z milik penumpang)
        double bx = e.getX() + (bwx - rwx);
        double by = e.getY() + (bwy - rwy);
        double bz = e.getZ() + (bwz - rwz);

        double[] s = WaveMath.sample(bwx, bwz, WaveMath.time());

        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0, s[0], 0.0);
        GlStateManager.translate(bx, by, bz);
        GlStateManager.rotate((float) (Math.toDegrees(Math.atan(s[1])) * WaveMath.tilt), 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate((float) (-Math.toDegrees(Math.atan(s[2])) * WaveMath.tilt), 1.0F, 0.0F, 0.0F);
        GlStateManager.translate(-bx, -by, -bz);
        pushed.add(rider.getEntityId());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    @SuppressWarnings("rawtypes")
    public void onPost(RenderLivingEvent.Post e) {
        if (pushed.remove(e.getEntity().getEntityId())) {
            GlStateManager.popMatrix();
        }
    }
}
