package cz.laerin.invsave.menu.inventory;

import cz.laerin.invsave.utils.InventoryInfo;
import cz.laerin.invsave.utils.MenuInventory;
import cz.laerin.invsave.utils.MenuType;
import cz.laerin.invsave.utils.Replacer;
import cz.laerin.invsave.utils.database.DBPlayer;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.bukkit.inventory.Inventory;

public class InventoryPlayerMenu extends MenuInventory {
   private UUID playerUUID;
   private String playerName;
   private DBPlayer dbPlayer;
   private Date createdAt;
   private HistoryMenu historyMenu;
   private InventoryInfo currentInventory;

   public InventoryPlayerMenu(String var1, MenuType var2, Inventory var3, List<Replacer> var4, HistoryMenu var5, InventoryInfo var6) {
      super(var1, var2, var3, var4);
      this.historyMenu = var5;
      this.currentInventory = var6;
      this.playerUUID = var6.getPlayerUUID();
      this.dbPlayer = var6.getDbPlayer();
      this.createdAt = var6.getCreatedAt();
   }

   public InventoryPlayerMenu(String var1, MenuType var2, Inventory var3, HistoryMenu var4, InventoryInfo var5) {
      super(var1, var2, var3);
      this.historyMenu = var4;
      this.currentInventory = var5;
      this.playerUUID = var5.getPlayerUUID();
      this.dbPlayer = var5.getDbPlayer();
      this.createdAt = var5.getCreatedAt();
   }

   public InventoryPlayerMenu(String var1, MenuType var2, Inventory var3, List<Replacer> var4, HistoryMenu var5, UUID var6, Date var7) {
      super(var1, var2, var3, var4);
      this.historyMenu = var5;
      this.playerUUID = var6;
      this.createdAt = var7;
   }

   public InventoryPlayerMenu(String var1, MenuType var2, Inventory var3, HistoryMenu var4, UUID var5, Date var6) {
      super(var1, var2, var3);
      this.historyMenu = var4;
      this.playerUUID = var5;
      this.createdAt = var6;
   }

   public HistoryMenu getHistoryMenu() {
      return this.historyMenu;
   }

   public void setHistoryMenu(HistoryMenu var1) {
      this.historyMenu = var1;
   }

   public InventoryInfo getCurrentInventory() {
      return this.currentInventory;
   }

   public void setCurrentInventory(InventoryInfo var1) {
      this.currentInventory = var1;
   }

   public UUID getPlayerUUID() {
      return this.playerUUID;
   }

   public void setPlayerUUID(UUID var1) {
      this.playerUUID = var1;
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

   public String getPlayerName() {
      return this.playerName;
   }

   public void setPlayerName(String var1) {
      this.playerName = var1;
   }
}
