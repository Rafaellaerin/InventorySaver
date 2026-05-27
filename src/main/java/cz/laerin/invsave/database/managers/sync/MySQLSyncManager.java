package cz.laerin.invsave.database.managers.sync;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.connectors.MySQLConnector;
import cz.laerin.invsave.database.models.SyncInventory;
import cz.laerin.invsave.utils.InventoryToBase64;
import java.io.IOException;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class MySQLSyncManager extends MySQLConnector implements SyncDBManager {
   private static String PREFIX = "invsave";
   private FileConfiguration config = InventorySaver.getInstance().getConfig();

   public MySQLSyncManager(String var1, int var2, String var3, String var4, String var5, boolean var6, InventorySaver var7) {
      super(var1, var2, var3, var4, var5, var6, var7, "Sync");
      if (this.config.isSet("Sync.Database.MySQL.prefix")) {
         PREFIX = this.config.getString("Sync.Database.MySQL.prefix");
      }
   }

   public void runTimeoutTask() {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1 = MySQLSyncManager.this.getConnection()
                     .prepareStatement("SELECT id FROM " + MySQLSyncManager.PREFIX + "_sync_players LIMIT 1");
                  var1.executeQuery();
               } catch (Exception var2) {
                  var2.printStackTrace();
               }
            }
         })
         .runTaskTimerAsynchronously(InventorySaver.getInstance(), 18000L, 18000L);
   }

   @Override
   public void setup() {
      if (this.isConnected()) {
         this.createTables();
         this.runTimeoutTask();
      }
   }

   @Override
   public void createTables() {
      this.createPlayersTable();
      this.createLocksTable();
      this.createInventoriesTable();
      this.createEnderchestInventoriesTable();
      this.createVaultTable();
   }

   @Override
   public void createPlayersTable() {
      String var1 = "`uuid`";
      if (this.config.getBoolean("Sync.General.perWorld")) {
         var1 = "`uuid`, `world`";
      }

      try {
         PreparedStatement var2 = this.getConnection()
            .prepareStatement(
               "CREATE TABLE IF NOT EXISTS `"
                  + PREFIX
                  + "_sync_players` (  `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT,  `uuid` varchar(36) NOT NULL,  `nickname` varchar(16) NOT NULL,  `potions` text NOT NULL,  `world` varchar(255) NOT NULL,  `loc_x` float NOT NULL,  `loc_y` float NOT NULL,  `loc_z` float NOT NULL,  `pitch` float NOT NULL,  `yaw` float NOT NULL,  `bed_world` varchar(255),  `bed_loc_x` float NOT NULL,  `bed_loc_y` float NOT NULL,  `bed_loc_z` float NOT NULL,  `compass_world` varchar(255),  `compass_loc_x` float NOT NULL,  `compass_loc_y` float NOT NULL,  `compass_loc_z` float NOT NULL,  `health` int UNSIGNED NOT NULL,  `max_health` int UNSIGNED NOT NULL,  `food` int NOT NULL,  `saturation` tinyint(3) UNSIGNED NOT NULL,  `sneaking` boolean NOT NULL,  `gamemode` varchar(32) NOT NULL,  `flying` tinyint(1) NOT NULL,  `fly_speed` tinyint(1) NOT NULL,  `walk_speed` tinyint(1) NOT NULL,  `xp_level` int(10) UNSIGNED NOT NULL,  `xp` float UNSIGNED NOT NULL,  `hotbar_slot` tinyint NOT NULL,  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,  UNIQUE ("
                  + var1
                  + "),  PRIMARY KEY (`id`)) ENGINE=InnoDB;"
            );
         var2.execute();
      } catch (Exception var9) {
         var9.printStackTrace();
      }

      try {
         DatabaseMetaData var10 = this.getConnection().getMetaData();
         ResultSet var3 = var10.getColumns(null, null, PREFIX + "_sync_players", "max_health");
         if (!var3.next()) {
            PreparedStatement var4 = this.getConnection()
               .prepareStatement("ALTER TABLE " + PREFIX + "_sync_players ADD COLUMN max_health int UNSIGNED NOT NULL AFTER health");
            var4.execute();
         }
      } catch (Exception var8) {
         var8.printStackTrace();
      }

      try {
         DatabaseMetaData var11 = this.getConnection().getMetaData();
         ResultSet var14 = var11.getColumns(null, null, PREFIX + "_sync_players", "nickname");
         if (!var14.next()) {
            PreparedStatement var17 = this.getConnection()
               .prepareStatement("ALTER TABLE " + PREFIX + "_sync_players ADD COLUMN nickname varchar(16) AFTER uuid");
            var17.execute();
         }
      } catch (Exception var7) {
         var7.printStackTrace();
      }

      try {
         DatabaseMetaData var12 = this.getConnection().getMetaData();
         ResultSet var15 = var12.getColumns(null, null, PREFIX + "_sync_players", "hotbar_slot");
         if (!var15.next()) {
            PreparedStatement var18 = this.getConnection()
               .prepareStatement("ALTER TABLE " + PREFIX + "_sync_players ADD COLUMN hotbar_slot tinyint NOT NULL AFTER xp");
            var18.execute();
         }
      } catch (Exception var6) {
         var6.printStackTrace();
      }

      try {
         DatabaseMetaData var13 = this.getConnection().getMetaData();
         ResultSet var16 = var13.getColumns(null, null, PREFIX + "_sync_players", "food");
         if (var16.next()) {
            PreparedStatement var19 = this.getConnection().prepareStatement("ALTER TABLE " + PREFIX + "_sync_players MODIFY food int NOT NULL");
            var19.execute();
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   @Override
   public void createLocksTable() {
      try {
         PreparedStatement var1 = this.getConnection()
            .prepareStatement(
               "CREATE TABLE IF NOT EXISTS `"
                  + PREFIX
                  + "_sync_locks` (  `uuid` varchar(36) NOT NULL,  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,  UNIQUE (`uuid`),  PRIMARY KEY (`uuid`)) ENGINE=InnoDB;"
            );
         var1.execute();
      } catch (Exception var2) {
         var2.printStackTrace();
      }
   }

   @Override
   public void createInventoriesTable() {
      String var1 = "`uuid`";
      if (this.config.getBoolean("Sync.General.perWorld")) {
         var1 = "`uuid`, `world`";
      }

      try {
         PreparedStatement var2 = this.getConnection()
            .prepareStatement(
               "CREATE TABLE IF NOT EXISTS `"
                  + PREFIX
                  + "_sync_inventories` (  `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT,  `uuid` varchar(36) NOT NULL,  `world` varchar(255) NOT NULL,  `inventory` longtext NOT NULL,  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,  UNIQUE ("
                  + var1
                  + "),  PRIMARY KEY (`id`)) ENGINE=InnoDB;"
            );
         var2.execute();
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   @Override
   public void createEnderchestInventoriesTable() {
      String var1 = "`uuid`";
      if (this.config.getBoolean("Sync.General.perWorld")) {
         var1 = "`uuid`, `world`";
      }

      try {
         PreparedStatement var2 = this.getConnection()
            .prepareStatement(
               "CREATE TABLE IF NOT EXISTS `"
                  + PREFIX
                  + "_sync_enderchests` (  `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT,  `uuid` varchar(36) NOT NULL,  `world` varchar(255) NOT NULL,  `inventory` longtext NOT NULL,  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,  UNIQUE ("
                  + var1
                  + "),  PRIMARY KEY (`id`)) ENGINE=InnoDB;"
            );
         var2.execute();
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   @Override
   public void createVaultTable() {
      String var1 = "`uuid`";
      if (this.config.getBoolean("Sync.General.perWorld")) {
         var1 = "`uuid`, `world`";
      }

      try {
         PreparedStatement var2 = this.getConnection()
            .prepareStatement(
               "CREATE TABLE IF NOT EXISTS `"
                  + PREFIX
                  + "_sync_vault_accounts` (  `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT,  `uuid` varchar(36) NOT NULL,  `world` varchar(255),  `balance` double NOT NULL,  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,  UNIQUE ("
                  + var1
                  + "),  PRIMARY KEY (`id`)) ENGINE=InnoDB;"
            );
         var2.execute();
      } catch (Exception var4) {
         var4.printStackTrace();
      }

      try {
         PreparedStatement var5 = this.getConnection()
            .prepareStatement("ALTER TABLE `" + PREFIX + "_sync_vault_accounts` MODIFY COLUMN balance double NOT NULL");
         var5.execute();
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   @Override
   public BukkitTask hasLock(final UUID var1, final Callback<Boolean> var2) {
      return (new BukkitRunnable() {
         public void run() {
            try {
               PreparedStatement var1x = null;

               try {
                  var1x = MySQLSyncManager.this.getConnection().prepareStatement("SELECT uuid FROM " + MySQLSyncManager.PREFIX + "_sync_locks WHERE uuid = ?");
               } catch (Exception var3) {
                  var3.printStackTrace();
               }

               if (var1x == null) {
                  return;
               }

               var1x.setString(1, var1.toString());
               ResultSet var2x = var1x.executeQuery();
               if (var2x.next()) {
                  var2.onSuccess(true);
               } else {
                  var2.onSuccess(false);
               }
            } catch (Exception var4) {
               var2.onError(var4);
               var4.printStackTrace();
            }
         }
      }).runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public BukkitTask addLock(final UUID var1, final Callback<UUID> var2) {
      return (new BukkitRunnable() {
         public void run() {
            try {
               PreparedStatement var1x = null;

               try {
                  var1x = MySQLSyncManager.this.getConnection().prepareStatement("INSERT INTO " + MySQLSyncManager.PREFIX + "_sync_locks (uuid) VALUES (?)");
               } catch (Exception var3) {
                  var3.printStackTrace();
               }

               if (var1x == null) {
                  return;
               }

               var1x.setString(1, var1.toString());
               var1x.executeUpdate();
               var2.onSuccess();
            } catch (Exception var4) {
               var2.onError(var4);
               var4.printStackTrace();
            }
         }
      }).runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public BukkitTask removeLock(final UUID var1, final Callback<UUID> var2) {
      return (new BukkitRunnable() {
         public void run() {
            try {
               PreparedStatement var1x = null;

               try {
                  var1x = MySQLSyncManager.this.getConnection().prepareStatement("DELETE FROM " + MySQLSyncManager.PREFIX + "_sync_locks WHERE uuid = ?");
               } catch (Exception var3) {
                  var3.printStackTrace();
               }

               if (var1x == null) {
                  return;
               }

               var1x.setString(1, var1.toString());
               var1x.executeUpdate();
               var2.onSuccess();
            } catch (Exception var4) {
               var2.onError(var4);
               var4.printStackTrace();
            }
         }
      }).runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public BukkitTask removeAllLocks(final Callback<Void> var1) {
      return (new BukkitRunnable() {
         public void run() {
            try {
               PreparedStatement var1x = null;

               try {
                  var1x = MySQLSyncManager.this.getConnection().prepareStatement("DELETE FROM " + MySQLSyncManager.PREFIX + "_sync_locks");
               } catch (Exception var3) {
                  var3.printStackTrace();
               }

               if (var1x == null) {
                  return;
               }

               var1x.executeUpdate();
               var1.onSuccess();
            } catch (Exception var4) {
               var1.onError(var4);
               var4.printStackTrace();
            }
         }
      }).runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public List<UUID> getLocks() {
      ArrayList var1 = new ArrayList();

      try {
         PreparedStatement var2 = null;

         try {
            var2 = this.getConnection().prepareStatement("SELECT * FROM " + PREFIX + "_sync_locks");
         } catch (Exception var4) {
            var4.printStackTrace();
         }

         if (var2 == null) {
            return var1;
         }

         ResultSet var3 = var2.executeQuery();

         while (var3.next()) {
            var1.add(UUID.fromString(var3.getString("uuid")));
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }

      return var1;
   }

   @Override
   public BukkitTask getLocks(final Callback<List<UUID>> var1) {
      return (new BukkitRunnable() {
         public void run() {
            ArrayList var1x = new ArrayList();

            try {
               PreparedStatement var2 = null;

               try {
                  var2 = MySQLSyncManager.this.getConnection().prepareStatement("SELECT * FROM " + MySQLSyncManager.PREFIX + "_sync_locks");
               } catch (Exception var4) {
                  var4.printStackTrace();
               }

               if (var2 == null) {
                  var1.onSuccess();
                  return;
               }

               ResultSet var3 = var2.executeQuery();

               while (var3.next()) {
                  var1x.add(UUID.fromString(var3.getString("uuid")));
               }

               var1.onSuccess(var1x);
            } catch (Exception var5) {
               var5.printStackTrace();
               var1.onError(var5);
            }
         }
      }).runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public BukkitTask loadPlayerData(final UUID var1, final World var2, final Callback<SyncInventory> var3) {
      return (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = null;

                  try {
                     if (var2 == null) {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement("SELECT * FROM " + MySQLSyncManager.PREFIX + "_sync_players WHERE uuid = ?");
                     } else {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement("SELECT * FROM " + MySQLSyncManager.PREFIX + "_sync_players WHERE uuid = ? AND world = ?");
                     }
                  } catch (Exception var4) {
                     var3.onError(var4);
                  }

                  if (var1x == null) {
                     return;
                  }

                  var1x.setString(1, var1.toString());
                  if (var2 != null) {
                     var1x.setString(2, var2.getName());
                  }

                  ResultSet var2x = var1x.executeQuery();

                  while (var2x.next()) {
                     SyncInventory var3x = MySQLSyncManager.this.convertResultSetToSyncInventory(var2x);
                     var3.onSuccess(var3x);
                  }

                  var3.onSuccess();
               } catch (Exception var5) {
                  var3.onError(var5);
                  var5.printStackTrace();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public BukkitTask loadInventory(final UUID var1, final World var2, final Callback<SyncInventory> var3) {
      return (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = null;

                  try {
                     if (var2 == null) {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement("SELECT inventory FROM " + MySQLSyncManager.PREFIX + "_sync_inventories WHERE uuid = ?");
                     } else {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement("SELECT inventory FROM " + MySQLSyncManager.PREFIX + "_sync_inventories WHERE uuid = ? AND world = ?");
                     }
                  } catch (Exception var4) {
                     var3.onError(var4);
                  }

                  if (var1x == null) {
                     return;
                  }

                  var1x.setString(1, var1.toString());
                  if (var2 != null) {
                     var1x.setString(2, var2.getName());
                  }

                  ResultSet var2x = var1x.executeQuery();

                  while (var2x.next()) {
                     SyncInventory var3x = new SyncInventory();
                     var3x.setInventory(InventoryToBase64.fromBase64(var2x.getString("inventory")));
                     var3.onSuccess(var3x);
                  }

                  var3.onSuccess();
               } catch (Exception var5) {
                  var3.onError(var5);
                  var5.printStackTrace();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public BukkitTask loadEnderchest(final UUID var1, final World var2, final Callback<SyncInventory> var3) {
      return (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = null;

                  try {
                     if (var2 == null) {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement("SELECT inventory FROM " + MySQLSyncManager.PREFIX + "_sync_enderchests WHERE uuid = ?");
                     } else {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement("SELECT inventory FROM " + MySQLSyncManager.PREFIX + "_sync_enderchests WHERE uuid = ? AND world = ?");
                     }
                  } catch (Exception var4) {
                     var3.onError(var4);
                  }

                  if (var1x == null) {
                     return;
                  }

                  var1x.setString(1, var1.toString());
                  if (var2 != null) {
                     var1x.setString(2, var2.getName());
                  }

                  ResultSet var2x = var1x.executeQuery();

                  while (var2x.next()) {
                     SyncInventory var3x = new SyncInventory();
                     var3x.setEnderchest(InventoryToBase64.fromBase64(var2x.getString("inventory")));
                     var3.onSuccess(var3x);
                  }

                  var3.onSuccess();
               } catch (Exception var5) {
                  var3.onError(var5);
                  var5.printStackTrace();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public BukkitTask loadEconomyAccount(final UUID var1, final World var2, final Callback<SyncInventory> var3) {
      return (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = null;

                  try {
                     if (var2 == null) {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement("SELECT * FROM " + MySQLSyncManager.PREFIX + "_sync_vault_accounts WHERE uuid = ?");
                     } else {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement("SELECT * FROM " + MySQLSyncManager.PREFIX + "_sync_vault_accounts WHERE uuid = ? AND world = ?");
                     }
                  } catch (Exception var4) {
                     var3.onError(var4);
                  }

                  if (var1x == null) {
                     return;
                  }

                  var1x.setString(1, var1.toString());
                  if (var2 != null) {
                     var1x.setString(2, var2.getName());
                  }

                  ResultSet var2x = var1x.executeQuery();

                  while (var2x.next()) {
                     SyncInventory var3x = new SyncInventory();
                     var3x.setBalance(var2x.getFloat("balance"));
                     var3.onSuccess(var3x);
                  }

                  var3.onSuccess();
               } catch (Exception var5) {
                  var3.onError(var5);
                  var5.printStackTrace();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public BukkitTask savePlayerData(final SyncInventory var1, final World var2, final Callback var3) {
      return (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = null;

                  try {
                     if (var2 == null) {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement(
                              "INSERT INTO "
                                 + MySQLSyncManager.PREFIX
                                 + "_sync_players (uuid, nickname, world, potions, loc_x, loc_y, loc_z, pitch, yaw, bed_world, bed_loc_x, bed_loc_y, bed_loc_z, compass_world, compass_loc_x, compass_loc_y, compass_loc_z, health, max_health, food, saturation, sneaking, gamemode, flying, fly_speed, walk_speed, xp_level, xp, hotbar_slot) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE nickname = VALUES(nickname), world = VALUES(world), potions = VALUES(potions), loc_x = VALUES(loc_x), loc_y = VALUES(loc_y), loc_z = VALUES(loc_z), pitch = VALUES(pitch), yaw = VALUES(yaw), bed_world = VALUES(bed_world), bed_loc_x = VALUES(bed_loc_x), bed_loc_y = VALUES(bed_loc_y), bed_loc_z = VALUES(bed_loc_z), compass_world = VALUES(compass_world), compass_loc_x = VALUES(compass_loc_x), compass_loc_y = VALUES(compass_loc_y), compass_loc_z = VALUES(compass_loc_z), health = VALUES(health), max_health = VALUES(max_health), food = VALUES(food), saturation = VALUES(saturation), sneaking = VALUES(sneaking), gamemode = VALUES(gamemode), flying = VALUES(flying), fly_speed = VALUES(fly_speed), walk_speed = VALUES(walk_speed), xp_level = VALUES(xp_level), xp = VALUES(xp), hotbar_slot = VALUES(hotbar_slot)"
                           );
                     } else {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement(
                              "INSERT INTO "
                                 + MySQLSyncManager.PREFIX
                                 + "_sync_players (uuid, nickname, world, potions, loc_x, loc_y, loc_z, pitch, yaw, bed_world, bed_loc_x, bed_loc_y, bed_loc_z, compass_world, compass_loc_x, compass_loc_y, compass_loc_z, health, max_health, food, saturation, sneaking, gamemode, flying, fly_speed, walk_speed, xp_level, xp, hotbar_slot) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE nickname = VALUES(nickname), potions = VALUES(potions), loc_x = VALUES(loc_x), loc_y = VALUES(loc_y), loc_z = VALUES(loc_z), pitch = VALUES(pitch), yaw = VALUES(yaw), bed_world = VALUES(bed_world), bed_loc_x = VALUES(bed_loc_x), bed_loc_y = VALUES(bed_loc_y), bed_loc_z = VALUES(bed_loc_z), compass_world = VALUES(compass_world), compass_loc_x = VALUES(compass_loc_x), compass_loc_y = VALUES(compass_loc_y), compass_loc_z = VALUES(compass_loc_z), health = VALUES(health), max_health = VALUES(max_health), food = VALUES(food), saturation = VALUES(saturation), sneaking = VALUES(sneaking), gamemode = VALUES(gamemode), flying = VALUES(flying), fly_speed = VALUES(fly_speed), walk_speed = VALUES(walk_speed), xp_level = VALUES(xp_level), xp = VALUES(xp), hotbar_slot = VALUES(hotbar_slot)"
                           );
                     }
                  } catch (Exception var3x) {
                     var3.onError(var3x);
                  }

                  if (var1x == null) {
                     return;
                  }

                  var1x.setString(1, var1.getUuid().toString());
                  var1x.setString(2, var1.getName());
                  var1x.setString(3, var1.getLocation() != null && var1.getLocation().getWorld() != null ? var1.getLocation().getWorld().getName() : "world");
                  var1x.setString(4, InventoryToBase64.toBase64(var1.getPotionEffects()));
                  var1x.setDouble(5, var1.getLocation() == null ? 0.0 : var1.getLocation().getX());
                  var1x.setDouble(6, var1.getLocation() == null ? 0.0 : var1.getLocation().getY());
                  var1x.setDouble(7, var1.getLocation() == null ? 0.0 : var1.getLocation().getZ());
                  var1x.setDouble(8, var1.getLocation() == null ? 0.0 : var1.getLocation().getPitch());
                  var1x.setDouble(9, var1.getLocation() == null ? 0.0 : var1.getLocation().getYaw());
                  if (var1.getBedLocation() != null) {
                     if (var1.getBedLocation().getWorld() == null) {
                        var1x.setString(10, null);
                     } else {
                        var1x.setString(10, var1.getBedLocation().getWorld().getName());
                     }

                     var1x.setDouble(11, var1.getBedLocation().getX());
                     var1x.setDouble(12, var1.getBedLocation().getY());
                     var1x.setDouble(13, var1.getBedLocation().getZ());
                  } else {
                     var1x.setString(10, null);
                     var1x.setDouble(11, 0.0);
                     var1x.setDouble(12, 0.0);
                     var1x.setDouble(13, 0.0);
                  }

                  if (var1.getCompassLocation() != null) {
                     if (var1.getCompassLocation().getWorld() == null) {
                        var1x.setString(14, null);
                     } else {
                        var1x.setString(14, var1.getCompassLocation().getWorld().getName());
                     }

                     var1x.setDouble(15, var1.getCompassLocation().getX());
                     var1x.setDouble(16, var1.getCompassLocation().getY());
                     var1x.setDouble(17, var1.getCompassLocation().getZ());
                  } else {
                     var1x.setString(14, null);
                     var1x.setDouble(15, 0.0);
                     var1x.setDouble(16, 0.0);
                     var1x.setDouble(17, 0.0);
                  }

                  var1x.setDouble(18, var1.getHealth());
                  var1x.setDouble(19, var1.getMaxHealth());
                  var1x.setDouble(20, var1.getFood());
                  var1x.setDouble(21, var1.getSaturation());
                  var1x.setBoolean(22, var1.isSneaking());
                  var1x.setString(23, var1.getGameMode() == null ? "SURVIVAL" : var1.getGameMode().name());
                  var1x.setBoolean(24, var1.isFlying());
                  var1x.setInt(25, var1.getFlySpeed());
                  var1x.setInt(26, var1.getWalkSpeed());
                  var1x.setInt(27, var1.getXpLevel());
                  var1x.setFloat(28, var1.getXp());
                  var1x.setInt(29, var1.getHotBarSlot());
                  var1x.executeUpdate();
                  var3.onSuccess();
               } catch (Exception var4) {
                  var3.onError(var4);
                  var4.printStackTrace();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public BukkitTask saveInventory(final SyncInventory var1, final World var2, final Callback var3) {
      return (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = null;

                  try {
                     if (var2 == null) {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement(
                              "INSERT INTO "
                                 + MySQLSyncManager.PREFIX
                                 + "_sync_inventories (uuid, world, inventory) VALUES(?,?,?) ON DUPLICATE KEY UPDATE world = VALUES(world), inventory = VALUES(inventory)"
                           );
                     } else {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement(
                              "INSERT INTO "
                                 + MySQLSyncManager.PREFIX
                                 + "_sync_inventories (uuid, world, inventory) VALUES(?,?,?) ON DUPLICATE KEY UPDATE inventory = VALUES(inventory)"
                           );
                     }
                  } catch (Exception var3x) {
                     var3.onError(var3x);
                  }

                  if (var1x == null) {
                     return;
                  }

                  var1x.setString(1, var1.getUuid().toString());
                  var1x.setString(2, var1.getLocation() != null && var1.getLocation().getWorld() != null ? var1.getLocation().getWorld().getName() : "world");
                  var1x.setString(3, InventoryToBase64.toBase64(var1.getInventory()));
                  var1x.executeUpdate();
                  var3.onSuccess();
               } catch (Exception var4) {
                  var3.onError(var4);
                  var4.printStackTrace();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public BukkitTask saveEnderchest(final SyncInventory var1, final World var2, final Callback var3) {
      return (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = null;

                  try {
                     if (var2 == null) {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement(
                              "INSERT INTO "
                                 + MySQLSyncManager.PREFIX
                                 + "_sync_enderchests (uuid, world, inventory) VALUES(?,?,?) ON DUPLICATE KEY UPDATE world = VALUES(world), inventory = VALUES(inventory)"
                           );
                     } else {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement(
                              "INSERT INTO "
                                 + MySQLSyncManager.PREFIX
                                 + "_sync_enderchests (uuid, world, inventory) VALUES(?,?,?) ON DUPLICATE KEY UPDATE inventory = VALUES(inventory)"
                           );
                     }
                  } catch (Exception var3x) {
                     var3.onError(var3x);
                  }

                  if (var1x == null) {
                     return;
                  }

                  var1x.setString(1, var1.getUuid().toString());
                  var1x.setString(2, var1.getLocation() != null && var1.getLocation().getWorld() != null ? var1.getLocation().getWorld().getName() : "world");
                  var1x.setString(3, InventoryToBase64.toBase64Enderchest(var1.getEnderchest()));
                  var1x.executeUpdate();
                  var3.onSuccess();
               } catch (Exception var4) {
                  var3.onError(var4);
                  var4.printStackTrace();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public BukkitTask saveEconomyAccount(final SyncInventory var1, final World var2, final Callback var3) {
      return (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = null;

                  try {
                     if (var2 == null) {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement(
                              "INSERT INTO "
                                 + MySQLSyncManager.PREFIX
                                 + "_sync_vault_accounts (uuid, world, balance) VALUES(?,?,?) ON DUPLICATE KEY UPDATE world = VALUES(world), balance = VALUES(balance)"
                           );
                     } else {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement(
                              "INSERT INTO "
                                 + MySQLSyncManager.PREFIX
                                 + "_sync_vault_accounts (uuid, world, balance) VALUES(?,?,?) ON DUPLICATE KEY UPDATE balance = VALUES(balance)"
                           );
                     }
                  } catch (Exception var3x) {
                     var3.onError(var3x);
                  }

                  if (var1x == null) {
                     return;
                  }

                  var1x.setString(1, var1.getUuid().toString());
                  var1x.setString(2, var2 == null ? null : var2.getName());
                  var1x.setDouble(3, var1.getBalance());
                  var1x.executeUpdate();
                  var3.onSuccess();
               } catch (Exception var4) {
                  var3.onError(var4);
                  var4.printStackTrace();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void saveAllData(SyncInventory var1, World var2) {
      try {
         PreparedStatement var3 = null;

         try {
            if (var2 == null) {
               var3 = this.getConnection()
                  .prepareStatement(
                     "INSERT INTO "
                        + PREFIX
                        + "_sync_players (uuid, nickname, world, potions, loc_x, loc_y, loc_z, pitch, yaw, bed_world, bed_loc_x, bed_loc_y, bed_loc_z, compass_world, compass_loc_x, compass_loc_y, compass_loc_z, health, max_health, food, saturation, sneaking, gamemode, flying, fly_speed, walk_speed, xp_level, xp, hotbar_slot) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE nickname = VALUES(nickname), world = VALUES(world), potions = VALUES(potions), loc_x = VALUES(loc_x), loc_y = VALUES(loc_y), loc_z = VALUES(loc_z), pitch = VALUES(pitch), yaw = VALUES(yaw), bed_world = VALUES(bed_world), bed_loc_x = VALUES(bed_loc_x), bed_loc_y = VALUES(bed_loc_y), bed_loc_z = VALUES(bed_loc_z), compass_world = VALUES(compass_world), compass_loc_x = VALUES(compass_loc_x), compass_loc_y = VALUES(compass_loc_y), compass_loc_z = VALUES(compass_loc_z), health = VALUES(health), max_health = VALUES(max_health), food = VALUES(food), saturation = VALUES(saturation), sneaking = VALUES(sneaking), gamemode = VALUES(gamemode), flying = VALUES(flying), fly_speed = VALUES(fly_speed), walk_speed = VALUES(walk_speed), xp_level = VALUES(xp_level), xp = VALUES(xp), hotbar_slot = VALUES(hotbar_slot)"
                  );
            } else {
               var3 = this.getConnection()
                  .prepareStatement(
                     "INSERT INTO "
                        + PREFIX
                        + "_sync_players (uuid, nickname, world, potions, loc_x, loc_y, loc_z, pitch, yaw, bed_world, bed_loc_x, bed_loc_y, bed_loc_z, compass_world, compass_loc_x, compass_loc_y, compass_loc_z, health, max_health, food, saturation, sneaking, gamemode, flying, fly_speed, walk_speed, xp_level, xp, hotbar_slot) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE nickname = VALUES(nickname), potions = VALUES(potions), loc_x = VALUES(loc_x), loc_y = VALUES(loc_y), loc_z = VALUES(loc_z), pitch = VALUES(pitch), yaw = VALUES(yaw), bed_world = VALUES(bed_world), bed_loc_x = VALUES(bed_loc_x), bed_loc_y = VALUES(bed_loc_y), bed_loc_z = VALUES(bed_loc_z), compass_world = VALUES(compass_world), compass_loc_x = VALUES(compass_loc_x), compass_loc_y = VALUES(compass_loc_y), compass_loc_z = VALUES(compass_loc_z), health = VALUES(health), max_health = VALUES(max_health), food = VALUES(food), saturation = VALUES(saturation), sneaking = VALUES(sneaking), gamemode = VALUES(gamemode), flying = VALUES(flying), fly_speed = VALUES(fly_speed), walk_speed = VALUES(walk_speed), xp_level = VALUES(xp_level), xp = VALUES(xp), hotbar_slot = VALUES(hotbar_slot)"
                  );
            }
         } catch (Exception var13) {
            var13.printStackTrace();
         }

         if (var3 == null) {
            return;
         }

         var3.setString(1, var1.getUuid().toString());
         var3.setString(2, var1.getName());
         var3.setString(3, var1.getLocation() != null && var1.getLocation().getWorld() != null ? var1.getLocation().getWorld().getName() : "world");
         var3.setString(4, InventoryToBase64.toBase64(var1.getPotionEffects()));
         var3.setDouble(5, var1.getLocation().getX());
         var3.setDouble(6, var1.getLocation().getY());
         var3.setDouble(7, var1.getLocation().getZ());
         var3.setDouble(8, var1.getLocation().getPitch());
         var3.setDouble(9, var1.getLocation().getYaw());
         if (var1.getBedLocation() != null) {
            if (var1.getBedLocation().getWorld() == null) {
               var3.setString(10, null);
            } else {
               var3.setString(10, var1.getBedLocation().getWorld().getName());
            }

            var3.setDouble(11, var1.getBedLocation().getX());
            var3.setDouble(12, var1.getBedLocation().getY());
            var3.setDouble(13, var1.getBedLocation().getZ());
         } else {
            var3.setString(10, null);
            var3.setDouble(11, 0.0);
            var3.setDouble(12, 0.0);
            var3.setDouble(13, 0.0);
         }

         if (var1.getCompassLocation() != null) {
            if (var1.getCompassLocation().getWorld() == null) {
               var3.setString(14, null);
            } else {
               var3.setString(14, var1.getCompassLocation().getWorld().getName());
            }

            var3.setDouble(15, var1.getCompassLocation().getX());
            var3.setDouble(16, var1.getCompassLocation().getY());
            var3.setDouble(17, var1.getCompassLocation().getZ());
         } else {
            var3.setString(14, null);
            var3.setDouble(15, 0.0);
            var3.setDouble(16, 0.0);
            var3.setDouble(17, 0.0);
         }

         var3.setDouble(18, var1.getHealth());
         var3.setDouble(19, var1.getHealth());
         var3.setDouble(20, var1.getFood());
         var3.setDouble(21, var1.getSaturation());
         var3.setBoolean(22, var1.isSneaking());
         var3.setString(23, var1.getGameMode() == null ? "SURVIVAL" : var1.getGameMode().name());
         var3.setBoolean(24, var1.isFlying());
         var3.setInt(25, var1.getFlySpeed());
         var3.setInt(26, var1.getWalkSpeed());
         var3.setInt(27, var1.getXpLevel());
         var3.setFloat(28, var1.getXp());
         var3.setInt(29, var1.getHotBarSlot());
         var3.executeUpdate();
      } catch (Exception var14) {
         var14.printStackTrace();
      }

      if (InventorySaver.getInstance().getConfig().getBoolean("Sync.Data.inventory", true)) {
         try {
            PreparedStatement var15 = null;

            try {
               if (var2 == null) {
                  var15 = this.getConnection()
                     .prepareStatement(
                        "INSERT INTO "
                           + PREFIX
                           + "_sync_inventories (uuid, world, inventory) VALUES(?,?,?) ON DUPLICATE KEY UPDATE world = VALUES(world), inventory = VALUES(inventory)"
                     );
               } else {
                  var15 = this.getConnection()
                     .prepareStatement(
                        "INSERT INTO "
                           + PREFIX
                           + "_sync_inventories (uuid, world, inventory) VALUES(?,?,?) ON DUPLICATE KEY UPDATE inventory = VALUES(inventory)"
                     );
               }
            } catch (Exception var11) {
               var11.printStackTrace();
            }

            if (var15 == null) {
               return;
            }

            var15.setString(1, var1.getUuid().toString());
            var15.setString(2, var1.getLocation().getWorld() == null ? null : var1.getLocation().getWorld().getName());
            var15.setString(3, InventoryToBase64.toBase64(var1.getInventory()));
            var15.executeUpdate();
         } catch (Exception var12) {
            var12.printStackTrace();
         }
      }

      if (InventorySaver.getInstance().getConfig().getBoolean("Sync.Data.enderchest", true)) {
         try {
            PreparedStatement var16 = null;

            try {
               if (var2 == null) {
                  var16 = this.getConnection()
                     .prepareStatement(
                        "INSERT INTO "
                           + PREFIX
                           + "_sync_enderchests (uuid, world, inventory) VALUES(?,?,?) ON DUPLICATE KEY UPDATE world = VALUES(world), inventory = VALUES(inventory)"
                     );
               } else {
                  var16 = this.getConnection()
                     .prepareStatement(
                        "INSERT INTO "
                           + PREFIX
                           + "_sync_enderchests (uuid, world, inventory) VALUES(?,?,?) ON DUPLICATE KEY UPDATE inventory = VALUES(inventory)"
                     );
               }
            } catch (Exception var9) {
               var9.printStackTrace();
            }

            if (var16 == null) {
               return;
            }

            var16.setString(1, var1.getUuid().toString());
            var16.setString(2, var1.getLocation().getWorld() == null ? null : var1.getLocation().getWorld().getName());
            var16.setString(3, InventoryToBase64.toBase64Enderchest(var1.getEnderchest()));
            var16.executeUpdate();
         } catch (Exception var10) {
            var10.printStackTrace();
         }
      }

      if (InventorySaver.getInstance().isEconomyEnabled()) {
         try {
            PreparedStatement var17 = null;

            try {
               if (var2 == null) {
                  var17 = this.getConnection()
                     .prepareStatement(
                        "INSERT INTO "
                           + PREFIX
                           + "_sync_vault_accounts (uuid, world, balance) VALUES(?,?,?) ON DUPLICATE KEY UPDATE world = VALUES(world), balance = VALUES(balance)"
                     );
               } else {
                  var17 = this.getConnection()
                     .prepareStatement(
                        "INSERT INTO " + PREFIX + "_sync_vault_accounts (uuid, world, balance) VALUES(?,?,?) ON DUPLICATE KEY UPDATE balance = VALUES(balance)"
                     );
               }
            } catch (Exception var7) {
               var7.printStackTrace();
            }

            if (var17 == null) {
               return;
            }

            var17.setString(1, var1.getUuid().toString());
            var17.setString(2, var1.getLocation().getWorld() == null ? null : var1.getLocation().getWorld().getName());
            var17.setDouble(3, var1.getBalance());
            var17.executeUpdate();
         } catch (Exception var8) {
            var8.printStackTrace();
         }
      }

      try {
         PreparedStatement var18 = null;

         try {
            var18 = this.getConnection().prepareStatement("DELETE FROM " + PREFIX + "_sync_locks WHERE uuid = ?");
         } catch (Exception var5) {
            var5.printStackTrace();
         }

         if (var18 == null) {
            return;
         }

         var18.setString(1, var1.getUuid().toString());
         var18.executeUpdate();
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   @Override
   public BukkitTask getInventory(final UUID var1, final Callback<SyncInventory> var2) {
      return (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = null;
                  World var2x = null;

                  try {
                     if (var2x == null) {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement("SELECT inventory FROM " + MySQLSyncManager.PREFIX + "_sync_inventories WHERE uuid = ?");
                     } else {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement("SELECT inventory FROM " + MySQLSyncManager.PREFIX + "_sync_inventories WHERE uuid = ? AND world = ?");
                     }
                  } catch (Exception var5) {
                     var2.onError(var5);
                  }

                  if (var1x == null) {
                     return;
                  }

                  var1x.setString(1, var1.toString());
                  if (var2x != null) {
                     var1x.setString(2, var2x.getName());
                  }

                  ResultSet var3 = var1x.executeQuery();

                  while (var3.next()) {
                     SyncInventory var4 = new SyncInventory();
                     var4.setInventory(InventoryToBase64.fromBase64(var3.getString("inventory")));
                     var2.onSuccess(var4);
                  }

                  var2.onSuccess();
               } catch (Exception var6) {
                  var2.onError(var6);
                  var6.printStackTrace();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public BukkitTask getEnderchest(final UUID var1, final Callback<SyncInventory> var2) {
      return (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = null;
                  World var2x = null;

                  try {
                     if (var2x == null) {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement("SELECT inventory FROM " + MySQLSyncManager.PREFIX + "_sync_enderchests WHERE uuid = ?");
                     } else {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement("SELECT inventory FROM " + MySQLSyncManager.PREFIX + "_sync_enderchests WHERE uuid = ? AND world = ?");
                     }
                  } catch (Exception var5) {
                     var2.onError(var5);
                  }

                  if (var1x == null) {
                     return;
                  }

                  var1x.setString(1, var1.toString());
                  if (var2x != null) {
                     var1x.setString(2, var2x.getName());
                  }

                  ResultSet var3 = var1x.executeQuery();

                  while (var3.next()) {
                     SyncInventory var4 = new SyncInventory();
                     var4.setEnderchest(InventoryToBase64.fromBase64(var3.getString("inventory")));
                     var2.onSuccess(var4);
                  }

                  var2.onSuccess();
               } catch (Exception var6) {
                  var2.onError(var6);
                  var6.printStackTrace();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public BukkitTask getPlayerData(final String var1, final Callback<SyncInventory> var2) {
      return (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = null;
                  World var2x = null;

                  try {
                     if (var2x == null) {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement("SELECT * FROM " + MySQLSyncManager.PREFIX + "_sync_players WHERE nickname = ?");
                     } else {
                        var1x = MySQLSyncManager.this.getConnection()
                           .prepareStatement("SELECT * FROM " + MySQLSyncManager.PREFIX + "_sync_players WHERE nickname = ? AND world = ?");
                     }
                  } catch (Exception var5) {
                     var2.onError(var5);
                  }

                  if (var1x == null) {
                     return;
                  }

                  var1x.setString(1, var1);
                  if (var2x != null) {
                     var1x.setString(2, var2x.getName());
                  }

                  ResultSet var3 = var1x.executeQuery();
                  if (var3.next()) {
                     SyncInventory var4 = MySQLSyncManager.this.convertResultSetToSyncInventory(var3);
                     var2.onSuccess(var4);
                     return;
                  }

                  var2.onSuccess();
               } catch (Exception var6) {
                  var2.onError(var6);
                  var6.printStackTrace();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   public SyncInventory convertResultSetToSyncInventory(ResultSet var1) throws SQLException, IOException {
      UUID var2 = UUID.fromString(var1.getString(PREFIX + "_sync_players.uuid"));
      String var3 = var1.getString(PREFIX + "_sync_players.nickname");
      String var4 = var1.getString(PREFIX + "_sync_players.world");
      World var5 = null;
      if (var4 != null) {
         var5 = Bukkit.getWorld(var4);
      }

      Location var6 = new Location(
         var5,
         var1.getDouble(PREFIX + "_sync_players.loc_x"),
         var1.getDouble(PREFIX + "_sync_players.loc_y"),
         var1.getDouble(PREFIX + "_sync_players.loc_z"),
         var1.getFloat(PREFIX + "_sync_players.yaw"),
         var1.getFloat(PREFIX + "_sync_players.pitch")
      );
      String var7 = var1.getString(PREFIX + "_sync_players.bed_world");
      Location var9 = null;
      if (var7 != null) {
         World var8 = Bukkit.getWorld(var7);
         var9 = new Location(
            var8,
            var1.getDouble(PREFIX + "_sync_players.bed_loc_x"),
            var1.getDouble(PREFIX + "_sync_players.bed_loc_y"),
            var1.getDouble(PREFIX + "_sync_players.bed_loc_z")
         );
      }

      String var10 = var1.getString(PREFIX + "_sync_players.compass_world");
      Location var12 = null;
      if (var10 != null) {
         World var11 = Bukkit.getWorld(var10);
         var12 = new Location(
            var11,
            var1.getDouble(PREFIX + "_sync_players.compass_loc_x"),
            var1.getDouble(PREFIX + "_sync_players.compass_loc_y"),
            var1.getDouble(PREFIX + "_sync_players.compass_loc_z")
         );
      }

      int var13 = var1.getInt(PREFIX + "_sync_players.food");
      int var14 = var1.getInt(PREFIX + "_sync_players.health");
      int var15 = var1.getInt(PREFIX + "_sync_players.max_health");
      boolean var16 = var1.getBoolean(PREFIX + "_sync_players.sneaking");
      GameMode var17 = GameMode.valueOf(var1.getString(PREFIX + "_sync_players.gamemode"));
      boolean var18 = var1.getBoolean(PREFIX + "_sync_players.flying");
      int var19 = var1.getInt(PREFIX + "_sync_players.fly_speed");
      int var20 = var1.getInt(PREFIX + "_sync_players.walk_speed");
      int var21 = var1.getInt("xp_level");
      float var22 = var1.getFloat("xp");
      SyncInventory var23 = new SyncInventory();
      var23.setName(var3);
      var23.setUuid(var2);
      var23.setPotionEffects(InventoryToBase64.fromBase64PotionEffects(var1.getString("potions")));
      var23.setLocation(var6);
      var23.setBedLocation(var9);
      var23.setCompassLocation(var12);
      var23.setFood(var13);
      var23.setHealth(var14);
      var23.setMaxHealth(var15);
      var23.setSneaking(var16);
      var23.setFlying(var18);
      var23.setWalkSpeed(var20);
      var23.setFlySpeed(var19);
      var23.setXp(var22);
      var23.setXpLevel(var21);
      var23.setGameMode(var17);
      return var23;
   }
}
