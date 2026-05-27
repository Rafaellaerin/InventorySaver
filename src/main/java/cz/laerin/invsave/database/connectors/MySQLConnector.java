package cz.laerin.invsave.database.connectors;

import cz.laerin.invsave.InventorySaver;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQLConnector implements DBConnector {
   private Connection con;
   private InventorySaver plugin;
   private String host;
   private int port;
   private String database;
   private String user;
   private String password;
   private boolean useSSL;
   private String logPrefix;

   public MySQLConnector(String var1, int var2, String var3, String var4, String var5, boolean var6, InventorySaver var7, String var8) {
      this.host = var1;
      this.port = var2;
      this.database = var3;
      this.user = var4;
      this.password = var5;
      this.plugin = var7;
      this.useSSL = var6;
      this.logPrefix = var8;
      this.connect();
   }

   @Override
   public Connection getConnection() {
      return this.con;
   }

   @Override
   public void unLockConnection() {
   }

   @Override
   public void connect() {
      try {
         if (this.useSSL) {
            this.con = DriverManager.getConnection(
               "jdbc:mysql://" + this.host + ":" + this.port + "/" + this.database + "?autoReconnect=true&useUnicode=true&characterEncoding=UTF-8",
               this.user,
               this.password
            );
         } else {
            this.con = DriverManager.getConnection(
               "jdbc:mysql://" + this.host + ":" + this.port + "/" + this.database + "?autoReconnect=true&useUnicode=true&characterEncoding=UTF-8&useSSL=false",
               this.user,
               this.password
            );
         }

         this.plugin.getLogger().info(String.format("[%s - MySQL] Database connection was successful created.", this.logPrefix));
      } catch (SQLException var2) {
         this.plugin.getLogger().warning(String.format("[%s - MySQL] Filed to create database connection. Reason: %s", this.logPrefix, var2.getMessage()));
      }
   }

   @Override
   public void disconnect() {
      try {
         if (this.isConnected()) {
            this.con.close();
            this.con = null;
            this.plugin.getLogger().info(String.format("[%s - MySQL] Database connection was successful disconnected.", this.logPrefix));
         } else {
            this.plugin.getLogger().info(String.format("[%s - MySQL] Database connection was already disconnected.", this.logPrefix));
         }
      } catch (SQLException var2) {
         this.plugin.getLogger().warning(String.format("[%s - MySQL] Filed to disconnect database connection. Reason: %s", this.logPrefix, var2.getMessage()));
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
