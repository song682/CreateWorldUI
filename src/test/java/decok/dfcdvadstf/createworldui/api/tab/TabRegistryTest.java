package decok.dfcdvadstf.createworldui.api.tab;

import decok.dfcdvadstf.catframe.ui.Text;
import decok.dfcdvadstf.catframe.ui.components.Button;
import decok.dfcdvadstf.catframe.ui.components.events.GuiEventListener;
import decok.dfcdvadstf.catframe.ui.components.tab.GridLayoutTab;
import decok.dfcdvadstf.catframe.ui.components.tab.Tab;
import decok.dfcdvadstf.catframe.ui.components.tab.TabManager;
import decok.dfcdvadstf.catframe.ui.navigation.ScreenRectangle;
import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

/**
 * 使用当前 CatFrame 依赖验证注册表及组件接入，不启动 Minecraft、Mixin 或 OpenGL。
 * 无客户端宿主的单元测试向工厂传入 null；不能据此宣称实际界面的渲染和输入已验证。
 * 注：涉及 CatFrame 按钮的用例被 @Ignore，见该方法上的说明——普通 JUnit 进程缺少 FML 的
 * SRG-&gt;MCP 重映射，无法加载依赖 Minecraft 成员的组件类。
 */
public class TabRegistryTest {
    @Before
    public void setUp() {
        TabRegistry.clear();
    }

    @After
    public void tearDown() {
        TabRegistry.clear();
    }

    @Test
    public void registrationStoresMetadataWithoutInstantiatingTab() {
        AtomicInteger calls = new AtomicInteger();
        TabRegistry.registerTab(screen -> {
            calls.incrementAndGet();
            return tab("custom");
        }, "example:custom");

        TabRegistry.TabEntry entry = TabRegistry.getEntries().get(0);
        assertEquals("example:custom", entry.tabId);
        assertEquals("example", entry.sourceModHint);
        assertEquals(TabRegistry.DEFAULT_PRIORITY, entry.priority);
        assertEquals(0, calls.get());
        assertFalse(TabRegistry.isFrozen());
    }

    @Test
    public void duplicateKeysAreRejectedEvenWithDifferentPriorities() {
        TabRegistry.registerTab(screen -> tab("first"), "example:custom", 99);

        IllegalArgumentException failure = assertThrows(IllegalArgumentException.class,
                () -> TabRegistry.registerTab(screen -> tab("second"), "example:custom", 200));

        assertTrue(failure.getMessage().contains("example:custom"));
        assertEquals(1, TabRegistry.getEntries().size());
    }

    @Test
    public void entriesAreSortedStablyAndReturnedAsImmutableSnapshot() {
        TabRegistry.registerTab(screen -> tab("last"), "example:last", 200);
        TabRegistry.registerTab(screen -> tab("first"), "example:first", 50);
        TabRegistry.registerTab(screen -> tab("second"), "example:second", 50);
        List<TabRegistry.TabEntry> snapshot = TabRegistry.getEntries();

        assertEquals("example:first", snapshot.get(0).tabId);
        assertEquals("example:second", snapshot.get(1).tabId);
        assertEquals("example:last", snapshot.get(2).tabId);
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        TabRegistry.registerTab(screen -> tab("new"), "example:new", 0);
        assertEquals(3, snapshot.size());
        assertEquals(4, TabRegistry.getEntries().size());
        TabRegistry.clear();
        assertEquals(3, snapshot.size());
    }

    @Test
    public void defaultPriorityAppendsCustomTabAfterAllBuiltIns() {
        Tab game = tab("game");
        Tab world = tab("world");
        Tab more = tab("more");
        Tab custom = tab("custom");
        TabRegistry.registerTab(screen -> custom, "example:custom");

        assertEquals(Arrays.asList(game, world, more, custom),
                TabRegistry.buildTabList(null, game, world, more));
    }

    @Test
    public void explicitPrioritiesMergeAroundBuiltInAnchorsWithoutOverflow() {
        Tab game = tab("game");
        Tab world = tab("world");
        Tab more = tab("more");
        Tab first = tab("first");
        Tab afterGame = tab("afterGame");
        Tab afterWorld = tab("afterWorld");
        Tab afterMore = tab("afterMore");
        Tab last = tab("last");
        TabRegistry.registerTab(screen -> last, "example:last", Integer.MAX_VALUE);
        TabRegistry.registerTab(screen -> afterWorld, "example:after_world", 101);
        TabRegistry.registerTab(screen -> first, "example:first", Integer.MIN_VALUE);
        TabRegistry.registerTab(screen -> afterMore, "example:after_more", 102);
        TabRegistry.registerTab(screen -> afterGame, "example:after_game", 100);

        assertEquals(Arrays.asList(first, game, afterGame, world, afterWorld, more, afterMore, last),
                TabRegistry.buildTabList(null, game, world, more));
    }

    @Test
    public void equalExternalPrioritiesKeepRegistrationOrderAndDistinctModKeys() {
        Tab first = tab("first");
        Tab second = tab("second");
        Tab third = tab("third");
        TabRegistry.registerTab(screen -> first, "mod_a:custom", 103);
        TabRegistry.registerTab(screen -> second, "mod_b:custom", 103);
        TabRegistry.registerTab(screen -> third, "mod_c:custom", 103);

        assertEquals(Arrays.asList(first, second, third), TabRegistry.buildTabList(null));
    }

    @Test
    public void emptyRegistryPreservesBuiltInsAndFreezesOnFirstBuild() {
        Tab game = tab("game");
        Tab world = tab("world");
        Tab more = tab("more");

        assertEquals(Arrays.asList(game, world, more), TabRegistry.buildTabList(null, game, world, more));
        assertTrue(TabRegistry.isFrozen());
    }

    @Test
    public void bothRegistrationOverloadsRejectLateRegistration() {
        TabRegistry.buildTabList(null);

        assertThrows(IllegalStateException.class,
                () -> TabRegistry.registerTab(screen -> tab("late"), "example:late"));
        assertThrows(IllegalStateException.class,
                () -> TabRegistry.registerTab(screen -> tab("late"), "example:late_priority", 99));
        assertTrue(TabRegistry.getEntries().isEmpty());
    }

    @Test
    public void explicitFreezePreventsRegistrationButStillAllowsBuilds() {
        Tab custom = tab("custom");
        TabRegistry.registerTab(screen -> custom, "example:custom");
        TabRegistry.freeze();

        assertTrue(TabRegistry.isFrozen());
        assertThrows(IllegalStateException.class,
                () -> TabRegistry.registerTab(screen -> tab("late"), "example:late"));
        assertEquals(Collections.singletonList(custom), TabRegistry.buildTabList(null));
    }

    @Test
    public void throwingAndNullFactoriesAreSkippedWithoutLosingLaterTabs() {
        Tab builtIn = tab("game");
        Tab healthy = tab("healthy");
        TabRegistry.registerTab(screen -> {
            throw new IllegalStateException("broken factory");
        }, "example:throwing", 103);
        TabRegistry.registerTab(screen -> null, "example:null", 104);
        TabRegistry.registerTab(screen -> {
            throw new AssertionError("broken external dependency");
        }, "example:error", 105);
        TabRegistry.registerTab(screen -> healthy, "example:healthy", 106);

        assertEquals(Arrays.asList(builtIn, healthy), TabRegistry.buildTabList(null, builtIn));
        assertEquals(4, TabRegistry.getEntries().size());
        assertTrue(TabRegistry.isFrozen());
    }

    @Test
    public void eachGuiRebuildCreatesFreshInstancesWithoutDuplicatingEntries() {
        AtomicInteger calls = new AtomicInteger();
        TabRegistry.registerTab(screen -> {
            assertNull(screen);
            assertTrue(TabRegistry.isFrozen());
            calls.incrementAndGet();
            return tab("custom");
        }, "example:custom");

        List<Tab> firstBuild = TabRegistry.buildTabList(null);
        List<Tab> secondBuild = TabRegistry.buildTabList(null);

        assertEquals(2, calls.get());
        assertEquals(1, firstBuild.size());
        assertEquals(1, secondBuild.size());
        assertNotSame(firstBuild.get(0), secondBuild.get(0));
        assertEquals(1, TabRegistry.getEntries().size());
    }

    @Test
    public void factoriesExecuteInPriorityOrder() {
        List<String> calls = new ArrayList<>();
        TabRegistry.registerTab(screen -> {
            calls.add("last");
            return tab("last");
        }, "example:last", 200);
        TabRegistry.registerTab(screen -> {
            calls.add("first");
            return tab("first");
        }, "example:first", 50);

        TabRegistry.buildTabList(null);

        assertEquals(Arrays.asList("first", "last"), calls);
    }

    @Test
    public void clearRemovesEntriesAndUnfreezesRegistry() {
        TabRegistry.registerTab(screen -> tab("old"), "example:custom");
        TabRegistry.buildTabList(null);

        TabRegistry.clear();

        assertTrue(TabRegistry.getEntries().isEmpty());
        assertFalse(TabRegistry.isFrozen());
        Tab replacement = tab("new");
        TabRegistry.registerTab(screen -> replacement, "example:custom");
        assertEquals(Collections.singletonList(replacement), TabRegistry.buildTabList(null));
    }

    /**
     * Disabled on purpose: creating a {@code Button} runs {@code AbstractButton.<clinit>}, which
     * builds {@code TextureLocation} constants. That constructor resolves the inherited Minecraft
     * accessor {@code ResourceLocation#func_110624_b} (SRG name of {@code getResourceDomain}), while
     * the test JVM runs the MCP-named dev jar (forgeSrc) without FML's launch-wrapper remapping,
     * so the case can only fail with NoSuchMethodError. Re-enable it inside a remapped runtime
     * (dev runClient / an SRG-named test classpath), not by weakening the assertions here.
     * 该用例依赖 FML 运行期 SRG-&gt;MCP 重映射，普通 JUnit 环境下必然 NoSuchMethodError，故注销。
     */
    @Ignore("Requires FML's SRG->MCP runtime remapping; a plain JUnit JVM loads the MCP-named "
            + "dev Minecraft jar, so AbstractButton.<clinit> -> TextureLocation.<init> -> "
            + "ResourceLocation#func_110624_b throws NoSuchMethodError")
    @Test
    public void registeredCustomTabWorksWithCurrentCatFrameManagerAndLayout() {
        AtomicInteger clicks = new AtomicInteger();
        Button button = Button.builder(Text.literal("test"), btn -> clicks.incrementAndGet())
                .width(210).height(20).useVanillaTexture(true).build();
        GridLayoutTab custom = new GridLayoutTab(Text.literal("custom")) {
            {
                layout.addChild(button, 0, 0);
            }
        };
        Tab game = tab("game");
        TabRegistry.registerTab(screen -> custom, "example:custom");
        List<Tab> ordered = TabRegistry.buildTabList(null, game);
        List<GuiEventListener> activeChildren = new ArrayList<>();
        TabManager manager = new TabManager(activeChildren::add, activeChildren::remove);
        ScreenRectangle area = new ScreenRectangle(0, 30, 320, 180);
        manager.setTabArea(area);
        manager.setCurrentTab(ordered.get(0), false);
        assertTrue(activeChildren.isEmpty());

        manager.setCurrentTab(ordered.get(1), false);

        assertSame(custom, manager.getCurrentTab());
        assertEquals(Collections.singletonList(button), activeChildren);
        assertTrue(area.encompasses(button.getRectangle()));
        button.onPress();
        assertEquals(1, clicks.get());
        manager.setCurrentTab(custom, false);
        assertEquals(1, activeChildren.size());
        manager.setCurrentTab(game, false);
        assertTrue(activeChildren.isEmpty());
        manager.setCurrentTab(custom, false);
        assertEquals(Collections.singletonList(button), activeChildren);
        button.onPress();
        assertEquals(2, clicks.get());

        ScreenRectangle resizedArea = new ScreenRectangle(0, 30, 640, 300);
        manager.setTabArea(resizedArea);
        assertTrue(resizedArea.encompasses(button.getRectangle()));
        assertEquals(215, button.getX());
    }

    private static Tab tab(String title) {
        return new GridLayoutTab(Text.literal(title));
    }
}
