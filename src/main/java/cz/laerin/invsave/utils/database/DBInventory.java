package cz.laerin.invsave.utils.database;

import cz.laerin.invsave.utils.InventorySaveCause;
import java.util.Date;
import org.bukkit.inventory.Inventory;

public class DBInventory {
   private int id;
   private Date createdAt;
   private Inventory inventory;
   private InventorySaveCause cause;
   private DBPlayer player;
   private String server;

   public DBInventory(int var1, Date var2, Inventory var3, InventorySaveCause var4, String var5, DBPlayer var6) {
      this.id = var1;
      this.createdAt = var2;
      this.inventory = var3;
      this.cause = var4;
      this.player = var6;
      this.server = var5;
   }

   public int getId() {
      return this.id;
   }

   public Date getCreatedAt() {
      return this.createdAt;
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public InventorySaveCause getCause() {
      return this.cause;
   }

   public DBPlayer getPlayer() {
      return this.player;
   }

   public String getServer() {
      return this.server;
   }
}
