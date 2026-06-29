package com.scrili.capturepoint.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.scrili.capturepoint.network.SyncPointsPacket;
import com.scrili.capturepoint.point.CapturePoint;
import com.scrili.capturepoint.team.Team;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(Dist.CLIENT)
public class CapturePointHud {

    private static final ResourceLocation PLAYER_ICON =
        new ResourceLocation("capturepoint", "textures/hud/player.png");

    private static final ResourceLocation LOCK_ICON =
        new ResourceLocation("capturepoint", "textures/hud/lock.png");

    private static final int W        = 32;
    private static final int H        = 32;
    private static final int GAP      = 8;
    private static final int TOP_Y    = 12; // leave room for triangle above
    private static final int TRI_H    = 7;  // triangle height in pixels

    @SubscribeEvent
    public static void onRenderGui(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.HOTBAR.type()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;

        List<SyncPointsPacket.PointData> points = ClientPointData.POINTS;
        if (points.isEmpty()) return;

        GuiGraphics gfx = event.getGuiGraphics();
        int screenW = mc.getWindow().getGuiScaledWidth();
        int count   = points.size();
        int totalW  = count * W + (count - 1) * GAP;

        // Scale down to 70%
        float scale = 0.7f;
        gfx.pose().pushPose();
        gfx.pose().scale(scale, scale, 1f);

        // Recalculate startX in scaled space
        int scaledScreenW = (int)(screenW / scale);
        int startX = (scaledScreenW - totalW) / 2;

        for (int i = 0; i < count; i++) {
            drawCard(gfx, points.get(i), startX + i * (W + GAP), TOP_Y);
        }

        gfx.pose().popPose();
    }

    private static void drawCard(GuiGraphics gfx, SyncPointsPacket.PointData p, int x, int y) {
        Team owner    = ClientPointData.ownerOf(p);
        Team capturer = ClientPointData.capturerOf(p);
        CapturePoint.State state = ClientPointData.stateOf(p);

        Team attacker = (state == CapturePoint.State.LOSING)
            ? (owner == Team.RED ? Team.BLUE : Team.RED)
            : capturer;
        boolean capturing = (state == CapturePoint.State.CAPTURING || state == CapturePoint.State.LOSING)
                            && attacker != null;

        // ── Triangle above card (shown when capturing) ────────────────────
        if (capturing) {
            int triColor = attacker == Team.RED ? 0xFFDD3333 : 0xFF3366DD;
            // pulsing alpha
            float pulse = (float)(Math.sin(System.currentTimeMillis() / 250.0) * 0.5 + 0.5);
            int alpha = (int)(0x99 + 0x66 * pulse);
            triColor = (alpha << 24) | (triColor & 0x00FFFFFF);
            drawTriangleDown(gfx, x + W / 2, y - 2, TRI_H, triColor);
        }

        // ── Background (rounded style) ────────────────────────────────────
        int bgColor = owner == Team.RED  ? 0xBBAA3333
                    : owner == Team.BLUE ? 0xBB4466AA
                    : 0xBB556677;
        if (!capturing) {
            drawRoundedRect(gfx, x, y, W, H, bgColor);
        }

        // ── Capture fill: right→left ──────────────────────────────────────
        if (capturing) {
            float anim = HudAnimState.get(p.id());
            // right side = owner color, left side (attacker) grows from left
            int rightColor = owner == Team.RED  ? 0xBBAA3333
                           : owner == Team.BLUE ? 0xBB4466AA
                           : 0xBB8899BB;
            int fillColor  = attacker == Team.RED ? 0xBBCC4444 : 0xBB4466BB;

            // draw full background (owner/right color)
            drawRoundedRect(gfx, x, y, W, H, rightColor);

            // draw attacker fill from left, width grows with anim
            int fillW = (int)(W * anim);
            if (fillW > 0) {
                // clip to rounded rect bounds per row
                for (int row = 0; row < H; row++) {
                    int minX = (row < 2 || row >= H - 2) ? x + 2 : x;
                    int maxX = (row < 2 || row >= H - 2) ? x + W - 2 : x + W;
                    int end = Math.min(x + fillW, maxX);
                    if (end > minX) {
                        gfx.fill(minX, y + row, end, y + row + 1, fillColor);
                    }
                }
            }
        }

        // ── White border (rounded) ────────────────────────────────────────
        int borderColor;
        if (capturing) {
            float pulse = (float)(Math.sin(System.currentTimeMillis() / 300.0) * 0.5 + 0.5);
            int alpha = (int)(0xBB + 0x44 * pulse);
            borderColor = (alpha << 24) | 0xFFFFFF;
        } else if (state == CapturePoint.State.CONTESTED) {
            borderColor = 0xFFDDAA00;
        } else {
            borderColor = 0xFFEEEEEE; // white border like screenshot
        }
        drawRoundedBorder(gfx, x, y, W, H, borderColor);

        // ── Display name below card ───────────────────────────────────────
        var nameFont = Minecraft.getInstance().font;
        String name = p.displayName();
        int nameW = nameFont.width(name);
        int nameX = x + (W - nameW) / 2;
        int nameY = y + H + 2;
        gfx.drawString(nameFont, name, nameX, nameY, 0xFFFFFFFF, true);

        // ── Lock overlay (shown when point is locked for local player's team) ──
        boolean showLock = (ClientPointData.LOCAL_TEAM == Team.RED && p.lockedForRed())
                        || (ClientPointData.LOCAL_TEAM == Team.BLUE && p.lockedForBlue())
                        || (ClientPointData.LOCAL_TEAM == null && (p.lockedForRed() || p.lockedForBlue()));
        if (showLock) {
            int lockSize = 16;
            int lx = x + (W - lockSize) / 2;
            int ly = y + (H - lockSize) / 2;
            RenderSystem.setShaderColor(1f, 1f, 1f, 0.9f);
            gfx.blit(LOCK_ICON, lx, ly, 0, 0, lockSize, lockSize, lockSize, lockSize);
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            return; // don't draw player icon on locked point
        }

        // ── Player icon + count (inside card, shown during capture) ──────
        boolean isActive = state == CapturePoint.State.CAPTURING
                        || state == CapturePoint.State.LOSING
                        || state == CapturePoint.State.CONTESTED;
        int total = p.redCount() + p.blueCount();
        if (isActive && total > 0) {
            var font = Minecraft.getInstance().font;
            String countStr = "x" + total;
            int iconSize = 16;
            int countW = font.width(countStr);
            int blockW = iconSize + 2 + countW;
            int ix = x + (W - blockW) / 2;
            int iy = y + (H - iconSize) / 2;

            // always grey, no team tint
            RenderSystem.setShaderColor(0.75f, 0.75f, 0.75f, 1.0f);
            gfx.blit(PLAYER_ICON, ix, iy, 0, 0, iconSize, iconSize, iconSize, iconSize);
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

            // count text vertically centered with icon
            int textY = iy + (iconSize - font.lineHeight) / 2;
            gfx.drawString(font, countStr, ix + iconSize + 2, textY, 0xFFFFFFFF, true);
        }
    }

    /**
     * Filled rounded rectangle — corners cut by 2px like the screenshot style.
     */
    private static void drawRoundedRect(GuiGraphics gfx, int x, int y, int w, int h, int color) {
        int c = 2; // corner cut size
        gfx.fill(x + c, y,     x + w - c, y + h,     color); // center column
        gfx.fill(x,     y + c, x + c,     y + h - c, color); // left strip
        gfx.fill(x + w - c, y + c, x + w, y + h - c, color); // right strip
    }

    /**
     * Rounded border — 1px white outline with cut corners.
     */
    private static void drawRoundedBorder(GuiGraphics gfx, int x, int y, int w, int h, int color) {
        int c = 2;
        // top & bottom
        gfx.fill(x + c, y,         x + w - c, y + 1,     color);
        gfx.fill(x + c, y + h - 1, x + w - c, y + h,     color);
        // left & right
        gfx.fill(x,         y + c, x + 1,     y + h - c, color);
        gfx.fill(x + w - 1, y + c, x + w,     y + h - c, color);
        // corner dots
        gfx.fill(x + 1,     y + 1,     x + 2,     y + 2,     color);
        gfx.fill(x + w - 2, y + 1,     x + w - 1, y + 2,     color);
        gfx.fill(x + 1,     y + h - 2, x + 2,     y + h - 1, color);
        gfx.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, color);
    }

    /**
     * Draw a downward-pointing triangle centered at (cx, tipY).
     * The tip points down, base is at top.
     */
    private static void drawTriangleDown(GuiGraphics gfx, int cx, int tipY, int h, int color) {
        // row 0 = base (widest), row h-1 = tip (1px)
        for (int row = 0; row < h; row++) {
            int halfW = h - row; // decreases toward tip
            int ry = tipY - (h - 1 - row); // tip is at tipY, base is above
            gfx.fill(cx - halfW, ry, cx + halfW, ry + 1, color);
        }
    }
}
