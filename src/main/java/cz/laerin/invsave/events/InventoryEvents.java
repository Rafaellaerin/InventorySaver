package cz.laerin.invsave.events;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.UUIDManager;
import cz.laerin.invsave.menu.inventory.HistoryMenu;
import cz.laerin.invsave.menu.inventory.InventoryManager;
import cz.laerin.invsave.menu.inventory.InventoryPlayerMenu;
import cz.laerin.invsave.menu.inventory.MenuManager;
import cz.laerin.invsave.utils.InvSavePlayer;
import cz.laerin.invsave.utils.InventoryInfo;
import cz.laerin.invsave.utils.InventorySaveCause;
import cz.laerin.invsave.utils.ItemCreator;
import cz.laerin.invsave.utils.MenuType;
import cz.laerin.invsave.versions.NMSPlayer;
import java.util.Map.Entry;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Jukebox;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.scheduler.BukkitRunnable;

public class InventoryEvents implements Listener {
   private final InventoryManager inventoryManager = InventorySaver.getInstance().getInventoryManager();
   private final FileConfiguration config = InventorySaver.getInstance().getConfig();

   @EventHandler
   public void onClick(InventoryClickEvent var1) {
      if (var1.getSlot() != -999) {
         InvSavePlayer var2 = InvSavePlayer.getPlayer((Player)var1.getWhoClicked());
         if (var2 != null && var2.getOpenMenu() != null) {
            if (var2.getOpenMenu().getType() == MenuType.INVENTORY_HISTORY) {
               if (var2.getOpenMenu().getInventory().equals(var1.getClickedInventory())) {
                  var1.setCancelled(true);
                  HistoryMenu var3 = (HistoryMenu)var2.getOpenMenu();
                  if (var1.getSlot() == 45 && var3.getPage() != 1 && var1.getCurrentItem() != null && var1.getCurrentItem().getType() != Material.AIR) {
                     this.inventoryManager.openInventory(var2, var3.getPlayerUUID(), var3.getPage() - 1);
                  } else {
                     if (var1.getSlot() == 49) {
                        var2.getPlayer().closeInventory();
                     }

                     if (var1.getSlot() == 53 && var1.getCurrentItem() != null && var1.getCurrentItem().getType() != Material.AIR) {
                        this.inventoryManager.openInventory(var2, var3.getPlayerUUID(), var3.getPage() + 1);
                     } else {
                        for (Entry var5 : var3.getInventories().entrySet()) {
                           if ((Integer)var5.getKey() == var1.getSlot()) {
                              if (var1.isLeftClick()) {
                                 this.inventoryManager
                                    .openPlayerInventory(var2, ((InventoryInfo)var5.getValue()).getPlayerUUID(), (InventoryInfo)var5.getValue(), var3);
                              } else {
                                 this.inventoryManager
                                    .openPlayerDetailInventory(var2, ((InventoryInfo)var5.getValue()).getPlayerUUID(), (InventoryInfo)var5.getValue(), var3);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onClickEnderchest(InventoryClickEvent var1) {
      if (var1.getSlot() != -999) {
         InvSavePlayer var2 = InvSavePlayer.getPlayer((Player)var1.getWhoClicked());
         if (var2 != null && var2.getOpenMenu() != null) {
            if (var2.getOpenMenu().getType() == MenuType.INVENTORY_HISTORY_ENDERCHEST) {
               if (var2.getOpenMenu().getInventory().equals(var1.getClickedInventory())) {
                  var1.setCancelled(!var1.getWhoClicked().hasPermission("invsave.enderchest.history.edit"));
                  var1.setCancelled(true);
                  HistoryMenu var3 = (HistoryMenu)var2.getOpenMenu();
                  if (var1.getSlot() == 45 && var3.getPage() != 1 && var1.getCurrentItem() != null && var1.getCurrentItem().getType() != Material.AIR) {
                     this.inventoryManager.openEnderchestInventory(var2, var3.getPlayerUUID(), var3.getPage() - 1);
                  } else {
                     if (var1.getSlot() == 49) {
                        var2.getPlayer().closeInventory();
                     }

                     if (var1.getSlot() == 53 && var1.getCurrentItem() != null && var1.getCurrentItem().getType() != Material.AIR) {
                        this.inventoryManager.openEnderchestInventory(var2, var3.getPlayerUUID(), var3.getPage() + 1);
                     } else {
                        for (Entry var5 : var3.getInventories().entrySet()) {
                           if ((Integer)var5.getKey() == var1.getSlot()) {
                              this.inventoryManager
                                 .openPlayerEnderchestInventory(var2, ((InventoryInfo)var5.getValue()).getPlayerUUID(), (InventoryInfo)var5.getValue(), var3);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onClickInv(InventoryClickEvent var1) {
      if (var1.getSlot() != -999) {
         InvSavePlayer var2 = InvSavePlayer.getPlayer((Player)var1.getWhoClicked());
         if (var2 != null && var2.getOpenMenu() != null) {
            if (var2.getOpenMenu().getType() == MenuType.INVENTORY_HISTORY_PLAYER) {
               if (var2.getOpenMenu().getInventory().equals(var1.getClickedInventory())) {
                  var1.setCancelled(!var1.getWhoClicked().hasPermission("invsave.inventory.history.edit"));
                  InventoryPlayerMenu var3 = (InventoryPlayerMenu)var2.getOpenMenu();
                  if (var1.getSlot() == 45) {
                     var1.setCancelled(true);
                     if (var3.getHistoryMenu() == null) {
                        this.inventoryManager.openInventory(var2, var3.getPlayerUUID(), 1);
                     } else {
                        this.inventoryManager.openInventory(var2, var3.getPlayerUUID(), var3.getHistoryMenu().getPage());
                     }
                  }

                  if (var1.getSlot() == 46) {
                     var1.setCancelled(true);
                     if (var3.getCurrentInventory().getPreviousInventoryInfo() != null) {
                        this.inventoryManager
                           .openPlayerInventory(var2, var3.getPlayerUUID(), var3.getCurrentInventory().getPreviousInventoryInfo(), var3.getHistoryMenu());
                     }
                  }

                  if (var1.getSlot() == 48 && var1.getWhoClicked().hasPermission("invsave.inventory.admin.load-inventory-to-admin")) {
                     var1.setCancelled(true);
                     this.inventoryManager.setInventoryToViewer(var2);
                  }

                  if (var1.getSlot() == 49) {
                     var2.getPlayer().closeInventory();
                  }

                  if (var1.getSlot() == 50 && var1.getWhoClicked().hasPermission("invsave.inventory.admin.load-inventory-to-player")) {
                     var1.setCancelled(true);
                     this.inventoryManager.setInventoryToPlayer(var2, var3);
                  }

                  if (var1.getSlot() == 51 && var1.getWhoClicked().hasPermission("invsave.inventory.admin.set-up-xp-to-player")) {
                     var1.setCancelled(true);
                     this.inventoryManager.setXpLevelToPlayer(var2, var3);
                  }

                  if (var1.getSlot() == 52) {
                     var1.setCancelled(true);
                     if (var3.getCurrentInventory().getNextInventoryInfo() != null) {
                        this.inventoryManager
                           .openPlayerInventory(var2, var3.getPlayerUUID(), var3.getCurrentInventory().getNextInventoryInfo(), var3.getHistoryMenu());
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onClickPlayerDetailInventory(InventoryClickEvent var1) {
      if (var1.getSlot() != -999) {
         InvSavePlayer var2 = InvSavePlayer.getPlayer((Player)var1.getWhoClicked());
         if (var2 != null && var2.getOpenMenu() != null) {
            if (var2.getOpenMenu().getType() == MenuType.INVENTORY_HISTORY_PLAYER_DETAIL) {
               if (var2.getOpenMenu().getInventory().equals(var1.getClickedInventory())) {
                  var1.setCancelled(true);
                  InventoryPlayerMenu var3 = (InventoryPlayerMenu)var2.getOpenMenu();
                  if (var1.getSlot() == 45) {
                     if (var3.getHistoryMenu() == null) {
                        this.inventoryManager.openInventory(var2, var3.getPlayerUUID(), 1);
                     } else {
                        this.inventoryManager.openInventory(var2, var3.getPlayerUUID(), var3.getHistoryMenu().getPage());
                     }
                  }

                  if (var1.getSlot() == 49) {
                     var2.getPlayer().closeInventory();
                  }

                  YamlConfiguration var4 = MenuManager.getMenuConfig(var3.getName());
                  if (var4 != null && var4.isSet("Items")) {
                     for (String var6 : var4.getConfigurationSection("Items").getKeys(false)) {
                        if (var4.getInt("Items." + var6 + ".position") == var1.getSlot()) {
                           ItemCreator.runCommands(var3, "Items." + var6, var4, var3.getReplacers());
                           ItemCreator.runTeleport(var3, "Items." + var6, var4, var3.getReplacers());
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onClickEnderchestInv(InventoryClickEvent var1) {
      if (var1.getSlot() != -999) {
         InvSavePlayer var2 = InvSavePlayer.getPlayer((Player)var1.getWhoClicked());
         if (var2 != null && var2.getOpenMenu() != null) {
            if (var2.getOpenMenu().getType() == MenuType.INVENTORY_HISTORY_PLAYER_ENDERCHEST) {
               if (var2.getOpenMenu().getInventory().equals(var1.getClickedInventory())) {
                  var1.setCancelled(false);
                  InventoryPlayerMenu var3 = (InventoryPlayerMenu)var2.getOpenMenu();
                  if (var1.getSlot() == 45) {
                     var1.setCancelled(true);
                     if (var3.getHistoryMenu() == null) {
                        this.inventoryManager.openEnderchestInventory(var2, var3.getPlayerUUID(), 1);
                     } else {
                        this.inventoryManager.openEnderchestInventory(var2, var3.getPlayerUUID(), var3.getHistoryMenu().getPage());
                     }
                  }

                  if (var1.getSlot() == 46) {
                     var1.setCancelled(true);
                     if (var3.getCurrentInventory().getPreviousInventoryInfo() != null) {
                        this.inventoryManager
                           .openPlayerEnderchestInventory(
                              var2, var3.getPlayerUUID(), var3.getCurrentInventory().getPreviousInventoryInfo(), var3.getHistoryMenu()
                           );
                     }
                  }

                  if (var1.getSlot() == 48 && var1.getWhoClicked().hasPermission("invsave.inventory.enderchest.admin.load-inventory-to-admin")) {
                     var1.setCancelled(true);
                     this.inventoryManager.setInventoryToViewer(var2);
                  }

                  if (var1.getSlot() == 49) {
                     var2.getPlayer().closeInventory();
                  }

                  if (var1.getSlot() == 50 && var1.getWhoClicked().hasPermission("invsave.inventory.enderchest.admin.load-inventory-to-player")) {
                     var1.setCancelled(true);
                     this.inventoryManager.setEnderchestToPlayer(var2, var3.getCurrentInventory().getInventory(), var3.getPlayerUUID());
                  }

                  if (var1.getSlot() == 52) {
                     var1.setCancelled(true);
                     if (var3.getCurrentInventory().getNextInventoryInfo() != null) {
                        this.inventoryManager
                           .openPlayerEnderchestInventory(var2, var3.getPlayerUUID(), var3.getCurrentInventory().getNextInventoryInfo(), var3.getHistoryMenu());
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onClickOfflineInv(InventoryClickEvent var1) {
      if (var1.getSlot() != -999) {
         InvSavePlayer var2 = InvSavePlayer.getPlayer((Player)var1.getWhoClicked());
         if (var2 != null && var2.getOpenMenu() != null) {
            if (var2.getOpenMenu().getType() == MenuType.INVENTORY_OFFLINE) {
               if (var2.getOpenMenu().getInventory().equals(var1.getClickedInventory())) {
                  if (!var1.getWhoClicked().hasPermission("invsave.inventory.offline.edit")) {
                     var1.setCancelled(true);
                  }

                  if (var1.getSlot() == 49) {
                     var1.setCancelled(true);
                     var2.getPlayer().closeInventory();
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onCloseOfflineInv(final InventoryCloseEvent var1) {
      if (var1.getPlayer() instanceof Player) {
         final InvSavePlayer var2 = InvSavePlayer.getPlayer((Player)var1.getPlayer());
         if (var2 != null && var2.getOpenMenu() != null) {
            if (var2.getOpenMenu().getType() == MenuType.INVENTORY_OFFLINE) {
               if (var2.getOpenMenu().getInventory().equals(var1.getInventory())) {
                  if (var1.getPlayer().hasPermission("invsave.inventory.offline.edit")) {
                     final InventoryPlayerMenu var3 = (InventoryPlayerMenu)var2.getOpenMenu();
                     UUIDManager.getNameFromUUID(
                        var3.getPlayerUUID(),
                        new Callback<String>() {
                           public void onSuccess(String var1x) {
                              if (var1x == null) {
                                 var1x = Messages.getRowMessage("General.PLAYER_UNKNOWN_USERNAME");
                              }

                              if (Bukkit.getPlayer(var3.getPlayerUUID()) != null) {
                                 var2.getPlayer()
                                    .sendMessage(Messages.getRowMessage("Inventory.View.PLAYER_DATA_SAVED_ERROR_ONLINE").replace("%playerName%", var1x));
                              } else {
                                 try {
                                    NMSPlayer.getOfflinePlayer(var1x, var3.getPlayerUUID(), new Callback<Player>() {
                                       public void onSuccess(Player var1x) {
                                          if (var1x != null) {
                                             for (int var2x = 0; var2x < 41; var2x++) {
                                                var1x.getInventory().setItem(var2x, var1.getInventory().getItem(var2x));
                                             }

                                             var1x.saveData();
                                          }
                                       }

                                       @Override
                                       public void onError() {
                                          var2.getPlayer().sendMessage(Messages.getRowMessage("General.PLAYER_UUID_NOT_FOUND"));
                                       }
                                    });
                                 } catch (Exception var3x) {
                                    InventorySaver.getInstance()
                                       .getLogger()
                                       .warning(
                                          "Ouch! There was an error occurred when getting offline player. Maybe this helps you to solve this error: "
                                             + var3x.getMessage()
                                       );
                                    var3x.printStackTrace();
                                 }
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
   public void onClickOfflineEnderInv(InventoryClickEvent var1) {
      if (var1.getSlot() != -999) {
         InvSavePlayer var2 = InvSavePlayer.getPlayer((Player)var1.getWhoClicked());
         if (var2 != null && var2.getOpenMenu() != null) {
            if (var2.getOpenMenu().getType() == MenuType.INVENTORY_OFFLINE_ENDERCHEST) {
               if (var2.getOpenMenu().getInventory().equals(var1.getClickedInventory())) {
                  if (var1.getWhoClicked().hasPermission("invsave.enderchest.offline.edit")) {
                     if (var1.getSlot() == 31) {
                        var1.setCancelled(true);
                        var2.getPlayer().closeInventory();
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onCloseOfflineEnderInv(final InventoryCloseEvent var1) {
      if (var1.getPlayer() instanceof Player) {
         final InvSavePlayer var2 = InvSavePlayer.getPlayer((Player)var1.getPlayer());
         if (var2 != null && var2.getOpenMenu() != null) {
            if (var2.getOpenMenu().getType() == MenuType.INVENTORY_OFFLINE_ENDERCHEST) {
               if (var2.getOpenMenu().getInventory().equals(var1.getInventory())) {
                  if (var1.getPlayer().hasPermission("invsave.enderchest.offline.edit")) {
                     final InventoryPlayerMenu var3 = (InventoryPlayerMenu)var2.getOpenMenu();
                     UUIDManager.getNameFromUUID(
                        var3.getPlayerUUID(),
                        new Callback<String>() {
                           public void onSuccess(String var1x) {
                              if (var1x == null) {
                                 var1x = Messages.getRowMessage("General.PLAYER_UNKNOWN_USERNAME");
                              }

                              if (Bukkit.getPlayer(var3.getPlayerUUID()) != null) {
                                 var2.getPlayer()
                                    .sendMessage(Messages.getRowMessage("Inventory.View.PLAYER_DATA_SAVED_ERROR_ONLINE").replace("%playerName%", var1x));
                              } else {
                                 try {
                                    NMSPlayer.getOfflinePlayer(var1x, var3.getPlayerUUID(), new Callback<Player>() {
                                       public void onSuccess(Player var1x) {
                                          if (var1x != null) {
                                             for (int var2x = 0; var2x < 27; var2x++) {
                                                var1x.getEnderChest().setItem(var2x, var1.getInventory().getItem(var2x));
                                             }

                                             var1x.saveData();
                                          }
                                       }

                                       @Override
                                       public void onError() {
                                          var2.getPlayer().sendMessage(Messages.getRowMessage("General.PLAYER_UUID_NOT_FOUND"));
                                       }
                                    });
                                 } catch (Exception var3x) {
                                    InventorySaver.getInstance()
                                       .getLogger()
                                       .warning(
                                          "Ouch! There was an error occurred when getting offline player. Maybe this helps you to solve this error: "
                                             + var3x.getMessage()
                                       );
                                    var3x.printStackTrace();
                                 }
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
   public void onClickEditInv(InventoryClickEvent var1) {
      if (var1.getSlot() != -999) {
         InvSavePlayer var2 = InvSavePlayer.getPlayer((Player)var1.getWhoClicked());
         if (var2 != null && var2.getOpenMenu() != null) {
            if (var2.getOpenMenu().getType() == MenuType.INVENTORY_ACTUAL_PLAYER) {
               if (var2.getOpenMenu().getInventory().equals(var1.getClickedInventory())) {
                  if (var1.getSlot() == 49) {
                     var1.setCancelled(true);
                     var2.getPlayer().closeInventory();
                  }

                  if (var1.getSlot() == 48) {
                     var1.setCancelled(true);
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onClickEditEnderchestInv(InventoryClickEvent var1) {
      if (var1.getSlot() != -999) {
         InvSavePlayer var2 = InvSavePlayer.getPlayer((Player)var1.getWhoClicked());
         if (var2 != null && var2.getOpenMenu() != null) {
            if (var2.getOpenMenu().getType() == MenuType.ENDERCHEST_ACTUAL_PLAYER) {
               if (var2.getOpenMenu().getInventory().equals(var1.getClickedInventory())) {
                  if (var1.getSlot() == 30) {
                     var1.setCancelled(true);
                  }

                  if (var1.getSlot() == 31) {
                     var1.setCancelled(true);
                     var2.getPlayer().closeInventory();
                  }
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void onLogin(final PlayerJoinEvent var1) {
      InvSavePlayer.addPlayer(var1.getPlayer());
      final Inventory var2 = Bukkit.createInventory(var1.getPlayer(), InventoryType.PLAYER);
      var2.setContents(var1.getPlayer().getInventory().getContents());
      final Inventory var3 = Bukkit.createInventory(var1.getPlayer(), InventoryType.ENDER_CHEST);
      var3.setContents(var1.getPlayer().getEnderChest().getContents());
      this.inventoryManager.savePlayer(var1.getPlayer(), new Callback() {
         @Override
         public void onSuccess() {
            if (InventoryEvents.this.config.getBoolean("Inventory.Save.login")) {
               InventoryEvents.this.inventoryManager.saveInventory(var1.getPlayer(), var2, InventorySaveCause.LOGIN, false, new Callback());
            }

            if (InventoryEvents.this.config.getBoolean("Inventory.Save.login")) {
               InventoryEvents.this.inventoryManager.saveEnderchestInventory(var1.getPlayer(), var3, InventorySaveCause.LOGIN, false, new Callback());
            }
         }
      });
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void onLogout(PlayerQuitEvent var1) {
      InvSavePlayer.removePlayer(var1.getPlayer());
      if (this.config.getBoolean("Inventory.Save.logout")) {
         Inventory var2 = Bukkit.createInventory(var1.getPlayer(), InventoryType.PLAYER);
         var2.setContents(var1.getPlayer().getInventory().getContents());
         this.inventoryManager.saveInventory(var1.getPlayer(), var2, InventorySaveCause.LOGOUT, false, new Callback());
      }

      if (this.config.getBoolean("Enderchest.Save.logout")) {
         Inventory var3 = Bukkit.createInventory(var1.getPlayer(), InventoryType.ENDER_CHEST);
         var3.setContents(var1.getPlayer().getEnderChest().getContents());
         this.inventoryManager.saveEnderchestInventory(var1.getPlayer(), var3, InventorySaveCause.LOGOUT, false, new Callback());
      }
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void onPlayerDeath(PlayerDeathEvent var1) {
      if (this.config.getBoolean("Inventory.Save.death")) {
         Inventory var2 = Bukkit.createInventory(var1.getEntity(), InventoryType.PLAYER);
         var2.setContents(var1.getEntity().getInventory().getContents());
         this.inventoryManager.saveInventory(var1.getEntity(), var2, InventorySaveCause.DEATH, false, new Callback());
      }

      if (this.config.getBoolean("Enderchest.Save.death")) {
         Inventory var3 = Bukkit.createInventory(var1.getEntity(), InventoryType.ENDER_CHEST);
         var3.setContents(var1.getEntity().getEnderChest().getContents());
         this.inventoryManager.saveEnderchestInventory(var1.getEntity(), var3, InventorySaveCause.DEATH, false, new Callback());
      }
   }

   @EventHandler
   public void onClickPlayer(final InventoryClickEvent var1) {
      if (var1.getSlot() != -999) {
         if (var1.getWhoClicked() instanceof Player) {
            if (this.inventoryManager.isWatching((Player)var1.getWhoClicked())) {
               (new BukkitRunnable() {
                  public void run() {
                     InventoryEvents.this.inventoryManager.setInventoryToWatchersFromPlayers((Player)var1.getWhoClicked());
                  }
               }).runTaskLater(InventorySaver.getInstance(), 0L);
            }

            if (this.inventoryManager.isEnderchestWatching((Player)var1.getWhoClicked())) {
               (new BukkitRunnable() {
                  public void run() {
                     InventoryEvents.this.inventoryManager.setEnderchestToWatchersFromPlayers((Player)var1.getWhoClicked());
                  }
               }).runTaskLater(InventorySaver.getInstance(), 0L);
            }
         }
      }
   }

   @EventHandler
   public void onClickWatcher(InventoryClickEvent var1) {
      if (var1.getSlot() != -999) {
         if (var1.getWhoClicked() instanceof Player) {
            final InvSavePlayer var2 = InvSavePlayer.getPlayer((Player)var1.getWhoClicked());
            if (this.inventoryManager.isWatcher(var2)) {
               if (var1.getWhoClicked().hasPermission("invsave.inventory.actual.edit")) {
                  (new BukkitRunnable() {
                     public void run() {
                        InventoryEvents.this.inventoryManager.setInventoryToPlayersFromWatchers(var2);
                     }
                  }).runTaskLater(InventorySaver.getInstance(), 0L);
               } else {
                  var1.setCancelled(true);
               }
            }

            if (this.inventoryManager.isEnderchestWatcher(var2)) {
               if (var1.getWhoClicked().hasPermission("invsave.inventory.actual.edit")) {
                  (new BukkitRunnable() {
                     public void run() {
                        InventoryEvents.this.inventoryManager.setEnderchestToPlayersFromWatchers(var2);
                     }
                  }).runTaskLater(InventorySaver.getInstance(), 0L);
               } else {
                  var1.setCancelled(true);
               }
            }
         }
      }
   }

   @EventHandler
   public void onDragWatcher(InventoryDragEvent var1) {
      if (var1.getWhoClicked() instanceof Player) {
         final InvSavePlayer var2 = InvSavePlayer.getPlayer((Player)var1.getWhoClicked());
         if (this.inventoryManager.isWatcher(var2)) {
            if (var1.getWhoClicked().hasPermission("invsave.inventory.actual.edit")) {
               (new BukkitRunnable() {
                  public void run() {
                     InventoryEvents.this.inventoryManager.setInventoryToPlayersFromWatchers(var2);
                  }
               }).runTaskLater(InventorySaver.getInstance(), 0L);
            } else {
               var1.setCancelled(true);
            }
         }

         if (this.inventoryManager.isEnderchestWatcher(var2)) {
            if (var1.getWhoClicked().hasPermission("invsave.inventory.actual.edit")) {
               (new BukkitRunnable() {
                  public void run() {
                     InventoryEvents.this.inventoryManager.setEnderchestToPlayersFromWatchers(var2);
                  }
               }).runTaskLater(InventorySaver.getInstance(), 0L);
            } else {
               var1.setCancelled(true);
            }
         }
      }
   }

   @EventHandler
   public void onDragPlayer(final InventoryDragEvent var1) {
      if (var1.getWhoClicked() instanceof Player) {
         if (this.inventoryManager.isWatching((Player)var1.getWhoClicked())) {
            (new BukkitRunnable() {
               public void run() {
                  InventoryEvents.this.inventoryManager.setInventoryToWatchersFromPlayers((Player)var1.getWhoClicked());
               }
            }).runTaskLater(InventorySaver.getInstance(), 0L);
         }

         if (this.inventoryManager.isEnderchestWatching((Player)var1.getWhoClicked())) {
            (new BukkitRunnable() {
               public void run() {
                  InventoryEvents.this.inventoryManager.setEnderchestToWatchersFromPlayers((Player)var1.getWhoClicked());
               }
            }).runTaskLater(InventorySaver.getInstance(), 0L);
         }
      }
   }

   @EventHandler
   public void onItemDrop(PlayerDropItemEvent var1) {
      if (this.inventoryManager.isWatching(var1.getPlayer())) {
         this.inventoryManager.setInventoryToWatchersFromPlayers(var1.getPlayer());
      }

      if (this.inventoryManager.isEnderchestWatching(var1.getPlayer())) {
         this.inventoryManager.setEnderchestToWatchersFromPlayers(var1.getPlayer());
      }
   }

   @EventHandler
   public void onItemPickUp(final PlayerPickupItemEvent var1) {
      if (this.inventoryManager.isWatching(var1.getPlayer())) {
         (new BukkitRunnable() {
            public void run() {
               InventoryEvents.this.inventoryManager.setInventoryToWatchersFromPlayers(var1.getPlayer());
            }
         }).runTaskLater(InventorySaver.getInstance(), 0L);
      }

      if (this.inventoryManager.isEnderchestWatching(var1.getPlayer())) {
         (new BukkitRunnable() {
            public void run() {
               InventoryEvents.this.inventoryManager.setEnderchestToWatchersFromPlayers(var1.getPlayer());
            }
         }).runTaskLater(InventorySaver.getInstance(), 0L);
      }
   }

   @EventHandler
   public void onCloseInventoryWatcher(InventoryCloseEvent var1) {
      InvSavePlayer var2 = InvSavePlayer.getPlayer((Player)var1.getPlayer());
      this.inventoryManager.removeWatcher(var2);
      this.inventoryManager.removeEnderchestWatcher(var2);
   }

   @EventHandler
   public void onPlayerInteractEvent(final PlayerInteractEvent var1) {
      if (var1.getClickedBlock() != null) {
         if (var1.getClickedBlock().getState() instanceof Jukebox) {
            Jukebox var2 = (Jukebox)var1.getClickedBlock().getState();
            if (var2.getPlaying() == Material.AIR) {
               (new BukkitRunnable() {
                  public void run() {
                     InventoryEvents.this.inventoryManager.setInventoryToWatchersFromPlayers(var1.getPlayer());
                  }
               }).runTaskLater(InventorySaver.getInstance(), 0L);
            }
         }
      }
   }
}
