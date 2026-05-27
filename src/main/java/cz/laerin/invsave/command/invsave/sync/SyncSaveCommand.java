package cz.laerin.invsave.command.invsave.sync;

import cz.laerin.invsave.command.invsave.sync.save.SaveKickAllInSyncCommand;
import cz.laerin.invsave.commands.BaseExecutor;
import cz.laerin.invsave.configuration.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

public class SyncSaveCommand extends BaseExecutor {
   public SyncSaveCommand() {
      this.register(new String[]{"kickallinsync"}, new SaveKickAllInSyncCommand(), "invsave.command.invsave.sync.save.kickallinsync");
   }

   @Override
   public boolean executeCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!var1.hasPermission("invsave.command.invsave.sync.save.help")) {
         var1.sendMessage(Messages.getRowMessage("General.PLAYER_NOT_PERMISSION"));
         return true;
      } else {
         this.sendHelp(var1, var2, var4, "Sync.Save");
         return true;
      }
   }
}
