package cz.laerin.invsave.command.invsave;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.UUIDManager;
import cz.laerin.invsave.menu.inventory.InventoryManager;
import cz.laerin.invsave.utils.InvSavePlayer;
import cz.laerin.invsave.versions.NMSPlayer;
import java.util.UUID;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class InvSaveViewCommand implements CommandExecutor {
   private final InventoryManager inventoryManager = InventorySaver.getInstance().getInventoryManager();

   InvSaveViewCommand() {
   }

   public boolean onCommand(final CommandSender var1, Command var2, String var3, final String[] var4) {
      if (!(var1 instanceof Player)) {
         var1.sendMessage(Messages.getRowMessage("General.PLAYER_ONLY_USE"));
         return true;
      }

      if (var4.length == 1 || var4.length == 2) {
         UUIDManager.getUUIDFromName(var4[0], new Callback<UUID>() {
            public void onSuccess(UUID var1x) {
               try {
                  NMSPlayer.getOfflinePlayer(var4[0], var1x, new Callback<Player>() {
                     public void onSuccess(Player var1x) {
                        if (var1x == null) {
                           var1.sendMessage(Messages.getRowMessage("Inventory.View.PLAYER_NOT_FOUND").replace("%playerName%", var4[0]));
                        } else {
                           InvSavePlayer var2x = InvSavePlayer.getPlayer((Player)var1);
                           if (var4.length == 2 && var4[1].equalsIgnoreCase("enderchest") && var1.hasPermission("invsave.command.invsave.view.enderchest")) {
                              InvSaveViewCommand.this.inventoryManager.openPlayerOfflineEnderInventory(var2x, var1x);
                              var1.sendMessage(Messages.getRowMessage("Inventory.View.OPEN_ENDERCHEST").replace("%playerName%", var1x.getName()));
                           } else if (var4.length == 2) {
                              var1.sendMessage(Messages.getRowMessage("Commands.Invsave.View.HELP"));
                           } else {
                              InvSaveViewCommand.this.inventoryManager.openPlayerOfflineInventory(var2x, var1x);
                              var1.sendMessage(Messages.getRowMessage("Inventory.View.OPEN").replace("%playerName%", var1x.getName()));
                           }
                        }
                     }

                     @Override
                     public void onError() {
                        var1.sendMessage(Messages.getRowMessage("General.PLAYER_UUID_NOT_FOUND"));
                     }
                  });
               } catch (Exception var3x) {
                  var1.sendMessage(Messages.getRowMessage("Inventory.View.UNKNOWN_ERROR_MESSAGE").replace("%error_message%", var3x.getMessage()));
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
      }

      var1.sendMessage(Messages.getRowMessage("Commands.Invsave.View.HELP"));
      return true;
   }
}
