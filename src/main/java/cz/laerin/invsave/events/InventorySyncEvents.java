package cz.laerin.invsave.events;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.models.SyncInventory;
import cz.laerin.invsave.manager.InventorySyncManager;
import cz.laerin.invsave.menu.inventory.InventoryPlayerMenu;
import cz.laerin.invsave.utils.InvSavePlayer;
import cz.laerin.invsave.utils.MenuType;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;

public class InventorySyncEvents implements Listener {
   private final InventorySyncManager inventorySyncManager = InventorySaver.getInstance().getInventorySyncManager();
   private final FileConfiguration config = InventorySaver.getInstance().getConfig();
   private final InventorySaver plugin = InventorySaver.getInstance();

   @EventHandler
   public void onPlayerInteractEvent(PlayerInteractEvent var1) {
      if (this.inventorySyncManager.containsPlayer(var1.getPlayer().getUniqueId())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void onPlayerMoveEvent(PlayerMoveEvent var1) {
      if (this.inventorySyncManager.containsPlayer(var1.getPlayer().getUniqueId())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void onEntityPickupItemEvent(EntityPickupItemEvent var1) {
      if (var1.getEntity() instanceof Player) {
         if (this.inventorySyncManager.containsPlayer(var1.getEntity().getUniqueId())) {
            var1.setCancelled(true);
         }
      }
   }

   @EventHandler
   public void onEntityDropItemEvent(EntityDropItemEvent var1) {
      if (var1.getEntity() instanceof Player) {
         if (this.inventorySyncManager.containsPlayer(var1.getEntity().getUniqueId())) {
            var1.setCancelled(true);
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void onPlayerJoinSyncEvent(PlayerJoinEvent var1) {
      this.plugin.sendDebugMessage("LOAD " + var1.getPlayer().getName() + " - Player connected to server");
      this.inventorySyncManager.loadPlayer(var1.getPlayer());
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void onPlayerQuitSyncEvent(final PlayerQuitEvent var1) {
      this.plugin.sendDebugMessage("SAVE " + var1.getPlayer().getName() + " - Player quitting the server");
      World var2 = null;
      if (this.config.getBoolean("Sync.General.perWorld")) {
         var2 = var1.getPlayer().getWorld();
      }

      this.inventorySyncManager
         .saveAll(
            var1.getPlayer(),
            var2,
            new Callback<Void>() {
               int counter;

               public synchronized void addCounter() {
                  this.counter++;
               }

               public synchronized int getCounter() {
                  return this.counter;
               }

               @Override
               public void onSuccess() {
                  int var1x = 1;
                  this.addCounter();
                  if (InventorySyncEvents.this.plugin.getConfig().getBoolean("Sync.Data.inventory", true)) {
                     var1x++;
                  }

                  if (InventorySyncEvents.this.plugin.getConfig().getBoolean("Sync.Data.enderchest", true)) {
                     var1x++;
                  }

                  if (InventorySaver.getInstance().isEconomyEnabled()) {
                     var1x++;
                  }

                  InventorySyncEvents.this.plugin
                     .sendDebugMessage("SAVE " + var1.getPlayer().getName() + " - Saving player data... Step " + this.counter + "/" + var1x);
                  if (this.getCounter() == var1x) {
                     InventorySyncEvents.this.plugin.sendDebugMessage("SAVE " + var1.getPlayer().getName() + " - Removing sync lock");
                     InventorySyncEvents.this.inventorySyncManager.removePlayerLock(var1.getPlayer().getUniqueId(), new Callback<UUID>() {
                        @Override
                        public void onSuccess() {
                           InventorySyncEvents.this.plugin.sendDebugMessage("SAVE " + var1.getPlayer().getName() + " - Sync lock removed");
                        }

                        @Override
                        public void onError(Exception var1x) {
                           InventorySyncEvents.this.plugin.sendDebugMessage("SAVE " + var1.getPlayer().getName() + " - Failed to remove sync lock");
                           super.onError(var1x);
                        }
                     });
                  }
               }
            }
         );
   }

   @EventHandler
   public void onCloseSyncInventory(final InventoryCloseEvent var1) {
      if (var1.getPlayer() instanceof Player) {
         final InvSavePlayer var2 = InvSavePlayer.getPlayer((Player)var1.getPlayer());
         if (var2 != null && var2.getOpenMenu() != null) {
            if (var2.getOpenMenu().getType() == MenuType.SYNC_INVENTORY) {
               if (var2.getOpenMenu().getInventory().equals(var1.getInventory())) {
                  if (var1.getPlayer().hasPermission("invsave.sync.inventory.edit")) {
                     final InventoryPlayerMenu var3 = (InventoryPlayerMenu)var2.getOpenMenu();
                     this.inventorySyncManager.hasPlayerLock(var3.getPlayerUUID(), new Callback<Boolean>() {
                        public void onSuccess(Boolean var1x) {
                           if (var1x) {
                              var2.getPlayer().sendMessage(Messages.getRowMessage("Sync.Edit.LOCKED").replace("%playerName%", var3.getPlayerName()));
                           } else {
                              SyncInventory var2x = new SyncInventory();
                              var2x.setUuid(var3.getPlayerUUID());
                              Inventory var3x = Bukkit.createInventory(null, InventoryType.PLAYER);

                              for (int var4 = 0; var4 < 41; var4++) {
                                 var3x.setItem(var4, var1.getInventory().getItem(var4));
                              }

                              var2x.setInventory(var3x);
                              InventorySyncEvents.this.inventorySyncManager.saveInventory(var2x, new Callback<Void>() {
                                 @Override
                                 public void onSuccess() {
                                    var2.getPlayer().sendMessage(Messages.getRowMessage("Sync.Edit.SAVED").replace("%playerName%", var3.getPlayerName()));
                                 }

                                 @Override
                                 public void onError(Exception var1x) {
                                    var2.getPlayer().sendMessage(Messages.getRowMessage("Sync.Edit.ERROR").replace("%playerName%", var3.getPlayerName()));
                                 }
                              });
                           }
                        }
                     });
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onCloseSyncEnderchestInventory(final InventoryCloseEvent var1) {
      if (var1.getPlayer() instanceof Player) {
         final InvSavePlayer var2 = InvSavePlayer.getPlayer((Player)var1.getPlayer());
         if (var2 != null && var2.getOpenMenu() != null) {
            if (var2.getOpenMenu().getType() == MenuType.SYNC_INVENTORY_ENDERCHEST) {
               if (var2.getOpenMenu().getInventory().equals(var1.getInventory())) {
                  if (var1.getPlayer().hasPermission("invsave.sync.enderchest.edit")) {
                     final InventoryPlayerMenu var3 = (InventoryPlayerMenu)var2.getOpenMenu();
                     this.inventorySyncManager
                        .hasPlayerLock(
                           var3.getPlayerUUID(),
                           new Callback<Boolean>() {
                              public void onSuccess(Boolean var1x) {
                                 if (var1x) {
                                    var2.getPlayer()
                                       .sendMessage(Messages.getRowMessage("Sync.Edit.LOCKED_ENDERCHEST").replace("%playerName%", var3.getPlayerName()));
                                 } else {
                                    SyncInventory var2x = new SyncInventory();
                                    var2x.setUuid(var3.getPlayerUUID());
                                    Inventory var3x = Bukkit.createInventory(null, InventoryType.ENDER_CHEST);

                                    for (int var4 = 0; var4 < 27; var4++) {
                                       var3x.setItem(var4, var1.getInventory().getItem(var4));
                                    }

                                    var2x.setEnderchest(var3x);
                                    InventorySyncEvents.this.inventorySyncManager
                                       .saveEnderchest(
                                          var2x,
                                          new Callback<Void>() {
                                             @Override
                                             public void onSuccess() {
                                                var2.getPlayer()
                                                   .sendMessage(
                                                      Messages.getRowMessage("Sync.Edit.SAVED_ENDERCHEST").replace("%playerName%", var3.getPlayerName())
                                                   );
                                             }

                                             @Override
                                             public void onError(Exception var1x) {
                                                var2.getPlayer()
                                                   .sendMessage(
                                                      Messages.getRowMessage("Sync.Edit.ERROR_ENDERCHEST").replace("%playerName%", var3.getPlayerName())
                                                   );
                                             }
                                          }
                                       );
                                 }
                              }
                           }
                        );
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onCommandExecuted(PlayerCommandPreprocessEvent var1) {
      if (this.inventorySyncManager.containsPlayer(var1.getPlayer().getUniqueId())
         || this.inventorySyncManager.containsWaitingPlayer(var1.getPlayer().getUniqueId())) {
         var1.setCancelled(true);
      }
   }
}
