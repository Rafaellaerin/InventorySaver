package cz.laerin.invsave.database.managers;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.connectors.SQLLiteConnector;
import cz.laerin.invsave.manager.DeathManager;
import cz.laerin.invsave.manager.WorldManager;
import cz.laerin.invsave.utils.InventorySaveCause;
import cz.laerin.invsave.utils.InventoryToBase64;
import cz.laerin.invsave.utils.database.DBInventory;
import cz.laerin.invsave.utils.database.DBPlayer;
import java.io.IOException;
import java.sql.DatabaseMetaData;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.scheduler.BukkitRunnable;

public class SQLLiteDBManager extends SQLLiteConnector implements DBManager {
   private static String PREFIX = "invsave";
   private WorldManager worldManager;
   private DeathManager deathManager;
   private FileConfiguration config = InventorySaver.getInstance().getConfig();

   public SQLLiteDBManager(InventorySaver var1) {
      super(var1);
      if (this.config.isSet("Database.SQLLite.prefix")) {
         PREFIX = this.config.getString("Database.SQLLite.prefix");
      }

      this.connect();
      this.createTables();
   }

   @Override
   public void setup() {
      this.worldManager = InventorySaver.getInstance().getWorldManager();
      this.deathManager = InventorySaver.getInstance().getDeathManager();
      this.runDeletes();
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
                     var2x = SQLLiteDBManager.this.getConnection()
                        .prepareStatement(
                           "SELECT uuid, "
                              + SQLLiteDBManager.PREFIX
                              + "_worlds.name, loc_x, loc_y, loc_z, yaw, pitch,food, health, gamemode, fly, "
                              + SQLLiteDBManager.PREFIX
                              + "_death_reasons.name, "
                              + SQLLiteDBManager.PREFIX
                              + "_inventories.id, created_at, inventory, cause, xp, xp_level, server FROM "
                              + SQLLiteDBManager.PREFIX
                              + "_inventories INNER JOIN "
                              + SQLLiteDBManager.PREFIX
                              + "_accounts ON "
                              + SQLLiteDBManager.PREFIX
                              + "_accounts.id = "
                              + SQLLiteDBManager.PREFIX
                              + "_inventories.account_id LEFT JOIN "
                              + SQLLiteDBManager.PREFIX
                              + "_player_informations ON "
                              + SQLLiteDBManager.PREFIX
                              + "_player_informations.inventory_id = "
                              + SQLLiteDBManager.PREFIX
                              + "_inventories.id LEFT JOIN "
                              + SQLLiteDBManager.PREFIX
                              + "_worlds ON "
                              + SQLLiteDBManager.PREFIX
                              + "_player_informations.world_id = "
                              + SQLLiteDBManager.PREFIX
                              + "_worlds.id LEFT JOIN "
                              + SQLLiteDBManager.PREFIX
                              + "_player_death_reasons ON "
                              + SQLLiteDBManager.PREFIX
                              + "_player_death_reasons.inventory_id = "
                              + SQLLiteDBManager.PREFIX
                              + "_inventories.id LEFT JOIN "
                              + SQLLiteDBManager.PREFIX
                              + "_death_reasons ON "
                              + SQLLiteDBManager.PREFIX
                              + "_death_reasons.id = "
                              + SQLLiteDBManager.PREFIX
                              + "_player_death_reasons.reason_id WHERE uuid = ? ORDER BY "
                              + SQLLiteDBManager.PREFIX
                              + "_inventories.id DESC LIMIT ?, 46"
                        );
                  } catch (SQLException var5) {
                     var3.onError(var5);
                  }

                  if (var2x == null) {
                     SQLLiteDBManager.this.unLockConnection();
                     return;
                  }

                  var2x.setString(1, var1.toString());
                  var2x.setInt(2, var2);
                  ResultSet var3x = var2x.executeQuery();

                  while (var3x.next()) {
                     DBInventory var4 = SQLLiteDBManager.this.convertResultSetToDBInventory(var3x);
                     var1x.add(var4);
                  }

                  var3.onSuccess(var1x);
               } catch (SQLException | IOException | ParseException var6) {
                  var3.onError(var6);
               }

               SQLLiteDBManager.this.unLockConnection();
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void getPlayerPreviousInventory(final Integer var1, final UUID var2, final Callback<DBInventory> var3) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = SQLLiteDBManager.this.getConnection()
                     .prepareStatement(
                        "SELECT uuid, "
                           + SQLLiteDBManager.PREFIX
                           + "_worlds.name, loc_x, loc_y, loc_z, yaw, pitch,food, health, gamemode, fly, "
                           + SQLLiteDBManager.PREFIX
                           + "_death_reasons.name, "
                           + SQLLiteDBManager.PREFIX
                           + "_inventories.id, created_at, inventory, cause, xp, xp_level, server FROM "
                           + SQLLiteDBManager.PREFIX
                           + "_inventories INNER JOIN "
                           + SQLLiteDBManager.PREFIX
                           + "_accounts ON "
                           + SQLLiteDBManager.PREFIX
                           + "_accounts.id = "
                           + SQLLiteDBManager.PREFIX
                           + "_inventories.account_id LEFT JOIN "
                           + SQLLiteDBManager.PREFIX
                           + "_player_informations ON "
                           + SQLLiteDBManager.PREFIX
                           + "_player_informations.inventory_id = "
                           + SQLLiteDBManager.PREFIX
                           + "_inventories.id LEFT JOIN "
                           + SQLLiteDBManager.PREFIX
                           + "_worlds ON "
                           + SQLLiteDBManager.PREFIX
                           + "_player_informations.world_id = "
                           + SQLLiteDBManager.PREFIX
                           + "_worlds.id LEFT JOIN "
                           + SQLLiteDBManager.PREFIX
                           + "_player_death_reasons ON "
                           + SQLLiteDBManager.PREFIX
                           + "_player_death_reasons.inventory_id = "
                           + SQLLiteDBManager.PREFIX
                           + "_inventories.id LEFT JOIN "
                           + SQLLiteDBManager.PREFIX
                           + "_death_reasons ON "
                           + SQLLiteDBManager.PREFIX
                           + "_death_reasons.id = "
                           + SQLLiteDBManager.PREFIX
                           + "_player_death_reasons.reason_id WHERE "
                           + SQLLiteDBManager.PREFIX
                           + "_inventories.id < ? AND uuid = ? ORDER BY "
                           + SQLLiteDBManager.PREFIX
                           + "_inventories.id DESC LIMIT 1"
                     );
                  var1x.setInt(1, var1);
                  var1x.setString(2, var2.toString());
                  ResultSet var2x = var1x.executeQuery();
                  if (var2x.next()) {
                     SQLLiteDBManager.this.unLockConnection();
                     DBInventory var3x = SQLLiteDBManager.this.convertResultSetToDBInventory(var2x);
                     var3.onSuccess(var3x);
                     return;
                  }

                  var3.onSuccess();
               } catch (SQLException | IOException | ParseException var4) {
                  var3.onError(var4);
               }

               SQLLiteDBManager.this.unLockConnection();
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void getPlayerNextInventory(final Integer var1, final UUID var2, final Callback<DBInventory> var3) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = SQLLiteDBManager.this.getConnection()
                     .prepareStatement(
                        "SELECT uuid, "
                           + SQLLiteDBManager.PREFIX
                           + "_worlds.name, loc_x, loc_y, loc_z, yaw, pitch,food, health, gamemode, fly, "
                           + SQLLiteDBManager.PREFIX
                           + "_death_reasons.name, "
                           + SQLLiteDBManager.PREFIX
                           + "_inventories.id, created_at, inventory, cause, xp, xp_level, server FROM "
                           + SQLLiteDBManager.PREFIX
                           + "_inventories INNER JOIN "
                           + SQLLiteDBManager.PREFIX
                           + "_accounts ON "
                           + SQLLiteDBManager.PREFIX
                           + "_accounts.id = "
                           + SQLLiteDBManager.PREFIX
                           + "_inventories.account_id LEFT JOIN "
                           + SQLLiteDBManager.PREFIX
                           + "_player_informations ON "
                           + SQLLiteDBManager.PREFIX
                           + "_player_informations.inventory_id = "
                           + SQLLiteDBManager.PREFIX
                           + "_inventories.id LEFT JOIN "
                           + SQLLiteDBManager.PREFIX
                           + "_worlds ON "
                           + SQLLiteDBManager.PREFIX
                           + "_player_informations.world_id = "
                           + SQLLiteDBManager.PREFIX
                           + "_worlds.id LEFT JOIN "
                           + SQLLiteDBManager.PREFIX
                           + "_player_death_reasons ON "
                           + SQLLiteDBManager.PREFIX
                           + "_player_death_reasons.inventory_id = "
                           + SQLLiteDBManager.PREFIX
                           + "_inventories.id LEFT JOIN "
                           + SQLLiteDBManager.PREFIX
                           + "_death_reasons ON "
                           + SQLLiteDBManager.PREFIX
                           + "_death_reasons.id = "
                           + SQLLiteDBManager.PREFIX
                           + "_player_death_reasons.reason_id WHERE "
                           + SQLLiteDBManager.PREFIX
                           + "_inventories.id > ? AND uuid = ? ORDER BY "
                           + SQLLiteDBManager.PREFIX
                           + "_inventories.id LIMIT 1"
                     );
                  var1x.setInt(1, var1);
                  var1x.setString(2, var2.toString());
                  ResultSet var2x = var1x.executeQuery();
                  if (var2x.next()) {
                     SQLLiteDBManager.this.unLockConnection();
                     DBInventory var3x = SQLLiteDBManager.this.convertResultSetToDBInventory(var2x);
                     var3.onSuccess(var3x);
                     return;
                  }

                  var3.onSuccess();
               } catch (SQLException | IOException | ParseException var4) {
                  var3.onError(var4);
               }

               SQLLiteDBManager.this.unLockConnection();
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void getPlayerInventory(final Integer var1, final Callback<Inventory> var2) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = SQLLiteDBManager.this.getConnection()
                     .prepareStatement("SELECT * FROM " + SQLLiteDBManager.PREFIX + "_inventories WHERE id = ?");
                  var1x.setInt(1, var1);
                  ResultSet var2x = var1x.executeQuery();
                  if (var2x.next()) {
                     SQLLiteDBManager.this.unLockConnection();
                     var2.onSuccess(InventoryToBase64.fromBase64(var2x.getString("inventory")));
                     return;
                  }

                  var2.onError();
               } catch (SQLException var3) {
                  var2.onError();
               }

               SQLLiteDBManager.this.unLockConnection();
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void getPlayerPreviousEnderchestInventory(final Integer var1, final UUID var2, final Callback<DBInventory> var3) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = SQLLiteDBManager.this.getConnection()
                     .prepareStatement(
                        "SELECT uuid, "
                           + SQLLiteDBManager.PREFIX
                           + "_worlds.name,"
                           + SQLLiteDBManager.PREFIX
                           + "_enderchest_inventories.id, created_at, inventory, cause, server FROM "
                           + SQLLiteDBManager.PREFIX
                           + "_enderchest_inventories INNER JOIN "
                           + SQLLiteDBManager.PREFIX
                           + "_accounts ON "
                           + SQLLiteDBManager.PREFIX
                           + "_accounts.id = "
                           + SQLLiteDBManager.PREFIX
                           + "_enderchest_inventories.account_id LEFT JOIN "
                           + SQLLiteDBManager.PREFIX
                           + "_worlds ON "
                           + SQLLiteDBManager.PREFIX
                           + "_enderchest_inventories.world_id = "
                           + SQLLiteDBManager.PREFIX
                           + "_worlds.id WHERE "
                           + SQLLiteDBManager.PREFIX
                           + "_enderchest_inventories.id < ? AND uuid = ? ORDER BY "
                           + SQLLiteDBManager.PREFIX
                           + "_enderchest_inventories.id DESC LIMIT 1"
                     );
                  var1x.setInt(1, var1);
                  var1x.setString(2, var2.toString());
                  ResultSet var2x = var1x.executeQuery();
                  if (var2x.next()) {
                     SQLLiteDBManager.this.unLockConnection();
                     DBInventory var3x = SQLLiteDBManager.this.convertResultSetToDBInventoryEnderchest(var2x);
                     var3.onSuccess(var3x);
                     return;
                  }

                  var3.onSuccess();
               } catch (SQLException | IOException | ParseException var4) {
                  var3.onError(var4);
               }

               SQLLiteDBManager.this.unLockConnection();
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void getPlayerNextEnderchestInventory(final Integer var1, final UUID var2, final Callback<DBInventory> var3) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = SQLLiteDBManager.this.getConnection()
                     .prepareStatement(
                        "SELECT uuid, "
                           + SQLLiteDBManager.PREFIX
                           + "_worlds.name,"
                           + SQLLiteDBManager.PREFIX
                           + "_enderchest_inventories.id, created_at, inventory, cause, server FROM "
                           + SQLLiteDBManager.PREFIX
                           + "_enderchest_inventories INNER JOIN "
                           + SQLLiteDBManager.PREFIX
                           + "_accounts ON "
                           + SQLLiteDBManager.PREFIX
                           + "_accounts.id = "
                           + SQLLiteDBManager.PREFIX
                           + "_enderchest_inventories.account_id LEFT JOIN "
                           + SQLLiteDBManager.PREFIX
                           + "_worlds ON "
                           + SQLLiteDBManager.PREFIX
                           + "_enderchest_inventories.world_id = "
                           + SQLLiteDBManager.PREFIX
                           + "_worlds.id WHERE "
                           + SQLLiteDBManager.PREFIX
                           + "_enderchest_inventories.id > ? AND uuid = ? ORDER BY "
                           + SQLLiteDBManager.PREFIX
                           + "_enderchest_inventories.id LIMIT 1"
                     );
                  var1x.setInt(1, var1);
                  var1x.setString(2, var2.toString());
                  ResultSet var2x = var1x.executeQuery();
                  if (var2x.next()) {
                     SQLLiteDBManager.this.unLockConnection();
                     DBInventory var3x = SQLLiteDBManager.this.convertResultSetToDBInventoryEnderchest(var2x);
                     var3.onSuccess(var3x);
                     return;
                  }

                  var3.onSuccess();
               } catch (SQLException | IOException | ParseException var4) {
                  var3.onError(var4);
               }

               SQLLiteDBManager.this.unLockConnection();
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void getPlayerEnderchestInventory(final Integer var1, final Callback<Inventory> var2) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = SQLLiteDBManager.this.getConnection()
                     .prepareStatement("SELECT * FROM " + SQLLiteDBManager.PREFIX + "_enderchest_inventories WHERE id = ?");
                  var1x.setInt(1, var1);
                  ResultSet var2x = var1x.executeQuery();
                  if (var2x.next()) {
                     SQLLiteDBManager.this.unLockConnection();
                     var2.onSuccess(InventoryToBase64.fromBase64(var2x.getString("inventory")));
                     return;
                  }

                  var2.onError();
               } catch (SQLException var3) {
                  var2.onError();
               }

               SQLLiteDBManager.this.unLockConnection();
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
                     var2x = SQLLiteDBManager.this.getConnection()
                        .prepareStatement(
                           "SELECT uuid, "
                              + SQLLiteDBManager.PREFIX
                              + "_worlds.name,"
                              + SQLLiteDBManager.PREFIX
                              + "_enderchest_inventories.id, created_at, inventory, cause, server FROM "
                              + SQLLiteDBManager.PREFIX
                              + "_enderchest_inventories INNER JOIN "
                              + SQLLiteDBManager.PREFIX
                              + "_accounts ON "
                              + SQLLiteDBManager.PREFIX
                              + "_accounts.id = "
                              + SQLLiteDBManager.PREFIX
                              + "_enderchest_inventories.account_id LEFT JOIN "
                              + SQLLiteDBManager.PREFIX
                              + "_worlds ON "
                              + SQLLiteDBManager.PREFIX
                              + "_enderchest_inventories.world_id = "
                              + SQLLiteDBManager.PREFIX
                              + "_worlds.id WHERE uuid = ? ORDER BY "
                              + SQLLiteDBManager.PREFIX
                              + "_enderchest_inventories.id DESC LIMIT ?, 46"
                        );
                  } catch (SQLException var5) {
                     var3.onError(var5);
                  }

                  if (var2x == null) {
                     SQLLiteDBManager.this.unLockConnection();
                     return;
                  }

                  var2x.setString(1, var1.toString());
                  var2x.setInt(2, var2);
                  ResultSet var3x = var2x.executeQuery();

                  while (var3x.next()) {
                     DBInventory var4 = SQLLiteDBManager.this.convertResultSetToDBInventoryEnderchest(var3x);
                     var1x.add(var4);
                  }

                  var3.onSuccess(var1x);
               } catch (SQLException | IOException | ParseException var6) {
                  var6.printStackTrace();
                  var3.onError(var6);
               }

               SQLLiteDBManager.this.unLockConnection();
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void saveInventory(final Player var1, final Inventory var2, final InventorySaveCause var3, final String var4, final Callback var5) {
      (new BukkitRunnable() {
            int inventoryID = -1;

            public void run() {
               int var1x = SQLLiteDBManager.this.worldManager.getWorldID(var1.getWorld().getName());
               String var2x = InventoryToBase64.toBase64(var2);

               try {
                  PreparedStatement var3x = SQLLiteDBManager.this.getConnection()
                     .prepareStatement(
                        "INSERT INTO "
                           + SQLLiteDBManager.PREFIX
                           + "_inventories (account_id, inventory, cause, server, created_at) SELECT id, ?, ?, ?, ? FROM "
                           + SQLLiteDBManager.PREFIX
                           + "_accounts WHERE uuid = ?",
                        1
                     );
                  var3x.setString(1, var2x);
                  var3x.setString(2, var3.toString());
                  var3x.setString(3, var4);
                  var3x.setDate(4, new Date(new java.util.Date().getTime()));
                  var3x.setString(5, var1.getUniqueId().toString());
                  var3x.executeUpdate();
                  ResultSet var4x = var3x.getGeneratedKeys();
                  SQLLiteDBManager.this.unLockConnection();
                  if (var4x.next()) {
                     this.inventoryID = var4x.getInt(1);
                  }

                  PreparedStatement var5x = SQLLiteDBManager.this.getConnection()
                     .prepareStatement(
                        "INSERT INTO "
                           + SQLLiteDBManager.PREFIX
                           + "_player_informations (inventory_id, world_id, loc_x, loc_y, loc_z, pitch, yaw, health, food, gamemode, fly, xp_level, xp) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)"
                     );
                  var5x.setInt(1, this.inventoryID);
                  var5x.setInt(2, var1x);
                  var5x.setDouble(3, var1.getLocation().getX());
                  var5x.setDouble(4, var1.getLocation().getY());
                  var5x.setDouble(5, var1.getLocation().getZ());
                  var5x.setFloat(6, var1.getLocation().getPitch());
                  var5x.setFloat(7, var1.getLocation().getYaw());
                  var5x.setFloat(8, (float)var1.getHealth());
                  var5x.setInt(9, var1.getFoodLevel());
                  var5x.setInt(10, var1.getGameMode().getValue());
                  var5x.setBoolean(11, var1.isFlying());
                  var5x.setInt(12, var1.getLevel());
                  var5x.setFloat(13, var1.getExp());
                  var5x.execute();
                  if (var3 == InventorySaveCause.DEATH && var1.getLastDamageCause() != null) {
                     SQLLiteDBManager.this.unLockConnection();
                     PreparedStatement var6 = SQLLiteDBManager.this.getConnection()
                        .prepareStatement("INSERT INTO " + SQLLiteDBManager.PREFIX + "_player_death_reasons (inventory_id, reason_id) VALUES (?,?)");
                     var6.setInt(1, this.inventoryID);
                     var6.setInt(2, SQLLiteDBManager.this.deathManager.getDeathReasonID(var1.getLastDamageCause().getCause().toString()));
                     var6.execute();
                  }
               } catch (SQLException var7) {
                  InventorySaver.getInstance().getLogger().warning("There was an error saving inventory.");
                  var5.onError(var7);
               }

               var5.onSuccess();
               SQLLiteDBManager.this.unLockConnection();
            }
         })
         .runTask(InventorySaver.getInstance());
   }

   @Override
   public void saveEnderchestInventory(final Player var1, final Inventory var2, final InventorySaveCause var3, final String var4, final Callback var5) {
      (new BukkitRunnable() {
            public void run() {
               int var1x = SQLLiteDBManager.this.worldManager.getWorldID(var1.getWorld().getName());
               String var2x = InventoryToBase64.toBase64Enderchest(var2);

               try {
                  PreparedStatement var3x = SQLLiteDBManager.this.getConnection()
                     .prepareStatement(
                        "INSERT INTO "
                           + SQLLiteDBManager.PREFIX
                           + "_enderchest_inventories (account_id, inventory, world_id, cause, server, created_at) SELECT id, ?, ?, ?, ?, ? FROM "
                           + SQLLiteDBManager.PREFIX
                           + "_accounts WHERE uuid = ?",
                        1
                     );
                  var3x.setString(1, var2x);
                  var3x.setInt(2, var1x);
                  var3x.setString(3, var3.toString());
                  var3x.setString(4, var4);
                  var3x.setDate(5, new Date(new java.util.Date().getTime()));
                  var3x.setString(6, var1.getUniqueId().toString());
                  var3x.execute();
               } catch (SQLException var4x) {
                  InventorySaver.getInstance().getLogger().warning("There was an error saving enderchest inventory.");
                  var5.onError(var4x);
               }

               var5.onSuccess();
               SQLLiteDBManager.this.unLockConnection();
            }
         })
         .runTask(InventorySaver.getInstance());
   }

   @Override
   public void savePlayer(final Player var1, final Callback var2) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = SQLLiteDBManager.this.getConnection()
                     .prepareStatement(
                        "INSERT OR IGNORE INTO "
                           + SQLLiteDBManager.PREFIX
                           + "_accounts (uuid, nickname) VALUES (?,?) ON CONFLICT(uuid) DO UPDATE SET nickname = ?"
                     );
                  var1x.setString(1, var1.getUniqueId().toString());
                  var1x.setString(2, var1.getName());
                  var1x.setString(3, var1.getName());
                  var1x.execute();
               } catch (SQLException var2x) {
                  InventorySaver.getInstance().getLogger().warning("There was an error saving player data.");
                  var2.onError(var2x);
               }

               var2.onSuccess();
               SQLLiteDBManager.this.unLockConnection();
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void deleteInventory(final Integer var1, final Callback var2) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = SQLLiteDBManager.this.getConnection()
                     .prepareStatement("DELETE FROM " + SQLLiteDBManager.PREFIX + "_inventories WHERE id = ?");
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

               SQLLiteDBManager.this.unLockConnection();
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void deleteEnderchestInventory(final Integer var1, final Callback var2) {
      (new BukkitRunnable() {
            public void run() {
               try {
                  PreparedStatement var1x = SQLLiteDBManager.this.getConnection()
                     .prepareStatement("DELETE FROM " + SQLLiteDBManager.PREFIX + "_enderchest_inventories WHERE id = ?");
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

               SQLLiteDBManager.this.unLockConnection();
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
               if (SQLLiteDBManager.this.config.getBoolean("Inventory.Save.autosave")) {
                  if (SQLLiteDBManager.this.config.isBoolean("Inventory.Backup.Autosave.deleteAfter")
                     && !SQLLiteDBManager.this.config.getBoolean("Inventory.Backup.Autosave.deleteAfter")) {
                     return;
                  }

                  int var1 = SQLLiteDBManager.this.config.getInt("Inventory.Backup.Autosave.deleteAfter");

                  try {
                     PreparedStatement var2 = SQLLiteDBManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM "
                              + SQLLiteDBManager.PREFIX
                              + "_inventories WHERE cause = 'AUTO_UPDATE' AND datetime(created_at/1000, 'unixepoch') < datetime('now', '-' || ? || ' day')"
                        );
                     var2.setInt(1, var1);
                     var2.execute();
                  } catch (SQLException var4) {
                     var4.printStackTrace();
                  }

                  SQLLiteDBManager.this.unLockConnection();
               }

               if (SQLLiteDBManager.this.config.getBoolean("Enderchest.Save.autosave")) {
                  if (SQLLiteDBManager.this.config.isBoolean("Enderchest.Backup.Autosave.deleteAfter")
                     && !SQLLiteDBManager.this.config.getBoolean("Enderchest.Backup.Autosave.deleteAfter")) {
                     return;
                  }

                  int var5 = SQLLiteDBManager.this.config.getInt("Enderchest.Backup.Autosave.deleteAfter");

                  try {
                     PreparedStatement var6 = SQLLiteDBManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM "
                              + SQLLiteDBManager.PREFIX
                              + "_enderchest_inventories WHERE cause = 'AUTO_UPDATE' AND datetime(created_at/1000, 'unixepoch') < datetime('now', '-' || ? || ' day')"
                        );
                     var6.setInt(1, var5);
                     var6.execute();
                  } catch (SQLException var3) {
                     var3.printStackTrace();
                  }

                  SQLLiteDBManager.this.unLockConnection();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void deleteLoginData() {
      (new BukkitRunnable() {
            public void run() {
               if (SQLLiteDBManager.this.config.getBoolean("Inventory.Save.login")) {
                  if (SQLLiteDBManager.this.config.isBoolean("Inventory.Backup.Login.deleteAfter")
                     && !SQLLiteDBManager.this.config.getBoolean("Inventory.Backup.Login.deleteAfter")) {
                     return;
                  }

                  int var1 = SQLLiteDBManager.this.config.getInt("Inventory.Backup.Login.deleteAfter");

                  try {
                     PreparedStatement var2 = SQLLiteDBManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM "
                              + SQLLiteDBManager.PREFIX
                              + "_inventories WHERE cause = 'LOGIN' AND datetime(created_at/1000, 'unixepoch') < datetime('now', '-' || ? || ' day')"
                        );
                     var2.setInt(1, var1);
                     var2.execute();
                  } catch (SQLException var4) {
                     var4.printStackTrace();
                  }

                  SQLLiteDBManager.this.unLockConnection();
               }

               if (SQLLiteDBManager.this.config.getBoolean("Enderchest.Save.login")) {
                  if (SQLLiteDBManager.this.config.isBoolean("Enderchest.Backup.Login.deleteAfter")
                     && !SQLLiteDBManager.this.config.getBoolean("Enderchest.Backup.Login.deleteAfter")) {
                     return;
                  }

                  int var5 = SQLLiteDBManager.this.config.getInt("Enderchest.Backup.Login.deleteAfter");

                  try {
                     PreparedStatement var6 = SQLLiteDBManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM "
                              + SQLLiteDBManager.PREFIX
                              + "_enderchest_inventories WHERE cause = 'LOGIN' AND datetime(created_at/1000, 'unixepoch') < datetime('now', '-' || ? || ' day')"
                        );
                     var6.setInt(1, var5);
                     var6.execute();
                  } catch (SQLException var3) {
                     var3.printStackTrace();
                  }

                  SQLLiteDBManager.this.unLockConnection();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void deleteLogoutData() {
      (new BukkitRunnable() {
            public void run() {
               if (SQLLiteDBManager.this.config.getBoolean("Inventory.Save.logout")) {
                  if (SQLLiteDBManager.this.config.isBoolean("Inventory.Backup.Logout.deleteAfter")
                     && !SQLLiteDBManager.this.config.getBoolean("Inventory.Backup.Logout.deleteAfter")) {
                     return;
                  }

                  int var1 = SQLLiteDBManager.this.config.getInt("Inventory.Backup.Logout.deleteAfter");

                  try {
                     PreparedStatement var2 = SQLLiteDBManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM "
                              + SQLLiteDBManager.PREFIX
                              + "_inventories WHERE cause = 'LOGOUT' AND datetime(created_at/1000, 'unixepoch') < datetime('now', '-' || ? || ' day')"
                        );
                     var2.setInt(1, var1);
                     var2.execute();
                  } catch (SQLException var4) {
                     var4.printStackTrace();
                  }

                  SQLLiteDBManager.this.unLockConnection();
               }

               if (SQLLiteDBManager.this.config.getBoolean("Enderchest.Save.logout")) {
                  if (SQLLiteDBManager.this.config.isBoolean("Enderchest.Backup.Logout.deleteAfter")
                     && !SQLLiteDBManager.this.config.getBoolean("Enderchest.Backup.Logout.deleteAfter")) {
                     return;
                  }

                  int var5 = SQLLiteDBManager.this.config.getInt("Enderchest.Backup.Logout.deleteAfter");

                  try {
                     PreparedStatement var6 = SQLLiteDBManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM "
                              + SQLLiteDBManager.PREFIX
                              + "_enderchest_inventories WHERE cause = 'LOGOUT' AND datetime(created_at/1000, 'unixepoch') < datetime('now', '-' || ? || ' day')"
                        );
                     var6.setInt(1, var5);
                     var6.execute();
                  } catch (SQLException var3) {
                     var3.printStackTrace();
                  }

                  SQLLiteDBManager.this.unLockConnection();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void deleteManualData() {
      (new BukkitRunnable() {
            public void run() {
               if (!SQLLiteDBManager.this.config.isBoolean("Inventory.Backup.Manual.deleteAfter")
                  || SQLLiteDBManager.this.config.getBoolean("Inventory.Backup.Manual.deleteAfter")) {
                  int var1 = SQLLiteDBManager.this.config.getInt("Inventory.Backup.Manual.deleteAfter");

                  try {
                     PreparedStatement var2 = SQLLiteDBManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM "
                              + SQLLiteDBManager.PREFIX
                              + "_inventories WHERE cause = 'MANUAL' AND datetime(created_at/1000, 'unixepoch') < datetime('now', '-' || ? || ' day')"
                        );
                     var2.setInt(1, var1);
                     var2.execute();
                  } catch (SQLException var4) {
                     var4.printStackTrace();
                  }

                  SQLLiteDBManager.this.unLockConnection();
                  if (!SQLLiteDBManager.this.config.isBoolean("Enderchest.Backup.Manual.deleteAfter")
                     || SQLLiteDBManager.this.config.getBoolean("Enderchest.Backup.Manual.deleteAfter")) {
                     var1 = SQLLiteDBManager.this.config.getInt("Enderchest.Backup.Manual.deleteAfter");

                     try {
                        PreparedStatement var6 = SQLLiteDBManager.this.getConnection()
                           .prepareStatement(
                              "DELETE FROM "
                                 + SQLLiteDBManager.PREFIX
                                 + "_enderchest_inventories WHERE cause = 'MANUAL' AND datetime(created_at/1000, 'unixepoch') < datetime('now', '-' || ? || ' day')"
                           );
                        var6.setInt(1, var1);
                        var6.execute();
                     } catch (SQLException var3) {
                        var3.printStackTrace();
                     }

                     SQLLiteDBManager.this.unLockConnection();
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
               if (SQLLiteDBManager.this.config.getBoolean("Inventory.Save.death")) {
                  if (SQLLiteDBManager.this.config.isBoolean("Inventory.Backup.Death.deleteAfter")
                     && !SQLLiteDBManager.this.config.getBoolean("Inventory.Backup.Death.deleteAfter")) {
                     return;
                  }

                  int var1 = SQLLiteDBManager.this.config.getInt("Inventory.Backup.Death.deleteAfter");

                  try {
                     PreparedStatement var2 = SQLLiteDBManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM "
                              + SQLLiteDBManager.PREFIX
                              + "_inventories WHERE cause = 'DEATH' AND datetime(created_at/1000, 'unixepoch') < datetime('now', '-' || ? || ' day')"
                        );
                     var2.setInt(1, var1);
                     var2.execute();
                  } catch (SQLException var4) {
                     var4.printStackTrace();
                  }

                  SQLLiteDBManager.this.unLockConnection();
               }

               if (SQLLiteDBManager.this.config.getBoolean("Enderchest.Save.death")) {
                  if (SQLLiteDBManager.this.config.isBoolean("Enderchest.Backup.Death.deleteAfter")
                     && !SQLLiteDBManager.this.config.getBoolean("Enderchest.Backup.Death.deleteAfter")) {
                     return;
                  }

                  int var5 = SQLLiteDBManager.this.config.getInt("Enderchest.Backup.Death.deleteAfter");

                  try {
                     PreparedStatement var6 = SQLLiteDBManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM "
                              + SQLLiteDBManager.PREFIX
                              + "_enderchest_inventories WHERE cause = 'DEATH' AND datetime(created_at/1000, 'unixepoch') < datetime('now', '-' || ? || ' day')"
                        );
                     var6.setInt(1, var5);
                     var6.execute();
                  } catch (SQLException var3) {
                     var3.printStackTrace();
                  }

                  SQLLiteDBManager.this.unLockConnection();
               }
            }
         })
         .runTaskAsynchronously(InventorySaver.getInstance());
   }

   @Override
   public void deleteWorldChangeData() {
      (new BukkitRunnable() {
            public void run() {
               if (SQLLiteDBManager.this.config.getBoolean("Inventory.Save.WorldChange.beforeTeleport")
                  || SQLLiteDBManager.this.config.getBoolean("Inventory.Save.WorldChange.afterTeleport")) {
                  if (SQLLiteDBManager.this.config.isBoolean("Inventory.Backup.WorldChange.deleteAfter")
                     && !SQLLiteDBManager.this.config.getBoolean("Inventory.Backup.WorldChange.deleteAfter")) {
                     return;
                  }

                  int var1 = SQLLiteDBManager.this.config.getInt("Inventory.Backup.WorldChange.deleteAfter");

                  try {
                     PreparedStatement var2 = SQLLiteDBManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM "
                              + SQLLiteDBManager.PREFIX
                              + "_inventories WHERE (cause = 'WORLD_SWITCH' OR cause = 'WORLD_CHANGE') AND datetime(created_at/1000, 'unixepoch') < datetime('now', '-' || ? || ' day')"
                        );
                     var2.setInt(1, var1);
                     var2.execute();
                  } catch (SQLException var4) {
                     var4.printStackTrace();
                  }

                  SQLLiteDBManager.this.unLockConnection();
               }

               if (SQLLiteDBManager.this.config.getBoolean("Enderchest.Save.WorldChange.beforeTeleport")
                  || SQLLiteDBManager.this.config.getBoolean("Enderchest.Save.WorldChange.afterTeleport")) {
                  if (SQLLiteDBManager.this.config.isBoolean("Enderchest.Backup.WorldChange.deleteAfter")
                     && !SQLLiteDBManager.this.config.getBoolean("Enderchest.Backup.WorldChange.deleteAfter")) {
                     return;
                  }

                  int var5 = SQLLiteDBManager.this.config.getInt("Enderchest.Backup.WorldChange.deleteAfter");

                  try {
                     PreparedStatement var6 = SQLLiteDBManager.this.getConnection()
                        .prepareStatement(
                           "DELETE FROM "
                              + SQLLiteDBManager.PREFIX
                              + "_enderchest_inventories WHERE (cause = 'WORLD_SWITCH' OR cause = 'WORLD_CHANGE') AND datetime(created_at/1000, 'unixepoch') < datetime('now', '-' || ? || ' day')"
                        );
                     var6.setInt(1, var5);
                     var6.execute();
                  } catch (SQLException var3) {
                     var3.printStackTrace();
                  }

                  SQLLiteDBManager.this.unLockConnection();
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
                  + "_accounts` (  `id` INTEGER PRIMARY KEY AUTOINCREMENT,  `uuid` VARCHAR(36) UNIQUE NOT NULL,  `nickname` VARCHAR(16) NOT NULL)"
            );
         var1.execute();
      } catch (SQLException var2) {
         var2.printStackTrace();
      }

      this.unLockConnection();
   }

   @Override
   public void createInventoriesTable() {
      try {
         PreparedStatement var1 = this.getConnection()
            .prepareStatement(
               "CREATE TABLE IF NOT EXISTS `"
                  + PREFIX
                  + "_inventories` (  `id` INTEGER PRIMARY KEY AUTOINCREMENT ,  `account_id` INTEGER NOT NULL,  `inventory` text NOT NULL,  `cause` varchar(64) NOT NULL,  `server` varchar(255),  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,  FOREIGN KEY(account_id) REFERENCES "
                  + PREFIX
                  + "_accounts(id))"
            );
         var1.execute();
      } catch (SQLException var5) {
         var5.printStackTrace();
      }

      this.unLockConnection();

      try {
         DatabaseMetaData var6 = this.getConnection().getMetaData();
         this.unLockConnection();
         ResultSet var2 = var6.getColumns(null, null, PREFIX + "_inventories", "server");
         if (!var2.next()) {
            PreparedStatement var3 = this.getConnection().prepareStatement("ALTER TABLE " + PREFIX + "_inventories ADD COLUMN server VARCHAR(255)");
            var3.execute();
            this.unLockConnection();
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
                  + "_enderchest_inventories` (  `id` INTEGER PRIMARY KEY AUTOINCREMENT ,  `account_id` INTEGER NOT NULL,  `inventory` text NOT NULL,  `world_id` INTEGER NOT NULL,  `cause` varchar(64) NOT NULL,  `server` varchar(255),  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,  FOREIGN KEY(account_id) REFERENCES "
                  + PREFIX
                  + "_accounts(id),  FOREIGN KEY(world_id) REFERENCES "
                  + PREFIX
                  + "_worlds(id))"
            );
         var1.execute();
      } catch (SQLException var5) {
         var5.printStackTrace();
      }

      this.unLockConnection();

      try {
         DatabaseMetaData var6 = this.getConnection().getMetaData();
         this.unLockConnection();
         ResultSet var2 = var6.getColumns(null, null, PREFIX + "_enderchest_inventories", "server");
         if (!var2.next()) {
            PreparedStatement var3 = this.getConnection().prepareStatement("ALTER TABLE " + PREFIX + "_enderchest_inventories ADD COLUMN server VARCHAR(255)");
            var3.execute();
            this.unLockConnection();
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
               "CREATE TABLE IF NOT EXISTS `" + PREFIX + "_worlds` (`id` INTEGER PRIMARY KEY AUTOINCREMENT ,`name` varchar(128) UNIQUE NOT NULL)"
            );
         var1.execute();
      } catch (SQLException var2) {
         var2.printStackTrace();
      }

      this.unLockConnection();
   }

   @Override
   public void createDeathReasonsTable() {
      try {
         PreparedStatement var1 = this.getConnection()
            .prepareStatement(
               "CREATE TABLE IF NOT EXISTS `" + PREFIX + "_death_reasons` (`id` INTEGER PRIMARY KEY AUTOINCREMENT ,`name` varchar(256) UNIQUE NOT NULL)"
            );
         var1.execute();
      } catch (SQLException var2) {
         var2.printStackTrace();
      }

      this.unLockConnection();
   }

   @Override
   public void createPlayerInformationTable() {
      try {
         PreparedStatement var1 = this.getConnection()
            .prepareStatement(
               "CREATE TABLE IF NOT EXISTS `"
                  + PREFIX
                  + "_player_informations` (`id` INTEGER PRIMARY KEY AUTOINCREMENT ,`inventory_id` INTEGER NOT NULL,`world_id` INTEGER NOT NULL,`loc_x` float NOT NULL,`loc_y` float NOT NULL,`loc_z` float NOT NULL,`pitch` float NOT NULL,`yaw` float NOT NULL,`health` tinyint(3) NOT NULL,`food` tinyint(3) NOT NULL,`gamemode` tinyint(3) NOT NULL,`fly` tinyint(1) NOT NULL,`xp_level` INTEGER NOT NULL,`xp` FLOAT NOT NULL,FOREIGN KEY(inventory_id) REFERENCES "
                  + PREFIX
                  + "_inventories(id) ON DELETE CASCADE,FOREIGN KEY(world_id) REFERENCES "
                  + PREFIX
                  + "_worlds(id))"
            );
         var1.execute();
      } catch (SQLException var6) {
         var6.printStackTrace();
      }

      this.unLockConnection();

      try {
         DatabaseMetaData var7 = this.getConnection().getMetaData();
         ResultSet var2 = var7.getColumns(null, null, PREFIX + "_player_informations", "xp_level");
         if (!var2.next()) {
            PreparedStatement var3 = this.getConnection().prepareStatement("ALTER TABLE " + PREFIX + "_player_informations ADD COLUMN xp_level INTEGER");
            var3.execute();
            PreparedStatement var4 = this.getConnection().prepareStatement("ALTER TABLE " + PREFIX + "_player_informations ADD COLUMN xp FLOAT");
            var4.execute();
         }
      } catch (SQLException var5) {
         var5.printStackTrace();
      }

      this.unLockConnection();
   }

   @Override
   public void createPlayerDeathReasonsTable() {
      try {
         PreparedStatement var1 = this.getConnection()
            .prepareStatement(
               "CREATE TABLE IF NOT EXISTS `"
                  + PREFIX
                  + "_player_death_reasons` (`id` INTEGER PRIMARY KEY AUTOINCREMENT ,`inventory_id` INTEGER NOT NULL,`reason_id` INTEGER NOT NULL,FOREIGN KEY(inventory_id) REFERENCES "
                  + PREFIX
                  + "_inventories(id) ON DELETE CASCADE)"
            );
         var1.execute();
      } catch (SQLException var2) {
         var2.printStackTrace();
      }

      this.unLockConnection();
   }

   public DBInventory convertResultSetToDBInventory(ResultSet var1) throws SQLException, IOException, ParseException {
      UUID var2 = UUID.fromString(var1.getString("uuid"));
      String var3 = var1.getString(2);
      Location var4 = new Location(
         null, var1.getDouble("loc_x"), var1.getDouble("loc_y"), var1.getDouble("loc_z"), var1.getFloat("yaw"), var1.getFloat("pitch")
      );
      int var5 = var1.getInt("food");
      int var6 = var1.getInt("health");
      GameMode var7 = this.getGamemode(var1.getInt("gamemode"));
      boolean var8 = var1.getBoolean("fly");
      int var9 = var1.getInt("xp_level");
      float var10 = var1.getFloat("xp");
      String var11 = var1.getString(12);
      DBPlayer var12 = new DBPlayer(var2, var3, var4, var7, var6, var5, var8, var9, var10, var11);
      int var13 = var1.getInt(13);
      Date var14 = var1.getDate("created_at");
      Inventory var15 = InventoryToBase64.fromBase64(var1.getString("inventory"));
      InventorySaveCause var16 = InventorySaveCause.valueOf(var1.getString("cause"));
      String var17 = var1.getString("server");
      if (var17 == null) {
         var17 = "";
      }

      return new DBInventory(var13, var14, var15, var16, var17, var12);
   }

   public DBInventory convertResultSetToDBInventoryEnderchest(ResultSet var1) throws SQLException, IOException, ParseException {
      UUID var2 = UUID.fromString(var1.getString("uuid"));
      String var3 = var1.getString(2);
      DBPlayer var4 = new DBPlayer(var2, var3);
      int var5 = var1.getInt(3);
      Timestamp var6 = var1.getTimestamp("created_at");
      Inventory var7 = InventoryToBase64.fromBase64(var1.getString("inventory"));
      InventorySaveCause var8 = InventorySaveCause.valueOf(var1.getString("cause"));
      String var9 = var1.getString("server");
      if (var9 == null) {
         var9 = "";
      }

      return new DBInventory(var5, var6, var7, var8, var9, var4);
   }
}
