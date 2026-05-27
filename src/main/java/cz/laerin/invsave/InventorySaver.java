package cz.laerin.invsave;

import cz.laerin.invsave.command.invsave.InvSaveCommand;
import cz.laerin.invsave.configuration.ConfigurationManager;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.UUIDManager;
import cz.laerin.invsave.database.managers.DBManager;
import cz.laerin.invsave.database.managers.MySQLManager;
import cz.laerin.invsave.database.managers.SQLLiteDBManager;
import cz.laerin.invsave.database.managers.sync.MySQLSyncManager;
import cz.laerin.invsave.database.managers.sync.SyncDBManager;
import cz.laerin.invsave.database.managers.sync.migrate.MPDBMigrateDBManager;
import cz.laerin.invsave.events.InventoryEvents;
import cz.laerin.invsave.events.InventorySyncEvents;
import cz.laerin.invsave.events.PlayerChangeWorldListener;
import cz.laerin.invsave.events.PlayerTeleportListener;
import cz.laerin.invsave.helpers.GeneralHelper;
import cz.laerin.invsave.manager.BackupManager;
import cz.laerin.invsave.manager.DeathManager;
import cz.laerin.invsave.manager.InventorySyncManager;
import cz.laerin.invsave.manager.WorldManager;
import cz.laerin.invsave.menu.inventory.InventoryManager;
import cz.laerin.invsave.menu.inventory.MenuManager;
import cz.laerin.invsave.utils.InvSavePlayer;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.TimeZone;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class InventorySaver extends JavaPlugin {
   private static InventorySaver plugin;
   private Economy econ = null;
   private ConfigurationManager configurationManager;
   private InventoryManager inventoryManager;
   private InventorySyncManager inventorySyncManager;
   private BackupManager backupManager;
   private MenuManager menuManager;
   private WorldManager worldManager;
   private DeathManager deathManager;
   private DBManager saveDBManager;
   private SyncDBManager syncDBManager;
   private MPDBMigrateDBManager migrateDBManager;
   private Messages messages;

   public void onEnable() {
      plugin = this;
      this.saveDefaultConfig();
      new GeneralHelper();
      this.configurationManager = new ConfigurationManager();
      this.messages = new Messages();
      this.connectToSaveDatabase();
      if (!this.saveDBManager.isConnected()) {
         this.getLogger().warning("Failed to connect to save database! Disabling plugin.. Check the config file and restart the server.");
         Bukkit.getPluginManager().disablePlugin(this);
      } else {
         if (this.isSyncEnabled()) {
            this.connectToSyncDatabase();
            if (!this.syncDBManager.isConnected()) {
               this.getLogger().warning("Failed to connect to sync database! Sync function is turned off. Check the config file and restart the server.");
            }
         }

         if (this.isMigratorEnabled()) {
            this.connectToSyncMigrateDatabase();
            if (!this.migrateDBManager.isConnected()) {
               this.getLogger().warning("Failed to connect to migrate database! Check the config file and restart the server.");
            }
         }

         new UUIDManager();
         this.menuManager = new MenuManager();
         this.inventoryManager = new InventoryManager();
         this.inventorySyncManager = new InventorySyncManager();
         if (this.isSyncEnabled() && this.syncDBManager.isConnected()) {
            this.inventorySyncManager.loadAllPlayers();
            this.inventorySyncManager.runSaveTask();
         }

         for (Player var2 : Bukkit.getOnlinePlayers()) {
            InvSavePlayer.addPlayer(var2);
         }

         this.registerCommands();
         this.registerEvents();
         this.createFolders();
         this.saveMenuResource("menus/inv-offline.yml", "inv-offline.yml");
         this.saveMenuResource("menus/inv-offline-ender.yml", "inv-offline-ender.yml");
         this.saveMenuResource("menus/inv-history.yml", "inv-history.yml");
         this.saveMenuResource("menus/inv-history-player.yml", "inv-history-player.yml");
         this.saveMenuResource("menus/inv-history-player-detail.yml", "inv-history-player-detail.yml");
         this.saveMenuResource("menus/inv-edit-player.yml", "inv-edit-player.yml");
         this.saveMenuResource("menus/inv-enderchest-edit-player.yml", "inv-enderchest-edit-player.yml");
         this.saveMenuResource("menus/inv-enderchest-history.yml", "inv-enderchest-history.yml");
         this.saveMenuResource("menus/inv-enderchest-history-player.yml", "inv-enderchest-history-player.yml");
         this.saveMenuResource("menus/inv-sync.yml", "inv-sync.yml");
         this.saveMenuResource("menus/inv-sync-ender.yml", "inv-sync-ender.yml");
         this.backupManager = new BackupManager(this);
         this.backupManager.start();
         String var3 = this.getConfig().getString("General.timezone", "default");
         if (!var3.equalsIgnoreCase("default")) {
            TimeZone.setDefault(TimeZone.getTimeZone(var3));
            this.getLogger().info(String.format("%s use different timezone (%s)", plugin.getName(), var3));
         }

         if (!this.setupEconomy()) {
            this.getLogger().info("Vault economy saving is disabled due to no Vault dependency found!");
         }
      }
   }

   public void onDisable() {
      if (this.inventorySyncManager != null && this.isSyncEnabled() && this.syncDBManager != null && this.syncDBManager.isConnected()) {
         this.inventorySyncManager.saveAllPlayers();
      }

      if (this.backupManager != null) {
         this.backupManager.stop();
      }

      if (this.saveDBManager != null) {
         this.saveDBManager.disconnect();
      }

      if (this.migrateDBManager != null) {
         this.migrateDBManager.disconnect();
      }

      if (this.syncDBManager != null) {
         this.syncDBManager.disconnect();
      }
   }

   private void createFolders() {
      File var1 = new File(this.getDataFolder(), File.separator + "menus");
      if (!var1.exists()) {
         var1.mkdirs();
      }
   }

   private void saveMenuResource(String var1, String var2) {
      File var3 = new File(this.getDataFolder(), File.separator + "menus" + File.separator + var2);
      if (!var3.exists()) {
         try (InputStream var4 = this.getResource(var1)) {
            if (var4 == null) {
               this.getLogger().warning("Menu resource not found: " + var1);
               return;
            }

            Files.copy(var4, var3.toPath());
         } catch (IOException var5) {
            this.getLogger().warning("Failed to save menu resource " + var1 + ": " + var5.getMessage());
         }
      }
   }

   private void connectToSaveDatabase() {
      String var1 = this.getConfig().getString("Database.MySQL.host", "localhost");
      int var2 = this.getConfig().getInt("Database.MySQL.port", 3306);
      String var3 = this.getConfig().getString("Database.MySQL.database");
      String var4 = this.getConfig().getString("Database.MySQL.user");
      String var5 = this.getConfig().getString("Database.MySQL.password");
      boolean var6 = this.getConfig().getBoolean("Database.MySQL.ssl");
      String var7 = this.getConfig().getString("Database.engine");
      if (var7 != null && var7.equalsIgnoreCase("mysql")) {
         this.saveDBManager = new MySQLManager(var1, var2, var3, var4, var5, var6, this);
      } else {
         this.saveDBManager = new SQLLiteDBManager(this);
      }

      this.worldManager = new WorldManager();
      this.deathManager = new DeathManager();
      this.saveDBManager.setup();
   }

   private void connectToSyncDatabase() {
      String var1 = this.getConfig().getString("Sync.Database.MySQL.host", "localhost");
      int var2 = this.getConfig().getInt("Sync.Database.MySQL.port", 3306);
      String var3 = this.getConfig().getString("Sync.Database.MySQL.database");
      String var4 = this.getConfig().getString("Sync.Database.MySQL.user");
      String var5 = this.getConfig().getString("Sync.Database.MySQL.password");
      boolean var6 = this.getConfig().getBoolean("Sync.Database.MySQL.ssl");
      this.syncDBManager = new MySQLSyncManager(var1, var2, var3, var4, var5, var6, this);
      this.syncDBManager.setup();
   }

   private void connectToSyncMigrateDatabase() {
      String var1 = this.getConfig().getString("Sync.Migrate.Database.MySQL.host", "localhost");
      int var2 = this.getConfig().getInt("Sync.Migrate.Database.MySQL.port", 3306);
      String var3 = this.getConfig().getString("Sync.Migrate.Database.MySQL.database");
      String var4 = this.getConfig().getString("Sync.Migrate.Database.MySQL.user");
      String var5 = this.getConfig().getString("Sync.Migrate.Database.MySQL.password");
      boolean var6 = this.getConfig().getBoolean("Sync.Migrate.Database.MySQL.ssl");
      this.migrateDBManager = new MPDBMigrateDBManager(var1, var2, var3, var4, var5, var6, this);
   }

   private void registerCommands() {
      PluginCommand command = this.getCommand("invsave");
      if (command == null) {
         this.getLogger().severe("Command 'invsave' is missing from plugin.yml. Disabling plugin.");
         Bukkit.getPluginManager().disablePlugin(this);
         return;
      }

      InvSaveCommand executor = new InvSaveCommand();
      command.setExecutor(executor);
      command.setTabCompleter(executor);
   }

   private void registerEvents() {
      Bukkit.getPluginManager().registerEvents(new InventoryEvents(), this);
      if (this.isSyncEnabled() && this.syncDBManager.isConnected()) {
         Bukkit.getPluginManager().registerEvents(new InventorySyncEvents(), this);
      }

      if (this.getConfig().getBoolean("Inventory.Save.WorldChange.afterTeleport") || this.getConfig().getBoolean("Enderchest.Save.WorldChange.afterTeleport")) {
         Bukkit.getPluginManager().registerEvents(new PlayerChangeWorldListener(), this);
      }

      if (this.getConfig().getBoolean("Inventory.Save.WorldChange.beforeTeleport") || this.getConfig().getBoolean("Enderchest.Save.WorldChange.beforeTeleport")
         )
       {
         Bukkit.getPluginManager().registerEvents(new PlayerTeleportListener(), this);
      }
   }

   public static InventorySaver getInstance() {
      return plugin;
   }

   public InventoryManager getInventoryManager() {
      return this.inventoryManager;
   }

   public InventorySyncManager getInventorySyncManager() {
      return this.inventorySyncManager;
   }

   public DBManager getDBManager() {
      return this.saveDBManager;
   }

   public SyncDBManager getSyncDBManager() {
      return this.syncDBManager;
   }

   public MPDBMigrateDBManager getMigrateDBManager() {
      return this.migrateDBManager;
   }

   public MenuManager getMenuManager() {
      return this.menuManager;
   }

   public BackupManager getBackupManager() {
      return this.backupManager;
   }

   public ConfigurationManager getConfiguration() {
      return this.configurationManager;
   }

   public Messages getMessages() {
      return this.messages;
   }

   public WorldManager getWorldManager() {
      return this.worldManager;
   }

   public DeathManager getDeathManager() {
      return this.deathManager;
   }

   public boolean isSyncEnabled() {
      return this.getConfig().getBoolean("Sync.General.enable");
   }

   public boolean isMigratorEnabled() {
      return this.getConfig().getBoolean("Sync.Migrate.enable");
   }

   public boolean isValidLicense() {
      return true;
   }

   public void sendDebugMessage(String var1) {
      if (this.getConfig().getBoolean("Sync.General.debug", false)) {
         this.getLogger().info(var1);
      }
   }

   public Economy getEconomy() {
      return this.econ;
   }

   public boolean isEconomyEnabled() {
      return this.econ != null && this.getConfig().getBoolean("Sync.Data.vault", false);
   }

   private boolean setupEconomy() {
      if (this.getServer().getPluginManager().getPlugin("Vault") == null) {
         return false;
      }

      RegisteredServiceProvider var1 = this.getServer().getServicesManager().getRegistration(Economy.class);
      if (var1 == null) {
         return false;
      }

      this.econ = (Economy)var1.getProvider();
      return this.econ != null;
   }
}
