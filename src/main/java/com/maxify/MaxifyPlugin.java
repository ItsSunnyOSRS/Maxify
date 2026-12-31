package com.maxify;

import com.google.inject.Provides;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.PlayerComposition;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.kit.KitType;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@PluginDescriptor(name = "Maxify", description = "Cosmetically replace capes and quivers with max cape appearances",
    tags = {"cape", "max", "fashion", "quiver"}, enabledByDefault = false)
public class MaxifyPlugin extends Plugin
{
    @Inject private Client client;
    @Inject private ClientThread clientThread;
    @Inject private MaxifyConfig config;

    private NativeCapeIcons icons;
    private Map<Integer, CapeMappings.Mapping> selected = Map.of();
    private volatile boolean active;
    private PlayerComposition changedPlayer;
    private int originalCape, replacementCape;

    @Provides
    MaxifyConfig provideConfig(ConfigManager manager)
    {
        return manager.getConfig(MaxifyConfig.class);
    }

    @Override
    protected void startUp()
    {
        selected = CapeMappings.enabled(config);
        icons = new NativeCapeIcons(client);
        active = true;
    }

    @Override
    protected void shutDown()
    {
        active = false;
        clientThread.invoke(() ->
        {
            restoreWorn();
            restoreIcons();
            selected = Map.of();
        });
    }

    @Subscribe
    public void onConfigChanged(ConfigChanged event)
    {
        if (!MaxifyConfig.GROUP.equals(event.getGroup())) return;
        clientThread.invoke(() ->
        {
            if (!active) return;
            // Rebuild on every settings change so turning off an individual
            // family restores its native sprites and worn appearance immediately.
            restoreWorn();
            restoreIcons();
            selected = CapeMappings.enabled(config);
        });
    }

    @Subscribe
    public void onClientTick(ClientTick event)
    {
        if (!active || client.getGameState() != GameState.LOGGED_IN) return;

        if (config.worn())
        {
            updateWorn();
        }
    }

    @Subscribe
    public void onBeforeRender(BeforeRender event)
    {
        if (!active || !config.icons() || client.getGameState() != GameState.LOGGED_IN) return;
        icons.initialize(selected);
        icons.refresh();
    }

    private void restoreIcons()
    {
        if (icons != null) icons.restore();
    }

    private int wornCapeId()
    {
        ItemContainer equipment = client.getItemContainer(InventoryID.WORN);
        if (equipment == null) return -1;
        Item cape = equipment.getItem(EquipmentInventorySlot.CAPE.getSlotIdx());
        return cape == null ? -1 : cape.getId();
    }

    private void updateWorn()
    {
        Player player = client.getLocalPlayer();
        if (player == null) return;
        PlayerComposition appearance = player.getPlayerComposition();
        if (appearance == null || appearance.getTransformedNpcId() != -1) return;
        int realCape = wornCapeId();
        CapeMappings.Mapping mapping = selected.get(realCape);
        if (mapping == null || mapping.state.damaged)
        {
            restoreWorn();
            return;
        }
        int target = mapping.target;
        int index = KitType.CAPE.getIndex();
        int[] equipment = appearance.getEquipmentIds();
        // Respect other cosmetic plugins and server appearance changes: only
        // replace a slot that still contains the real cape.
        int sourceRaw = realCape + PlayerComposition.ITEM_OFFSET;
        int targetRaw = target + PlayerComposition.ITEM_OFFSET;
        if (equipment[index] != sourceRaw) return;
        equipment[index] = targetRaw;
        appearance.setHash();
        changedPlayer = appearance;
        originalCape = realCape;
        replacementCape = target;
    }

    private void restoreWorn()
    {
        Player player = client.getLocalPlayer();
        if (changedPlayer != null && player != null
            && player.getPlayerComposition() == changedPlayer
            && wornCapeId() == originalCape)
        {
            int index = KitType.CAPE.getIndex();
            int[] equipment = changedPlayer.getEquipmentIds();
            if (equipment[index] == replacementCape + PlayerComposition.ITEM_OFFSET)
            {
                equipment[index] = originalCape + PlayerComposition.ITEM_OFFSET;
                changedPlayer.setHash();
            }
        }
        changedPlayer = null;
    }

}
