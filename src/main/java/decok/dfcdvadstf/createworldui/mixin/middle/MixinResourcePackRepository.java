package decok.dfcdvadstf.createworldui.mixin.middle;

import decok.dfcdvadstf.createworldui.client.resource.BuiltInResourcePackRegistry;
import net.minecraft.client.resources.ResourcePackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Keeps built-in resource packs in the repository after vanilla rescans the resourcepacks folder.
 */
@Mixin(ResourcePackRepository.class)
public abstract class MixinResourcePackRepository {

    @Shadow
    private List<ResourcePackRepository.Entry> repositoryEntriesAll;

    @Inject(method = "updateRepositoryEntriesAll", at = @At("TAIL"))
    private void createWorldUI$registerBuiltInResourcePacks(CallbackInfo ci) {
        BuiltInResourcePackRegistry.register((ResourcePackRepository) (Object) this, repositoryEntriesAll);
    }
}
