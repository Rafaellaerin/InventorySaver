package cz.laerin.invsave.utils;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.inventory.Inventory;

public class MenuInventory {
   private final String name;
   private final MenuType menuType;
   private final Inventory menuInventory;
   private final List<Replacer> replacers;

   public MenuInventory(String var1, MenuType var2, Inventory var3, List<Replacer> var4) {
      this.name = var1;
      this.menuType = var2;
      this.menuInventory = var3;
      this.replacers = var4;
   }

   public MenuInventory(String var1, MenuType var2, Inventory var3) {
      this.name = var1;
      this.menuType = var2;
      this.menuInventory = var3;
      this.replacers = new ArrayList<>();
   }

   public String getName() {
      return this.name;
   }

   public MenuType getType() {
      return this.menuType;
   }

   public Inventory getInventory() {
      return this.menuInventory;
   }

   public List<Replacer> getReplacers() {
      return this.replacers;
   }
}
