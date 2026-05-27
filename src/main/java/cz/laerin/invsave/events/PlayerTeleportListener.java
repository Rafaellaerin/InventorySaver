package cz.laerin.invsave.events;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.menu.inventory.InventoryManager;
import cz.laerin.invsave.utils.InventorySaveCause;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerTeleportEvent;

public class PlayerTeleportListener implements Listener {
   private final InventoryManager inventoryManager = InventorySaver.getInstance().getInventoryManager();
   private final FileConfiguration config = InventorySaver.getInstance().getConfig();

   @EventHandler
   public void onPlayerWorldChange(PlayerTeleportEvent var1) {
      if (var1.getFrom().getWorld() == null
         || var1.getTo() == null
         || var1.getTo().getWorld() == null
         || !var1.getFrom().getWorld().getUID().equals(var1.getTo().getWorld().getUID())) {
         if (this.config.getBoolean("Inventory.Save.WorldChange.beforeTeleport")) {
            this.inventoryManager.saveInventory(var1.getPlayer(), var1.getPlayer().getInventory(), InventorySaveCause.WORLD_CHANGE, false, new Callback());
         }

         if (this.config.getBoolean("Enderchest.Save.WorldChange.beforeTeleport")) {
            this.inventoryManager
               .saveEnderchestInventory(var1.getPlayer(), var1.getPlayer().getEnderChest(), InventorySaveCause.WORLD_CHANGE, false, new Callback());
         }
      }
   }
}
