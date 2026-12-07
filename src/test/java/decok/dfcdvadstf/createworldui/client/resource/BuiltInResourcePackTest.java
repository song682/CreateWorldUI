package decok.dfcdvadstf.createworldui.client.resource;

import net.minecraft.client.resources.data.MetadataSerializer;
import net.minecraft.client.resources.data.PackMetadataSection;
import net.minecraft.client.resources.data.PackMetadataSectionSerializer;
import net.minecraft.util.ResourceLocation;
import org.junit.Before;
import org.junit.Test;

import java.io.InputStream;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class BuiltInResourcePackTest {

    private BuiltInResourcePack pack;

    @Before
    public void setUp() {
        pack = new BuiltInResourcePack(
                "builtin_resourcepacks/mcnt-crwui-compatibility/",
                "MCNT - CrWUI Compactibility",
                Collections.singleton("createworldui")
        );
    }

    @Test
    public void exposesExpectedPackNameAndDomain() {
        assertEquals("MCNT - CrWUI Compactibility", pack.getPackName());
        assertTrue(pack.getResourceDomains().contains("createworldui"));
    }

    @Test
    public void loadsBundledTexture() throws Exception {
        ResourceLocation texture = new ResourceLocation("createworldui", "textures/gui/tabs.png");
        assertTrue(pack.resourceExists(texture));

        try (InputStream input = pack.getInputStream(texture)) {
            assertTrue(input.read() >= 0);
        }
    }

    @Test
    public void readsPackMetadata() throws Exception {
        MetadataSerializer serializer = new MetadataSerializer();
        serializer.registerMetadataSectionType(new PackMetadataSectionSerializer(), PackMetadataSection.class);

        PackMetadataSection metadata = pack.getPackMetadata(serializer, "pack");
        assertNotNull(metadata);
        assertEquals(3, metadata.getPackFormat());
    }

    @Test
    public void loadsPackIcon() throws Exception {
        assertNotNull(pack.getPackImage());
    }
}
