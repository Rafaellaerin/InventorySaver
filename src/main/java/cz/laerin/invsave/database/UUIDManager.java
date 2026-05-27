package cz.laerin.invsave.database;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.database.managers.DBManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.UUID;
import java.util.Map.Entry;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class UUIDManager {
   private static HashMap<String, UUID> uuids = new HashMap<>();
   private static DBManager dbManager;

   public UUIDManager() {
      dbManager = InventorySaver.getInstance().getDBManager();
   }

   public static void getUUIDFromName(final String var0, final Callback<UUID> var1) {
      if (uuids.containsKey(var0)) {
         var1.onSuccess(uuids.get(var0));
      } else {
         Player var2 = Bukkit.getPlayer(var0);
         if (var2 != null) {
            uuids.put(var0, var2.getUniqueId());
            var1.onSuccess(var2.getUniqueId());
         } else {
            (new BukkitRunnable() {
                  public void run() {
                     try {
                        PreparedStatement var1x = UUIDManager.dbManager
                           .getConnection()
                           .prepareStatement("SELECT uuid FROM " + UUIDManager.dbManager.getPrefix() + "_accounts WHERE LOWER(nickname) = ?");
                        var1x.setString(1, var0.toLowerCase());
                        ResultSet var2x = var1x.executeQuery();
                        if (var2x.next()) {
                           UUID var3 = UUID.fromString(var2x.getString("uuid"));
                           UUIDManager.uuids.put(var0, var3);
                           UUIDManager.dbManager.unLockConnection();
                           var1.onSuccess(var3);
                           UUIDManager.dbManager.unLockConnection();
                           return;
                        }

                        var1.onSuccess();
                     } catch (SQLException var4) {
                        var1.onError();
                        var4.printStackTrace();
                     }

                     UUIDManager.dbManager.unLockConnection();
                  }
               })
               .runTaskAsynchronously(InventorySaver.getInstance());
         }
      }
   }

   public static void getNameFromUUID(final UUID var0, final Callback<String> var1) {
      if (uuids.containsValue(var0)) {
         for (Entry var3 : uuids.entrySet()) {
            if (((UUID)var3.getValue()).equals(var0)) {
               var1.onSuccess((String)var3.getKey());
               return;
            }
         }
      }

      Player var4 = Bukkit.getPlayer(var0);
      if (var4 != null) {
         uuids.put(var4.getName(), var0);
         var1.onSuccess(var4.getName());
      } else {
         (new BukkitRunnable() {
               public void run() {
                  try {
                     PreparedStatement var1x = UUIDManager.dbManager
                        .getConnection()
                        .prepareStatement("SELECT nickname FROM " + UUIDManager.dbManager.getPrefix() + "_accounts WHERE uuid = ?");
                     var1x.setString(1, var0.toString());
                     ResultSet var2 = var1x.executeQuery();
                     if (var2.next()) {
                        String var3 = var2.getString("nickname");
                        UUIDManager.uuids.put(var3, var0);
                        var1.onSuccess(var3);
                        UUIDManager.dbManager.unLockConnection();
                        return;
                     }

                     var1.onSuccess();
                  } catch (SQLException var4x) {
                     var4x.printStackTrace();
                  }

                  UUIDManager.dbManager.unLockConnection();
               }
            })
            .runTaskAsynchronously(InventorySaver.getInstance());
      }
   }
}
