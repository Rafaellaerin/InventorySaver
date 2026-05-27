package cz.laerin.invsave.manager;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.utils.SearchType;
import cz.laerin.invsave.utils.SearchUtil;
import cz.laerin.invsave.versions.NMSPlayer;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class SearchManager {
   private final SearchUtil searchUtil;

   public SearchManager(SearchUtil var1) {
      this.searchUtil = var1;
   }

   public void search(Callback<Set<Player>> var1) {
      if (this.searchUtil.getSearchType() == SearchType.ONLINE) {
         this.searchOnline(var1);
      } else {
         this.searchOffline(var1);
      }
   }

   private boolean searchPlayer(SearchUtil var1, Player var2) {
      if (var1.isEnderchest()) {
         if (var1.getMaterial() != null) {
            return var2.getEnderChest().contains(var1.getMaterial());
         }

         for (ItemStack var4 : var2.getEnderChest()) {
            if (var4 != null && var4.isSimilar(var1.getItemStack())) {
               return true;
            }
         }
      } else {
         if (var1.getMaterial() != null) {
            return var2.getInventory().contains(var1.getMaterial());
         }

         for (ItemStack var6 : var2.getInventory()) {
            if (var6 != null && var6.isSimilar(var1.getItemStack())) {
               return true;
            }
         }
      }

      return false;
   }

   private void searchOnline(final Callback<Set<Player>> var1) {
      final HashSet var2 = new HashSet();
      (new BukkitRunnable() {
         public void run() {
            Iterator var1x = Bukkit.getOnlinePlayers().iterator();

            while (true) {
               Player var3;
               while (true) {
                  if (!var1x.hasNext()) {
                     var1.onSuccess(var2);
                     return;
                  }

                  OfflinePlayer var2x = (OfflinePlayer)var1x.next();
                  var3 = var2x.getPlayer();
                  if (var3 != null) {
                     break;
                  }

                  try {
                     NMSPlayer.getOfflinePlayer(var2x.getName(), var2x.getUniqueId(), new Callback<Player>() {
                        public void onSuccess(Player var1x) {
                           if (var1x != null) {
                              if (SearchManager.this.searchPlayer(SearchManager.this.searchUtil, var1x)) {
                                 var2.add(var1x);
                              }
                           }
                        }
                     });
                     break;
                  } catch (Exception var5) {
                     var5.printStackTrace();
                  }
               }

               if (SearchManager.this.searchPlayer(SearchManager.this.searchUtil, var3)) {
                  var2.add(var3);
               }
            }
         }
      }).runTaskAsynchronously(InventorySaver.getInstance());
   }

   private void searchOffline(final Callback<Set<Player>> var1) {
      final HashSet var2 = new HashSet();
      (new BukkitRunnable() {
         final int max = Bukkit.getOfflinePlayers().length;
         int current = 0;
         int infoCountdown = 50;

         public void run() {
            this.infoCountdown--;
            int var1x = this.current;
            int var2x = this.current + 5;
            if (var2x > this.max) {
               var2x = this.max;
            }

            var2.addAll(SearchManager.this.searchOfflineRunner(var1x, var2x));
            this.current = var2x;
            if (var2x == this.max) {
               this.cancel();
               var1.onSuccess(var2);
            }

            if (this.infoCountdown == 0) {
               this.infoCountdown = 50;
               var1.onProgress(var2x, this.max - var2x, var2x / this.max * 100);
            }
         }
      }).runTaskTimer(InventorySaver.getInstance(), 0L, 20L);
   }

   private Set<Player> searchOfflineRunner(int var1, int var2) {
      final HashSet var3 = new HashSet();
      OfflinePlayer[] var4 = Bukkit.getOfflinePlayers();

      for (int var5 = var1; var5 < var2; var5++) {
         Player var6 = var4[var5].getPlayer();
         if (var6 == null) {
            try {
               NMSPlayer.getOfflinePlayer(var4[var5].getName(), var4[var5].getUniqueId(), new Callback<Player>() {
                  public void onSuccess(Player var1) {
                     if (var1 != null) {
                        if (SearchManager.this.searchPlayer(SearchManager.this.searchUtil, var1)) {
                           var3.add(var1);
                        }
                     }
                  }
               });
            } catch (Exception var8) {
               var8.printStackTrace();
               continue;
            }
         }

         if (var6 != null && this.searchPlayer(this.searchUtil, var6)) {
            var3.add(var6);
         }
      }

      return var3;
   }
}
