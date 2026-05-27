package cz.laerin.invsave.utils;

import cz.laerin.invsave.utils.database.DBPlayer;
import java.util.Date;
import java.util.UUID;
import org.bukkit.inventory.Inventory;

public class InventoryInfo {
   private int id;
   private Inventory inventory;
   private UUID playerUUID;
   private DBPlayer dbPlayer;
   private Date createdAt;
   private String server;
   private InventoryInfo previousInventoryInfo;
   private InventoryInfo nextInventoryInfo;

   public InventoryInfo(int var1, Inventory var2, UUID var3, DBPlayer var4, Date var5, String var6) {
      this.id = var1;
      this.inventory = var2;
      this.playerUUID = var3;
      this.dbPlayer = var4;
      this.createdAt = var5;
      this.server = var6;
   }

   public InventoryInfo(int var1, Inventory var2, UUID var3, DBPlayer var4, Date var5, String var6, InventoryInfo var7, InventoryInfo var8) {
      this.id = var1;
      this.inventory = var2;
      this.playerUUID = var3;
      this.dbPlayer = var4;
      this.createdAt = var5;
      this.server = var6;
      this.previousInventoryInfo = var7;
      this.nextInventoryInfo = var8;
   }

   public UUID getPlayerUUID() {
      return this.playerUUID;
   }

   public void setPlayerUUID(UUID var1) {
      this.playerUUID = var1;
   }

   public int getId() {
      return this.id;
   }

   public void setId(int var1) {
      this.id = var1;
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public void setInventory(Inventory var1) {
      this.inventory = var1;
   }

   public DBPlayer getDbPlayer() {
      return this.dbPlayer;
   }

   public void setDbPlayer(DBPlayer var1) {
      this.dbPlayer = var1;
   }

   public Date getCreatedAt() {
      return this.createdAt;
   }

   public void setCreatedAt(Date var1) {
      this.createdAt = var1;
   }

   public String getServer() {
      return this.server;
   }

   public void setServer(String var1) {
      this.server = var1;
   }

   public InventoryInfo getPreviousInventoryInfo() {
      return this.previousInventoryInfo;
   }

   public void setPreviousInventoryInfo(InventoryInfo var1) {
      this.previousInventoryInfo = var1;
   }

   public InventoryInfo getNextInventoryInfo() {
      return this.nextInventoryInfo;
   }

   public void setNextInventoryInfo(InventoryInfo var1) {
      this.nextInventoryInfo = var1;
   }
}
