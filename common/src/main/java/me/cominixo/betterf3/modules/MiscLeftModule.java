package me.cominixo.betterf3.modules;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import me.cominixo.betterf3.utils.DebugLineList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.TextColor;

/**
 * The Misc left module.
 */
public class MiscLeftModule extends BaseModule {

    private static final List<String> VANILLA_DEBUG_LEFT = Arrays.asList(
            "Minecraft",
            "Integrated",
            "C:",
            "E:",
            "P:",
            "Client",
            "ServerChunkCache:",
            "minecraft:overworld",
            "XYZ:",
            "Block:",
            "Chunk:",
            "Facing:",
            "Waiting",
            "SC:",
            "Sounds:",
            "CH",
            "SH",
            "Server Light:",
            "Biome:",
            "Local Difficulty:",
            "Chunks[");

    /**
     * Instantiates a new Misc left module.
     */
    public MiscLeftModule() {
        this.defaultNameColor = TextColor.fromRgb(0xfdfd96);
        this.defaultValueColor = legacyColor(ChatFormatting.AQUA);

        this.nameColor = defaultNameColor;
        this.valueColor = defaultValueColor;

        final DebugLineList leftDebugLines = new DebugLineList("misc_left");
        leftDebugLines.inReducedDebug = true;

        lines.add(leftDebugLines);
    }

    /**
     * Does nothing.
     *
     * @param client the Minecraft client
     */
    public void update(final Minecraft client) {
        // Do nothing
    }

    /**
     * Updates the lines.
     *
     * @param immutableLines the input lines
     */
    public void update(final List<String> immutableLines) {
        final List<String> lines = new ArrayList<>(immutableLines);

        // Filter legacy vanilla lines without modifying the caller's data.
        lines.removeIf(line -> {
            if (line.isEmpty() || (line.contains("tx") && line.contains("rx"))) {
                return true;
            }
            final String[] words = line.split(" ");
            return (words.length > 1 && words[1].equals("fps"))
                    || VANILLA_DEBUG_LEFT.stream().anyMatch(line::startsWith);
        });
        ((DebugLineList) this.lines.getFirst()).values(lines);
    }
}
