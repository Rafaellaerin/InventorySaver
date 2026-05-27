package cz.laerin.invsave.command.invsave;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.UUIDManager;
import cz.laerin.invsave.menu.inventory.InventoryManager;
import cz.laerin.invsave.utils.InvSavePlayer;
import java.util.UUID;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class InvSaveHistoryCommand implements CommandExecutor {
   private final InventoryManager inventoryManager = InventorySaver.getInstance().getInventoryManager();

   InvSaveHistoryCommand() {
   }

   public boolean onCommand(final CommandSender var1, Command var2, String var3, final String[] var4) {
      if (!(var1 instanceof Player)) {
         var1.sendMessage(Messages.getRowMessage("General.PLAYER_ONLY_USE"));
         return true;
      } else if (var4.length != 1 && var4.length != 2) {
         var1.sendMessage(Messages.getRowMessage("Commands.Invsave.History.HELP"));
         return true;
      } else {
         UUIDManager.getUUIDFromName(var4[0], new Callback<UUID>() {
            public void onSuccess(UUID var1x) {
               InvSavePlayer var2x = InvSavePlayer.getPlayer(var1.getName());
               if (var4.length == 1) {
                  InvSaveHistoryCommand.this.inventoryManager.openInventory(var2x, var1x, 1);
                  var1.sendMessage(Messages.getRowMessage("Inventory.History.Open.OPEN").replace("%playerName%", var4[0]));
               } else if (var4[1].equalsIgnoreCase("enderchest") && var1.hasPermission("invsave.command.invsave.history.enderchest")) {
                  InvSaveHistoryCommand.this.inventoryManager.openEnderchestInventory(var2x, var1x, 1);
                  var1.sendMessage(Messages.getRowMessage("Inventory.History.Open.OPEN_ENDERCHEST").replace("%playerName%", var4[0]));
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
}
