package me.cominixo.betterf3.modules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HelpModuleTest {
    @Test
    void formatsDefaultAndRemappedDebugOptionsBindings() {
        assertEquals("F3 + F6", HelpModule.formatShortcut("F3", false, "F6", false));
        assertEquals("F4 + K", HelpModule.formatShortcut("F4", false, "K", false));
    }

    @Test
    void handlesUnboundModifierAndAction() {
        assertEquals("F6", HelpModule.formatShortcut("Not bound", true, "F6", false));
        assertEquals("Not bound", HelpModule.formatShortcut("F3", false, "Not bound", true));
    }
}
