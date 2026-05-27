package cz.laerin.invsave.events;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.menu.inventory.InventoryManager;
import cz.laerin.invsave.utils.InventorySaveCause;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;

public class PlayerChangeWorldListener implements Listener {
   private final InventoryManager inventoryManager = InventorySaver.getInstance().getInventoryManager();
   private final FileConfiguration config = InventorySaver.getInstance().getConfig();

   @EventHandler
   public void onPlayerWorldChange(PlayerChangedWorldEvent var1) {
      if (this.config.getBoolean("Inventory.Save.WorldChange.afterTeleport")) {
         this.inventoryManager.saveInventory(var1.getPlayer(), var1.getPlayer().getInventory(), InventorySaveCause.WORLD_CHANGE, false, new Callback());
      }

      if (this.config.getBoolean("Enderchest.Save.WorldChange.afterTeleport")) {
         this.inventoryManager
            .saveEnderchestInventory(var1.getPlayer(), var1.getPlayer().getEnderChest(), InventorySaveCause.WORLD_CHANGE, false, new Callback());
      }
   }
}
