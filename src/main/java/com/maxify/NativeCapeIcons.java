package com.maxify;

import java.awt.Rectangle;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.logging.Logger;
import net.runelite.api.Client;
import net.runelite.api.Constants;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.SpritePixels;
import net.runelite.api.TextureProvider;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.widgets.ItemQuantityMode;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;

/**
 * Replaces only live icon pixel buffers with native game-rendered max cape
 * sprites. Uses public RuneLite API methods; no reflective field access,
 * definition changes, game asset files, or changes to item IDs.
 *
 * The idea of refreshing the native cache before rendering and targeting both
 * native shadow colours was informed by Pernixify (blazemondota2):
 * https://github.com/blazemondota2/pernix-transmog
 * Maxify copies the entire native target sprite instead of drawing icons.
 */
final class NativeCapeIcons
{
    private static final Logger LOG = Logger.getLogger(NativeCapeIcons.class.getName());
    private static final int SIDE_PANEL_SHADOW = 0x333333;
    private static final int DEFAULT_SHADOW = SpritePixels.DEFAULT_SHADOW_COLOR;
    private static final int PIXELS = 36 * 32;
    // Leave room in the game's shared native cache for ordinary items.
    private static final int MAX_REQUESTS = 160;
    private static final int MAX_TARGET_SPRITES = 512;
    private final Client client;
    private final Map<Integer, Integer> targets = new HashMap<>();
    private final Set<Integer> placeholders = new HashSet<>();
    private final Map<int[], Painted> changed = new WeakHashMap<>();
    private final Set<Integer> logged = new HashSet<>();
    private final Map<Request, int[]> genuine = new LinkedHashMap<Request, int[]>(16, .75f, true)
    {
        @Override protected boolean removeEldestEntry(Map.Entry<Request, int[]> eldest)
        {
            return size() > MAX_TARGET_SPRITES;
        }
    };
    private boolean initialized;
    private double brightness = Double.NaN;

    NativeCapeIcons(Client client)
    {
        this.client = client;
    }

    void initialize(Map<Integer, CapeMappings.Mapping> mappings)
    {
        if (initialized) return;
        for (CapeMappings.Mapping mapping : mappings.values())
        {
            targets.put(mapping.source, mapping.target);
            ItemComposition from = client.getItemDefinition(mapping.source);
            ItemComposition to = client.getItemDefinition(mapping.target);
            int sp = from.getPlaceholderId(), tp = to.getPlaceholderId();
            if (sp > 0 && tp > 0 && sp != mapping.source && tp != mapping.target)
            {
                ItemComposition source = client.getItemDefinition(sp);
                ItemComposition target = client.getItemDefinition(tp);
                if (source.getPlaceholderTemplateId() >= 0
                    && target.getPlaceholderTemplateId() >= 0
                    && source.getPlaceholderId() == mapping.source
                    && target.getPlaceholderId() == mapping.target)
                {
                    targets.putIfAbsent(sp, tp);
                    placeholders.add(sp);
                }
            }
        }
        initialized = true;
        if (!targets.isEmpty()) client.getItemSpriteCache().reset();
    }

    /** Called on BeforeRender rather than ClientTick, before native widgets draw. */
    void refresh()
    {
        if (!initialized || targets.isEmpty()) return;
        TextureProvider textureProvider = client.getTextureProvider();
        if (textureProvider == null) return;
        double now = textureProvider.getBrightness();
        if (Double.compare(brightness, now) != 0)
        {
            undoPixels();
            genuine.clear();
            if (!Double.isNaN(brightness)) client.getItemSpriteCache().reset();
            brightness = now;
        }

        // Build a bounded, deduplicated list of native cache request keys.
        // Native widget requests come first; containers also supply fallback
        // keys so inventory/bank swaps don't depend on widget discovery.
        Set<Request> primary = new LinkedHashSet<>();
        Set<Request> fallback = new LinkedHashSet<>();
        scanWidgets(primary);
        carried(client.getItemContainer(InventoryID.INV), primary, fallback);
        carried(client.getItemContainer(InventoryID.WORN), primary, fallback);

        Widget bank = client.getWidget(InterfaceID.Bankmain.ITEMS);
        if (bank != null && !bank.isHidden())
        {
            ItemContainer container = client.getItemContainer(InventoryID.BANK);
            if (container != null)
            {
                for (Item item : container.getItems())
                {
                    if (item == null || !targets.containsKey(item.getId())) continue;
                    int amount = Math.max(0, item.getQuantity());
                    add(primary, item.getId(), amount, 1, SIDE_PANEL_SHADOW, ItemQuantityMode.STACKABLE);
                    if (placeholders.contains(item.getId()))
                    {
                        // Bank tabs can request a placeholder at either count.
                        add(primary, item.getId(), 0, 1, SIDE_PANEL_SHADOW, ItemQuantityMode.STACKABLE);
                        add(primary, item.getId(), 1, 1, SIDE_PANEL_SHADOW, ItemQuantityMode.STACKABLE);
                    }
                    add(fallback, item.getId(), amount, 2, SIDE_PANEL_SHADOW, ItemQuantityMode.STACKABLE);
                    add(fallback, item.getId(), amount, 1, DEFAULT_SHADOW, ItemQuantityMode.STACKABLE);
                }
            }
        }
        primary.addAll(fallback);
        // The normal inventory, equipment and visible bank keys win if an
        // extreme custom interface asks for hundreds of different variants.
        int count = 0;
        for (Request key : primary)
        {
            if (count++ >= MAX_REQUESTS) break;
            paint(key);
        }
    }

    private void carried(ItemContainer container, Set<Request> primary, Set<Request> fallback)
    {
        if (container == null) return;
        for (Item item : container.getItems())
        {
            if (item == null || !targets.containsKey(item.getId())) continue;
            int id = item.getId(), amount = Math.max(1, item.getQuantity());
            add(primary, id, amount, 1, SIDE_PANEL_SHADOW, ItemQuantityMode.STACKABLE);
            add(primary, id, amount, 1, DEFAULT_SHADOW, ItemQuantityMode.STACKABLE);
            add(primary, id, amount, 2, SIDE_PANEL_SHADOW, ItemQuantityMode.STACKABLE);
            add(primary, id, amount, 2, DEFAULT_SHADOW, ItemQuantityMode.STACKABLE);
            add(fallback, id, amount, 2, 0, ItemQuantityMode.STACKABLE);
            add(fallback, id, amount, 1, DEFAULT_SHADOW, ItemQuantityMode.NEVER);
            add(fallback, id, amount, 1, 0, ItemQuantityMode.NEVER);
        }
    }

    private void scanWidgets(Set<Request> requests)
    {
        Deque<Widget> pending = new ArrayDeque<>();
        enqueue(pending, client.getWidgetRoots());
        Set<Widget> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Rectangle screen = new Rectangle(0, 0, client.getCanvasWidth(), client.getCanvasHeight());
        while (!pending.isEmpty())
        {
            Widget widget = pending.removeFirst();
            if (!visited.add(widget) || widget.isHidden()) continue;
            int id = widget.getItemId();
            if (widget.getType() == WidgetType.GRAPHIC && targets.containsKey(id)
                && widget.getBounds().intersects(screen))
            {
                int quantity = Math.max(0, widget.getItemQuantity());
                int border = widget.getBorderType();
                int mode = widget.getItemQuantityMode();
                add(requests, id, quantity, border, SIDE_PANEL_SHADOW, mode);
                add(requests, id, quantity, border, DEFAULT_SHADOW, mode);
                add(requests, id, quantity, border, 0, mode);
            }
            if (widget.getType() == WidgetType.LAYER)
            {
                enqueue(pending, widget.getDynamicChildren());
                enqueue(pending, widget.getStaticChildren());
                enqueue(pending, widget.getNestedChildren());
            }
        }
    }

    private static void enqueue(Deque<Widget> pending, Widget[] widgets)
    {
        if (widgets != null)
            for (Widget widget : widgets) if (widget != null) pending.addLast(widget);
    }

    private static void add(Set<Request> requests, int id, int quantity, int border, int shadow, int mode)
    {
        requests.add(new Request(id, quantity, border, shadow, mode));
    }

    private SpritePixels render(Request key)
    {
        return client.createItemSprite(key.id, key.quantity, key.border, key.shadow,
            key.mode, false, Constants.CLIENT_DEFAULT_ZOOM);
    }

    private void paint(Request key)
    {
        Integer target = targets.get(key.id);
        if (target == null) return;
        Request targetKey = key.withId(target);
        int[] reference = genuine.get(targetKey);
        if (reference == null)
        {
            SpritePixels targetSprite = render(targetKey);
            if (!valid(targetSprite)) return; // cache/model may not be available yet
            reference = targetSprite.getPixels().clone();
            genuine.put(targetKey, reference);
        }

        SpritePixels destination = render(key);
        if (!valid(destination)) return;
        int[] pixels = destination.getPixels();
        if (changed.containsKey(pixels) || Arrays.equals(pixels, reference)) return;
        Painted state = new Painted(pixels, reference);
        if (state.apply(pixels))
        {
            changed.put(pixels, state);
            if (logged.add(key.id))
                LOG.info("Maxify: copied exact native sprite " + key.id + " -> " + target);
        }
    }

    private static boolean valid(SpritePixels sprite)
    {
        return sprite != null && sprite.getWidth() == 36 && sprite.getHeight() == 32
            && sprite.getPixels() != null && sprite.getPixels().length == PIXELS;
    }

    private void undoPixels()
    {
        changed.forEach((pixels, state) -> state.restore(pixels));
        changed.clear();
    }

    void restore()
    {
        undoPixels();
        if (initialized && !targets.isEmpty()) client.getItemSpriteCache().reset();
        targets.clear();
        placeholders.clear();
        genuine.clear();
        logged.clear();
        brightness = Double.NaN;
        initialized = false;
    }

    static final class Request
    {
        final int id, quantity, border, shadow, mode;
        Request(int id, int quantity, int border, int shadow, int mode)
        {
            this.id = id;
            this.quantity = quantity;
            this.border = border;
            this.shadow = shadow;
            this.mode = mode;
        }
        Request withId(int target) { return new Request(target, quantity, border, shadow, mode); }
        @Override public boolean equals(Object value)
        {
            if (!(value instanceof Request)) return false;
            Request other = (Request) value;
            return id == other.id && quantity == other.quantity && border == other.border
                && shadow == other.shadow && mode == other.mode;
        }
        @Override public int hashCode() { return Objects.hash(id, quantity, border, shadow, mode); }
    }

    static final class Painted
    {
        private final int[] original, replacement;
        Painted(int[] original, int[] replacement)
        {
            this.original = original.clone();
            this.replacement = replacement.clone();
        }

        boolean apply(int[] destination)
        {
            if (destination.length != replacement.length || !Arrays.equals(destination, original)) return false;
            copyExact(destination, replacement);
            return true;
        }

        // Do not overwrite another plugin's more recent edits to this buffer.
        void restore(int[] destination)
        {
            if (Arrays.equals(destination, replacement)) copyExact(destination, original);
        }
    }

    static void copyExact(int[] destination, int[] source)
    {
        if (destination.length != source.length) throw new IllegalArgumentException("Sprite dimensions differ");
        System.arraycopy(source, 0, destination, 0, source.length);
    }
}
