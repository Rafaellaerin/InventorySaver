package cz.laerin.invsave.database.managers.sync.migrate;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.connectors.MySQLConnector;
import cz.laerin.invsave.database.models.SyncInventory;
import cz.laerin.invsave.utils.InventoryToBase64;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class MPDBMigrateDBManager extends MySQLConnector {
   private static String INVENTORY_TABLE = "mpdb_inventory";
   private static String ENDERCHEST_TABLE = "mpdb_enderchest";
   private static String EXPERIENCE_TABLE = "mpdb_experience";
   private static String POTION_EFFECTS_TABLE = "mpdb_potionEffects";
   private static String HEALTH_FOOD_AIR_TABLE = "mpdb_health_food_air";
   private static String LOCATION_TABLE = "mpdb_location";
   private static String ECONOMY_TABLE = "mpdb_economy";
   private FileConfiguration config = InventorySaver.getInstance().getConfig();
   private static Object mySqlPlayerDataBridge;

   public MPDBMigrateDBManager(String var1, int var2, String var3, String var4, String var5, boolean var6, InventorySaver var7) {
      super(var1, var2, var3, var4, var5, var6, var7, "MPDB Migrator");
      INVENTORY_TABLE = this.config.getString("Sync.Migrate.Database.Tables.Inventory.name", "mpdb_inventory");
      ENDERCHEST_TABLE = this.config.getString("Sync.Migrate.Database.Tables.Enderchest.name", "mpdb_enderchest");
      EXPERIENCE_TABLE = this.config.getString("Sync.Migrate.Database.Tables.Experience.name", "mpdb_experience");
      POTION_EFFECTS_TABLE = this.config.getString("Sync.Migrate.Database.Tables.PotionEffects.name", "mpdb_potionEffects");
      HEALTH_FOOD_AIR_TABLE = this.config.getString("Sync.Migrate.Database.Tables.OtherData.name", "mpdb_health_food_air");
      LOCATION_TABLE = this.config.getString("Sync.Migrate.Database.Tables.Location.name", "mpdb_location");
      ECONOMY_TABLE = this.config.getString("Sync.Migrate.Database.Tables.Economy.name", "mpdb_economy");
      mySqlPlayerDataBridge = Bukkit.getPluginManager().getPlugin("MysqlPlayerDataBridge");
   }

   public BukkitTask getInventories(final Callback<List<SyncInventory>> var1) {
      return (new BukkitRunnable() {
         public void run() {
            try {
               PreparedStatement var1x = null;

               try {
                  var1x = MPDBMigrateDBManager.this.getConnection().prepareStatement("SELECT * FROM " + MPDBMigrateDBManager.INVENTORY_TABLE);
               } catch (SQLException var5) {
                  var1.onError(var5);
               }

               if (var1x == null) {
                  return;
               }

               ResultSet var2 = var1x.executeQuery();
               ArrayList var3 = new ArrayList();

               while (var2.next()) {
                  SyncInventory var4 = MPDBMigrateDBManager.this.convertResultSetToMPDPPlayerData(var2);
                  if (var4.getUuid() != null) {
                     var3.add(var4);
                  } else {
                     var1.onError(Collections.singletonList(var4));
                  }
               }

               var1.onSuccess(var3);
            } catch (SQLException | IOException var6) {
               var1.onError(var6);
               var6.printStackTrace();
            }
         }
      }).runTaskAsynchronously(InventorySaver.getInstance());
   }

   public BukkitTask getPotionEffects(final Callback<List<SyncInventory>> var1) {
      return (new BukkitRunnable() {
         public void run() {
            try {
               PreparedStatement var1x = null;

               try {
                  var1x = MPDBMigrateDBManager.this.getConnection().prepareStatement("SELECT * FROM " + MPDBMigrateDBManager.POTION_EFFECTS_TABLE);
               } catch (SQLException var5) {
                  var1.onError(var5);
               }

               if (var1x == null) {
                  return;
               }

               ResultSet var2 = var1x.executeQuery();
               ArrayList var3 = new ArrayList();

               while (var2.next()) {
                  SyncInventory var4 = MPDBMigrateDBManager.this.convertResultSetToMPDPPlayerData(var2);
                  if (var4.getUuid() != null) {
                     var3.add(var4);
                  } else {
                     var1.onError(Collections.singletonList(var4));
                  }
               }

               var1.onSuccess(var3);
            } catch (SQLException | IOException var6) {
               var1.onError(var6);
               var6.printStackTrace();
            }
         }
      }).runTaskAsynchronously(InventorySaver.getInstance());
   }

   public BukkitTask getLocations(final Callback<List<SyncInventory>> var1) {
      return (new BukkitRunnable() {
         public void run() {
            try {
               PreparedStatement var1x = null;

               try {
                  var1x = MPDBMigrateDBManager.this.getConnection().prepareStatement("SELECT * FROM " + MPDBMigrateDBManager.LOCATION_TABLE);
               } catch (SQLException var5) {
                  var1.onError(var5);
               }

               if (var1x == null) {
                  return;
               }

               ResultSet var2 = var1x.executeQuery();
               ArrayList var3 = new ArrayList();

               while (var2.next()) {
                  SyncInventory var4 = MPDBMigrateDBManager.this.convertResultSetToMPDPPlayerData(var2);
                  if (var4.getUuid() != null) {
                     var3.add(var4);
                  } else {
                     var1.onError(Collections.singletonList(var4));
                  }
               }

               var1.onSuccess(var3);
            } catch (SQLException | IOException var6) {
               var1.onError(var6);
               var6.printStackTrace();
            }
         }
      }).runTaskAsynchronously(InventorySaver.getInstance());
   }

   public BukkitTask getOtherData(final Callback<List<SyncInventory>> var1) {
      return (new BukkitRunnable() {
         public void run() {
            try {
               PreparedStatement var1x = null;

               try {
                  var1x = MPDBMigrateDBManager.this.getConnection().prepareStatement("SELECT * FROM " + MPDBMigrateDBManager.HEALTH_FOOD_AIR_TABLE);
               } catch (SQLException var5) {
                  var1.onError(var5);
               }

               if (var1x == null) {
                  return;
               }

               ResultSet var2 = var1x.executeQuery();
               ArrayList var3 = new ArrayList();

               while (var2.next()) {
                  SyncInventory var4 = MPDBMigrateDBManager.this.convertResultSetToMPDPPlayerData(var2);
                  if (var4.getUuid() != null) {
                     var3.add(var4);
                  } else {
                     var1.onError(Collections.singletonList(var4));
                  }
               }

               var1.onSuccess(var3);
            } catch (SQLException | IOException var6) {
               var1.onError(var6);
               var6.printStackTrace();
            }
         }
      }).runTaskAsynchronously(InventorySaver.getInstance());
   }

   public BukkitTask getExperiences(final Callback<List<SyncInventory>> var1) {
      return (new BukkitRunnable() {
         public void run() {
            try {
               PreparedStatement var1x = null;

               try {
                  var1x = MPDBMigrateDBManager.this.getConnection().prepareStatement("SELECT * FROM " + MPDBMigrateDBManager.EXPERIENCE_TABLE);
               } catch (SQLException var5) {
                  var1.onError(var5);
               }

               if (var1x == null) {
                  return;
               }

               ResultSet var2 = var1x.executeQuery();
               ArrayList var3 = new ArrayList();

               while (var2.next()) {
                  SyncInventory var4 = MPDBMigrateDBManager.this.convertResultSetToMPDPPlayerData(var2);
                  if (var4.getUuid() != null) {
                     var3.add(var4);
                  } else {
                     var1.onError(Collections.singletonList(var4));
                  }
               }

               var1.onSuccess(var3);
            } catch (SQLException | IOException var6) {
               var1.onError(var6);
               var6.printStackTrace();
            }
         }
      }).runTaskAsynchronously(InventorySaver.getInstance());
   }

   public BukkitTask getEnderchests(final Callback<List<SyncInventory>> var1) {
      return (new BukkitRunnable() {
         public void run() {
            try {
               PreparedStatement var1x = null;

               try {
                  var1x = MPDBMigrateDBManager.this.getConnection().prepareStatement("SELECT * FROM " + MPDBMigrateDBManager.ENDERCHEST_TABLE);
               } catch (SQLException var5) {
                  var1.onError(var5);
               }

               if (var1x == null) {
                  return;
               }

               ResultSet var2 = var1x.executeQuery();
               ArrayList var3 = new ArrayList();

               while (var2.next()) {
                  SyncInventory var4 = MPDBMigrateDBManager.this.convertResultSetToMPDPPlayerData(var2);
                  if (var4.getUuid() != null) {
                     var3.add(var4);
                  } else {
                     var1.onError(Collections.singletonList(var4));
                  }
               }

               var1.onSuccess(var3);
            } catch (SQLException | IOException var6) {
               var1.onError(var6);
               var6.printStackTrace();
            }
         }
      }).runTaskAsynchronously(InventorySaver.getInstance());
   }

   public BukkitTask getVaultAccounts(final Callback<List<SyncInventory>> var1) {
      return (new BukkitRunnable() {
         public void run() {
            try {
               PreparedStatement var1x = null;

               try {
                  var1x = MPDBMigrateDBManager.this.getConnection().prepareStatement("SELECT * FROM " + MPDBMigrateDBManager.ECONOMY_TABLE);
               } catch (SQLException var5) {
                  var1.onError(var5);
               }

               if (var1x == null) {
                  return;
               }

               ResultSet var2 = var1x.executeQuery();
               ArrayList var3 = new ArrayList();

               while (var2.next()) {
                  SyncInventory var4 = MPDBMigrateDBManager.this.convertResultSetToMPDPPlayerData(var2);
                  if (var4.getUuid() != null) {
                     var3.add(var4);
                  } else {
                     var1.onError(Collections.singletonList(var4));
                  }
               }

               var1.onSuccess(var3);
            } catch (SQLException | IOException var6) {
               var1.onError(var6);
               var6.printStackTrace();
            }
         }
      }).runTaskAsynchronously(InventorySaver.getInstance());
   }

   public SyncInventory convertResultSetToMPDPPlayerData(ResultSet var1) throws SQLException, IOException {
      UUID var2;
      try {
         var2 = UUID.fromString(var1.getString("player_uuid"));
      } catch (NumberFormatException var16) {
         SyncInventory var4 = new SyncInventory();
         var4.setName(var1.getString("player_name"));
         return var4;
      }

      SyncInventory var3 = new SyncInventory();
      var3.setUuid(var2);

      try {
         var3.setName(var1.getString("player_name"));
      } catch (SQLException var15) {
      }

      try {
         ItemStack[] var17 = this.decodeMpdbItems(var1.getString("inventory"));
         ItemStack[] var5 = this.decodeMpdbItems(var1.getString("armor"));
         Inventory var6 = Bukkit.createInventory(null, InventoryType.PLAYER);
         var6.setContents(var17);
         var3.setInventory(var6);
         var3.setHotBarSlot(var1.getInt("hotbar_slot"));
         switch (var1.getInt("gamemode")) {
            case 0:
               var3.setGameMode(GameMode.SURVIVAL);
            case 1:
               var3.setGameMode(GameMode.CREATIVE);
            case 2:
               var3.setGameMode(GameMode.ADVENTURE);
            case 3:
               var3.setGameMode(GameMode.SPECTATOR);
            default:
               var3.setGameMode(GameMode.SURVIVAL);
         }
      } catch (SQLException var14) {
      }

      try {
         var3.setBalance(var1.getFloat("money"));
      } catch (SQLException var13) {
      }

      try {
         ItemStack[] var18 = this.decodeMpdbItems(var1.getString("enderchest"));
         Inventory var22 = Bukkit.createInventory(null, InventoryType.CHEST);
         var22.setContents(var18);
         var3.setEnderchest(var22);
      } catch (SQLException var12) {
      }

      try {
         Collection var19 = InventoryToBase64.fromBase64PotionEffects(var1.getString("potion_effects"));
         var3.setPotionEffects(var19);
      } catch (SQLException var11) {
      }

      try {
         ItemStack[] var20 = this.decodeMpdbItems(var1.getString("armor"));
      } catch (SQLException var10) {
      }

      try {
         World var21 = Bukkit.getWorld(var1.getString("world"));
         Location var23 = new Location(var21, var1.getDouble("x"), var1.getDouble("y"), var1.getDouble("z"), var1.getFloat("yaw"), var1.getFloat("pitch"));
         var3.setLocation(var23);
      } catch (SQLException var9) {
      }

      try {
         var3.setHealth(var1.getDouble("health"));
         var3.setMaxHealth(var1.getDouble("max_health"));
         var3.setFood(var1.getInt("food"));
         var3.setSaturation(var1.getInt("saturation"));
      } catch (SQLException var8) {
      }

      try {
         var3.setXp(var1.getFloat("exp"));
         var3.setXpLevel(var1.getInt("exp_lvl"));
      } catch (SQLException var7) {
      }

      return var3;
   }

   private ItemStack[] decodeMpdbItems(String var1) throws IOException {
      if (mySqlPlayerDataBridge == null) {
         throw new IOException("MysqlPlayerDataBridge plugin is not available.");
      }

      try {
         Object var2 = mySqlPlayerDataBridge.getClass().getMethod("getItemStackSerializer").invoke(mySqlPlayerDataBridge);
         return (ItemStack[])var2.getClass().getMethod("fromBase64", String.class).invoke(var2, var1);
      } catch (ReflectiveOperationException var3) {
         throw new IOException("Failed to use MysqlPlayerDataBridge item serializer.", var3);
      }
   }
}
