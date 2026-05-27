package cz.laerin.invsave.command.invsave.sync.unlock;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.manager.InventorySyncManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class UnlockAllCommand implements CommandExecutor {
   private final InventorySyncManager inventorySyncManager = InventorySaver.getInstance().getInventorySyncManager();

   public boolean onCommand(final CommandSender var1, Command var2, String var3, String[] var4) {
      if (!InventorySaver.getInstance().isSyncEnabled()) {
         var1.sendMessage(Messages.getRowMessage("General.SYNC_NOT_ENABLED"));
         return true;
      } else {
         this.inventorySyncManager.removeAllLocks(new Callback<Void>() {
            @Override
            public void onSuccess() {
               var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Unlock.All.RELEASED"));
            }

            @Override
            public void onError(Exception var1x) {
               var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Unlock.All.FAILED_TO_RELEASE"));
               super.onError(var1x);
            }
         });
         return true;
      }
   }
}
