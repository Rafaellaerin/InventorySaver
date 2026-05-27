package cz.laerin.invsave.configuration;

import cz.laerin.invsave.InventorySaver;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;

public class Messages {
   private static YamlConfiguration generalMessages;

   public Messages() {
      this.loadGeneralMessages();
   }

   public void loadGeneralMessages() {
      File var1 = new File(InventorySaver.getInstance().getDataFolder(), "messages.yml");
      BufferedReader var2 = null;
      if (!var1.exists()) {
         try {
            var1.createNewFile();
         } catch (IOException var8) {
            InventorySaver.getInstance().getLogger().warning("There was an unknown error where creating messages.yml configuration.");
         }
      }

      try {
         var2 = new BufferedReader(new InputStreamReader(new FileInputStream(var1), StandardCharsets.UTF_8));
      } catch (Exception var7) {
         InventorySaver.getInstance().getLogger().warning("Failed to load configuration file!");
      }

      generalMessages = YamlConfiguration.loadConfiguration(var2);
      var2 = new BufferedReader(new InputStreamReader(InventorySaver.getInstance().getResource("messages.yml"), StandardCharsets.UTF_8));
      YamlConfiguration var3 = YamlConfiguration.loadConfiguration(var2);
      generalMessages.addDefaults(var3);
      generalMessages.options().copyDefaults(true);

      try {
         generalMessages.save(var1);
      } catch (IOException var6) {
         InventorySaver.getInstance().getLogger().warning("Filed to save config.yml configuration. Unknown error.");
      }

      try {
         var2.close();
      } catch (IOException var5) {
         InventorySaver.getInstance().getLogger().warning("There was an unknown error where loading messages.yml configuration.");
      }
   }

   public static String getRowMessage(String var0) {
      String var1 = generalMessages.getString(var0);
      return var1 != null ? ChatColor.translateAlternateColorCodes('&', var1) : ChatColor.translateAlternateColorCodes('&', "&c" + var0);
   }

   public static List<String> getListMessage(String var0) {
      return generalMessages.getStringList(var0);
   }
}
