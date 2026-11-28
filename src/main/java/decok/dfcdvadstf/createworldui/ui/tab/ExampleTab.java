package decok.dfcdvadstf.createworldui.ui.tab;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import decok.dfcdvadstf.catframe.ui.Text;
import decok.dfcdvadstf.catframe.ui.components.Button;
import decok.dfcdvadstf.catframe.ui.components.StringWidget;
import decok.dfcdvadstf.catframe.ui.components.tab.GridLayoutTab;
import decok.dfcdvadstf.createworldui.mixin.middle.access.IGuiCreateWorldAccess;
import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.client.resources.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 通过 TabRegistry 工厂创建的自定义标签页示例；仅验证显示和输入，不修改世界设置。
 * 点击计数属于当前标签页实例，切换标签页时保留，宿主 initGui 重建时归零。
 */
@SideOnly(Side.CLIENT)
public class ExampleTab extends GridLayoutTab {
    private static final Logger LOGGER = LogManager.getLogger("CreateWorldUI/ExampleTab");
    private int clickCount;

    public ExampleTab(GuiCreateWorld screen) {
        super(Text.translatable("createworldui.tab.example"));
        IGuiCreateWorldAccess access = (IGuiCreateWorldAccess) screen;
        layout.rowSpacing(8);
        layout.addChild(new StringWidget(Text.translatable("createworldui.example_tab.description"), 0xA0A0A0), 0, 0);
        layout.addChild(Button.builder(
                Text.literal(I18n.format("createworldui.example_tab.clicks", clickCount)),
                button -> {
                    button.setMessage(Text.literal(I18n.format("createworldui.example_tab.clicks", ++clickCount)));
                    LOGGER.info("Example tab click {} on world {}", clickCount, access.modernWorldCreatingUI$getWorldName());
                })
                .width(210).height(20).useVanillaTexture(true).build(), 1, 0);
        LOGGER.info("Created example tab through TabRegistry for world {}", access.modernWorldCreatingUI$getWorldName());
    }
}
