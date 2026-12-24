package me.cominixo.betterf3.mixin;

import static me.cominixo.betterf3.utils.Utils.START_X_POS;
import static me.cominixo.betterf3.utils.Utils.closingAnimation;
import static me.cominixo.betterf3.utils.Utils.lastAnimationUpdate;
import static me.cominixo.betterf3.utils.Utils.xPos;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import me.cominixo.betterf3.config.GeneralOptions;
import me.cominixo.betterf3.modules.SystemModule;
import me.cominixo.betterf3.utils.DebugRenderer;
import me.cominixo.betterf3.utils.DebugStatistics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debug.DebugColumn;
import net.minecraft.client.gui.components.debug.DebugGroupContents;
import net.minecraft.client.gui.components.debug.DebugGroups;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adapts the 26.4 grouped debug overlay to BetterF3's two-column renderer. */
@Mixin(DebugScreenOverlay.class)
@SuppressWarnings("NullAway.Init")
public abstract class DebugMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private Font font;

    @Shadow
    @Final
    private DebugColumn leftColumn;

    @Unique
    private boolean betterf3$replaceText;

    @Unique
    private int betterf3$width;

    @Unique
    private final List<String> betterf3$leftLines = new ArrayList<>();

    @Unique
    private final List<String> betterf3$rightLines = new ArrayList<>();

    @Unique
    private final List<DebugGroupContents> betterf3$leftCustom = new ArrayList<>();

    @Unique
    private final List<DebugGroupContents> betterf3$rightCustom = new ArrayList<>();

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void betterf3$begin(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
        this.betterf3$replaceText = !GeneralOptions.disableMod && this.minecraft.debugEntries.isOverlayVisible();
        this.betterf3$width = 0;
        this.betterf3$leftLines.clear();
        this.betterf3$rightLines.clear();
        this.betterf3$leftCustom.clear();
        this.betterf3$rightCustom.clear();
    }

    // The enabled-entry list can be empty, but BetterF3's own modules still need to render.
    @Redirect(
            method = "extractRenderState",
            at = @At(value = "INVOKE", target = "Ljava/util/Collection;isEmpty()Z", ordinal = 0))
    private boolean betterf3$allowEmptyEntries(final Collection<?> entries) {
        return !this.betterf3$replaceText && entries.isEmpty();
    }

    // Vanilla resolves each entry and groups its content before assigning it to a column.
    @Redirect(
            method = "extractRenderState",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/components/debug/DebugColumn;add(Lnet/minecraft/client/gui/components/debug/DebugGroupContents;Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;I)V"))
    private void betterf3$collect(
            final DebugColumn column,
            final DebugGroupContents contents,
            final GuiGraphicsExtractor graphics,
            final Font font,
            final int width) {
        if (!this.betterf3$replaceText) {
            column.add(contents, graphics, font, width);
            return;
        }
        this.betterf3$width = width;
        final boolean left = column == this.leftColumn;
        final List<String> lines = left ? this.betterf3$leftLines : this.betterf3$rightLines;
        if (contents.group() == DebugGroups.MISC || contents.group() == DebugGroups.PRIORITY) {
            final boolean priority = contents.group() == DebugGroups.PRIORITY;
            for (final String line : contents.lines()) {
                if (!priority || !DebugStatistics.isDuplicatePriorityLine(line)) {
                    lines.add(line);
                }
            }
            contents.facts().forEach(fact -> {
                final String name = fact.getFirst();
                final boolean duplicateGpu = "GPU Utilization".equals(name) && SystemModule.requestsGpuUtilization();
                if (priority || (!DebugStatistics.isDuplicateMiscFact(name) && !duplicateGpu)) {
                    lines.add(name + ": " + fact.getSecond().getString());
                }
            });
        }
        if (!contents.customRenderers().isEmpty()) {
            (left ? this.betterf3$leftCustom : this.betterf3$rightCustom).add(contents);
        }
    }

    // This is the second stratum boundary in 26.4: after text groups and before chart extraction.
    // The vanilla debug GUI scale is already applied to the matrix at this point.
    @Inject(
            method = "extractRenderState",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;nextStratum()V",
                            ordinal = 1))
    private void betterf3$draw(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
        if (!this.betterf3$replaceText || !this.minecraft.debugEntries.isOverlayVisible()) {
            return;
        }
        final float scale = (float) GeneralOptions.fontScale;
        final int width = this.betterf3$width > 0 ? this.betterf3$width : this.betterf3$overlayWidth(graphics);
        final List<Component> left =
                DebugRenderer.newText(this.minecraft, true, this.betterf3$leftLines, this.betterf3$rightLines);
        final List<Component> right =
                DebugRenderer.newText(this.minecraft, false, this.betterf3$leftLines, this.betterf3$rightLines);
        graphics.pose().pushMatrix();
        try {
            graphics.pose().scale(scale, scale);
            DebugRenderer.drawLeftText(left, graphics, width, this.font, null);
            DebugRenderer.drawRightText(right, graphics, width, this.font, null);
        } finally {
            graphics.pose().popMatrix();
        }
        // Keep native graphical entries (for example the lightmap) beneath the custom text.
        this.betterf3$drawCustom(this.betterf3$leftCustom, graphics, DebugColumn.Side.LEFT, width, (int)
                Math.ceil((left.size() * 9 + 2) * scale));
        this.betterf3$drawCustom(this.betterf3$rightCustom, graphics, DebugColumn.Side.RIGHT, width, (int)
                Math.ceil((right.size() * 9 + 2) * scale));
    }

    @Unique
    private int betterf3$overlayWidth(final GuiGraphicsExtractor graphics) {
        final var window = this.minecraft.getWindow();
        final int guiScale = window.getGuiScale();
        int debugScale = this.minecraft.options.debugGuiScale().get();
        if (debugScale == -1) {
            debugScale = guiScale;
        } else if (debugScale == 0) {
            debugScale = window.calculateScale(0, this.minecraft.isEnforceUnicode()) / 2;
        } else {
            debugScale = window.calculateScale(debugScale, this.minecraft.isEnforceUnicode());
        }
        return debugScale > 0 && debugScale < guiScale ? window.getWidth() / debugScale : graphics.guiWidth();
    }

    @Unique
    private void betterf3$drawCustom(
            final List<DebugGroupContents> groups,
            final GuiGraphicsExtractor graphics,
            final DebugColumn.Side side,
            final int width,
            int y) {
        for (final DebugGroupContents group : groups) {
            final var graphical = new DebugGroupContents(group.group(), List.of(), List.of(), group.customRenderers());
            final var bounds = graphical.extract(graphics, y, this.font, side, width);
            y += bounds.getHeight() + 2;
        }
    }

    /**
     * Renders the animation.
     *
     * @param graphics Draw Context
     * @param ci Callback info
     */
    @Inject(
            method = "extractRenderState",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/util/profiling/ProfilerFiller;push(Ljava/lang/String;)V"))
    public void renderAnimation(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {

        if (!this.betterf3$replaceText) {
            return;
        }
        if (!GeneralOptions.enableAnimations) {
            return;
        } // Only displays the animation if set to true

        final long time = Util.getMillis();
        if (time - lastAnimationUpdate >= 10 && (xPos != 0 || closingAnimation)) {

            int i = ((START_X_POS / 2 + xPos) / 10) - 9;

            if (xPos != 0 && !closingAnimation) {
                xPos = (int) (xPos / GeneralOptions.animationSpeed);
                xPos -= i;
            }

            if (i == 0) {
                i = 1;
            }

            if (closingAnimation) {

                xPos += i;
                xPos = (int) (xPos * GeneralOptions.animationSpeed);

                if (xPos >= 300) {
                    closingAnimation = false;
                    this.minecraft.debugEntries.isOverlayVisible = false;
                    this.minecraft.debugEntries.rebuildCurrentList();
                }
            }

            lastAnimationUpdate = time;
        }
    }
}
