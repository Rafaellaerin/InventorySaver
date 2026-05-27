package cz.laerin.invsave.command.invsave.sync;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.UUIDManager;
import cz.laerin.invsave.manager.InventorySyncManager;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class SyncLocksCommand implements CommandExecutor {
   private final InventorySyncManager inventorySyncManager = InventorySaver.getInstance().getInventorySyncManager();

   public boolean onCommand(final CommandSender var1, Command var2, String var3, String[] var4) {
      if (!InventorySaver.getInstance().isSyncEnabled()) {
         var1.sendMessage(Messages.getRowMessage("General.SYNC_NOT_ENABLED"));
         return true;
      } else {
         this.inventorySyncManager
            .getPlayerLocks(
               new Callback<List<UUID>>() {
                  public void onSuccess(List<UUID> var1x) {
                     if (var1x.isEmpty()) {
                        var1.sendMessage(Messages.getRowMessage("Sync.Locks.NO_ACTIVE_LOCKS"));
                     } else {
                        var1.sendMessage(Messages.getRowMessage("Sync.Locks.ACTIVE_LOCKS").replace("%count%", String.valueOf(var1x.size())));
                     }

                     for (final UUID var3x : var1x) {
                        UUIDManager.getNameFromUUID(
                           var3x,
                           new Callback<String>() {
                              public void onSuccess(String var1x) {
                                 var1.sendMessage(
                                    Messages.getRowMessage("Sync.Locks.PLAYER_LOCK")
                                       .replace("%playerUUID%", var3.toString())
                                       .replace("%playerName%", var1x)
                                       .replace(
                                          "%state%",
                                          Bukkit.getPlayer(var3) == null
                                             ? Messages.getRowMessage("Sync.Locks.OFFLINE_PLACEHOLDER")
                                             : Messages.getRowMessage("Sync.Locks.ONLINE_PLACEHOLDER")
                                       )
                                 );
                              }
                           }
                        );
                     }
                  }

                  @Override
                  public void onSuccess() {
                     var1.sendMessage(Messages.getRowMessage("Sync.Locks.NO_ACTIVE_LOCKS"));
                  }

                  @Override
                  public void onError(Exception var1x) {
                     var1.sendMessage(Messages.getRowMessage("Sync.Locks.ERROR"));
                  }
               }
            );
         return true;
      }
   }
}
