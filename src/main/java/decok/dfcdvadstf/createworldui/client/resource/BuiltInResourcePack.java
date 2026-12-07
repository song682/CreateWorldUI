package decok.dfcdvadstf.createworldui.client.resource;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.MetadataSerializer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * Resource pack backed by a directory inside the mod jar or classpath.
 */
@SideOnly(Side.CLIENT)
public class BuiltInResourcePack implements IResourcePack {

    private final String rootPath;
    private final String packName;
    private final Set<String> resourceDomains;

    public BuiltInResourcePack(String rootPath, String packName, Set<String> resourceDomains) {
        this.rootPath = rootPath.endsWith("/") ? rootPath : rootPath + "/";
        this.packName = packName;
        this.resourceDomains = resourceDomains;
    }

    @Override
    public InputStream getInputStream(ResourceLocation location) throws IOException {
        return openResource("assets/" + location.getResourceDomain() + "/" + location.getResourcePath());
    }

    @Override
    public boolean resourceExists(ResourceLocation location) {
        return getResourceUrl("assets/" + location.getResourceDomain() + "/" + location.getResourcePath()) != null;
    }

    @Override
    public Set<String> getResourceDomains() {
        return resourceDomains;
    }

    @Override
    public <T extends IMetadataSection> T getPackMetadata(MetadataSerializer metadataSerializer, String metadataSectionName) throws IOException {
        URL resource = getResourceUrl("pack.mcmeta");
        if (resource == null) {
            return null;
        }

        try (InputStream inputStream = resource.openStream();
             Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
            JsonObject metadata = new JsonParser().parse(reader).getAsJsonObject();
            return metadataSerializer.parseMetadataSection(metadataSectionName, metadata);
        }
    }

    @Override
    public BufferedImage getPackImage() throws IOException {
        URL resource = getResourceUrl("pack.png");
        if (resource == null) {
            return null;
        }

        try (InputStream inputStream = resource.openStream()) {
            return ImageIO.read(inputStream);
        }
    }

    @Override
    public String getPackName() {
        return packName;
    }

    private InputStream openResource(String path) throws IOException {
        URL resource = getResourceUrl(path);
        if (resource == null) {
            throw new FileNotFoundException(path + " in built-in resource pack " + packName);
        }
        return resource.openStream();
    }

    private URL getResourceUrl(String path) {
        return BuiltInResourcePack.class.getClassLoader().getResource(rootPath + path);
    }
}
