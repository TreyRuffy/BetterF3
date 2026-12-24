package me.cominixo.betterf3.modules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.ChatFormatting;
import org.junit.jupiter.api.Test;

class GpuUtilizationTest {

    @Test
    void requestsTimingOnlyForEnabledSystemModuleAndGpuLine() {
        final SystemModule system = new SystemModule();
        assertFalse(SystemModule.requestsGpuUtilization(List.of()));
        assertFalse(SystemModule.requestsGpuUtilization(List.of(new HelpModule())));
        assertTrue(SystemModule.requestsGpuUtilization(List.of(system)));
        system.enabled = false;
        assertFalse(SystemModule.requestsGpuUtilization(List.of(system)));
        system.enabled = true;
        final var gpu = system.lines().stream()
                .filter(line -> "gpu_utilization".equals(line.id()))
                .findFirst()
                .orElseThrow();
        gpu.enabled = false;
        assertFalse(SystemModule.requestsGpuUtilization(List.of(system)));
        gpu.enabled = true;
        assertTrue(SystemModule.requestsGpuUtilization(List.of(system)));
    }

    @Test
    void formatsOnlyValidNativeGpuMeasurements() {
        assertEquals("65%", SystemModule.gpuUtilization(64.6));
        assertEquals("100%", SystemModule.gpuUtilization(100.0));
        assertEquals(ChatFormatting.RED + "100%", SystemModule.gpuUtilization(105.0));
        assertEquals("N/A", SystemModule.gpuUtilization(0.0));
        assertEquals("N/A", SystemModule.gpuUtilization(-1.0));
        assertEquals("N/A", SystemModule.gpuUtilization(Double.NaN));
        assertEquals("N/A", SystemModule.gpuUtilization(Double.POSITIVE_INFINITY));
    }
}
