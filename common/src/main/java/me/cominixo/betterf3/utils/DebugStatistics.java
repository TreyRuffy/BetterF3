package me.cominixo.betterf3.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import net.minecraft.client.gui.components.debug.DebugFact;

/** Adapts the structured 26.4 debug statistics to BetterF3 modules. */
public final class DebugStatistics {
    private static final Pattern SECTION_COUNTS = Pattern.compile("(\\d+)\\s*/\\s*(\\d+)");
    private static final Pattern VANILLA_VERSION = Pattern.compile("Minecraft \\S+ \\(.*\\)");
    private static final Pattern VANILLA_FPS = Pattern.compile("\\d+ fps(?: T:.*)?");

    private DebugStatistics() {
        // Utility class
    }

    /**
     * A pair of counts supplied by the same renderer.
     *
     * @param rendered the rendered section count
     * @param total the renderer's total section count
     */
    public record SectionCounts(int rendered, int total) {}

    /**
     * Reads the native renderer's chunk section fact, if present and valid.
     *
     * @param statistics the renderer's fact provider
     * @return the available, valid section counts
     */
    public static Optional<SectionCounts> sectionCounts(
            final Consumer<BiConsumer<String, Consumer<DebugFact>>> statistics) {
        final List<SectionCounts> counts = new ArrayList<>(1);
        statistics.accept((name, fill) -> {
            if ("Chunk Sections".equals(name)) {
                final DebugFact fact = new DebugFact();
                fill.accept(fact);
                parseSectionCounts(fact.result().getString()).ifPresent(counts::add);
            }
        });
        return counts.stream().findFirst();
    }

    /**
     * Rejects unknown formats and impossible totals rather than displaying fabricated numbers.
     *
     * @param value the native fact value
     * @return the parsed counts, or an empty result if invalid
     */
    public static Optional<SectionCounts> parseSectionCounts(final String value) {
        final var matcher = SECTION_COUNTS.matcher(value.strip());
        if (!matcher.matches()) {
            return Optional.empty();
        }
        try {
            final int rendered = Integer.parseInt(matcher.group(1));
            final int total = Integer.parseInt(matcher.group(2));
            return rendered <= total ? Optional.of(new SectionCounts(rendered, total)) : Optional.empty();
        } catch (final NumberFormatException exception) {
            return Optional.empty();
        }
    }

    /**
     * Identifies vanilla priority lines already provided by the Minecraft and FPS modules.
     *
     * @param line the native priority line
     * @return whether the line duplicates a BetterF3 module
     */
    public static boolean isDuplicatePriorityLine(final String line) {
        return VANILLA_VERSION.matcher(line).matches()
                || VANILLA_FPS.matcher(line).matches();
    }

    /**
     * Identifies vanilla MISC facts already provided by the Server module.
     *
     * @param name the native fact name
     * @return whether the fact duplicates a BetterF3 module
     */
    public static boolean isDuplicateMiscFact(final String name) {
        return "Server".equals(name) || "Packets".equals(name);
    }
}
