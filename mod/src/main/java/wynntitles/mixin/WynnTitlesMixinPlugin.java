package wynntitles.mixin;

import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import wynntitles.mc.AziFemModel;

/**
 * Skips the compatibility mixins for mods that are not installed, so players
 * without them get no changed classes at all.
 */
public final class WynnTitlesMixinPlugin implements IMixinConfigPlugin {
	private static final String PACKAGE = "wynntitles.mixin.";

	/** Mixins for Azi's Fem model, requested by Ace. */
	private static final Set<String> AZI_MIXINS =
			Set.of(PACKAGE + "AziFemModelMixin", PACKAGE + "EntityRendererInvoker");

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		if (AZI_MIXINS.contains(mixinClassName)) {
			return FabricLoader.getInstance().isModLoaded(AziFemModel.MOD_ID);
		}
		return true;
	}

	@Override
	public void onLoad(String mixinPackage) {}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

	@Override
	public List<String> getMixins() {
		return null;
	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
