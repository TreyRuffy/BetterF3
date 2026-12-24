package me.cominixo.betterf3.modules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import me.cominixo.betterf3.utils.DebugStatistics;
import me.cominixo.betterf3.utils.DebugStatistics.SectionCounts;
import org.junit.jupiter.api.Test;

class DebugStatisticsTest {

    @Test
    void acceptsVanillaAndSodiumSectionFacts() {
        assertEquals(
                Optional.of(new SectionCounts(3650, 101400)),
                DebugStatistics.sectionCounts(emit -> emit.accept(
                        "Chunk Sections", fact -> fact.value(3650).text(" / ").value(101400))));
        assertEquals(
                Optional.of(new SectionCounts(3650, 28740)),
                DebugStatistics.sectionCounts(emit -> emit.accept(
                        "Chunk Sections", fact -> fact.value(3650).text(" /").value(28740))));
    }

    @Test
    void rejectsImpossibleAndMissingCounts() {
        assertTrue(DebugStatistics.parseSectionCounts("3650 / 1").isEmpty());
        assertTrue(DebugStatistics.parseSectionCounts("unknown").isEmpty());
        assertTrue(DebugStatistics.parseSectionCounts("2147483648 / 2147483648").isEmpty());
        assertTrue(DebugStatistics.sectionCounts(emit -> {}).isEmpty());
        assertEquals(Optional.of(new SectionCounts(0, 0)), DebugStatistics.parseSectionCounts("0/0"));
    }

    @Test
    void filtersNativeDuplicatesWithoutHidingOtherModInformation() {
        assertTrue(DebugStatistics.isDuplicatePriorityLine("Minecraft 26.4 (26.4/fabric)"));
        assertTrue(DebugStatistics.isDuplicatePriorityLine("430 fps T: inf"));
        assertFalse(DebugStatistics.isDuplicatePriorityLine("p50=780 p98=469 p99.5=483 fps"));
        assertFalse(DebugStatistics.isDuplicatePriorityLine("BetterF3 Version: 20.0.1-dev.2"));
        assertTrue(DebugStatistics.isDuplicateMiscFact("Server"));
        assertTrue(DebugStatistics.isDuplicateMiscFact("Packets"));
        assertFalse(DebugStatistics.isDuplicateMiscFact("Server Chunk Cache"));
        assertFalse(DebugStatistics.isDuplicateMiscFact("Packet Loss"));
    }
}
