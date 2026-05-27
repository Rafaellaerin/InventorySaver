package cz.laerin.invsave.database.managers;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.connectors.MySQLConnector;
import cz.laerin.invsave.manager.DeathManager;
import cz.laerin.invsave.manager.WorldManager;
import cz.laerin.invsave.utils.InventorySaveCause;
import cz.laerin.invsave.utils.InventoryToBase64;
import cz.laerin.invsave.utils.database.DBInventory;
import cz.laerin.invsave.utils.database.DBPlayer;
import java.io.IOException;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.scheduler.BukkitRunnable;

public class MySQLManager extends MySQLConnector implements DBManager {
   private static String PREFIX = "invsave";
   private WorldManager worldManager;
   private DeathManager deathManager;
   private FileConfiguration config = InventorySaver.getInstance().getConfig();

   public MySQLManager(String var1, int var2, String var3, String var4, String var5, boolean var6, InventorySaver var7) {
      super(var1, var2, var3, var4, var5, var6, var7, "History");
      if (this.config.isSet("Database.MySQL.prefix")) {
         PREFIX = this.config.getString("Database.MySQL.prefix");
      }
   }

   @Override
   public void setup() {
      this.worldManager = InventorySaver.getInstance().getWorldManager();
      this.deathManager = InventorySaver.getInstance().getDeathManager();
      if (this.isConnected()) {
         this.createTables();
         this.runDeletes();
         this.runTimeoutTask();
      }
   }

   public void runTimeoutTask() {
      (new BukkitRunnable() {
         public void run() {
            try {
               PreparedStatement var1 = MySQLManager.this.getConnection().prepareStatement("SELECT * FROM " + MySQLManager.PREFIX + "_worlds LIMIT 1");
               var1.executeQuery();
            } catch (SQLException var2) {
               var2.printStackTrace();
            }
         }
      }).runTaskTimerAsynchronously(InventorySaver.getInstance(), 18000L, 18000L);
   }

   @Override
   public String getPrefix() {
      return PREFIX;
   }

   @Override
   public void getPlayerInventories(final UUID var1, final int var2, final Callback<List<DBInventory>> var3) {
      (new BukkitRunnable() {
            public void run() {
               ArrayList var1x = new ArrayList();

               try {
                  PreparedStatement var2x = null;

                  try {
                     var2x = MySQLManager.this.getConnection()
                        .prepareStatement(
                           "SELECT * FROM "
                              + MySQLManager.PREFIX
                              + "_inventories INNER JOIN "
                              + MySQLManager.PREFIX
                              + "_accounts ON "
                              + MySQLManager.PREFIX
                              + "_accounts.id = "
                              + MySQLManager.PREFIX
                              + "_inventories.account_id LEFT JOIN "
                              + MySQLManager.PREFIX
                              + "_player_informations ON "
                              + MySQLManager.PREFIX
                              + "_player_informations.inventory_id = "
                              + MySQLManager.PREFIX
                              + "_inventories.id LEFT JOIN "
                              + MySQLManager.PREFIX
                              + "_worlds ON "
                              + MySQLManager.PREFIX
                              + "_player_informations.world_id = "
                              + MySQLManager.PREFIX
                              + "_worlds.id LEFT JOIN "
                              + MySQLManager.PREFIX
                              + "_player_death_reasons ON "
                              + MySQLManager.PREFIX
                              + "_player_death_reasons.inventory_id = "
                              + MySQLManager.PREFIX
                              + "_inventories.id LEFT JOIN "
                              + MySQLManager.PREFIX
                              + "_death_reasons ON "
                              + MySQLManager.PREFIX
                              + "_death_reasons.id = "
                              + MySQLManager.PREFIX
                              + "_player_death_reasons.reason_id WHERE uuid = ? ORDER BY "
                              + MySQLManager.PREFIX
                              + "_inventories.id DESC LIMIT ?, 46"
                        );
                  } catch (SQLException var5) {
                     var3.onError(var5);
                  }

                  if (var2x == null) {
                     return;
                  }

                  var2x.setString(1, var1.toString());
                  var2x.setInt(2, var2);
                  ResultSet var3x = var2x.executeQuery();

                  while (var3x.next()) {
                     DBInventory var4 = MySQLManager.this.convertResultSetToDBInventory(var3x);
                     var1x.add(var4);
                  }

                  var3.onSuccess(var1x);
               } catch (SQLException | IOException var6) {
                  var3.onError(var6);
                  var6.printStackTrace();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void getPlayerPreviousInventory(final Integer var1, final UUID var2, final Callback<DBInventory> var3) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = MySQLManager.this.getConnection()
                     .prepareStatement(
                        "SELECT * FROM "
                           + MySQLManager.PREFIX
                           + "_inventories INNER JOIN "
                           + MySQLManager.PREFIX
                           + "_accounts ON "
                           + MySQLManager.PREFIX
                           + "_accounts.id = "
                           + MySQLManager.PREFIX
                           + "_inventories.account_id LEFT JOIN "
                           + MySQLManager.PREFIX
                           + "_player_informations ON "
                           + MySQLManager.PREFIX
                           + "_player_informations.inventory_id = "
                           + MySQLManager.PREFIX
                           + "_inventories.id LEFT JOIN "
                           + MySQLManager.PREFIX
                           + "_worlds ON "
                           + MySQLManager.PREFIX
                           + "_player_informations.world_id = "
                           + MySQLManager.PREFIX
                           + "_worlds.id LEFT JOIN "
                           + MySQLManager.PREFIX
                           + "_player_death_reasons ON "
                           + MySQLManager.PREFIX
                           + "_player_death_reasons.inventory_id = "
                           + MySQLManager.PREFIX
                           + "_inventories.id LEFT JOIN "
                           + MySQLManager.PREFIX
                           + "_death_reasons ON "
                           + MySQLManager.PREFIX
                           + "_death_reasons.id = "
                           + MySQLManager.PREFIX
                           + "_player_death_reasons.reason_id WHERE "
                           + MySQLManager.PREFIX
                           + "_inventories.id < ? AND uuid = ? ORDER BY "
                           + MySQLManager.PREFIX
                           + "_inventories.id DESC LIMIT 1"
                     );
                  var1x.setInt(1, var1);
                  var1x.setString(2, var2.toString());
                  ResultSet var2x = var1x.executeQuery();
                  if (var2x.next()) {
                     DBInventory var3x = MySQLManager.this.convertResultSetToDBInventory(var2x);
                     var3.onSuccess(var3x);
                     return;
                  }

                  var3.onSuccess();
               } catch (SQLException | IOException var4) {
                  var3.onError(var4);
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void getPlayerNextInventory(final Integer var1, final UUID var2, final Callback<DBInventory> var3) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = MySQLManager.this.getConnection()
                     .prepareStatement(
                        "SELECT * FROM "
                           + MySQLManager.PREFIX
                           + "_inventories INNER JOIN "
                           + MySQLManager.PREFIX
                           + "_accounts ON "
                           + MySQLManager.PREFIX
                           + "_accounts.id = "
                           + MySQLManager.PREFIX
                           + "_inventories.account_id LEFT JOIN "
                           + MySQLManager.PREFIX
                           + "_player_informations ON "
                           + MySQLManager.PREFIX
                           + "_player_informations.inventory_id = "
                           + MySQLManager.PREFIX
                           + "_inventories.id LEFT JOIN "
                           + MySQLManager.PREFIX
                           + "_worlds ON "
                           + MySQLManager.PREFIX
                           + "_player_informations.world_id = "
                           + MySQLManager.PREFIX
                           + "_worlds.id LEFT JOIN "
                           + MySQLManager.PREFIX
                           + "_player_death_reasons ON "
                           + MySQLManager.PREFIX
                           + "_player_death_reasons.inventory_id = "
                           + MySQLManager.PREFIX
                           + "_inventories.id LEFT JOIN "
                           + MySQLManager.PREFIX
                           + "_death_reasons ON "
                           + MySQLManager.PREFIX
                           + "_death_reasons.id = "
                           + MySQLManager.PREFIX
                           + "_player_death_reasons.reason_id WHERE "
                           + MySQLManager.PREFIX
                           + "_inventories.id > ? AND uuid = ? ORDER BY "
                           + MySQLManager.PREFIX
                           + "_inventories.id LIMIT 1"
                     );
                  var1x.setInt(1, var1);
                  var1x.setString(2, var2.toString());
                  ResultSet var2x = var1x.executeQuery();
                  if (var2x.next()) {
                     DBInventory var3x = MySQLManager.this.convertResultSetToDBInventory(var2x);
                     var3.onSuccess(var3x);
                     return;
                  }

                  var3.onSuccess();
               } catch (SQLException | IOException var4) {
                  var3.onError(var4);
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void getPlayerInventory(final Integer var1, final Callback<Inventory> var2) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = MySQLManager.this.getConnection()
                     .prepareStatement("SELECT * FROM " + MySQLManager.PREFIX + "_inventories WHERE id = ?");
                  var1x.setInt(1, var1);
                  ResultSet var2x = var1x.executeQuery();
                  if (var2x.next()) {
                     var2.onSuccess(InventoryToBase64.fromBase64(var2x.getString("inventory")));
                     return;
                  }

                  var2.onError();
               } catch (SQLException var3) {
                  var2.onError();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void getPlayerPreviousEnderchestInventory(final Integer var1, final UUID var2, final Callback<DBInventory> var3) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = MySQLManager.this.getConnection()
                     .prepareStatement(
                        "SELECT * FROM "
                           + MySQLManager.PREFIX
                           + "_enderchest_inventories INNER JOIN "
                           + MySQLManager.PREFIX
                           + "_accounts ON "
                           + MySQLManager.PREFIX
                           + "_accounts.id = "
                           + MySQLManager.PREFIX
                           + "_enderchest_inventories.account_id LEFT JOIN "
                           + MySQLManager.PREFIX
                           + "_worlds ON "
                           + MySQLManager.PREFIX
                           + "_enderchest_inventories.world_id = "
                           + MySQLManager.PREFIX
                           + "_worlds.id WHERE "
                           + MySQLManager.PREFIX
                           + "_enderchest_inventories.id < ? AND uuid = ? ORDER BY "
                           + MySQLManager.PREFIX
                           + "_enderchest_inventories.id DESC LIMIT 1"
                     );
                  var1x.setInt(1, var1);
                  var1x.setString(2, var2.toString());
                  ResultSet var2x = var1x.executeQuery();
                  if (var2x.next()) {
                     DBInventory var3x = MySQLManager.this.convertResultSetToDBInventoryEnderchest(var2x);
                     var3.onSuccess(var3x);
                     return;
                  }

                  var3.onSuccess();
               } catch (SQLException | IOException var4) {
                  var3.onError(var4);
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void getPlayerNextEnderchestInventory(final Integer var1, final UUID var2, final Callback<DBInventory> var3) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = MySQLManager.this.getConnection()
                     .prepareStatement(
                        "SELECT * FROM "
                           + MySQLManager.PREFIX
                           + "_enderchest_inventories INNER JOIN "
                           + MySQLManager.PREFIX
                           + "_accounts ON "
                           + MySQLManager.PREFIX
                           + "_accounts.id = "
                           + MySQLManager.PREFIX
                           + "_enderchest_inventories.account_id LEFT JOIN "
                           + MySQLManager.PREFIX
                           + "_worlds ON "
                           + MySQLManager.PREFIX
                           + "_enderchest_inventories.world_id = "
                           + MySQLManager.PREFIX
                           + "_worlds.id WHERE "
                           + MySQLManager.PREFIX
                           + "_enderchest_inventories.id > ? AND uuid = ? ORDER BY "
                           + MySQLManager.PREFIX
                           + "_enderchest_inventories.id LIMIT 1"
                     );
                  var1x.setInt(1, var1);
                  var1x.setString(2, var2.toString());
                  ResultSet var2x = var1x.executeQuery();
                  if (var2x.next()) {
                     DBInventory var3x = MySQLManager.this.convertResultSetToDBInventoryEnderchest(var2x);
                     var3.onSuccess(var3x);
                     return;
                  }

                  var3.onSuccess();
               } catch (SQLException | IOException var4) {
                  var3.onError(var4);
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void getPlayerEnderchestInventory(final Integer var1, final Callback<Inventory> var2) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = MySQLManager.this.getConnection()
                     .prepareStatement("SELECT * FROM " + MySQLManager.PREFIX + "_enderchest_inventories WHERE id = ?");
                  var1x.setInt(1, var1);
                  ResultSet var2x = var1x.executeQuery();
                  if (var2x.next()) {
                     var2.onSuccess(InventoryToBase64.fromBase64(var2x.getString("inventory")));
                     return;
                  }

                  var2.onError();
               } catch (SQLException var3) {
                  var2.onError();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void getPlayerEnderchestInventories(final UUID var1, final int var2, final Callback<List<DBInventory>> var3) {
      (new BukkitRunnable() {
            public void run() {
               ArrayList var1x = new ArrayList();

               try {
                  PreparedStatement var2x = null;

                  try {
                     var2x = MySQLManager.this.getConnection()
                        .prepareStatement(
                           "SELECT * FROM "
                              + MySQLManager.PREFIX
                              + "_enderchest_inventories INNER JOIN "
                              + MySQLManager.PREFIX
                              + "_accounts ON "
                              + MySQLManager.PREFIX
                              + "_accounts.id = "
                              + MySQLManager.PREFIX
                              + "_enderchest_inventories.account_id LEFT JOIN "
                              + MySQLManager.PREFIX
                              + "_worlds ON "
                              + MySQLManager.PREFIX
                              + "_enderchest_inventories.world_id = "
                              + MySQLManager.PREFIX
                              + "_worlds.id WHERE uuid = ? ORDER BY "
                              + MySQLManager.PREFIX
                              + "_enderchest_inventories.id DESC LIMIT ?, 46"
                        );
                  } catch (SQLException var5) {
                     var3.onError(var5);
                  }

                  if (var2x == null) {
                     return;
                  }

                  var2x.setString(1, var1.toString());
                  var2x.setInt(2, var2);
                  ResultSet var3x = var2x.executeQuery();

                  while (var3x.next()) {
                     DBInventory var4 = MySQLManager.this.convertResultSetToDBInventoryEnderchest(var3x);
                     var1x.add(var4);
                  }

                  var3.onSuccess(var1x);
               } catch (SQLException | IOException var6) {
                  var3.onError(var6);
                  var6.printStackTrace();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void saveInventory(final Player var1, final Inventory var2, final InventorySaveCause var3, final String var4, final Callback var5) {
      (new BukkitRunnable() {
            int inventoryID = -1;

            public void run() {
               int var1x = MySQLManager.this.worldManager.getWorldID(var1.getWorld().getName());
               String var2x = InventoryToBase64.toBase64(var2);

               try {
                  PreparedStatement var3x = MySQLManager.this.getConnection()
                     .prepareStatement(
                        "INSERT INTO "
                           + MySQLManager.PREFIX
                           + "_inventories (account_id, inventory, cause, server, created_at) SELECT id, ?, ?, ?, ? FROM "
                           + MySQLManager.PREFIX
                           + "_accounts WHERE uuid = ?",
                        1
                     );
                  var3x.setString(1, var2x);
                  var3x.setString(2, var3.toString());
                  var3x.setString(3, var4);
                  var3x.setTimestamp(4, new Timestamp(new Date().getTime()));
                  var3x.setString(5, var1.getUniqueId().toString());
                  var3x.execute();
                  ResultSet var4x = var3x.getGeneratedKeys();
                  if (var4x.next()) {
                     this.inventoryID = var4x.getInt(1);
                  }

                  var3x = MySQLManager.this.getConnection()
                     .prepareStatement(
                        "INSERT INTO "
                           + MySQLManager.PREFIX
                           + "_player_informations (inventory_id, world_id, loc_x, loc_y, loc_z, pitch, yaw, health, food, gamemode, fly, xp_level, xp) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)"
                     );
                  var3x.setInt(1, this.inventoryID);
                  var3x.setInt(2, var1x);
                  var3x.setDouble(3, var1.getLocation().getX());
                  var3x.setDouble(4, var1.getLocation().getY());
                  var3x.setDouble(5, var1.getLocation().getZ());
                  var3x.setFloat(6, var1.getLocation().getPitch());
                  var3x.setFloat(7, var1.getLocation().getYaw());
                  var3x.setFloat(8, (float)var1.getHealth());
                  var3x.setInt(9, var1.getFoodLevel());
                  var3x.setInt(10, var1.getGameMode().getValue());
                  var3x.setBoolean(11, var1.isFlying());
                  var3x.setInt(12, var1.getLevel());
                  var3x.setFloat(13, var1.getExp());
                  var3x.execute();
                  if (var3 == InventorySaveCause.DEATH && var1.getLastDamageCause() != null) {
                     var3x = MySQLManager.this.getConnection()
                        .prepareStatement("INSERT INTO " + MySQLManager.PREFIX + "_player_death_reasons (inventory_id, reason_id) VALUES (?,?)");
                     var3x.setInt(1, this.inventoryID);
                     var3x.setInt(2, MySQLManager.this.deathManager.getDeathReasonID(var1.getLastDamageCause().getCause().toString()));
                     var3x.execute();
                  }
               } catch (SQLException var5x) {
                  InventorySaver.getInstance().getLogger().warning("There was an error saving inventory.");
                  var5.onError(var5x);
               }

               var5.onSuccess();
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void saveEnderchestInventory(final Player var1, final Inventory var2, final InventorySaveCause var3, final String var4, final Callback var5) {
      (new BukkitRunnable() {
            int inventoryID = -1;

            public void run() {
               int var1x = MySQLManager.this.worldManager.getWorldID(var1.getWorld().getName());
               String var2x = InventoryToBase64.toBase64Enderchest(var2);

               try {
                  PreparedStatement var3x = MySQLManager.this.getConnection()
                     .prepareStatement(
                        "INSERT INTO "
                           + MySQLManager.PREFIX
                           + "_enderchest_inventories (account_id, inventory, world_id, cause, server, created_at) SELECT id, ?, ?, ?, ?, ? FROM "
                           + MySQLManager.PREFIX
                           + "_accounts WHERE uuid = ?",
                        1
                     );
                  var3x.setString(1, var2x);
                  var3x.setInt(2, var1x);
                  var3x.setString(3, var3.toString());
                  var3x.setString(4, var4);
                  var3x.setTimestamp(5, new Timestamp(new Date().getTime()));
                  var3x.setString(6, var1.getUniqueId().toString());
                  var3x.execute();
                  ResultSet var4x = var3x.getGeneratedKeys();
                  if (var4x.next()) {
                     this.inventoryID = var4x.getInt(1);
                  }
               } catch (SQLException var5x) {
                  InventorySaver.getInstance().getLogger().warning("There was an error saving enderchest inventory.");
                  var5.onError(var5x);
               }

               var5.onSuccess();
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void savePlayer(final Player var1, final Callback var2) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = MySQLManager.this.getConnection()
                     .prepareStatement("INSERT INTO " + MySQLManager.PREFIX + "_accounts (uuid, nickname) VALUES (?,?) ON DUPLICATE KEY UPDATE nickname=?");
                  var1x.setString(1, var1.getUniqueId().toString());
                  var1x.setString(2, var1.getName());
                  var1x.setString(3, var1.getName());
                  var1x.execute();
               } catch (SQLException var2x) {
                  InventorySaver.getInstance().getLogger().warning("There was an error saving player data.");
                  var2.onError(var2x);
               }

               var2.onSuccess();
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void deleteInventory(final Integer var1, final Callback var2) {
      (new BukkitRunnable() {
         public void run() {
            try {
               PreparedStatement var1x = MySQLManager.this.getConnection().prepareStatement("DELETE FROM " + MySQLManager.PREFIX + "_inventories WHERE id = ?");
               var1x.setInt(1, var1);
               if (var1x.executeUpdate() == 0) {
                  var2.onSuccess(false);
               } else {
                  var2.onSuccess(true);
               }
            } catch (SQLException var2x) {
               InventorySaver.getInstance().getLogger().warning("There was an error deleting inventory.");
               var2.onError(var2x);
            }
         }
      }).runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void deleteEnderchestInventory(final Integer var1, final Callback var2) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = MySQLManager.this.getConnection()
                     .prepareStatement("DELETE FROM " + MySQLManager.PREFIX + "_enderchest_inventories WHERE id = ?");
                  var1x.setInt(1, var1);
                  if (var1x.executeUpdate() == 0) {
                     var2.onSuccess(false);
                  } else {
                     var2.onSuccess(true);
                  }
               } catch (SQLException var2x) {
                  InventorySaver.getInstance().getLogger().warning("There was an error deleting enderchest inventory.");
                  var2.onError(var2x);
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void runDeletes() {
      this.deleteAutosaveData();
      this.deleteLoginData();
      this.deleteLogoutData();
      this.deleteManualData();
      this.deleteDeathData();
      this.deleteWorldChangeData();
   }

   @Override
   public void createTables() {
      this.createAccountsTable();
      this.createWorldsTable();
      this.createDeathReasonsTable();
      this.createInventoriesTable();
      this.createEnderchestInventoriesTable();
      this.createPlayerDeathReasonsTable();
      this.createPlayerInformationTable();
   }

   @Override
   public void deleteAutosaveData() {
      (new BukkitRunnable() {
            public void run() {
               if (MySQLManager.this.config.getBoolean("Inventory.Save.autosave")) {
                  if (MySQLManager.this.config.isBoolean("Inventory.Backup.Autosave.deleteAfter")
                     && !MySQLManager.this.config.getBoolean("Inventory.Backup.Autosave.deleteAfter")) {
                     return;
                  }

                  int var1 = MySQLManager.this.config.getInt("Inventory.Backup.Autosave.deleteAfter");

                  try {
                     PreparedStatement var2 = MySQLManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM " + MySQLManager.PREFIX + "_inventories WHERE cause = 'AUTO_UPDATE' AND created_at < NOW() - INTERVAL ? DAY"
                        );
                     var2.setInt(1, var1);
                     var2.execute();
                  } catch (SQLException var4) {
                     var4.printStackTrace();
                  }
               }

               if (MySQLManager.this.config.getBoolean("Enderchest.Save.autosave")) {
                  if (MySQLManager.this.config.isBoolean("Enderchest.Backup.Autosave.deleteAfter")
                     && !MySQLManager.this.config.getBoolean("Enderchest.Backup.Autosave.deleteAfter")) {
                     return;
                  }

                  int var5 = MySQLManager.this.config.getInt("Enderchest.Backup.Autosave.deleteAfter");

                  try {
                     PreparedStatement var6 = MySQLManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM " + MySQLManager.PREFIX + "_enderchest_inventories WHERE cause = 'AUTO_UPDATE' AND created_at < NOW() - INTERVAL ? DAY"
                        );
                     var6.setInt(1, var5);
                     var6.execute();
                  } catch (SQLException var3) {
                     var3.printStackTrace();
                  }
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void deleteLoginData() {
      (new BukkitRunnable() {
            public void run() {
               if (MySQLManager.this.config.getBoolean("Inventory.Save.login")) {
                  if (MySQLManager.this.config.isBoolean("Inventory.Backup.Login.deleteAfter")
                     && !MySQLManager.this.config.getBoolean("Inventory.Backup.Login.deleteAfter")) {
                     return;
                  }

                  int var1 = MySQLManager.this.config.getInt("Inventory.Backup.Login.deleteAfter");

                  try {
                     PreparedStatement var2 = MySQLManager.this.getConnection()
                        .prepareStatement("DELETE FROM " + MySQLManager.PREFIX + "_inventories WHERE cause = 'LOGIN' AND created_at < NOW() - INTERVAL ? DAY");
                     var2.setInt(1, var1);
                     var2.execute();
                  } catch (SQLException var4) {
                     var4.printStackTrace();
                  }
               }

               if (MySQLManager.this.config.getBoolean("Enderchest.Save.login")) {
                  if (MySQLManager.this.config.isBoolean("Enderchest.Backup.Login.deleteAfter")
                     && !MySQLManager.this.config.getBoolean("Enderchest.Backup.Login.deleteAfter")) {
                     return;
                  }

                  int var5 = MySQLManager.this.config.getInt("Enderchest.Backup.Login.deleteAfter");

                  try {
                     PreparedStatement var6 = MySQLManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM " + MySQLManager.PREFIX + "_enderchest_inventories WHERE cause = 'LOGIN' AND created_at < NOW() - INTERVAL ? DAY"
                        );
                     var6.setInt(1, var5);
                     var6.execute();
                  } catch (SQLException var3) {
                     var3.printStackTrace();
                  }
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void deleteLogoutData() {
      (new BukkitRunnable() {
            public void run() {
               if (MySQLManager.this.config.getBoolean("Inventory.Save.logout")) {
                  if (MySQLManager.this.config.isBoolean("Inventory.Backup.Logout.deleteAfter")
                     && !MySQLManager.this.config.getBoolean("Inventory.Backup.Logout.deleteAfter")) {
                     return;
                  }

                  int var1 = MySQLManager.this.config.getInt("Inventory.Backup.Logout.deleteAfter");

                  try {
                     PreparedStatement var2 = MySQLManager.this.getConnection()
                        .prepareStatement("DELETE FROM " + MySQLManager.PREFIX + "_inventories WHERE cause = 'LOGOUT' AND created_at < NOW() - INTERVAL ? DAY");
                     var2.setInt(1, var1);
                     var2.execute();
                  } catch (SQLException var4) {
                     var4.printStackTrace();
                  }
               }

               if (MySQLManager.this.config.getBoolean("Enderchest.Save.logout")) {
                  if (MySQLManager.this.config.isBoolean("Enderchest.Backup.Logout.deleteAfter")
                     && !MySQLManager.this.config.getBoolean("Enderchest.Backup.Logout.deleteAfter")) {
                     return;
                  }

                  int var5 = MySQLManager.this.config.getInt("Enderchest.Backup.Logout.deleteAfter");

                  try {
                     PreparedStatement var6 = MySQLManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM " + MySQLManager.PREFIX + "_enderchest_inventories WHERE cause = 'LOGOUT' AND created_at < NOW() - INTERVAL ? DAY"
                        );
                     var6.setInt(1, var5);
                     var6.execute();
                  } catch (SQLException var3) {
                     var3.printStackTrace();
                  }
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void deleteManualData() {
      (new BukkitRunnable() {
            public void run() {
               if (!MySQLManager.this.config.isBoolean("Inventory.Backup.Manual.deleteAfter")
                  || MySQLManager.this.config.getBoolean("Inventory.Backup.Manual.deleteAfter")) {
                  int var1 = MySQLManager.this.config.getInt("Inventory.Backup.Manual.deleteAfter");

                  try {
                     PreparedStatement var2 = MySQLManager.this.getConnection()
                        .prepareStatement("DELETE FROM " + MySQLManager.PREFIX + "_inventories WHERE cause = 'MANUAL' AND created_at < NOW() - INTERVAL ? DAY");
                     var2.setInt(1, var1);
                     var2.execute();
                  } catch (SQLException var4) {
                     var4.printStackTrace();
                  }

                  if (!MySQLManager.this.config.isBoolean("Enderchest.Backup.Manual.deleteAfter")
                     || MySQLManager.this.config.getBoolean("Enderchest.Backup.Manual.deleteAfter")) {
                     var1 = MySQLManager.this.config.getInt("Enderchest.Backup.Manual.deleteAfter");

                     try {
                        PreparedStatement var6 = MySQLManager.this.getConnection()
                           .prepareStatement(
                              "DELETE FROM " + MySQLManager.PREFIX + "_enderchest_inventories WHERE cause = 'MANUAL' AND created_at < NOW() - INTERVAL ? DAY"
                           );
                        var6.setInt(1, var1);
                        var6.execute();
                     } catch (SQLException var3) {
                        var3.printStackTrace();
                     }
                  }
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void deleteDeathData() {
      (new BukkitRunnable() {
            public void run() {
               if (MySQLManager.this.config.getBoolean("Inventory.Save.death")) {
                  if (MySQLManager.this.config.isBoolean("Inventory.Backup.Death.deleteAfter")
                     && !MySQLManager.this.config.getBoolean("Inventory.Backup.Death.deleteAfter")) {
                     return;
                  }

                  int var1 = MySQLManager.this.config.getInt("Inventory.Backup.Death.deleteAfter");

                  try {
                     PreparedStatement var2 = MySQLManager.this.getConnection()
                        .prepareStatement("DELETE FROM " + MySQLManager.PREFIX + "_inventories WHERE cause = 'DEATH' AND created_at < NOW() - INTERVAL ? DAY");
                     var2.setInt(1, var1);
                     var2.execute();
                  } catch (SQLException var4) {
                     var4.printStackTrace();
                  }
               }

               if (MySQLManager.this.config.getBoolean("Enderchest.Save.death")) {
                  if (MySQLManager.this.config.isBoolean("Enderchest.Backup.Death.deleteAfter")
                     && !MySQLManager.this.config.getBoolean("Enderchest.Backup.Death.deleteAfter")) {
                     return;
                  }

                  int var5 = MySQLManager.this.config.getInt("Enderchest.Backup.Death.deleteAfter");

                  try {
                     PreparedStatement var6 = MySQLManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM " + MySQLManager.PREFIX + "_enderchest_inventories WHERE cause = 'DEATH' AND created_at < NOW() - INTERVAL ? DAY"
                        );
                     var6.setInt(1, var5);
                     var6.execute();
                  } catch (SQLException var3) {
                     var3.printStackTrace();
                  }
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void deleteWorldChangeData() {
      (new BukkitRunnable() {
            public void run() {
               if (MySQLManager.this.config.getBoolean("Inventory.Save.WorldChange.beforeTeleport")
                  || MySQLManager.this.config.getBoolean("Inventory.Save.WorldChange.afterTeleport")) {
                  if (MySQLManager.this.config.isBoolean("Inventory.Backup.WorldChange.deleteAfter")
                     && !MySQLManager.this.config.getBoolean("Inventory.Backup.WorldChange.deleteAfter")) {
                     return;
                  }

                  int var1 = MySQLManager.this.config.getInt("Inventory.Backup.WorldChange.deleteAfter");

                  try {
                     PreparedStatement var2 = MySQLManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM "
                              + MySQLManager.PREFIX
                              + "_inventories WHERE (cause = 'WORLD_SWITCH' OR cause = 'WORLD_CHANGE') AND created_at < NOW() - INTERVAL ? DAY"
                        );
                     var2.setInt(1, var1);
                     var2.execute();
                  } catch (SQLException var4) {
                     var4.printStackTrace();
                  }
               }

               if (MySQLManager.this.config.getBoolean("Enderchest.Save.WorldChange.beforeTeleport")
                  || MySQLManager.this.config.getBoolean("Enderchest.Save.WorldChange.afterTeleport")) {
                  if (MySQLManager.this.config.isBoolean("Enderchest.Backup.WorldChange.deleteAfter")
                     && !MySQLManager.this.config.getBoolean("Enderchest.Backup.WorldChange.deleteAfter")) {
                     return;
                  }

                  int var5 = MySQLManager.this.config.getInt("Enderchest.Backup.WorldChange.deleteAfter");

                  try {
                     PreparedStatement var6 = MySQLManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM "
                              + MySQLManager.PREFIX
                              + "_enderchest_inventories WHERE (cause = 'WORLD_SWITCH' OR cause = 'WORLD_CHANGE') AND created_at < NOW() - INTERVAL ? DAY"
                        );
                     var6.setInt(1, var5);
                     var6.execute();
                  } catch (SQLException var3) {
                     var3.printStackTrace();
                  }
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void createAccountsTable() {
      try {
         PreparedStatement var1 = this.getConnection()
            .prepareStatement(
               "CREATE TABLE IF NOT EXISTS `"
                  + PREFIX
                  + "_accounts` (  `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT,  `uuid` varchar(36) NOT NULL,  `nickname` varchar(16) NOT NULL,  PRIMARY KEY (`id`),  UNIQUE KEY `uuid` (`uuid`)) ENGINE=InnoDB;"
            );
         var1.execute();
      } catch (SQLException var2) {
         var2.printStackTrace();
      }
   }

   @Override
   public void createInventoriesTable() {
      try {
         PreparedStatement var1 = this.getConnection()
            .prepareStatement(
               "CREATE TABLE IF NOT EXISTS `"
                  + PREFIX
                  + "_inventories` (  `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT,  `account_id` int(10) UNSIGNED NOT NULL,  `inventory` text NOT NULL,  `cause` varchar(64) NOT NULL,  `server` varchar(255),  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,  PRIMARY KEY (`id`),  FOREIGN KEY(account_id) REFERENCES "
                  + PREFIX
                  + "_accounts(id)) ENGINE=InnoDB;"
            );
         var1.execute();
      } catch (SQLException var5) {
         var5.printStackTrace();
      }

      try {
         DatabaseMetaData var6 = this.getConnection().getMetaData();
         ResultSet var2 = var6.getColumns(null, null, PREFIX + "_inventories", "server");
         if (!var2.next()) {
            PreparedStatement var3 = this.getConnection().prepareStatement("ALTER TABLE " + PREFIX + "_inventories ADD COLUMN server VARCHAR(255)");
            var3.execute();
         }
      } catch (SQLException var4) {
         var4.printStackTrace();
      }
   }

   @Override
   public void createEnderchestInventoriesTable() {
      try {
         PreparedStatement var1 = this.getConnection()
            .prepareStatement(
               "CREATE TABLE IF NOT EXISTS `"
                  + PREFIX
                  + "_enderchest_inventories` (  `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT,  `account_id` int(10) UNSIGNED NOT NULL,  `inventory` text NOT NULL,  `world_id` int(10) UNSIGNED NOT NULL,  `cause` varchar(64) NOT NULL,  `server` varchar(255),  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,  PRIMARY KEY (`id`),  FOREIGN KEY(account_id) REFERENCES "
                  + PREFIX
                  + "_accounts(id)) ENGINE=InnoDB;"
            );
         var1.execute();
      } catch (SQLException var5) {
         var5.printStackTrace();
      }

      try {
         DatabaseMetaData var6 = this.getConnection().getMetaData();
         ResultSet var2 = var6.getColumns(null, null, PREFIX + "_enderchest_inventories", "server");
         if (!var2.next()) {
            PreparedStatement var3 = this.getConnection().prepareStatement("ALTER TABLE " + PREFIX + "_enderchest_inventories ADD COLUMN server VARCHAR(255)");
            var3.execute();
         }
      } catch (SQLException var4) {
         var4.printStackTrace();
      }
   }

   @Override
   public void createWorldsTable() {
      try {
         PreparedStatement var1 = this.getConnection()
            .prepareStatement(
               "CREATE TABLE IF NOT EXISTS `"
                  + PREFIX
                  + "_worlds` (`id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT,`name` varchar(128) NOT NULL,PRIMARY KEY (`id`),UNIQUE KEY `name` (`name`))ENGINE=InnoDB;"
            );
         var1.execute();
      } catch (SQLException var2) {
         var2.printStackTrace();
      }
   }

   @Override
   public void createDeathReasonsTable() {
      try {
         PreparedStatement var1 = this.getConnection()
            .prepareStatement(
               "CREATE TABLE IF NOT EXISTS `"
                  + PREFIX
                  + "_death_reasons` (`id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT,`name` varchar(255) NOT NULL,PRIMARY KEY (`id`),UNIQUE KEY `name` (`name`))ENGINE=InnoDB;"
            );
         var1.execute();
      } catch (SQLException var2) {
         var2.printStackTrace();
      }
   }

   @Override
   public void createPlayerInformationTable() {
      try {
         PreparedStatement var1 = this.getConnection()
            .prepareStatement(
               "CREATE TABLE IF NOT EXISTS `"
                  + PREFIX
                  + "_player_informations` (`id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT,`inventory_id` int(10) UNSIGNED NOT NULL,`world_id` int(10) UNSIGNED NOT NULL,`loc_x` float NOT NULL,`loc_y` float NOT NULL,`loc_z` float NOT NULL,`pitch` float NOT NULL,`yaw` float NOT NULL,`health` tinyint(3) UNSIGNED NOT NULL,`food` int NOT NULL,`gamemode` tinyint(3) UNSIGNED NOT NULL,`fly` tinyint(1) NOT NULL,`xp_level` int(10) UNSIGNED NOT NULL,`xp` float UNSIGNED NOT NULL,PRIMARY KEY (`id`),FOREIGN KEY(inventory_id) REFERENCES "
                  + PREFIX
                  + "_inventories(id) ON DELETE CASCADE)ENGINE=InnoDB;"
            );
         var1.execute();
      } catch (SQLException var7) {
         var7.printStackTrace();
      }

      try {
         DatabaseMetaData var8 = this.getConnection().getMetaData();
         ResultSet var2 = var8.getColumns(null, null, PREFIX + "_player_informations", "xp_level");
         if (!var2.next()) {
            PreparedStatement var3 = this.getConnection().prepareStatement("ALTER TABLE " + PREFIX + "_player_informations ADD COLUMN xp_level INTEGER(10)");
            var3.execute();
            PreparedStatement var4 = this.getConnection().prepareStatement("ALTER TABLE " + PREFIX + "_player_informations ADD COLUMN xp FLOAT");
            var4.execute();
         }
      } catch (SQLException var6) {
         var6.printStackTrace();
      }

      try {
         DatabaseMetaData var9 = this.getConnection().getMetaData();
         ResultSet var10 = var9.getColumns(null, null, PREFIX + "_player_informations", "food");
         if (var10.next()) {
            PreparedStatement var11 = this.getConnection().prepareStatement("ALTER TABLE " + PREFIX + "_player_informations MODIFY food int NOT NULL");
            var11.execute();
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   @Override
   public void createPlayerDeathReasonsTable() {
      try {
         PreparedStatement var1 = this.getConnection()
            .prepareStatement(
               "CREATE TABLE IF NOT EXISTS `"
                  + PREFIX
                  + "_player_death_reasons` (`id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT,`inventory_id` int(10) UNSIGNED NOT NULL,`reason_id` int(10) UNSIGNED NOT NULL,PRIMARY KEY (`id`),FOREIGN KEY(inventory_id) REFERENCES "
                  + PREFIX
                  + "_inventories(id) ON DELETE CASCADE)ENGINE=InnoDB;"
            );
         var1.execute();
      } catch (SQLException var2) {
         var2.printStackTrace();
      }
   }

   public DBInventory convertResultSetToDBInventory(ResultSet var1) throws SQLException, IOException {
      UUID var2 = UUID.fromString(var1.getString(PREFIX + "_accounts.uuid"));
      String var3 = var1.getString(PREFIX + "_worlds.name");
      Location var4 = new Location(
         null,
         var1.getDouble(PREFIX + "_player_informations.loc_x"),
         var1.getDouble(PREFIX + "_player_informations.loc_y"),
         var1.getDouble(PREFIX + "_player_informations.loc_z"),
         var1.getFloat(PREFIX + "_player_informations.yaw"),
         var1.getFloat(PREFIX + "_player_informations.pitch")
      );
      int var5 = var1.getInt(PREFIX + "_player_informations.food");
      int var6 = var1.getInt(PREFIX + "_player_informations.health");
      GameMode var7 = this.getGamemode(var1.getInt(PREFIX + "_player_informations.gamemode"));
      boolean var8 = var1.getBoolean(PREFIX + "_player_informations.fly");
      int var9 = var1.getInt("xp_level");
      float var10 = var1.getFloat("xp");
      String var11 = var1.getString(PREFIX + "_death_reasons.name");
      DBPlayer var12 = new DBPlayer(var2, var3, var4, var7, var6, var5, var8, var9, var10, var11);
      int var13 = var1.getInt(PREFIX + "_inventories.id");
      Timestamp var14 = var1.getTimestamp(PREFIX + "_inventories.created_at");
      Inventory var15 = InventoryToBase64.fromBase64(var1.getString("inventory"));
      InventorySaveCause var16 = InventorySaveCause.valueOf(var1.getString("cause"));
      String var17 = var1.getString(PREFIX + "_inventories.server");
      if (var17 == null) {
         var17 = "";
      }

      return new DBInventory(var13, var14, var15, var16, var17, var12);
   }

   public DBInventory convertResultSetToDBInventoryEnderchest(ResultSet var1) throws SQLException, IOException {
      UUID var2 = UUID.fromString(var1.getString(PREFIX + "_accounts.uuid"));
      String var3 = var1.getString(PREFIX + "_worlds.name");
      DBPlayer var4 = new DBPlayer(var2, var3);
      int var5 = var1.getInt(PREFIX + "_enderchest_inventories.id");
      Timestamp var6 = var1.getTimestamp(PREFIX + "_enderchest_inventories.created_at");
      Inventory var7 = InventoryToBase64.fromBase64(var1.getString("inventory"));
      InventorySaveCause var8 = InventorySaveCause.valueOf(var1.getString("cause"));
      String var9 = var1.getString(PREFIX + "_enderchest_inventories.server");
      if (var9 == null) {
         var9 = "";
      }

      return new DBInventory(var5, var6, var7, var8, var9, var4);
   }
}
