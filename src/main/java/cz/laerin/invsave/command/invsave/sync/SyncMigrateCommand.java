package cz.laerin.invsave.command.invsave.sync;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.models.SyncInventory;
import cz.laerin.invsave.manager.InventorySyncManager;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SyncMigrateCommand implements CommandExecutor {
   private final InventorySyncManager inventorySyncManager = InventorySaver.getInstance().getInventorySyncManager();
   private int migrateDataCounter;
   private HashMap<UUID, SyncInventory> migratedPlayerData;
   private HashSet<UUID> failedPlayers;
   private HashSet<String> unknownPlayers;
   private boolean isRunning;

   public boolean onCommand(final CommandSender var1, Command var2, String var3, String[] var4) {
      if (!InventorySaver.getInstance().isSyncEnabled()) {
         var1.sendMessage(Messages.getRowMessage("General.SYNC_NOT_ENABLED"));
         return true;
      }

      if (var1 instanceof Player) {
         var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Migrate.CONSOLE_USE_ONLY"));
         return true;
      }

      if (Bukkit.getOnlinePlayers().size() != 0) {
         var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Migrate.NEED_EMPTY_SERVER"));
         return true;
      }

      if (!InventorySaver.getInstance().isMigratorEnabled()) {
         var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Migrate.NOT_ENABLED"));
         return true;
      }

      if (this.isRunning) {
         var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Migrate.RUNNING"));
         return true;
      }

      if (Bukkit.getPluginManager().getPlugin("MysqlPlayerDataBridge") == null) {
         var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Migrate.MPDB_REQUIRED"));
         return true;
      }

      if (!InventorySaver.getInstance().getMigrateDBManager().isConnected()) {
         var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Migrate.NO_DATABASE_CONNECTION"));
         return true;
      }

      var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Migrate.STARTED"));
      this.migrateDataCounter = 0;
      this.migratedPlayerData = new HashMap<>();
      this.failedPlayers = new HashSet<>();
      this.unknownPlayers = new HashSet<>();
      this.isRunning = true;
      if (this.inventorySyncManager.isMigrateInventory()) {
         InventorySaver.getInstance().getMigrateDBManager().getInventories(new Callback<List<SyncInventory>>() {
            public void onSuccess(List<SyncInventory> var1x) {
               for (SyncInventory var3x : var1x) {
                  SyncMigrateCommand.this.updateInventory(var3x);
               }

               SyncMigrateCommand.this.runSync(var1);
            }

            public void onError(List<SyncInventory> var1x) {
               for (SyncInventory var3x : var1x) {
                  SyncMigrateCommand.this.unknownPlayers.add(var3x.getName());
               }
            }
         });
      }

      if (this.inventorySyncManager.isMigrateEnderchest()) {
         InventorySaver.getInstance().getMigrateDBManager().getEnderchests(new Callback<List<SyncInventory>>() {
            public void onSuccess(List<SyncInventory> var1x) {
               for (SyncInventory var3 : var1x) {
                  SyncMigrateCommand.this.updateEnderchests(var3);
               }

               SyncMigrateCommand.this.runSync(var1);
            }

            public void onError(List<SyncInventory> var1x) {
               for (SyncInventory var3 : var1x) {
                  SyncMigrateCommand.this.unknownPlayers.add(var3.getName());
               }
            }
         });
      }

      if (this.inventorySyncManager.isMigrateLocation()) {
         InventorySaver.getInstance().getMigrateDBManager().getLocations(new Callback<List<SyncInventory>>() {
            public void onSuccess(List<SyncInventory> var1x) {
               for (SyncInventory var3 : var1x) {
                  SyncMigrateCommand.this.updateLocations(var3);
               }

               SyncMigrateCommand.this.runSync(var1);
            }

            public void onError(List<SyncInventory> var1x) {
               for (SyncInventory var3 : var1x) {
                  SyncMigrateCommand.this.unknownPlayers.add(var3.getName());
               }
            }
         });
      }

      if (this.inventorySyncManager.isMigrateExperience()) {
         InventorySaver.getInstance().getMigrateDBManager().getExperiences(new Callback<List<SyncInventory>>() {
            public void onSuccess(List<SyncInventory> var1x) {
               for (SyncInventory var3 : var1x) {
                  SyncMigrateCommand.this.updateExperiences(var3);
               }

               SyncMigrateCommand.this.runSync(var1);
            }

            public void onError(List<SyncInventory> var1x) {
               for (SyncInventory var3 : var1x) {
                  SyncMigrateCommand.this.unknownPlayers.add(var3.getName());
               }
            }
         });
      }

      if (this.inventorySyncManager.isMigrateOtherData()) {
         InventorySaver.getInstance().getMigrateDBManager().getOtherData(new Callback<List<SyncInventory>>() {
            public void onSuccess(List<SyncInventory> var1x) {
               for (SyncInventory var3 : var1x) {
                  SyncMigrateCommand.this.updateOtherData(var3);
               }

               SyncMigrateCommand.this.runSync(var1);
            }

            public void onError(List<SyncInventory> var1x) {
               for (SyncInventory var3 : var1x) {
                  SyncMigrateCommand.this.unknownPlayers.add(var3.getName());
               }
            }
         });
      }

      if (this.inventorySyncManager.isMigratePotionEffects()) {
         InventorySaver.getInstance().getMigrateDBManager().getPotionEffects(new Callback<List<SyncInventory>>() {
            public void onSuccess(List<SyncInventory> var1x) {
               for (SyncInventory var3 : var1x) {
                  SyncMigrateCommand.this.updatePotionEffects(var3);
               }

               SyncMigrateCommand.this.runSync(var1);
            }

            public void onError(List<SyncInventory> var1x) {
               for (SyncInventory var3 : var1x) {
                  SyncMigrateCommand.this.unknownPlayers.add(var3.getName());
               }
            }
         });
      }

      if (this.inventorySyncManager.isMigrateEconomy()) {
         InventorySaver.getInstance().getMigrateDBManager().getVaultAccounts(new Callback<List<SyncInventory>>() {
            public void onSuccess(List<SyncInventory> var1x) {
               for (SyncInventory var3 : var1x) {
                  SyncMigrateCommand.this.updateVaultAccounts(var3);
               }

               SyncMigrateCommand.this.runSync(var1);
            }

            public void onError(List<SyncInventory> var1x) {
               for (SyncInventory var3 : var1x) {
                  SyncMigrateCommand.this.unknownPlayers.add(var3.getName());
               }
            }
         });
      }

      return true;
   }

   public synchronized void updateInventory(SyncInventory var1) {
      if (this.migratedPlayerData.containsKey(var1.getUuid())) {
         SyncInventory var2 = this.migratedPlayerData.get(var1.getUuid());
         var2.setGameMode(var1.getGameMode());
         var2.setInventory(var1.getInventory());
         var2.setHotBarSlot(var1.getHotBarSlot());
         this.migratedPlayerData.put(var1.getUuid(), var2);
      } else {
         this.migratedPlayerData.put(var1.getUuid(), var1);
      }
   }

   public synchronized void updateEnderchests(SyncInventory var1) {
      if (this.migratedPlayerData.containsKey(var1.getUuid())) {
         SyncInventory var2 = this.migratedPlayerData.get(var1.getUuid());
         var2.setEnderchest(var1.getEnderchest());
         this.migratedPlayerData.put(var1.getUuid(), var2);
      } else {
         this.migratedPlayerData.put(var1.getUuid(), var1);
      }
   }

   public synchronized void updateLocations(SyncInventory var1) {
      if (this.migratedPlayerData.containsKey(var1.getUuid())) {
         SyncInventory var2 = this.migratedPlayerData.get(var1.getUuid());
         var2.setLocation(var1.getLocation());
         this.migratedPlayerData.put(var1.getUuid(), var2);
      } else {
         this.migratedPlayerData.put(var1.getUuid(), var1);
      }
   }

   public synchronized void updateExperiences(SyncInventory var1) {
      if (this.migratedPlayerData.containsKey(var1.getUuid())) {
         SyncInventory var2 = this.migratedPlayerData.get(var1.getUuid());
         var2.setXp(var1.getXp());
         var2.setXpLevel(var1.getXpLevel());
         this.migratedPlayerData.put(var1.getUuid(), var2);
      } else {
         this.migratedPlayerData.put(var1.getUuid(), var1);
      }
   }

   public synchronized void updatePotionEffects(SyncInventory var1) {
      if (this.migratedPlayerData.containsKey(var1.getUuid())) {
         SyncInventory var2 = this.migratedPlayerData.get(var1.getUuid());
         var2.setPotionEffects(var1.getPotionEffects());
         this.migratedPlayerData.put(var1.getUuid(), var2);
      } else {
         this.migratedPlayerData.put(var1.getUuid(), var1);
      }
   }

   public synchronized void updateOtherData(SyncInventory var1) {
      if (this.migratedPlayerData.containsKey(var1.getUuid())) {
         SyncInventory var2 = this.migratedPlayerData.get(var1.getUuid());
         var2.setHealth(var1.getHealth());
         var2.setMaxHealth(var1.getMaxHealth());
         var2.setFood(var1.getFood());
         var2.setSaturation(var1.getSaturation());
         var2.setFlying(false);
         var2.setFlySpeed(1);
         var2.setWalkSpeed(2);
         this.migratedPlayerData.put(var1.getUuid(), var2);
      } else {
         this.migratedPlayerData.put(var1.getUuid(), var1);
      }
   }

   public synchronized void updateVaultAccounts(SyncInventory var1) {
      if (this.migratedPlayerData.containsKey(var1.getUuid())) {
         SyncInventory var2 = this.migratedPlayerData.get(var1.getUuid());
         var2.setBalance(var1.getBalance());
         this.migratedPlayerData.put(var1.getUuid(), var2);
      } else {
         this.migratedPlayerData.put(var1.getUuid(), var1);
      }
   }

   public void runSync(final CommandSender var1) {
      this.addCounter();
      var1.sendMessage(
         Messages.getRowMessage("Inventory.Sync.Migrate.PROGRESS")
            .replace("%step%", String.valueOf(this.migrateDataCounter))
            .replace("%finalStep%", String.valueOf(this.inventorySyncManager.getMigratorCounter()))
      );
      if (this.getMigrateDataCounter() == this.inventorySyncManager.getMigratorCounter()) {
         InventorySaver.getInstance()
            .sendDebugMessage(
               "Loading data from MysqlPlayerDataBridge database... Step " + this.migrateDataCounter + "/" + this.inventorySyncManager.getMigratorCounter()
            );
         int var2 = 0;
         if (this.inventorySyncManager.isMigratePotionEffects()
            || this.inventorySyncManager.isMigrateExperience()
            || this.inventorySyncManager.isMigrateOtherData()
            || this.inventorySyncManager.isMigrateLocation()) {
            var2++;
         }

         if (this.inventorySyncManager.isMigrateInventory()) {
            var2++;
         }

         if (this.inventorySyncManager.isMigrateEnderchest()) {
            var2++;
         }

         if (this.inventorySyncManager.isMigrateEconomy()) {
            var2++;
         }

         final int[] var3 = new int[]{0};
         final int[] var4 = new int[]{0};
         final int var5 = this.migratedPlayerData.keySet().size();
         if (this.unknownPlayers.size() == 0) {
            var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Migrate.SAVING").replace("%players%", String.valueOf(var5)));
         } else {
            var1.sendMessage(
               Messages.getRowMessage("Inventory.Sync.Migrate.SAVING_UNKNOWN_PLAYERS")
                  .replace("%players%", String.valueOf(var5))
                  .replace("%unknownPlayers%", String.valueOf(this.unknownPlayers.size()))
            );

            for (String var7 : this.unknownPlayers) {
               InventorySaver.getInstance().getLogger().warning(String.format("Player with name %s failed to convert due to invalid UUID.", var7));
            }
         }

         for (final SyncInventory var10 : this.migratedPlayerData.values()) {
            final int var8 = var2;
            this.inventorySyncManager
               .saveAll(
                  var10,
                  new Callback<String>() {
                     public void onSuccess(String var1x) {
                        var3[0]++;
                        int var2x = var3[0] + var4[0];
                        InventorySaver.getInstance()
                           .sendDebugMessage("Saved MysqlPlayerDataBridge player " + var10.getUuid() + " " + var1x + " Step " + var2x + "/" + var5 * var8);
                        if (var2x == var5 * var8) {
                           var1.sendMessage(
                              Messages.getRowMessage("Inventory.Sync.Migrate.FINISHED")
                                 .replace("%players%", String.valueOf(var5 - SyncMigrateCommand.this.failedPlayers.size()))
                                 .replace("%playersFailed%", String.valueOf(SyncMigrateCommand.this.failedPlayers.size()))
                           );

                           for (UUID var4x : SyncMigrateCommand.this.failedPlayers) {
                              InventorySaver.getInstance()
                                 .getLogger()
                                 .warning(
                                    String.format(
                                       "Player with UUID %s failed to save and migrate due to MPDB data error (part of data not found in database or data is corrupted).",
                                       var4x
                                    )
                                 );
                           }

                           SyncMigrateCommand.this.isRunning = false;
                        }
                     }

                     public void onError(String var1x) {
                        SyncMigrateCommand.this.failedPlayers.add(var10.getUuid());
                        var4[0]++;
                        int var2x = var3[0] + var4[0];
                        InventorySaver.getInstance()
                           .sendDebugMessage(
                              "Failed to save MysqlPlayerDataBridge player " + var10.getUuid() + " " + var1x + " Step " + var2x + "/" + var5 * var8
                           );
                        if (var2x == var5 * var8) {
                           var1.sendMessage(
                              Messages.getRowMessage("Inventory.Sync.Migrate.FINISHED")
                                 .replace("%players%", String.valueOf(var5 - SyncMigrateCommand.this.failedPlayers.size()))
                                 .replace("%playersFailed%", String.valueOf(SyncMigrateCommand.this.failedPlayers.size()))
                           );

                           for (UUID var4x : SyncMigrateCommand.this.failedPlayers) {
                              InventorySaver.getInstance()
                                 .getLogger()
                                 .warning(
                                    String.format(
                                       "Player with UUID %s failed to save and migrate due to MPDB data error (part of data not found in database or data is corrupted).",
                                       var4x
                                    )
                                 );
                           }

                           SyncMigrateCommand.this.isRunning = false;
                        }
                     }

                     @Override
                     public void onError(Exception var1x) {
                        SyncMigrateCommand.this.failedPlayers.add(var10.getUuid());
                        var4[0]++;
                        int var2x = var3[0] + var4[0];
                        InventorySaver.getInstance()
                           .sendDebugMessage("Failed to save MysqlPlayerDataBridge player " + var10.getUuid() + " Step " + var2x + "/" + var5 * var8);
                        if (var2x == var5 * var8) {
                           var1.sendMessage(
                              Messages.getRowMessage("Inventory.Sync.Migrate.FINISHED")
                                 .replace("%players%", String.valueOf(var5 - SyncMigrateCommand.this.failedPlayers.size()))
                                 .replace("%playersFailed%", String.valueOf(SyncMigrateCommand.this.failedPlayers.size()))
                           );

                           for (UUID var4x : SyncMigrateCommand.this.failedPlayers) {
                              InventorySaver.getInstance()
                                 .getLogger()
                                 .warning(
                                    String.format(
                                       "Player with UUID %s failed to save and migrate due to MPDB data error (part of data not found in database or data is corrupted).",
                                       var4x
                                    )
                                 );
                           }

                           SyncMigrateCommand.this.isRunning = false;
                        }
                     }
                  }
               );
         }
      } else {
         InventorySaver.getInstance()
            .sendDebugMessage(
               "Loading data from MysqlPlayerDataBridge database... Step " + this.migrateDataCounter + "/" + this.inventorySyncManager.getMigratorCounter()
            );
      }
   }

   public synchronized void addCounter() {
      this.migrateDataCounter++;
   }

   public synchronized int getMigrateDataCounter() {
      return this.migrateDataCounter;
   }
}
