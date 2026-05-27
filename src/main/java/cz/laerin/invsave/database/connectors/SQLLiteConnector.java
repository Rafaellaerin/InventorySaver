package cz.laerin.invsave.database.connectors;

import cz.laerin.invsave.InventorySaver;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.locks.ReentrantLock;

public class SQLLiteConnector implements DBConnector {
   private final ReentrantLock lock = new ReentrantLock();
   private Connection con;
   private InventorySaver plugin;

   public SQLLiteConnector(InventorySaver var1) {
      this.plugin = var1;
   }

   @Override
   public Connection getConnection() {
      this.lock.lock();
      return this.con;
   }

   @Override
   public void unLockConnection() {
      if (this.lock.isHeldByCurrentThread()) {
         this.lock.unlock();
      }
   }

   @Override
   public void connect() {
      try {
         Class.forName("org.sqlite.JDBC");
      } catch (ClassNotFoundException var3) {
         var3.printStackTrace();
      }

      try {
         if (!this.plugin.getDataFolder().exists()) {
            this.plugin.getDataFolder().mkdirs();
         }

         String var1 = "jdbc:sqlite:" + this.plugin.getDataFolder() + "/sqllite.db";
         this.con = DriverManager.getConnection(var1);
         this.plugin.getLogger().info("[History - SQLite] Database connection was successful created.");
      } catch (SQLException var2) {
         this.plugin.getLogger().warning("[History - SQLite] Filed to create SQLite database connection. Reason: " + var2.getMessage());
      }
   }

   @Override
   public void disconnect() {
      try {
         if (this.isConnected()) {
            this.con.close();
            this.con = null;
            this.plugin.getLogger().info("[History - SQLite] Database connection was successful disconnected.");
         } else {
            this.plugin.getLogger().info("[History - SQLite] Database connection was already disconnected.");
         }
      } catch (SQLException var2) {
         this.plugin.getLogger().warning("[History - SQLite] Filed to disconnect SQLite database connection. Reason: " + var2.getMessage());
      }
   }

   @Override
   public boolean isConnected() {
      try {
         return this.con != null && !this.con.isClosed();
      } catch (SQLException var1) {
         return false;
      }
   }
}
