package decok.dfcdvadstf.createworldui.client.resource;

import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.List;

/**
 * Registers built-in resource packs as repository entries without creating files in the resourcepacks folder.
 */
@SideOnly(Side.CLIENT)
public final class BuiltInResourcePackRegistry {

    private static final Logger LOGGER = LogManager.getLogger("CreateWorldUI");
    private static final String PACK_ROOT = "builtin_resourcepacks/mcnt-crwui-compatibility/";
    private static final String PACK_NAME = "MCNT - CrWUI Compactibility";

    private static ResourcePackRepository registeredRepository;
    private static ResourcePackRepository.Entry registeredEntry;

    private BuiltInResourcePackRegistry() {
    }

    public static void register(ResourcePackRepository repository, List<ResourcePackRepository.Entry> entries) {
        if (repository == null || entries == null) {
            return;
        }

        if (registeredRepository != repository || registeredEntry == null) {
            try {
                IResourcePack pack = new BuiltInResourcePack(PACK_ROOT, PACK_NAME, Collections.singleton("createworldui"));
                Constructor<ResourcePackRepository.Entry> constructor = ResourcePackRepository.Entry.class
                        .getDeclaredConstructor(ResourcePackRepository.class, IResourcePack.class);
                constructor.setAccessible(true);
                registeredEntry = constructor.newInstance(repository, pack);
                registeredEntry.updateResourcePack();
                registeredRepository = repository;
                LOGGER.info("Registered built-in resource pack {}", PACK_NAME);
            } catch (Exception e) {
                LOGGER.error("Failed to register built-in resource pack {}", PACK_NAME, e);
                return;
            }
        }

        if (!entries.contains(registeredEntry)) {
            entries.add(registeredEntry);
        }
    }
}
