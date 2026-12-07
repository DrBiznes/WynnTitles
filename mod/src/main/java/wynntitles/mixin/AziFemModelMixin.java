package wynntitles.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import wynntitles.mc.AziFemModel;

/**
 * Compatibility with Azi's Fem model (mod id "femalemodel"). Requested by Ace.
 *
 * <p>That mod cancels LivingEntityRenderer#submit and draws players itself,
 * including its own copy of the player nametag code. The copy skips
 * AvatarRenderer#submitNameDisplay, where Wynntils fires the event our title hangs
 * off, so titles (and Wynntils' own nametag lines) vanished for its players.
 * This swaps its copy for the vanilla call. See {@link AziFemModel}.
 *
 * <p>Only applied when Azi's mod is loaded (see WynnTitlesMixinPlugin). Pseudo,
 * by name and with require = 0, because the mod has no public source and can
 * change without notice; AziFemModel.hookPresent reports it when that happens.
 */
@Pseudo
@Mixin(targets = AziFemModel.RENDER_CLASS, remap = false)
public class AziFemModelMixin {
	@WrapOperation(
			method = "renderCustomPlayer",
			at = @At(value = "INVOKE", target = "L" + AziFemModel.RENDER_CLASS_INTERNAL + ";" + AziFemModel.NAMETAG_METHOD),
			require = 0)
	@SuppressWarnings("rawtypes")
	private static void wynntitles$vanillaNametag(
			AvatarRenderState state,
			PoseStack poseStack,
			SubmitNodeCollector collector,
			CameraRenderState camera,
			Operation<Void> original,
			@Local(argsOnly = true) LivingEntityRenderer renderer) {
		if (!AziFemModel.submitVanillaNametag(renderer, state, poseStack, collector, camera)) {
			original.call(state, poseStack, collector, camera);
		}
	}
}
