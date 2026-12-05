package wynntitles.config;

import java.util.concurrent.atomic.AtomicReference;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.minecraft.world.InteractionResult;

/** Player-facing options, edited through Mod Menu with a Cloth Config screen. */
@Config(name = "wynntitles")
public class WynnTitlesConfig implements ConfigData {
	@ConfigEntry.Gui.Tooltip
	public boolean showTitles = true;

	@ConfigEntry.Gui.Tooltip
	public boolean hideTitlesInRaids = false;

	/** Nametag title size, in percent of the name's. */
	@ConfigEntry.Gui.Tooltip
	@ConfigEntry.BoundedDiscrete(min = 50, max = 150)
	public int titleScale = 80;

	/** Above the name by default; null after a hand-edited config with an unknown value, which {@link #validatePostLoad} repairs. */
	@ConfigEntry.Gui.Tooltip
	@ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
	public TitlePosition titlePosition = TitlePosition.ABOVE;

	/** Your own title in third person; with Wynntils' Show Own Nametag on it sits with your name, otherwise alone. */
	@ConfigEntry.Gui.Tooltip
	public boolean showOwnTitle = false;

	@ConfigEntry.Gui.Tooltip
	public boolean animateTitles = true;

	/** The chat line only; kept under its old name so existing configs carry over. */
	@ConfigEntry.Gui.Tooltip
	public boolean announceUnlocks = true;

	@ConfigEntry.Gui.Tooltip
	public boolean unlockToasts = true;

	/** Once per launch, asks Modrinth for a newer release and says so in chat. */
	@ConfigEntry.Gui.Tooltip
	public boolean checkForUpdates = true;

	@ConfigEntry.Category("advanced")
	@ConfigEntry.Gui.Tooltip
	public String serverUrl = "";

	@ConfigEntry.Category("advanced")
	@ConfigEntry.Gui.Tooltip
	public boolean previewOwnTitleOnEveryone = false;

	/** {@code onServerChange} runs when a save points the mod at a different server. */
	public static void register(Runnable onServerChange) {
		AutoConfig.register(WynnTitlesConfig.class, GsonConfigSerializer::new);
		AtomicReference<String> lastServerUrl = new AtomicReference<>(resolvedServerUrl());
		AutoConfig.getConfigHolder(WynnTitlesConfig.class).registerSaveListener((holder, config) -> {
			String url = resolve(config.serverUrl);
			if (!url.equals(lastServerUrl.getAndSet(url))) {
				onServerChange.run();
			}
			return InteractionResult.PASS;
		});
	}

	public static WynnTitlesConfig get() {
		return AutoConfig.getConfigHolder(WynnTitlesConfig.class).getConfig();
	}

	public static String resolvedServerUrl() {
		return resolve(get().serverUrl);
	}

	/** The config value wins, then the dev-run system property, then the built-in default. */
	private static String resolve(String configured) {
		if (configured != null && !configured.isBlank()) {
			return configured.trim();
		}
		return System.getProperty("wynntitles.serverUrl", "https://wynntitles.jamino.me");
	}

	@Override
	public void validatePostLoad() {
		titleScale = Math.clamp(titleScale, 50, 150);
		if (titlePosition == null) {
			titlePosition = TitlePosition.ABOVE;
		}
	}
}
