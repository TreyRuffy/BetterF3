package me.cominixo.betterf3.mixin;

import me.cominixo.betterf3.config.GeneralOptions;
import me.cominixo.betterf3.config.gui.modules.ModulesScreen;
import me.cominixo.betterf3.modules.SystemModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Enables Minecraft's native GPU measurement when BetterF3 displays the corresponding statistic. */
@Mixin(Minecraft.class)
public abstract class GpuUtilizationMixin {

    @Redirect(
            method = "renderFrame",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/components/debug/DebugScreenEntryList;isCurrentlyEnabled(Lnet/minecraft/resources/ResourceKey;)Z"),
            require = 1)
    private boolean betterf3$requestGpuTiming(
            final DebugScreenEntryList entries, final ResourceKey<DebugScreenEntry> entry) {
        // Preserve the native setting and profiling pipeline without modifying the saved debug profile.
        if (entries.isCurrentlyEnabled(entry)) {
            return true;
        }
        if (!DebugScreenEntries.GPU_UTILIZATION.equals(entry)
                || GeneralOptions.disableMod
                || !entries.isOverlayVisible()) {
            return false;
        }
        final Minecraft client = (Minecraft) (Object) this;
        return client.level != null
                && (client.gui.screen() == null
                        || client.gui.screen() instanceof ModulesScreen
                        || client.gui.screen() instanceof ChatScreen)
                && SystemModule.requestsGpuUtilization();
    }
}
