package cz.laerin.invsave.command.invsave;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.menu.inventory.InventoryManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class InvSaveDeleteCommand implements CommandExecutor {
   private final InventoryManager inventoryManager = InventorySaver.getInstance().getInventoryManager();

   InvSaveDeleteCommand() {
   }

   public boolean onCommand(final CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player)) {
         var1.sendMessage(Messages.getRowMessage("General.PLAYER_ONLY_USE"));
         return true;
      }

      if (var4.length != 1 && var4.length != 2) {
         var1.sendMessage(Messages.getRowMessage("Commands.Invsave.Delete.HELP"));
         return true;
      }

      int var5 = -1;

      try {
         var5 = Integer.parseInt(var4[0]);
      } catch (NumberFormatException var7) {
         var1.sendMessage(Messages.getRowMessage("Inventory.Delete.INVALID_ID"));
      }

      if (var4.length == 2 && var4[1].equalsIgnoreCase("enderchest") && var1.hasPermission("invsave.command.invsave.delete.enderchest")) {
         this.inventoryManager.deleteEnderchestInventory(var5, new Callback<Boolean>() {
            public void onSuccess(Boolean var1x) {
               if (var1x) {
                  var1.sendMessage(Messages.getRowMessage("Inventory.Delete.ENDERCHEST_DELETED"));
               } else {
                  var1.sendMessage(Messages.getRowMessage("Inventory.Delete.ENDERCHEST_NOT_EXIST"));
               }
            }

            @Override
            public void onError() {
               var1.sendMessage(Messages.getRowMessage("Inventory.Delete.FAILED_TO_DELETE_ENDERCHEST_INVENTORY"));
            }
         });
      } else {
         this.inventoryManager.deleteInventory(var5, new Callback<Boolean>() {
            public void onSuccess(Boolean var1x) {
               if (var1x) {
                  var1.sendMessage(Messages.getRowMessage("Inventory.Delete.INVENTORY_DELETED"));
               } else {
                  var1.sendMessage(Messages.getRowMessage("Inventory.Delete.INVENTORY_NOT_EXIST"));
               }
            }

            @Override
            public void onError() {
               var1.sendMessage(Messages.getRowMessage("Inventory.Delete.FAILED_TO_DELETE_INVENTORY"));
            }
         });
      }

      return true;
   }
}
