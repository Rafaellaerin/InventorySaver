package cz.laerin.invsave.manager;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.managers.sync.SyncDBManager;
import cz.laerin.invsave.database.models.SyncInventory;
import cz.laerin.invsave.menu.inventory.InventoryPlayerMenu;
import cz.laerin.invsave.menu.inventory.MenuManager;
import cz.laerin.invsave.utils.BukkitCompat;
import cz.laerin.invsave.utils.InvSavePlayer;
import cz.laerin.invsave.utils.MenuType;
import cz.laerin.invsave.utils.Replacer;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason;
import org.bukkit.inventory.Inventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class InventorySyncManager {
   private final SyncDBManager syncDBManager = InventorySaver.getInstance().getSyncDBManager();
   private final Set<UUID> players;
   private final Set<UUID> waitingPlayers;
   private final InventorySaver plugin = InventorySaver.getInstance();
   private final MenuManager menuManager = InventorySaver.getInstance().getMenuManager();

   public InventorySyncManager() {
      this.players = new HashSet<>();
      this.waitingPlayers = new HashSet<>();
   }

   public BukkitTask loadData(final Player var1, final Callback<SyncInventory> var2) {
      World var3 = null;
      if (this.plugin.getConfig().getBoolean("Sync.General.perWorld")) {
         var3 = var1.getWorld();
      }

      return this.syncDBManager
         .loadPlayerData(
            var1.getUniqueId(),
            var3,
            new Callback<SyncInventory>() {
               @Override
               public void onSuccess() {
                  var2.onSuccess();
               }

               public void onSuccess(final SyncInventory var1x) {
                  (new BukkitRunnable() {
                        public void run() {
                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.compassLocation", true)
                              && var1x.getCompassLocation() != null
                              && var1x.getCompassLocation().getWorld() != null) {
                              var1.setCompassTarget(var1x.getCompassLocation());
                           }

                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.xp", true)) {
                              var1.setExp(var1x.getXp());
                           }

                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.xpLevel", true)) {
                              var1.setLevel(var1x.getXpLevel());
                           }

                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.flying", true) && var1x.isFlying()) {
                              if (var1.getAllowFlight()) {
                                 var1.setFlying(var1x.isFlying());
                              } else {
                                 var1.setAllowFlight(true);
                                 var1.setFlying(var1x.isFlying());
                              }
                           }

                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.sneaking", true)) {
                              var1.setSneaking(var1x.isSneaking());
                           }

                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.flySpeed", true)) {
                              var1.setFlySpeed((float)(var1x.getFlySpeed() / 10.0));
                           }

                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.walkSpeed", true)) {
                              var1.setWalkSpeed((float)(var1x.getWalkSpeed() / 10.0));
                           }

                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.food", true)) {
                              var1.setFoodLevel(var1x.getFood());
                           }

                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.saturation", true)) {
                              var1.setSaturation((float)(var1x.getSaturation() / 10.0));
                           }

                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.hotBarSlot", true)) {
                              var1.getInventory().setHeldItemSlot(var1x.getHotBarSlot());
                           }

                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.maxHealth", false) && var1x.getMaxHealth() > 0.0) {
                              BukkitCompat.setMaxHealth(var1, var1x.getMaxHealth());
                           }

                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.health", true) && var1x.getHealth() >= 0.0 && !var1.isDead()) {
                              Double var3x = BukkitCompat.getMaxHealth(var1);
                              if (var3x != null && var1x.getHealth() > var3x) {
                                 EntityRegainHealthEvent var5 = new EntityRegainHealthEvent(var1, var3x, RegainReason.CUSTOM);
                                 Bukkit.getServer().getPluginManager().callEvent(var5);
                                 var1.setHealth(var3x);
                              } else {
                                 EntityRegainHealthEvent var2x = new EntityRegainHealthEvent(var1, var1x.getHealth(), RegainReason.CUSTOM);
                                 Bukkit.getServer().getPluginManager().callEvent(var2x);
                                 var1.setHealth(var1x.getHealth());
                              }
                           }

                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.bedLocation", true)
                              && var1x.getBedLocation() != null
                              && var1x.getBedLocation().getWorld() != null) {
                              var1.setBedSpawnLocation(var1x.getBedLocation());
                           }

                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.potions", true)) {
                              for (PotionEffect var6 : var1.getActivePotionEffects()) {
                                 var1.removePotionEffect(var6.getType());
                              }

                              var1.addPotionEffects(var1x.getPotionEffects());
                           }

                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.gamemode", true)) {
                              var1.setGameMode(var1x.getGameMode());
                           }

                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.location", true) && var1x.getLocation().getWorld() != null) {
                              var1.teleport(var1x.getLocation());
                           }
                        }
                     })
                     .runTask(InventorySyncManager.this.plugin);
                  var2.onSuccess(var1x);
               }

               @Override
               public void onError() {
                  var2.onError();
               }

               @Override
               public void onError(Exception var1x) {
                  var2.onError(var1x);
               }

               public void onError(SyncInventory var1x) {
                  var2.onError(var1x);
               }
            }
         );
   }

   public BukkitTask loadInventory(final Player var1, final Callback<SyncInventory> var2) {
      World var3 = null;
      if (this.plugin.getConfig().getBoolean("Sync.General.perWorld")) {
         var3 = var1.getWorld();
      }

      return this.syncDBManager.loadInventory(var1.getUniqueId(), var3, new Callback<SyncInventory>() {
         @Override
         public void onSuccess() {
            var2.onSuccess();
         }

         public void onSuccess(SyncInventory var1x) {
            for (int var2x = 0; var2x < 41; var2x++) {
               var1.getInventory().setItem(var2x, var1x.getInventory().getItem(var2x));
            }

            var2.onSuccess(var1x);
         }

         @Override
         public void onError() {
            var2.onError();
         }

         @Override
         public void onError(Exception var1x) {
            var2.onError(var1x);
         }

         public void onError(SyncInventory var1x) {
            var2.onError(var1x);
         }
      });
   }

   public BukkitTask loadEnderchest(final Player var1, final Callback<SyncInventory> var2) {
      World var3 = null;
      if (this.plugin.getConfig().getBoolean("Sync.General.perWorld")) {
         var3 = var1.getWorld();
      }

      return this.syncDBManager.loadEnderchest(var1.getUniqueId(), var3, new Callback<SyncInventory>() {
         @Override
         public void onSuccess() {
            var2.onSuccess();
         }

         public void onSuccess(SyncInventory var1x) {
            for (int var2x = 0; var2x < var1x.getEnderchest().getSize(); var2x++) {
               if (var2x >= var1.getEnderChest().getSize()) {
                  return;
               }

               var1.getEnderChest().setItem(var2x, var1x.getEnderchest().getItem(var2x));
            }

            var2.onSuccess(var1x);
         }

         @Override
         public void onError() {
            var2.onError();
         }

         @Override
         public void onError(Exception var1x) {
            var2.onError(var1x);
         }

         public void onError(SyncInventory var1x) {
            var2.onError(var1x);
         }
      });
   }

   public BukkitTask loadEconomyAccount(final Player var1, final Callback<SyncInventory> var2) {
      World var3 = null;
      if (this.plugin.getConfig().getBoolean("Sync.General.perWorld")) {
         var3 = var1.getWorld();
      }

      final World var4 = var3;
      return this.syncDBManager
         .loadEconomyAccount(
            var1.getUniqueId(),
            var3,
            new Callback<SyncInventory>() {
               @Override
               public void onSuccess() {
                  var2.onSuccess();
               }

               public void onSuccess(SyncInventory var1x) {
                  if (var4 == null) {
                     double var2x = InventorySyncManager.this.plugin.getEconomy().getBalance(var1);
                     InventorySyncManager.this.plugin
                        .sendDebugMessage(
                           "LOAD "
                              + var1.getName()
                              + " - (1) Saved Vault balance is "
                              + var2x
                              + "("
                              + new BigDecimal(var2x).toPlainString()
                              + ") settings new vault balance to "
                              + var1x.getBalance()
                        );
                     double var4x = InventorySyncManager.this.plugin.getEconomy().getBalance(var1);
                     double var6 = var4x - var1x.getBalance();
                     InventorySyncManager.this.plugin.sendDebugMessage("LOAD " + var1.getName() + " - (2) The diff is " + var6);
                     if (var6 > 0.0) {
                        InventorySyncManager.this.plugin.sendDebugMessage("LOAD " + var1.getName() + " - (3) Remove from Vault account " + var6);
                        InventorySyncManager.this.plugin.getEconomy().withdrawPlayer(var1, var6);
                     } else {
                        InventorySyncManager.this.plugin.sendDebugMessage("LOAD " + var1.getName() + " - (3) Add to vault account " + var6);
                        InventorySyncManager.this.plugin.getEconomy().depositPlayer(var1, -var6);
                     }

                     InventorySyncManager.this.plugin
                        .sendDebugMessage(
                           "LOAD " + var1.getName() + " - (3) New vault balance is " + InventorySyncManager.this.plugin.getEconomy().getBalance(var1)
                        );
                  } else {
                     double var8 = InventorySyncManager.this.plugin.getEconomy().getBalance(var1, var4.getName());
                     InventorySyncManager.this.plugin
                        .sendDebugMessage(
                           "LOAD "
                              + var1.getName()
                              + " - (1) Saved Vault balance is "
                              + var8
                              + "("
                              + new BigDecimal(var8).toPlainString()
                              + ") settings new vault balance to "
                              + var1x.getBalance()
                        );
                     double var9 = InventorySyncManager.this.plugin.getEconomy().getBalance(var1);
                     double var10 = var9 - var1x.getBalance();
                     InventorySyncManager.this.plugin.sendDebugMessage("LOAD " + var1.getName() + " - (2) The diff is " + var10);
                     if (var10 > 0.0) {
                        InventorySyncManager.this.plugin.sendDebugMessage("LOAD " + var1.getName() + " - (3) Remove from Vault account " + var10);
                        InventorySyncManager.this.plugin.getEconomy().withdrawPlayer(var1, var4.getName(), var10);
                     } else {
                        InventorySyncManager.this.plugin.sendDebugMessage("LOAD " + var1.getName() + " - (3) Add to vault account " + var10);
                        InventorySyncManager.this.plugin.getEconomy().depositPlayer(var1, var4.getName(), -var10);
                     }

                     InventorySyncManager.this.plugin
                        .sendDebugMessage(
                           "LOAD "
                              + var1.getName()
                              + " - (3) New vault balance is "
                              + InventorySyncManager.this.plugin.getEconomy().getBalance(var1, var4.getName())
                        );
                  }

                  var2.onSuccess(var1x);
               }

               @Override
               public void onError() {
                  var2.onError();
               }

               @Override
               public void onError(Exception var1x) {
                  var2.onError(var1x);
               }

               public void onError(SyncInventory var1x) {
                  var2.onError(var1x);
               }
            }
         );
   }

   public void loadPlayer(final Player var1) {
      if (this.containsPlayer(var1.getUniqueId())) {
         this.plugin.sendDebugMessage("LOAD " + var1.getName() + " - Disabling the data load, because previous load is not finish");
         var1.kickPlayer(Messages.getRowMessage("Kick.TOO_FAST_RECONNECT"));
      } else {
         var1.setInvulnerable(true);
         if (var1.hasPlayedBefore()) {
            if (this.plugin.getConfig().getBoolean("Sync.Data.inventory", true)) {
               var1.getInventory().clear();
            }

            if (this.plugin.getConfig().getBoolean("Sync.Data.enderchest", true)) {
               var1.getEnderChest().clear();
            }
         }

         this.addPlayer(var1.getUniqueId());
         Callback var2 = new Callback<Boolean>() {
            public void onSuccess(Boolean var1x) {
               if (var1x) {
                  InventorySyncManager.this.addWaitingPlayer(var1.getUniqueId());
                  final Callback<Boolean> var2x = this;
                  if (InventorySyncManager.this.containsPlayer(var1.getUniqueId())) {
                     InventorySyncManager.this.plugin.sendDebugMessage("LOAD " + var1.getName() + " - Waiting for releasing lock...");
                     (new BukkitRunnable() {
                        public void run() {
                           InventorySyncManager.this.hasPlayerLock(var1.getUniqueId(), var2x);
                        }
                     }).runTaskLaterAsynchronously(InventorySyncManager.this.plugin, 20L);
                  } else {
                     InventorySyncManager.this.plugin
                        .sendDebugMessage("LOAD " + var1.getName() + " - Removing from waiting list while waiting for releasing lock...");
                  }
               } else {
                  if (InventorySyncManager.this.containsWaitingPlayer(var1.getUniqueId())) {
                     InventorySyncManager.this.plugin.sendDebugMessage("LOAD " + var1.getName() + " - Removing from waiting list...");
                     InventorySyncManager.this.removeWaitingPlayer(var1.getUniqueId());
                  }

                  final Callback var3 = new Callback<SyncInventory>() {
                     int counter;

                     public synchronized void addCounter() {
                        this.counter++;
                     }

                     public synchronized int getCounter() {
                        return this.counter;
                     }

                     @Override
                     public void onSuccess() {
                        int var1xx = 1;
                        this.addCounter();
                        if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.inventory", true)) {
                           var1xx++;
                        }

                        if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.enderchest", true)) {
                           var1xx++;
                        }

                        if (InventorySyncManager.this.plugin.isEconomyEnabled()) {
                           var1xx++;
                        }

                        InventorySyncManager.this.plugin
                           .sendDebugMessage("LOAD " + var1.getName() + " - Loading player data... Step " + this.counter + "/" + var1xx);
                        if (this.getCounter() == var1xx) {
                           InventorySyncManager.this.plugin.sendDebugMessage("LOAD " + var1.getName() + " - Player data loaded");
                           var1.setInvulnerable(false);
                           InventorySyncManager.this.removePlayer(var1.getUniqueId());
                           if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Message.Complete.enable")) {
                              var1.sendMessage(Messages.getRowMessage("Notify.SYNC_COMPLETE"));
                           }
                        }
                     }
                  };
                  if (Bukkit.getPlayer(var1.getUniqueId()) == null) {
                     InventorySyncManager.this.plugin
                        .sendDebugMessage("LOAD " + var1.getName() + " - Disabling loading the data, because player is disconnected!");
                     InventorySyncManager.this.removePlayer(var1.getUniqueId());
                     return;
                  }

                  InventorySyncManager.this.addPlayerLock(
                     var1.getUniqueId(),
                     new Callback<UUID>() {
                        @Override
                        public void onSuccess() {
                           InventorySyncManager.this.plugin.sendDebugMessage("LOAD " + var1.getName() + " - Added sync lock!");
                           if (Bukkit.getPlayer(var1.getUniqueId()) == null) {
                              InventorySyncManager.this.plugin
                                 .sendDebugMessage(
                                    "LOAD " + var1.getName() + " - Disabling loading the data (2), because player is disconnected! Removing syncing lock!"
                                 );
                              InventorySyncManager.this.removePlayerLock(var1.getUniqueId(), new Callback<UUID>() {
                                 @Override
                                 public void onSuccess() {
                                    InventorySyncManager.this.removePlayer(var1.getUniqueId());
                                    InventorySyncManager.this.plugin.sendDebugMessage("LOAD " + var1.getName() + " - Sync lock removed");
                                 }

                                 @Override
                                 public void onError(Exception var1x) {
                                    InventorySyncManager.this.removePlayer(var1.getUniqueId());
                                    InventorySyncManager.this.plugin.sendDebugMessage("LOAD " + var1.getName() + " - Failed to remove sync lock");
                                    super.onError(var1x);
                                 }
                              });
                           } else {
                              if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.inventory", true)) {
                                 InventorySyncManager.this.loadInventory(var1, var3);
                              }

                              if (InventorySyncManager.this.plugin.getConfig().getBoolean("Sync.Data.enderchest", true)) {
                                 InventorySyncManager.this.loadEnderchest(var1, var3);
                              }

                              if (InventorySyncManager.this.plugin.isEconomyEnabled()) {
                                 InventorySyncManager.this.plugin.sendDebugMessage("LOAD " + var1.getName() + " - Loading player economy...");
                                 InventorySyncManager.this.loadEconomyAccount(var1, var3);
                              }

                              InventorySyncManager.this.loadData(var1, var3);
                           }
                        }

                        @Override
                        public void onError(Exception var1x) {
                           InventorySyncManager.this.plugin.sendDebugMessage("LOAD " + var1.getName() + " - Failed to load player data!");
                           (new BukkitRunnable() {
                              public void run() {
                                 var1.kickPlayer(Messages.getRowMessage("Kick.SYNC_FAILED"));
                              }
                           }).runTask(InventorySyncManager.this.plugin);
                        }
                     }
                  );
               }
            }
         };
         this.hasPlayerLock(var1.getUniqueId(), var2);
      }
   }

   public void saveAll(final Player var1, World var2, Callback<Void> var3) {
      if (this.containsPlayer(var1.getUniqueId()) && !this.containsWaitingPlayer(var1.getUniqueId())) {
         this.plugin.sendDebugMessage("SAVE " + var1.getName() + " - Saving is disabled! Because player is not loaded!");
         this.removePlayerLock(var1.getUniqueId(), new Callback<UUID>() {
            @Override
            public void onSuccess() {
               InventorySyncManager.this.plugin.sendDebugMessage("SAVE " + var1.getName() + " - Sync lock removed");
            }

            @Override
            public void onError(Exception var1x) {
               InventorySyncManager.this.plugin.sendDebugMessage("SAVE " + var1.getName() + " - Failed to remove sync lock");
               super.onError(var1x);
            }
         });
      } else if (this.containsWaitingPlayer(var1.getUniqueId())) {
         this.plugin.sendDebugMessage("SAVE " + var1.getName() + " - Saving is disabled! Because player is not loaded and waiting for releasing lock!");
         this.removePlayer(var1.getUniqueId());
      } else {
         this.saveData(var1, var2, var3);
         if (this.plugin.getConfig().getBoolean("Sync.Data.inventory", true)) {
            this.saveInventory(var1, var2, var3);
         }

         if (this.plugin.getConfig().getBoolean("Sync.Data.enderchest", true)) {
            this.saveEnderchest(var1, var2, var3);
         }

         if (this.plugin.isEconomyEnabled()) {
            this.saveEconomyAccount(var1, var2, var3);
         }
      }
   }

   public void saveAll(SyncInventory var1, final Callback<String> var2) {
      if (this.isMigratePotionEffects() || this.isMigrateExperience() || this.isMigrateOtherData() || this.isMigrateLocation()) {
         this.syncDBManager.savePlayerData(var1, null, new Callback<Void>() {
            @Override
            public void onSuccess() {
               var2.onSuccess("data");
            }

            @Override
            public void onError() {
               var2.onError("data");
            }

            @Override
            public void onError(Exception var1) {
               var2.onError(var1);
            }
         });
      }

      if (this.isMigrateInventory()) {
         if (var1.getInventory() == null) {
            var2.onError("inventory");
         } else {
            this.syncDBManager.saveInventory(var1, null, new Callback<Void>() {
               @Override
               public void onSuccess() {
                  var2.onSuccess("inventory");
               }

               @Override
               public void onError() {
                  var2.onError("inventory");
               }

               @Override
               public void onError(Exception var1) {
                  var2.onError(var1);
               }
            });
         }
      }

      if (this.isMigrateEnderchest()) {
         if (var1.getEnderchest() == null) {
            var2.onError("enderchest");
         } else {
            this.syncDBManager.saveEnderchest(var1, null, new Callback<Void>() {
               @Override
               public void onSuccess() {
                  var2.onSuccess("enderchest");
               }

               @Override
               public void onError() {
                  var2.onError("enderchest");
               }

               @Override
               public void onError(Exception var1) {
                  var2.onError(var1);
               }
            });
         }
      }

      if (this.isMigrateEconomy()) {
         this.syncDBManager.saveEconomyAccount(var1, null, new Callback<Void>() {
            @Override
            public void onSuccess() {
               var2.onSuccess("economy");
            }

            @Override
            public void onError() {
               var2.onError("economy");
            }

            @Override
            public void onError(Exception var1) {
               var2.onError(var1);
            }
         });
      }
   }

   public void saveData(Player var1, World var2, final Callback<Void> var3) {
      SyncInventory var4 = new SyncInventory();
      var4.setUuid(var1.getUniqueId());
      var4.setName(var1.getName());
      var4.setLocation(var1.getLocation());
      var4.setBedLocation(var1.getBedSpawnLocation());
      var4.setCompassLocation(var1.getCompassTarget());
      var4.setFood(var1.getFoodLevel());
      var4.setHealth(var1.getHealth());
      var4.setFlying(var1.isFlying());
      var4.setFlySpeed((int)(var1.getFlySpeed() * 10.0F));
      var4.setWalkSpeed((int)(var1.getWalkSpeed() * 10.0F));
      var4.setGameMode(var1.getGameMode());
      var4.setPotionEffects(var1.getActivePotionEffects());
      var4.setXpLevel(var1.getLevel());
      var4.setXp(var1.getExp());
      var4.setHotBarSlot(var1.getInventory().getHeldItemSlot());
      Double var5 = BukkitCompat.getMaxHealth(var1);
      if (var5 != null) {
         var4.setMaxHealth(var5);
      }

      this.syncDBManager.savePlayerData(var4, var2, new Callback<Void>() {
         @Override
         public void onSuccess() {
            var3.onSuccess();
         }

         @Override
         public void onError() {
            var3.onError();
         }

         @Override
         public void onError(Exception var1) {
            var3.onError(var1);
         }
      });
   }

   public void saveInventory(Player var1, World var2, final Callback<Void> var3) {
      SyncInventory var4 = new SyncInventory();
      var4.setUuid(var1.getUniqueId());
      var4.setLocation(var1.getLocation());
      var4.setInventory(var1.getInventory());
      this.syncDBManager.saveInventory(var4, var2, new Callback<Void>() {
         @Override
         public void onSuccess() {
            var3.onSuccess();
         }

         @Override
         public void onError() {
            var3.onError();
         }

         @Override
         public void onError(Exception var1) {
            var3.onError(var1);
         }
      });
   }

   public void saveEnderchest(Player var1, World var2, final Callback<Void> var3) {
      SyncInventory var4 = new SyncInventory();
      var4.setUuid(var1.getUniqueId());
      var4.setLocation(var1.getLocation());
      var4.setEnderchest(var1.getEnderChest());
      this.syncDBManager.saveEnderchest(var4, var2, new Callback<Void>() {
         @Override
         public void onSuccess() {
            var3.onSuccess();
         }

         @Override
         public void onError() {
            var3.onError();
         }

         @Override
         public void onError(Exception var1) {
            var3.onError(var1);
         }
      });
   }

   public void saveEconomyAccount(Player var1, World var2, final Callback<Void> var3) {
      SyncInventory var4 = new SyncInventory();
      double var5;
      if (var2 == null) {
         var5 = this.plugin.getEconomy().getBalance(var1);
      } else {
         var5 = this.plugin.getEconomy().getBalance(var1, var2.getName());
      }

      var4.setUuid(var1.getUniqueId());
      var4.setBalance(var5);
      this.syncDBManager.saveEconomyAccount(var4, var2, new Callback<Void>() {
         @Override
         public void onSuccess() {
            var3.onSuccess();
         }

         @Override
         public void onError() {
            var3.onError();
         }

         @Override
         public void onError(Exception var1) {
            var3.onError(var1);
         }
      });
   }

   public void runSaveTask() {
      if (InventorySaver.getInstance().getConfig().getBoolean("Sync.Tasks.Save.enable")) {
         (new BukkitRunnable() {
               public void run() {
                  InventorySaver.getInstance()
                     .sendDebugMessage(
                        String.format(
                           "Automatic saving task is running, saving %d players, exclude %d locked players and %d waiting players...",
                           Bukkit.getOnlinePlayers().size(),
                           InventorySyncManager.this.players.size(),
                           InventorySyncManager.this.waitingPlayers.size()
                        )
                     );

                  for (Player var2 : Bukkit.getOnlinePlayers()) {
                     if (!InventorySyncManager.this.containsPlayer(var2.getUniqueId()) && !InventorySyncManager.this.containsWaitingPlayer(var2.getUniqueId())) {
                        InventorySyncManager.this.saveData(var2, null, new Callback<Void>());
                     }
                  }
               }
            })
            .runTaskTimerAsynchronously(
               InventorySaver.getInstance(),
               20L * InventorySaver.getInstance().getConfig().getLong("Sync.Tasks.Save.every", 300L),
               20L * InventorySaver.getInstance().getConfig().getLong("Sync.Tasks.Save.every", 300L)
            );
      }
   }

   public void loadAllPlayers() {
      for (Player var2 : Bukkit.getOnlinePlayers()) {
         this.loadPlayer(var2);
      }
   }

   public void saveAllPlayers() {
      if (Bukkit.getOnlinePlayers().size() != 0) {
         this.plugin.getLogger().info("Starting to save all players data. Players to save: " + Bukkit.getOnlinePlayers().size());
      }

      for (Player var2 : Bukkit.getOnlinePlayers()) {
         SyncInventory var3 = new SyncInventory();
         var3.setUuid(var2.getUniqueId());
         var3.setName(var2.getName());
         var3.setLocation(var2.getLocation());
         var3.setInventory(var2.getInventory());
         var3.setEnderchest(var2.getEnderChest());
         var3.setBedLocation(var2.getBedSpawnLocation());
         var3.setCompassLocation(var2.getCompassTarget());
         var3.setFood(var2.getFoodLevel());
         var3.setHealth(var2.getHealth());
         var3.setFlying(var2.isFlying());
         var3.setFlySpeed((int)(var2.getFlySpeed() * 10.0F));
         var3.setWalkSpeed((int)(var2.getWalkSpeed() * 10.0F));
         var3.setGameMode(var2.getGameMode());
         var3.setPotionEffects(var2.getActivePotionEffects());
         var3.setXpLevel(var2.getLevel());
         var3.setXp(var2.getExp());
         var3.setHotBarSlot(var2.getInventory().getHeldItemSlot());
         if (InventorySaver.getInstance().isEconomyEnabled()) {
            var3.setBalance(this.plugin.getEconomy().getBalance(var2));
         }

         Double var4 = BukkitCompat.getMaxHealth(var2);
         if (var4 != null) {
            var3.setMaxHealth(var4);
         }

         this.syncDBManager.saveAllData(var3, var2.getWorld());
      }

      List<UUID> var5 = this.syncDBManager.getLocks();
      if (var5.size() == 0) {
         this.plugin.getLogger().info("All player data is synced.");
      } else {
         for (UUID var7 : var5) {
            if (Bukkit.getPlayer(var7) != null) {
               this.plugin.getLogger().warning("Player with UUID " + var7 + " has active syncing lock!");
            }
         }
      }
   }

   public void getPlayerByName(String var1, Callback<SyncInventory> var2) {
      this.syncDBManager.getPlayerData(var1, var2);
   }

   public void openPlayerInventory(final InvSavePlayer var1, final SyncInventory var2) {
      ArrayList var3 = new ArrayList();
      var3.add(new Replacer("playerName", var2.getName()));
      final String var4 = "inv-sync";
      final Inventory var5 = this.menuManager.getMenu(var4, var3);
      this.syncDBManager.getInventory(var2.getUuid(), new Callback<SyncInventory>() {
         public void onSuccess(SyncInventory var1x) {
            final InventoryPlayerMenu var2x = new InventoryPlayerMenu(var4, MenuType.SYNC_INVENTORY, var5, null, var2.getUuid(), null);
            var2x.setPlayerName(var2.getName());

            for (int var3x = 0; var3x < var1x.getInventory().getContents().length; var3x++) {
               if (var1x.getInventory().getItem(var3x) != null) {
                  var5.setItem(var3x, var1x.getInventory().getItem(var3x));
               }
            }

            var1.setMenu(var2x);
            var1.setInventory(var5);
            (new BukkitRunnable() {
               public void run() {
                  var1.getPlayer().openInventory(var2x.getInventory());
               }
            }).runTask(InventorySaver.getInstance());
         }
      });
   }

   public void openPlayerEnderchestInventory(final InvSavePlayer var1, final SyncInventory var2) {
      ArrayList var3 = new ArrayList();
      var3.add(new Replacer("playerName", var2.getName()));
      final String var4 = "inv-sync-ender";
      final Inventory var5 = this.menuManager.getMenu(var4, var3);
      this.syncDBManager.getEnderchest(var2.getUuid(), new Callback<SyncInventory>() {
         public void onSuccess(SyncInventory var1x) {
            final InventoryPlayerMenu var2x = new InventoryPlayerMenu(var4, MenuType.SYNC_INVENTORY_ENDERCHEST, var5, null, var2.getUuid(), null);
            var2x.setPlayerName(var2.getName());

            for (int var3x = 0; var3x < var1x.getEnderchest().getContents().length; var3x++) {
               if (var1x.getEnderchest().getItem(var3x) != null) {
                  var5.setItem(var3x, var1x.getEnderchest().getItem(var3x));
               }
            }

            var1.setMenu(var2x);
            var1.setInventory(var5);
            (new BukkitRunnable() {
               public void run() {
                  var1.getPlayer().openInventory(var2x.getInventory());
               }
            }).runTask(InventorySaver.getInstance());
         }
      });
   }

   public void saveInventory(SyncInventory var1, final Callback<Void> var2) {
      this.syncDBManager.saveInventory(var1, null, new Callback<Void>() {
         @Override
         public void onSuccess() {
            var2.onSuccess();
         }

         @Override
         public void onError() {
            var2.onError();
         }

         @Override
         public void onError(Exception var1) {
            var2.onError(var1);
         }
      });
   }

   public void saveEnderchest(SyncInventory var1, final Callback<Void> var2) {
      this.syncDBManager.saveEnderchest(var1, null, new Callback<Void>() {
         @Override
         public void onSuccess() {
            var2.onSuccess();
         }

         @Override
         public void onError() {
            var2.onError();
         }

         @Override
         public void onError(Exception var1) {
            var2.onError(var1);
         }
      });
   }

   public void getPlayerLocks(Callback<List<UUID>> var1) {
      this.syncDBManager.getLocks(var1);
   }

   public void hasPlayerLock(UUID var1, Callback<Boolean> var2) {
      this.syncDBManager.hasLock(var1, var2);
   }

   public void removeAllLocks(Callback<Void> var1) {
      this.syncDBManager.removeAllLocks(var1);
   }

   public void removePlayerLock(UUID var1, Callback<UUID> var2) {
      this.syncDBManager.removeLock(var1, var2);
   }

   public void addPlayerLock(UUID var1, Callback<UUID> var2) {
      this.syncDBManager.addLock(var1, var2);
   }

   public boolean containsPlayer(UUID var1) {
      return this.players.contains(var1);
   }

   public void addPlayer(UUID var1) {
      this.players.add(var1);
   }

   public void removePlayer(UUID var1) {
      this.players.remove(var1);
   }

   public boolean containsWaitingPlayer(UUID var1) {
      return this.waitingPlayers.contains(var1);
   }

   public void addWaitingPlayer(UUID var1) {
      this.waitingPlayers.add(var1);
   }

   public void removeWaitingPlayer(UUID var1) {
      this.waitingPlayers.remove(var1);
   }

   public boolean isMigrateInventory() {
      return this.plugin.getConfig().getBoolean("Sync.Migrate.Database.Tables.Inventory.migrate", true);
   }

   public boolean isMigrateEnderchest() {
      return this.plugin.getConfig().getBoolean("Sync.Migrate.Database.Tables.Enderchest.migrate", true);
   }

   public boolean isMigrateExperience() {
      return this.plugin.getConfig().getBoolean("Sync.Migrate.Database.Tables.Experience.migrate", true);
   }

   public boolean isMigratePotionEffects() {
      return this.plugin.getConfig().getBoolean("Sync.Migrate.Database.Tables.PotionEffects.migrate", true);
   }

   public boolean isMigrateOtherData() {
      return this.plugin.getConfig().getBoolean("Sync.Migrate.Database.Tables.OtherData.migrate", true);
   }

   public boolean isMigrateLocation() {
      return this.plugin.getConfig().getBoolean("Sync.Migrate.Database.Tables.Location.migrate", true);
   }

   public boolean isMigrateEconomy() {
      return this.plugin.getConfig().getBoolean("Sync.Migrate.Database.Tables.Economy.migrate", false);
   }

   public int getMigratorCounter() {
      int var1 = 0;
      if (this.isMigrateInventory()) {
         var1++;
      }

      if (this.isMigrateEnderchest()) {
         var1++;
      }

      if (this.isMigrateExperience()) {
         var1++;
      }

      if (this.isMigratePotionEffects()) {
         var1++;
      }

      if (this.isMigrateOtherData()) {
         var1++;
      }

      if (this.isMigrateLocation()) {
         var1++;
      }

      if (this.isMigrateEconomy()) {
         var1++;
      }

      return var1;
   }
}
