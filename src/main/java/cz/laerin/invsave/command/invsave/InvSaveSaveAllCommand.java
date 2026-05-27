package cz.laerin.invsave.command.invsave;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.menu.inventory.InventoryManager;
import cz.laerin.invsave.utils.InventorySaveCause;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class InvSaveSaveAllCommand implements CommandExecutor {
   private final InventorySaver plugin = InventorySaver.getInstance();
   private final InventoryManager inventoryManager = InventorySaver.getInstance().getInventoryManager();

   @Override
   public boolean onCommand(final CommandSender sender, Command command, String label, String[] args) {
      String mode = args.length == 0 ? "all" : args[0].toLowerCase(Locale.ENGLISH);
      if (!mode.equals("all") && !mode.equals("inventory") && !mode.equals("enderchest")) {
         sender.sendMessage(color("&8[&6InventorySaver&8] &cUsage: /invsave saveall [all|inventory|enderchest]"));
         return true;
      }

      final boolean saveInventory = mode.equals("all") || mode.equals("inventory");
      final boolean saveEnderchest = mode.equals("all") || mode.equals("enderchest");
      if (saveEnderchest && !sender.hasPermission("invsave.command.invsave.saveall.enderchest")) {
         sender.sendMessage(color("&8[&6InventorySaver&8] &cYou do not have permission to save all enderchests."));
         return true;
      }

      final int playerCount = Bukkit.getOnlinePlayers().size();
      if (playerCount == 0) {
         sender.sendMessage(color("&8[&6InventorySaver&8] &eThere are no online players to save."));
         return true;
      }

      final int operationsPerPlayer = (saveInventory ? 1 : 0) + (saveEnderchest ? 1 : 0);
      final int totalOperations = playerCount * operationsPerPlayer;
      final AtomicInteger completed = new AtomicInteger();
      final AtomicInteger failed = new AtomicInteger();
      sender.sendMessage(color("&8[&6InventorySaver&8] &7Saving &f" + playerCount + " &7online player(s)..."));

      for (final Player player : Bukkit.getOnlinePlayers()) {
         this.inventoryManager.savePlayer(player, new Callback<Object>() {
            @Override
            public void onSuccess() {
               if (saveInventory) {
                  InvSaveSaveAllCommand.this.inventoryManager.saveInventory(
                     player,
                     player.getInventory(),
                     InventorySaveCause.MANUAL,
                     true,
                     InvSaveSaveAllCommand.this.createSaveCallback(sender, completed, failed, totalOperations)
                  );
               }

               if (saveEnderchest) {
                  InvSaveSaveAllCommand.this.inventoryManager.saveEnderchestInventory(
                     player,
                     player.getEnderChest(),
                     InventorySaveCause.MANUAL,
                     true,
                     InvSaveSaveAllCommand.this.createSaveCallback(sender, completed, failed, totalOperations)
                  );
               }
            }
         });
      }

      return true;
   }

   private Callback<Object> createSaveCallback(
      final CommandSender sender,
      final AtomicInteger completed,
      final AtomicInteger failed,
      final int totalOperations
   ) {
      return new Callback<Object>() {
         @Override
         public void onError(Exception exception) {
            failed.incrementAndGet();
         }

         @Override
         public void onError() {
            failed.incrementAndGet();
         }

         @Override
         public void onSuccess() {
            if (completed.incrementAndGet() >= totalOperations) {
               Bukkit.getScheduler().runTask(InvSaveSaveAllCommand.this.plugin, () -> sender.sendMessage(
                  color(
                     "&8[&6InventorySaver&8] &aSave-all finished. &7Operations=&f"
                        + totalOperations
                        + " &7failed=&f"
                        + failed.get()
                  )
               ));
            }
         }
      };
   }

   private static String color(String message) {
      return ChatColor.translateAlternateColorCodes('&', message);
   }
}
