package cz.laerin.invsave.menu.inventory;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.utils.ItemCreator;
import cz.laerin.invsave.utils.Replacer;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class MenuManager {
   private static HashMap<String, YamlConfiguration> menusCache = new HashMap<>();

   public static void clearCache() {
      menusCache.clear();
   }

   public static YamlConfiguration getMenuConfig(String var0) {
      if (menusCache.containsKey(var0)) {
         return menusCache.get(var0);
      }

      File var1 = new File(InventorySaver.getInstance().getDataFolder() + File.separator + "menus", var0 + ".yml");

      BufferedReader var2;
      try {
         var2 = new BufferedReader(new InputStreamReader(new FileInputStream(var1), StandardCharsets.UTF_8));
      } catch (FileNotFoundException var6) {
         return null;
      }

      YamlConfiguration var3 = YamlConfiguration.loadConfiguration(var2);

      try {
         var2.close();
      } catch (IOException var5) {
         InventorySaver.getInstance().getLogger().warning(String.format("There was an unknown error where loading menu %s.yml configuration.", var0));
      }

      menusCache.put(var0, var3);
      return var3;
   }

   public Inventory getMenu(String var1, List<Replacer> var2) {
      YamlConfiguration var3 = getMenuConfig(var1);
      if (var3 == null) {
         return null;
      }

      if (var3.getInt("Menu.size") % 9 == 0 && var3.getInt("Menu.size") != 0) {
         String var4 = var3.getString("Menu.title");

         for (Replacer var6 : var2) {
            var4 = var4.replace(var6.getKey(), var6.getData());
         }

         Inventory var11 = Bukkit.createInventory(null, var3.getInt("Menu.size"), ChatColor.translateAlternateColorCodes('&', var4));

         for (String var7 : var3.getConfigurationSection("Items").getKeys(false)) {
            String var8 = "Items." + var7;
            int var9 = var3.getInt(var8 + ".position");
            if (var9 <= var3.getInt("Menu.size")) {
               ItemStack var10 = ItemCreator.generateItem(var8, var3);
               if (var10 != null) {
                  ItemCreator.setDisplayName(var10, var8, var3, var2);
                  ItemCreator.setLore(var10, var8, var3, var2);
                  var11.setItem(var9, var10);
               }
            }
         }

         return var11;
      } else {
         return null;
      }
   }
}
