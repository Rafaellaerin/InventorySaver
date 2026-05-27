package cz.laerin.invsave.versions;

import cz.laerin.invsave.InventorySaver;
import org.bukkit.Bukkit;

class NMSBase {
   static boolean isOrAbove17() {
      String[] versionParts = getVersion().split("_");
      if (versionParts.length < 2) {
         return true;
      }

      try {
         int major = Integer.parseInt(versionParts[0]);
         int minor = Integer.parseInt(versionParts[1]);
         return major > 1 || minor >= 17;
      } catch (NumberFormatException ignored) {
         return true;
      }
   }

   static Class<?> getNMSClass(String var0) {
      try {
         return isOrAbove17()
            ? Class.forName("net.minecraft.server." + var0)
            : Class.forName("net.minecraft.server." + getCraftBukkitVersionPackage() + "." + var0);
      } catch (ClassNotFoundException var2) {
         InventorySaver.getInstance().getLogger().warning("Error with method \"getNMSClass\"! Please contact developer.");
         var2.printStackTrace();
         return null;
      }
   }

   static Class<?> getRootNMSClass(String var0) {
      try {
         return Class.forName("net.minecraft." + var0);
      } catch (ClassNotFoundException var2) {
         InventorySaver.getInstance().getLogger().warning("Error with method \"getNMSClass\"! Please contact developer.");
         var2.printStackTrace();
         return null;
      }
   }

   static String getVersion() {
      String craftBukkitPackage = getCraftBukkitVersionPackage();
      return craftBukkitPackage == null ? "modern" : craftBukkitPackage.replace("v", "");
   }

   static Class<?> getBukkitNMSClass(String var0) {
      try {
         String craftBukkitPackage = getCraftBukkitVersionPackage();
         if (craftBukkitPackage == null) {
            return Class.forName("org.bukkit.craftbukkit." + var0);
         }

         return Class.forName("org.bukkit.craftbukkit." + craftBukkitPackage + "." + var0);
      } catch (ClassNotFoundException var2) {
         InventorySaver.getInstance().getLogger().warning("Error with method \"getNMSClass\"! Please contact developer.");
         return null;
      }
   }

   private static String getCraftBukkitVersionPackage() {
      String[] packageParts = Bukkit.getServer().getClass().getPackage().getName().split("\\.");
      return packageParts.length > 3 ? packageParts[3] : null;
   }
}
