package cz.laerin.invsave.utils;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class SearchUtil {
   private Material material;
   private ItemStack itemStack;
   private boolean enderchest;
   private SearchType searchType;

   public Material getMaterial() {
      return this.material;
   }

   public void setMaterial(Material var1) {
      this.material = var1;
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }

   public void setItemStack(ItemStack var1) {
      this.itemStack = var1;
   }

   public SearchType getSearchType() {
      return this.searchType;
   }

   public void setSearchType(SearchType var1) {
      this.searchType = var1;
   }

   public boolean isEnderchest() {
      return this.enderchest;
   }

   public void setEnderchest(boolean var1) {
      this.enderchest = var1;
   }
}
