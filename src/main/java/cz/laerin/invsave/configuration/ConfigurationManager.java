package cz.laerin.invsave.configuration;

import cz.laerin.invsave.InventorySaver;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import org.bukkit.configuration.file.YamlConfiguration;

public class ConfigurationManager {
   private final ArrayList<String> requiredPaths = new ArrayList<>();
   private static String pluginInfo = "Your user ID is %%__USER__%% - This resource ID is 58817 - Unique download ID is %%__NONCE__%%";

   public ConfigurationManager() {
      this.loadRequiredPaths();
      this.loadDefaultConfig();
   }

   private void loadRequiredPaths() {
      this.requiredPaths.add("Inventory.Menu.History.Cause.Login.material");
      this.requiredPaths.add("Inventory.Menu.History.Cause.Login.count");
      this.requiredPaths.add("Inventory.Menu.History.Cause.Logout.material");
      this.requiredPaths.add("Inventory.Menu.History.Cause.Logout.count");
      this.requiredPaths.add("Inventory.Menu.History.Cause.AutoSave.material");
      this.requiredPaths.add("Inventory.Menu.History.Cause.AutoSave.count");
      this.requiredPaths.add("Inventory.Menu.History.Cause.Death.material");
      this.requiredPaths.add("Inventory.Menu.History.Cause.Death.count");
      this.requiredPaths.add("Inventory.Menu.History.Cause.Manual.material");
      this.requiredPaths.add("Inventory.Menu.History.Cause.Manual.count");
      this.requiredPaths.add("Inventory.Menu.History.Cause.WorldChange.material");
      this.requiredPaths.add("Inventory.Menu.History.Cause.WorldChange.count");
      this.requiredPaths.add("Enderchest.Menu.History.Cause.Login.material");
      this.requiredPaths.add("Enderchest.Menu.History.Cause.Login.count");
      this.requiredPaths.add("Enderchest.Menu.History.Cause.Logout.material");
      this.requiredPaths.add("Enderchest.Menu.History.Cause.Logout.count");
      this.requiredPaths.add("Enderchest.Menu.History.Cause.AutoSave.material");
      this.requiredPaths.add("Enderchest.Menu.History.Cause.AutoSave.count");
      this.requiredPaths.add("Enderchest.Menu.History.Cause.Death.material");
      this.requiredPaths.add("Enderchest.Menu.History.Cause.Death.count");
      this.requiredPaths.add("Enderchest.Menu.History.Cause.Manual.material");
      this.requiredPaths.add("Enderchest.Menu.History.Cause.Manual.count");
      this.requiredPaths.add("Enderchest.Menu.History.Cause.WorldChange.material");
      this.requiredPaths.add("Enderchest.Menu.History.Cause.WorldChange.count");
   }

   public void loadDefaultConfig() {
      File var1 = new File(InventorySaver.getInstance().getDataFolder(), "config.yml");
      if (!var1.exists()) {
         InventorySaver.getInstance().getLogger().info("Configuration file not found. Creating new file.");
         InventorySaver.getInstance().saveDefaultConfig();
      } else {
         InventorySaver.getInstance().getLogger().info("Configuration file found. Loading configuration file.");

         try {
            BufferedReader var2 = new BufferedReader(new InputStreamReader(new FileInputStream(var1), StandardCharsets.UTF_8));
            InventorySaver.getInstance().getConfig().load(var2);
         } catch (Exception var8) {
            InventorySaver.getInstance().getLogger().warning("Failed to load configuration file!");
         }

         BufferedReader var9 = new BufferedReader(new InputStreamReader(InventorySaver.getInstance().getResource("config.yml"), StandardCharsets.UTF_8));
         YamlConfiguration var3 = YamlConfiguration.loadConfiguration(var9);

         for (String var5 : this.requiredPaths) {
            if (InventorySaver.getInstance().getConfig().isSet(var5)) {
               var3.set(var5, null);
            }
         }

         InventorySaver.getInstance().getConfig().addDefaults(var3);
         InventorySaver.getInstance().getConfig().options().copyDefaults(true);

         try {
            InventorySaver.getInstance().getConfig().save(var1);
         } catch (IOException var7) {
            InventorySaver.getInstance().getLogger().warning("Filed to save config.yml configuration. Unknown error.");
         }

         try {
            var9.close();
         } catch (IOException var6) {
            InventorySaver.getInstance().getLogger().warning("There was an unknown error where loading config.yml configuration.");
         }
      }
   }
}
