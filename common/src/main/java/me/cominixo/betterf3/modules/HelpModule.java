package me.cominixo.betterf3.modules;

import com.electronwill.nightconfig.core.Config;
import me.cominixo.betterf3.utils.DebugLine;
import me.cominixo.betterf3.utils.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.TextColor;

/**
 * The Help module.
 */
public class HelpModule extends BaseModule {

    /**
     * Default enabled color.
     */
    public final TextColor defaultEnabledColor = legacyColor(ChatFormatting.GREEN);

    /**
     * Default disabled color.
     */
    public final TextColor defaultDisabledColor = legacyColor(ChatFormatting.RED);

    /**
     * Enabled color.
     */
    public TextColor enabledColor;

    /**
     * Disabled color.
     */
    public TextColor disabledColor;

    /**
     * Instantiates a new Help module.
     */
    public HelpModule() {
        this.defaultNameColor = TextColor.fromRgb(0xfdfd96);
        this.defaultValueColor = legacyColor(ChatFormatting.AQUA);

        this.nameColor = defaultNameColor;
        this.valueColor = defaultValueColor;
        this.enabledColor = this.defaultEnabledColor;
        this.disabledColor = this.defaultDisabledColor;

        lines.add(new DebugLine("pie_graph_new"));
        lines.add(new DebugLine("fps_tps_new"));
        lines.add(new DebugLine("ping"));
        final DebugLine debugOptions = new DebugLine("help");
        debugOptions.name(I18n.get("key.debug.debugOptions"));
        lines.add(debugOptions);

        for (final DebugLine line : lines) {
            line.inReducedDebug = true;
        }
    }

    /**
     * Updates the Help module.
     *
     * @param client the Minecraft client
     */
    public void update(final Minecraft client) {

        final String visible = I18n.get("text.betterf3.line.visible");
        final String hidden = I18n.get("text.betterf3.line.hidden");

        // Pie Graph (F3+1)
        lines.get(0)
                .value(
                        client.getDebugOverlay().showProfilerChart()
                                ? Utils.styledText(visible, this.enabledColor)
                                : Utils.styledText(hidden, this.disabledColor));

        // FPS / TPS (F3+2)
        lines.get(1)
                .value(
                        client.getDebugOverlay().renderFpsCharts
                                ? Utils.styledText(visible, this.enabledColor)
                                : Utils.styledText(hidden, this.disabledColor));

        // Ping / Bandwidth (F3+3)
        lines.get(2)
                .value(
                        client.getDebugOverlay().showNetworkCharts()
                                ? Utils.styledText(visible, this.enabledColor)
                                : Utils.styledText(hidden, this.disabledColor));

        // Minecraft 26.4 removed the old F3 + Q help list; use the actual debug options binding.
        final KeyMapping modifier = client.options.keyDebugModifier;
        final KeyMapping debugOptions = client.options.keyDebugDebugOptions;
        lines.get(3).name(I18n.get("key.debug.debugOptions"));
        lines.get(3)
                .value(formatShortcut(
                        modifier.getTranslatedKeyMessage().getString(),
                        modifier.isUnbound(),
                        debugOptions.getTranslatedKeyMessage().getString(),
                        debugOptions.isUnbound()));
    }

    // Display the translated unbound key label alone if the action is unbound.
    static String formatShortcut(
            final String modifier, final boolean modifierUnbound, final String key, final boolean keyUnbound) {
        return modifierUnbound || keyUnbound ? key : modifier + " + " + key;
    }

    @Override
    protected void loadModuleConfig(final Config moduleConfig) {
        this.enabledColor = readColor(moduleConfig, "enabled_color", this.defaultEnabledColor);
        this.disabledColor = readColor(moduleConfig, "disabled_color", this.defaultDisabledColor);
    }

    @Override
    protected void saveModuleConfig(final Config moduleConfig) {
        writeColor(moduleConfig, "enabled_color", this.enabledColor);
        writeColor(moduleConfig, "disabled_color", this.disabledColor);
    }
}
