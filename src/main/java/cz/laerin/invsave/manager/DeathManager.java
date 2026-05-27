package cz.laerin.invsave.manager;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.database.managers.DBManager;
import cz.laerin.invsave.database.managers.SQLLiteDBManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DeathManager {
   private final DBManager dbManager = InventorySaver.getInstance().getDBManager();

   public int getDeathReasonID(String var1) {
      try {
         PreparedStatement var2 = this.dbManager
            .getConnection()
            .prepareStatement("SELECT id FROM " + this.dbManager.getPrefix() + "_death_reasons WHERE name = ? LIMIT 1");
         var2.setString(1, var1);
         ResultSet var3 = var2.executeQuery();
         this.dbManager.unLockConnection();
         return var3.next() ? var3.getInt("id") : this.insertNewDeathReason(var1);
      } catch (SQLException var4) {
         var4.printStackTrace();
         this.dbManager.unLockConnection();
         return -1;
      }
   }

   private int insertNewDeathReason(String var1) {
      try {
         PreparedStatement var2;
         if (this.dbManager instanceof SQLLiteDBManager) {
            var2 = this.dbManager
               .getConnection()
               .prepareStatement("INSERT OR IGNORE INTO " + this.dbManager.getPrefix() + "_death_reasons (name) VALUES (?)", 1);
         } else {
            var2 = this.dbManager.getConnection().prepareStatement("INSERT IGNORE INTO " + this.dbManager.getPrefix() + "_death_reasons (name) VALUES (?)", 1);
         }

         var2.setString(1, var1);
         var2.execute();
         ResultSet var3 = var2.getGeneratedKeys();
         this.dbManager.unLockConnection();
         if (var3.next()) {
            return var3.getInt(1);
         }
      } catch (SQLException var4) {
         var4.printStackTrace();
      }

      this.dbManager.unLockConnection();
      return -1;
   }
}
