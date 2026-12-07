package wynntitles.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Calls the protected EntityRenderer#submitNameDisplay, which dispatches to
 * AvatarRenderer's override for players. Used by the Azi's Fem model fix
 * (requested by Ace) and, like it, only applied when that mod is loaded.
 */
@Mixin(EntityRenderer.class)
public interface EntityRendererInvoker {
	@Invoker("submitNameDisplay")
	void wynntitles$submitNameDisplay(
			EntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera);
}
