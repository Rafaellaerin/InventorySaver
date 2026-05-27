package cz.laerin.invsave.utils;

import java.util.Collection;
import java.util.HashMap;
import java.util.UUID;
import java.util.Map.Entry;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class InvSavePlayer {
   private static final HashMap<Player, InvSavePlayer> players = new HashMap<>();
   private final Player player;
   private MenuInventory menuInventory;
   private Inventory inventory;

   public InvSavePlayer(Player var1) {
      this.player = var1;
   }

   public static InvSavePlayer getPlayer(UUID var0) {
      for (Entry var2 : players.entrySet()) {
         if (((InvSavePlayer)var2.getValue()).getPlayer().getUniqueId().equals(var0)) {
            return (InvSavePlayer)var2.getValue();
         }
      }

      return null;
   }

   public static InvSavePlayer getPlayer(String var0) {
      for (Entry var2 : players.entrySet()) {
         if (((InvSavePlayer)var2.getValue()).getPlayer().getName().equals(var0)) {
            return (InvSavePlayer)var2.getValue();
         }
      }

      return null;
   }

   public static InvSavePlayer getPlayer(Player var0) {
      return players.get(var0);
   }

   public static InvSavePlayer addPlayer(Player var0) {
      InvSavePlayer var1 = new InvSavePlayer(var0);
      players.put(var0, var1);
      return var1;
   }

   public static void removePlayer(Player var0) {
      players.remove(var0);
   }

   public static Collection<InvSavePlayer> getPlayers() {
      return players.values();
   }

   public Player getPlayer() {
      return this.player;
   }

   public MenuInventory getOpenMenu() {
      return this.menuInventory;
   }

   public void setMenu(MenuInventory var1) {
      this.menuInventory = var1;
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public void setInventory(Inventory var1) {
      this.inventory = var1;
   }
}
