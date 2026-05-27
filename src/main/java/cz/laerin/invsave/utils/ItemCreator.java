package cz.laerin.invsave.utils;

import cz.laerin.invsave.menu.inventory.InventoryPlayerMenu;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

public class ItemCreator {
   public static ItemStack generateItem(String var0, Configuration var1) {
      String var2 = var1.getString(var0 + ".material");
      int var3 = var1.getInt(var0 + ".count");
      ItemStack var5 = BukkitCompat.createConfiguredItem(var2, var3);

      String var6;
      if (BukkitCompat.isPlayerHead(var5) && (var6 = var1.getString(var0 + ".texture")) != null) {
         var5 = generateTextureHead(var6, var3);
      }

      return var5;
   }

   public static ItemStack generateItem(String var0, Configuration var1, Player var2) {
      ItemStack var3 = generateItem(var0, var1);
      int var4 = var1.getInt(var0 + ".count");
      if (BukkitCompat.isPlayerHead(var3)) {
         String var5 = var1.getString(var0 + ".player");
         if (var5 != null) {
            var5 = var5.replace("%playerUUID%", var2.getUniqueId().toString()).replace("%playerName%", var2.getName());

            try {
               UUID var6 = UUID.fromString(var5);
               var3 = generatePlayerHead(var6, var4);
            } catch (IllegalArgumentException var7) {
               var3 = generatePlayerHead(var5, var4);
            }
         }
      }

      return var3;
   }

   public static ItemStack generateItem(String var0, Configuration var1, UUID var2) {
      ItemStack var3 = generateItem(var0, var1);
      int var4 = var1.getInt(var0 + ".count");
      if (BukkitCompat.isPlayerHead(var3)) {
         String var5 = var1.getString(var0 + ".player");
         if (var5 != null) {
            var5 = var5.replace("%playerUUID%", var2.toString());

            try {
               UUID var6 = UUID.fromString(var5);
               var3 = generatePlayerHead(var6, var4);
            } catch (IllegalArgumentException var7) {
               var3 = generatePlayerHead(var5, var4);
            }
         }
      }

      return var3;
   }

   public static void setDisplayName(ItemStack var0, String var1, Configuration var2, List<Replacer> var3) {
      if (var0 != null) {
         ItemMeta var4 = var0.getItemMeta();
         String var5 = var2.getString(var1 + ".title");
         if (var5 != null) {
            for (Replacer var7 : var3) {
               var5 = var5.replace(var7.getKey(), var7.getData());
            }

            if (var4 != null) {
               var4.setDisplayName(ChatColor.translateAlternateColorCodes('&', var5));
            }

            var0.setItemMeta(var4);
         }
      }
   }

   public static void setLore(ItemStack var0, String var1, Configuration var2, List<Replacer> var3) {
      if (var0 != null) {
         ItemMeta var4 = var0.getItemMeta();
         List var5 = var2.getStringList(var1 + ".lore");

         for (int var6 = 0; var6 < var5.size(); var6++) {
            for (Replacer var8 : var3) {
               var5.set(var6, ChatColor.translateAlternateColorCodes('&', ((String)var5.get(var6)).replace(var8.getKey(), var8.getData())));
            }
         }

         if (var4 != null) {
            var4.setLore(var5);
         }

         var0.setItemMeta(var4);
      }
   }

   public static ItemStack generatePlayerHead(String var0, int var1) {
      ItemStack var2 = BukkitCompat.createPlayerHead(var1);
      SkullMeta var3 = (SkullMeta)var2.getItemMeta();
      BukkitCompat.setSkullOwner(var3, var0);
      var2.setItemMeta(var3);
      return var2;
   }

   public static ItemStack generatePlayerHead(UUID var0, int var1) {
      ItemStack var2 = BukkitCompat.createPlayerHead(var1);
      SkullMeta var3 = (SkullMeta)var2.getItemMeta();
      BukkitCompat.setSkullOwner(var3, var0);
      var2.setItemMeta(var3);
      return var2;
   }

   public static ItemStack generateTextureHead(String var0, int var1) {
      ItemStack var2 = BukkitCompat.createPlayerHead(var1);
      BukkitCompat.setSkullTexture(var2, var0);
      return var2;
   }

   public static void setDisplayName(ItemStack var0, String var1) {
      if (var0 != null) {
         ItemMeta var2 = var0.getItemMeta();
         if (var2 != null) {
            var2.setDisplayName(var1);
         }

         var0.setItemMeta(var2);
      }
   }

   public static void setLore(ItemStack var0, List<String> var1) {
      if (var0 != null) {
         ItemMeta var2 = var0.getItemMeta();

         for (int var3 = 0; var3 < var1.size(); var3++) {
            var1.set(var3, ChatColor.translateAlternateColorCodes('&', (String)var1.get(var3)));
         }

         if (var2 != null) {
            var2.setLore(var1);
         }

         var0.setItemMeta(var2);
      }
   }

   public static void runCommands(InventoryPlayerMenu var0, String var1, YamlConfiguration var2, List<Replacer> var3) {
      for (String var6 : var2.getStringList(var1 + ".commands")) {
         String[] var7 = var6.split(":");
         if (var7.length >= 2) {
            if (var7[0].equals("server")) {
               Bukkit.dispatchCommand(Bukkit.getConsoleSender(), variablesPlacer(var7[1].trim(), var3));
            } else {
               Player var8 = Bukkit.getPlayer(var0.getPlayerUUID());
               if (var8 != null) {
                  Bukkit.dispatchCommand(var8, variablesPlacer(var7[1].trim(), var3));
               }
            }
         }
      }
   }

   public static void runTeleport(InventoryPlayerMenu var0, String var1, YamlConfiguration var2, List<Replacer> var3) {
      String var4 = var2.getString(var1 + ".Teleport.player");
      String var5 = var2.getString(var1 + ".Teleport.Location.world");
      String var6 = var2.getString(var1 + ".Teleport.Location.x");
      String var7 = var2.getString(var1 + ".Teleport.Location.y");
      String var8 = var2.getString(var1 + ".Teleport.Location.z");
      if (var4 != null && var5 != null && var6 != null && var7 != null && var8 != null) {
         var4 = variablesPlacer(var4.trim(), var3);
         var5 = variablesPlacer(var5.trim(), var3);
         var6 = variablesPlacer(var6.trim(), var3);
         var7 = variablesPlacer(var7.trim(), var3);
         var8 = variablesPlacer(var8.trim(), var3);
         Player var9 = Bukkit.getPlayer(var4);
         World var10 = Bukkit.getWorld(var5);
         if (var9 != null && var10 != null) {
            try {
               double var11 = Double.parseDouble(var6);
               double var13 = Double.parseDouble(var7);
               double var15 = Double.parseDouble(var8);
               var9.teleport(new Location(var10, var11, var13, var15));
            } catch (Exception var17) {
            }
         }
      }
   }

   public static String variablesPlacer(String var0, List<Replacer> var1) {
      if (var1 == null) {
         return var0;
      }

      for (Replacer var3 : var1) {
         var0 = var0.replace(String.format("%s", var3.getKey()), var3.getData());
      }

      return var0;
   }
}
