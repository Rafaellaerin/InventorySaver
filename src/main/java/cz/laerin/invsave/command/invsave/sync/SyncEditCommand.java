package cz.laerin.invsave.command.invsave.sync;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.models.SyncInventory;
import cz.laerin.invsave.manager.InventorySyncManager;
import cz.laerin.invsave.utils.InvSavePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SyncEditCommand implements CommandExecutor {
   private final InventorySyncManager inventorySyncManager = InventorySaver.getInstance().getInventorySyncManager();

   public boolean onCommand(final CommandSender var1, Command var2, String var3, final String[] var4) {
      if (!InventorySaver.getInstance().isSyncEnabled()) {
         var1.sendMessage(Messages.getRowMessage("General.SYNC_NOT_ENABLED"));
         return true;
      } else if (!(var1 instanceof Player)) {
         var1.sendMessage(Messages.getRowMessage("General.PLAYER_ONLY_USE"));
         return true;
      } else if (var4.length != 1 && var4.length != 2) {
         var1.sendMessage(Messages.getRowMessage("Commands.Invsave.Edit.HELP"));
         return true;
      } else {
         this.inventorySyncManager.getPlayerByName(var4[0], new Callback<SyncInventory>() {
            public void onSuccess(SyncInventory var1x) {
               InvSavePlayer var2x = InvSavePlayer.getPlayer((Player)var1);
               if (var2x.getPlayer().getUniqueId().equals(var1x.getUuid())) {
                  var1.sendMessage(Messages.getRowMessage("Sync.Edit.SAME_PLAYER_AS_VIEWER"));
               } else if (var4.length == 2 && var4[1].equalsIgnoreCase("enderchest") && var1.hasPermission("invsave.command.invsave.sync.edit.enderchest")) {
                  SyncEditCommand.this.inventorySyncManager.openPlayerEnderchestInventory(var2x, var1x);
                  var1.sendMessage(Messages.getRowMessage("Sync.Edit.OPEN_ENDERCHEST").replace("%playerName%", var1x.getName()));
               } else if (var4.length == 2) {
                  var1.sendMessage(Messages.getRowMessage("Commands.Invsave.Sync.Edit.HELP"));
               } else {
                  SyncEditCommand.this.inventorySyncManager.openPlayerInventory(var2x, var1x);
                  var1.sendMessage(Messages.getRowMessage("Sync.Edit.OPEN").replace("%playerName%", var1x.getName()));
               }
            }

            @Override
            public void onSuccess() {
               var1.sendMessage(Messages.getRowMessage("Sync.Edit.PLAYER_NOT_FOUND"));
            }
         });
         return true;
      }
   }
}
