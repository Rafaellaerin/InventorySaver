package cz.laerin.invsave.command.invsave;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.UUIDManager;
import cz.laerin.invsave.menu.inventory.InventoryManager;
import cz.laerin.invsave.versions.NMSPlayer;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class InvSaveLoadCommand implements CommandExecutor {
   private final InventoryManager inventoryManager = InventorySaver.getInstance().getInventoryManager();

   InvSaveLoadCommand() {
   }

   public boolean onCommand(final CommandSender var1, Command var2, String var3, final String[] var4) {
      if (!(var1 instanceof Player)) {
         var1.sendMessage(Messages.getRowMessage("General.PLAYER_ONLY_USE"));
         return true;
      } else if (var4.length != 2 && var4.length != 3) {
         var1.sendMessage(Messages.getRowMessage("Commands.Invsave.Load.HELP"));
         return true;
      } else {
         UUIDManager.getUUIDFromName(var4[0], new Callback<UUID>() {
            public void onSuccess(UUID var1x) {
               Player var2x = Bukkit.getPlayer(var4[0]);
               if (var2x == null) {
                  try {
                     NMSPlayer.getOfflinePlayer(var4[0], var1x, new Callback<Player>() {
                        public void onSuccess(Player var1x) {
                           InvSaveLoadCommand.this.loadInventory(var1, var4, var1x);
                        }

                        @Override
                        public void onError() {
                           var1.sendMessage(Messages.getRowMessage("General.PLAYER_UUID_NOT_FOUND"));
                        }
                     });
                  } catch (Exception var4x) {
                     var1.sendMessage(Messages.getRowMessage("Inventory.Load.UNKNOWN_ERROR_MESSAGE").replace("%error_message%", var4x.getMessage()));
                     var4x.printStackTrace();
                  }
               } else {
                  InvSaveLoadCommand.this.loadInventory(var1, var4, var2x);
               }
            }

            @Override
            public void onSuccess() {
               var1.sendMessage(Messages.getRowMessage("General.PLAYER_UUID_NOT_FOUND"));
            }

            @Override
            public void onError() {
               var1.sendMessage(Messages.getRowMessage("General.PLAYER_UUID_ERROR"));
            }
         });
         return true;
      }
   }

   private void loadInventory(final CommandSender var1, final String[] var2, Player var3) {
      if (var3 == null) {
         var1.sendMessage(Messages.getRowMessage("Inventory.Load.PLAYER_NOT_FOUND").replace("%playerName%", var2[0]));
      } else {
         int var4 = -1;

         try {
            var4 = Integer.parseInt(var2[1]);
         } catch (NumberFormatException var6) {
            var1.sendMessage(Messages.getRowMessage("Inventory.Load.INVALID_ID"));
         }

         final Player var5 = var3;
         if (var2.length == 3 && var2[2].equalsIgnoreCase("enderchest") && var1.hasPermission("invsave.command.invsave.load.enderchest")) {
            this.inventoryManager
               .getPlayerEnderchestInventory(
                  var4,
                  new Callback<Inventory>() {
                     public void onSuccess(Inventory var1x) {
                        var5.getEnderChest().clear();
                        int var2x = 0;

                        for (ItemStack var4x : var1x) {
                           var5.getEnderChest().setItem(var2x, var4x);
                           var2x++;
                        }

                        var5.saveData();
                        var1.sendMessage(
                           Messages.getRowMessage("Inventory.Load.LOADED_ENDERCHEST").replace("%playerName%", var5.getName()).replace("%inventoryID%", var2[1])
                        );
                     }

                     @Override
                     public void onError() {
                        var1.sendMessage(Messages.getRowMessage("Inventory.Load.FAILED_ENDERCHEST"));
                     }
                  }
               );
         } else if (var2.length == 2) {
            this.inventoryManager.getPlayerInventory(var4, new Callback<Inventory>() {
               public void onSuccess(Inventory var1x) {
                  var5.getInventory().clear();
                  int var2x = 0;

                  for (ItemStack var4 : var1x) {
                     var5.getInventory().setItem(var2x, var4);
                     var2x++;
                  }

                  var5.saveData();
                  var1.sendMessage(Messages.getRowMessage("Inventory.Load.LOADED").replace("%playerName%", var5.getName()).replace("%inventoryID%", var2[1]));
               }

               @Override
               public void onError() {
                  var1.sendMessage(Messages.getRowMessage("Inventory.Load.FAILED"));
               }
            });
         }
      }
   }
}
