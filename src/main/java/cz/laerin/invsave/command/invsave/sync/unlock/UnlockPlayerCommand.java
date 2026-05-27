package cz.laerin.invsave.command.invsave.sync.unlock;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.UUIDManager;
import cz.laerin.invsave.manager.InventorySyncManager;
import java.util.UUID;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class UnlockPlayerCommand implements CommandExecutor {
   private final InventorySyncManager inventorySyncManager = InventorySaver.getInstance().getInventorySyncManager();

   public boolean onCommand(final CommandSender var1, Command var2, String var3, String[] var4) {
      if (!InventorySaver.getInstance().isSyncEnabled()) {
         var1.sendMessage(Messages.getRowMessage("General.SYNC_NOT_ENABLED"));
         return true;
      } else if (var4.length == 1) {
         UUIDManager.getUUIDFromName(var4[0], new Callback<UUID>() {
            public void onSuccess(final UUID var1x) {
               if (var1x == null) {
                  var1.sendMessage(Messages.getRowMessage("General.PLAYER_UUID_NOT_FOUND"));
               } else {
                  UnlockPlayerCommand.this.inventorySyncManager.hasPlayerLock(var1x, new Callback<Boolean>() {
                     public void onSuccess(Boolean var1xx) {
                        if (var1xx) {
                           UnlockPlayerCommand.this.inventorySyncManager.removePlayerLock(var1x, new Callback<UUID>() {
                              @Override
                              public void onSuccess() {
                                 var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Unlock.Player.RELEASED"));
                              }

                              @Override
                              public void onError(Exception var1xx) {
                                 var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Unlock.Player.FAILED_TO_RELEASE"));
                                 super.onError(var1xx);
                              }
                           });
                        } else {
                           var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Unlock.Player.PLAYER_NOT_LOCKED"));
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
            }
         });
         return true;
      } else {
         var1.sendMessage(Messages.getRowMessage("Commands.Invsave.Sync.Unlock.Player.HELP"));
         return true;
      }
   }
}
