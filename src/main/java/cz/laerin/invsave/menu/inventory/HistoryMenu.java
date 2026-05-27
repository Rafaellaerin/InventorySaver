package cz.laerin.invsave.menu.inventory;

import cz.laerin.invsave.utils.InventoryInfo;
import cz.laerin.invsave.utils.MenuInventory;
import cz.laerin.invsave.utils.MenuType;
import java.util.HashMap;
import java.util.UUID;
import org.bukkit.inventory.Inventory;

public class HistoryMenu extends MenuInventory {
   private HashMap<Integer, InventoryInfo> inventories = new HashMap<>();
   private UUID playerUUID;
   private int page;

   public HistoryMenu(String var1, MenuType var2, Inventory var3, UUID var4) {
      super(var1, var2, var3);
      this.page = 1;
      this.playerUUID = var4;
   }

   public HistoryMenu(String var1, MenuType var2, Inventory var3, UUID var4, int var5) {
      super(var1, var2, var3);
      this.page = var5;
      this.playerUUID = var4;
   }

   public UUID getPlayerUUID() {
      return this.playerUUID;
   }

   public void setPlayerUUID(UUID var1) {
      this.playerUUID = var1;
   }

   public int getPage() {
      return this.page;
   }

   public void setPage(int var1) {
      this.page = var1;
   }

   public HashMap<Integer, InventoryInfo> getInventories() {
      return this.inventories;
   }

   public void setInventories(HashMap<Integer, InventoryInfo> var1) {
      this.inventories = var1;
   }
}
