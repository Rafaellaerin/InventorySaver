package cz.laerin.invsave.versions;

import com.mojang.authlib.GameProfile;
import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.database.Callback;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class NMSPlayer extends NMSBase {
   public static Class<?> nmsMinecraftServerClass = getNMSClass("MinecraftServer");
   public static Class<?> nmsCraftServerClass = getBukkitNMSClass("CraftServer");

   public static void getOfflinePlayer(String var0, UUID var1, final Callback<Player> var2) throws Exception {
      final GameProfile var3 = new GameProfile(var1, var0);
      if (nmsCraftServerClass == null) {
         var2.onError();
      } else {
         Object var4 = nmsCraftServerClass.cast(Bukkit.getServer());
         if (nmsMinecraftServerClass == null) {
            var2.onError();
         } else {
            final Object var5 = nmsMinecraftServerClass.cast(nmsCraftServerClass.getMethod("getServer").invoke(var4));
            final Class var6;
            if (isOrAbove17()) {
               var6 = getNMSClass("level.EntityPlayer");
            } else {
               var6 = getNMSClass("EntityPlayer");
            }

            if (var6 == null) {
               var2.onError();
            } else {
               Object var9 = null;
               Class var10;
               if (isOrAbove17()) {
                  var10 = getNMSClass("level.PlayerInteractManager");
               } else {
                  var10 = getNMSClass("PlayerInteractManager");
               }

               if (var10 == null) {
                  var2.onError();
               }

               Object var12 = null;
               Object var11;
               Object var19;
               switch (getVersion()) {
                  case "1_8_R1":
                  case "1_8_R2":
                  case "1_8_R3":
                  case "1_9_R1":
                  case "1_9_R2":
                  case "1_10_R1":
                  case "1_11_R1":
                  case "1_12_R1":
                  case "1_12_R2":
                  case "1_13_R1":
                  case "1_13_R2":
                     var19 = nmsMinecraftServerClass.getDeclaredMethod("getWorldServer", int.class).invoke(var5, 0);
                     var11 = var10.getConstructor(getNMSClass("World")).newInstance(var19);
                     break;
                  case "1_14_R1":
                  case "1_15_R1":
                     Class var8 = getNMSClass("DimensionManager");
                     if (var8 != null) {
                        var9 = var8.getDeclaredField("OVERWORLD").get(nmsCraftServerClass);
                     }

                     var19 = nmsMinecraftServerClass.getDeclaredMethod("getWorldServer", var8).invoke(var5, var9);
                     var11 = var10.getConstructor(getNMSClass("WorldServer")).newInstance(var19);
                     break;
                  case "1_16_R1":
                     var19 = nmsMinecraftServerClass.getDeclaredMethod("D").invoke(var5);
                     var11 = var10.getConstructor(getNMSClass("WorldServer")).newInstance(var19);
                     break;
                  case "1_16_R2":
                  case "1_16_R3":
                     var19 = nmsMinecraftServerClass.getDeclaredMethod("E").invoke(var5);
                     var11 = var10.getConstructor(getNMSClass("WorldServer")).newInstance(var19);
                     break;
                  case "1_17_R1":
                     var19 = nmsMinecraftServerClass.getDeclaredMethod("F").invoke(var5);
                     if (var19.getClass() == null || !var19.getClass().toString().equals("class net.minecraft.server.level.WorldServer")) {
                        var19 = nmsMinecraftServerClass.getDeclaredMethod("E").invoke(var5);
                     }

                     var12 = var6.getConstructor(nmsMinecraftServerClass, getNMSClass("level.WorldServer"), GameProfile.class).newInstance(var5, var19, var3);
                     var11 = var10.getConstructor(getNMSClass("level.EntityPlayer")).newInstance(var12);
                     break;
                  case "1_18_R1":
                  case "1_18_R2":
                     Object var21 = nmsMinecraftServerClass.getDeclaredMethod("F").invoke(var5);
                     Iterable var22 = (Iterable)var21;
                     var19 = var22.iterator().next();
                     var12 = var6.getConstructor(nmsMinecraftServerClass, getNMSClass("level.WorldServer"), GameProfile.class).newInstance(var5, var19, var3);
                     var11 = var10.getConstructor(getNMSClass("level.EntityPlayer")).newInstance(var12);
                     break;
                  case "1_19_R1":
                  case "1_19_R2":
                     Object var20 = nmsMinecraftServerClass.getDeclaredMethod("E").invoke(var5);
                     Iterable var13 = (Iterable)var20;
                     var19 = var13.iterator().next();
                     Class var16 = getRootNMSClass("world.entity.player.ProfilePublicKey");
                     var12 = var6.getConstructor(nmsMinecraftServerClass, getNMSClass("level.WorldServer"), GameProfile.class, var16)
                        .newInstance(var5, var19, var3, null);
                     var11 = var10.getConstructor(getNMSClass("level.EntityPlayer")).newInstance(var12);
                     break;
                  case "1_19_R3":
                     var19 = nmsMinecraftServerClass.getDeclaredMethod("D").invoke(var5);
                     var12 = var6.getConstructor(nmsMinecraftServerClass, getNMSClass("level.WorldServer"), GameProfile.class).newInstance(var5, var19, var3);
                     var11 = var10.getConstructor(getNMSClass("level.EntityPlayer")).newInstance(var12);
                     break;
                  case "1_20_R1":
                  default:
                     var19 = nmsMinecraftServerClass.getDeclaredMethod("D").invoke(var5);
                     final Class var17 = getNMSClass("level.ClientInformation");
                     if (var17 == null) {
                        var2.onError();
                     }

                     final Object var18 = var19;
                     (new BukkitRunnable() {
                           public void run() {
                              try {
                                 Object var1x = var17.getMethod("a").invoke(null);
                                 Object var2x = var6.getConstructor(
                                       NMSPlayer.nmsMinecraftServerClass, NMSBase.getNMSClass("level.WorldServer"), GameProfile.class, var17
                                    )
                                    .newInstance(var5, var18, var3, var1x);
                                 NMSPlayer.getPlayer(var6, var2x, var2);
                              } catch (Exception var3x) {
                                 var2.onError(var3x);
                              }
                           }
                        })
                        .runTask(InventorySaver.getInstance());
                     return;
               }

               if (!isOrAbove17()) {
                  var12 = var6.getConstructor(nmsMinecraftServerClass, getNMSClass("WorldServer"), GameProfile.class, var10)
                     .newInstance(var5, var19, var3, var11);
               }

               getPlayer(var6, var12, var2);
            }
         }
      }
   }

   public static void getPlayer(Class<?> var0, Object var1, Callback<Player> var2) throws Exception {
      Player var3 = (Player)var0.getDeclaredMethod("getBukkitEntity").invoke(var1);
      if (var3 != null) {
         var3.loadData();
         var2.onSuccess(var3);
      }

      var2.onSuccess();
   }
}
