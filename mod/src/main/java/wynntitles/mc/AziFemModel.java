package wynntitles.mc;

import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Method;
import java.util.Arrays;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import wynntitles.WynnTitles;
import wynntitles.mixin.EntityRendererInvoker;

/**
 * Compatibility with Azi's Fem model (https://modrinth.com/mod/azis-fem-model).
 * Requested by Ace.
 *
 * <p>Azi's mod cancels LivingEntityRenderer#submit for players and draws its own
 * model, then draws the name with its own copy of vanilla's player nametag code.
 * That copy never reaches AvatarRenderer#submitNameDisplay, where Wynntils fires
 * PlayerNametagRenderEvent, so neither our title nor Wynntils' own nametag lines
 * showed on those players. AziFemModelMixin replaces the copy with the vanilla
 * call, which draws the same score line and name when Wynntils adds nothing.
 *
 * <p>Checked against Azi's Fem model 1.1 for 1.21.11 (Fabric). The mod has no
 * public source: re-check {@link #RENDER_CLASS} and {@link #NAMETAG_METHOD}
 * after its updates.
 */
public final class AziFemModel {
	public static final String MOD_ID = "femalemodel";
	public static final String RENDER_CLASS = "com.aroon.femalemodel.modern.FemaleModelModernFabricRender";
	public static final String RENDER_CLASS_INTERNAL = "com/aroon/femalemodel/modern/FemaleModelModernFabricRender";
	/** Azi's static copy of the player nametag code, called from renderCustomPlayer. */
	public static final String NAMETAG_METHOD = "submitNameTags";
	private static final String RENDER_METHOD = "renderCustomPlayer";

	/** Set by the first failure; this runs every frame per player, so log once and leave Azi's code alone after. */
	private static boolean failed;

	private AziFemModel() {}

	/**
	 * Draws the nametag the vanilla way. Returns false when Azi's own code should
	 * draw it instead: a renderer that isn't the player one, or a broken hook.
	 */
	@SuppressWarnings("rawtypes")
	public static boolean submitVanillaNametag(
			EntityRenderer renderer,
			AvatarRenderState state,
			PoseStack poseStack,
			SubmitNodeCollector collector,
			CameraRenderState camera) {
		if (failed || !(renderer instanceof AvatarRenderer)) {
			return false;
		}
		// Vanilla only draws the nametag (and the score line under it) when there is a name.
		if (state.nameTag == null) {
			return true;
		}
		try {
			((EntityRendererInvoker) renderer).wynntitles$submitNameDisplay(state, poseStack, collector, camera);
			return true;
		} catch (Throwable t) {
			// Rendering crashes the game on anything thrown, so fall back to Azi's code instead.
			failed = true;
			WynnTitles.LOGGER.error("Azi's Fem model nametag fix failed; titles will not show on its players", t);
			return false;
		}
	}

	/**
	 * Logs at startup when Azi's mod is installed but no longer has the method we
	 * hook, since the mixin is optional and would otherwise fail silently.
	 */
	public static void hookPresent() {
		if (!FabricLoader.getInstance().isModLoaded(MOD_ID)) {
			return;
		}
		try {
			Class<?> render = Class.forName(RENDER_CLASS);
			Method[] methods = render.getDeclaredMethods();
			boolean found = Arrays.stream(methods).anyMatch(m -> m.getName().equals(NAMETAG_METHOD))
					&& Arrays.stream(methods).anyMatch(m -> m.getName().equals(RENDER_METHOD));
			if (!found) {
				WynnTitles.LOGGER.warn("Azi's Fem model changed its renderer; titles will not show on its players");
			}
		} catch (ReflectiveOperationException | LinkageError e) {
			WynnTitles.LOGGER.warn("Azi's Fem model changed its renderer; titles will not show on its players", e);
		}
	}
}
