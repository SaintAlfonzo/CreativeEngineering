// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import java.util.List;

import org.slf4j.Logger;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.Theme;
import com.simibubi.create.foundation.gui.UIRenderHelper;
import com.simibubi.create.foundation.gui.element.GuiGameElement;
import com.simibubi.create.foundation.utility.Color;
import com.simibubi.create.foundation.utility.worldWrappers.WrappedWorld;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The wrench menu (#219): a ring with the looked-at block in each of its positions. Releasing the key or a left click
 * takes the pointed one, a right click closes, the wheel changes to the block's next property. From Create 6's
 * RadialWrenchMenu (MIT, NOTICE-thirdparty-create6.txt).
 */
final class WrenchMenuScreen extends Screen {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final float INNER = 50;
	private static final float OUTER = 110;
	/** Pointer distance from the center below which the pick does not change. */
	private static final float DEAD_ZONE = 45;
	private static final float BLOCK_SCALE = 24;
	private static final int HIGHLIGHT = 0xCCCC33;

	private final BlockState state;
	private final BlockPos pos;
	private final List<Integer> turns;
	/** Level of the previews' block entities: Flywheel does not instance a wrapped level, so they draw themselves. */
	private WrappedWorld previewLevel;
	private int turn;
	private List<BlockState> states = List.of();
	private BlockEntity[] previews = new BlockEntity[0];
	private int selected;
	private int ticksOpen;

	WrenchMenuScreen(BlockState state, BlockPos pos, List<Integer> turns) {
		super(Component.translatable("creativeengineering.wrench_menu.title"));
		this.state = state;
		this.pos = pos;
		this.turns = turns;
		show(0);
	}

	private void show(int index) {
		turn = index;
		states = WrenchMenuRules.states(state, rule(index).property());
		selected = 0;
		previews = new BlockEntity[states.size()];
		Minecraft mc = Minecraft.getInstance();
		if (!(state.getBlock() instanceof EntityBlock block) || mc.level == null) return;
		try {
			if (previewLevel == null) previewLevel = new WrappedWorld(mc.level);
			for (int i = 0; i < previews.length; i++) {
				BlockEntity be = block.newBlockEntity(pos, states.get(i));
				if (be != null) be.setLevel(previewLevel);
				previews[i] = be;
			}
		} catch (RuntimeException e) {
			LOGGER.warn("[creativeengineering] wrench menu: no block entity preview for {}", state, e);
			previews = new BlockEntity[states.size()];
		}
	}

	private WrenchMenuRules.Turn rule(int index) {
		return WrenchMenuRules.TURNS.get(turns.get(index));
	}

	private Component label(int index) {
		return Component.translatable("creativeengineering.wrench_menu." + rule(index).label());
	}

	@Override
	public void tick() {
		ticksOpen++;
		if (minecraft == null || minecraft.level == null || !minecraft.level.getBlockState(pos).is(state.getBlock())) onClose();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void render(PoseStack ms, int mouseX, int mouseY, float partialTick) {
		int dim = (int) (0x80 * Math.min(1, (ticksOpen + partialTick) / 20F)) << 24;
		fillGradient(ms, 0, 0, width, height, dim, dim);

		ms.pushPose();
		ms.translate(width / 2.0, height / 2.0, 0);
		float dx = mouseX - width / 2F;
		float dy = mouseY - height / 2F;
		boolean pointing = dx * dx + dy * dy > DEAD_ZONE * DEAD_ZONE;
		float angle = (float) Math.toDegrees(Math.atan2(dx, -dy)); // clockwise from the top
		float sector = 360F / states.size();
		if (pointing) {
			selected = Mth.clamp((int) (Mth.positiveModulo(angle + sector / 2, 360F) / sector), 0, states.size() - 1);
			pointer(ms, angle);
		}
		for (int i = 0; i < states.size(); i++) sector(ms, i, sector, partialTick);
		center(ms);
		ms.popPose();
	}

	private void center(PoseStack ms) {
		int text = Theme.i(Theme.Key.TEXT);
		Color shade = new Color(0xCC000000, true);
		UIRenderHelper.streak(ms, 0, 0, 0, 32, 65, shade);
		UIRenderHelper.streak(ms, 180, 0, 0, 32, 65, shade);
		if (turn > 0) {
			AllIcons.I_PRIORITY_HIGH.render(ms, -8, -46);
			drawCenteredString(ms, font, label(turn - 1), 0, -30, text);
		}
		if (turn < turns.size() - 1) {
			AllIcons.I_PRIORITY_LOW.render(ms, -8, 30);
			drawCenteredString(ms, font, label(turn + 1), 0, 22, text);
		}
		drawCenteredString(ms, font, title, 0, -9, text);
		drawCenteredString(ms, font, label(turn), 0, 2, text);
	}

	private void sector(PoseStack ms, int i, float sector, float partialTick) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) return;
		boolean picked = i == selected;
		int rgb = picked ? HIGHLIGHT : 0xFFFFFF;
		ms.pushPose();
		ms.mulPose(Vector3f.ZP.rotationDegrees(i * sector));
		if (picked) ring(ms, OUTER + 2, OUTER + 3, sector, argb(0.45F, rgb), argb(0.45F, rgb));
		ring(ms, INNER, OUTER, sector, argb(picked ? 0.12F : 0.05F, rgb), argb(picked ? 0.45F : 0.3F, rgb));
		ring(ms, INNER - 3, INNER - 2, sector, argb(0.5F, rgb), argb(0.5F, rgb));
		if (states.size() > 1) divider(ms, sector / 2);

		ms.translate(0, -(INNER + OUTER) / 2, 100);
		ms.mulPose(Vector3f.ZP.rotationDegrees(-i * sector));
		block(ms, i, player.getViewXRot(partialTick), player.getViewYRot(partialTick) + 180, partialTick);
		if (picked) {
			ms.translate(0, 0, 50);
			String value = WrenchMenuRules.valueName(states.get(i), rule(turn).property());
			drawCenteredString(ms, font, Component.translatable("creativeengineering.wrench_menu.value." + value), 0, 15, Theme.i(Theme.Key.TEXT));
		}
		ms.popPose();
	}

	/** The block's model, then its block entity (shafts in casings, wheels and the like), turned as the player sees the world. */
	private void block(PoseStack ms, int i, float xRot, float yRot, float partialTick) {
		GuiGameElement.of(states.get(i)).rotateBlock(xRot, yRot, 0).scale(BLOCK_SCALE)
				.at(-BLOCK_SCALE / 2, BLOCK_SCALE / 2).render(ms);
		BlockEntity be = previews[i];
		if (be == null) return;
		BlockEntityRenderer<BlockEntity> renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(be);
		if (renderer == null) return;
		// the renderer gets its own stack: one that throws leaves pushed poses behind
		PoseStack own = new PoseStack();
		own.last().pose().load(ms.last().pose());
		own.last().normal().load(ms.last().normal());
		own.translate(-BLOCK_SCALE / 2, BLOCK_SCALE / 2, 0);
		own.scale(BLOCK_SCALE, BLOCK_SCALE, BLOCK_SCALE);
		UIRenderHelper.flipForGuiRender(own);
		own.translate(0.5, 0.5, 0.5);
		own.mulPose(Vector3f.XP.rotationDegrees(xRot));
		own.mulPose(Vector3f.YP.rotationDegrees(yRot));
		own.translate(-0.5, -0.5, -0.5);
		MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
		try {
			renderer.render(be, partialTick, own, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
		} catch (RuntimeException e) {
			LOGGER.warn("[creativeengineering] wrench menu: block entity preview of {} failed", states.get(i), e);
			previews[i] = null;
		}
		buffers.endBatch();
	}

	private static int argb(float alpha, int rgb) {
		return (int) (alpha * 255) << 24 | rgb;
	}

	private static BufferBuilder begin(VertexFormat.Mode mode) {
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableTexture();
		RenderSystem.disableCull();
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		BufferBuilder buf = Tesselator.getInstance().getBuilder();
		buf.begin(mode, DefaultVertexFormat.POSITION_COLOR);
		return buf;
	}

	private static void end(BufferBuilder buf) {
		BufferUploader.drawWithShader(buf.end());
		RenderSystem.enableCull();
		RenderSystem.enableTexture();
	}

	/** A part of a ring, {@code arc} degrees wide around the top. */
	private static void ring(PoseStack ms, float inner, float outer, float arc, int innerColor, int outerColor) {
		Matrix4f m = ms.last().pose();
		BufferBuilder buf = begin(VertexFormat.Mode.TRIANGLE_STRIP);
		int steps = Math.max(1, Mth.ceil(arc / 5));
		for (int s = 0; s <= steps; s++) {
			double a = Math.toRadians(-arc / 2 + arc * s / steps);
			float x = (float) Math.sin(a);
			float y = (float) -Math.cos(a);
			buf.vertex(m, x * inner, y * inner, 0).color(innerColor).endVertex();
			buf.vertex(m, x * outer, y * outer, 0).color(outerColor).endVertex();
		}
		end(buf);
	}

	/** The line between two sectors, fading to both ends. */
	private static void divider(PoseStack ms, float degrees) {
		ms.pushPose();
		ms.mulPose(Vector3f.ZP.rotationDegrees(degrees));
		ms.translate(0, 0, 10);
		Matrix4f m = ms.last().pose();
		BufferBuilder buf = begin(VertexFormat.Mode.TRIANGLE_STRIP);
		for (float[] p : new float[][] {{INNER - 5, 0.15F}, {INNER + 20, 0.5F}, {OUTER + 10, 0.15F}}) {
			buf.vertex(m, -0.25F, -p[0], 0).color(argb(p[1], 0xFFFFFF)).endVertex();
			buf.vertex(m, 0.25F, -p[0], 0).color(argb(p[1], 0xFFFFFF)).endVertex();
		}
		end(buf);
		ms.popPose();
	}

	private static void pointer(PoseStack ms, float degrees) {
		ms.pushPose();
		ms.mulPose(Vector3f.ZP.rotationDegrees(degrees));
		ms.translate(0, -INNER - 3, 15);
		Matrix4f m = ms.last().pose();
		BufferBuilder buf = begin(VertexFormat.Mode.TRIANGLE_FAN);
		buf.vertex(m, 0, 0, 0).color(0xBFCCCCCC).endVertex();
		for (float[] p : new float[][] {{5, 5}, {3, 4.5F}, {0, 4.2F}, {-3, 4.5F}, {-5, 5}}) {
			buf.vertex(m, p[0], p[1], 0).color(0x66CCCCCC).endVertex();
		}
		end(buf);
		ms.popPose();
	}

	@Override
	public void removed() {
		WrenchMenuKey.closed();
	}

	private void submit() {
		BlockState pick = states.get(selected);
		if (pick != state) Create6Net.sendTurn(pos, turns.get(turn), WrenchMenuRules.valueName(pick, rule(turn).property()));
		onClose();
	}

	@Override
	public boolean keyReleased(int key, int scanCode, int modifiers) {
		if (!WrenchMenuKey.KEY.matches(key, scanCode)) return super.keyReleased(key, scanCode, modifiers);
		submit();
		return true;
	}

	@Override
	public boolean mouseReleased(double x, double y, int button) {
		if (!WrenchMenuKey.KEY.matchesMouse(button)) return super.mouseReleased(x, y, button);
		submit();
		return true;
	}

	@Override
	public boolean mouseClicked(double x, double y, int button) {
		if (button == 0) submit();
		else if (button == 1) onClose();
		else return super.mouseClicked(x, y, button);
		return true;
	}

	@Override
	public boolean mouseScrolled(double x, double y, double delta) {
		int next = turn - (int) Math.signum(delta);
		if (next < 0 || next >= turns.size() || next == turn) return false;
		show(next);
		return true;
	}
}
