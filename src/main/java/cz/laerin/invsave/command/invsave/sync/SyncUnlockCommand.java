package cz.laerin.invsave.command.invsave.sync;

import cz.laerin.invsave.command.invsave.sync.unlock.UnlockAllCommand;
import cz.laerin.invsave.command.invsave.sync.unlock.UnlockPlayerCommand;
import cz.laerin.invsave.commands.BaseExecutor;
import cz.laerin.invsave.configuration.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

public class SyncUnlockCommand extends BaseExecutor {
   public SyncUnlockCommand() {
      this.register(new String[]{"player"}, new UnlockPlayerCommand(), "invsave.command.invsave.sync.unlock.player");
      this.register(new String[]{"all"}, new UnlockAllCommand(), "invsave.command.invsave.sync.unlock.all");
   }

   @Override
   public boolean executeCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!var1.hasPermission("invsave.command.invsave.sync.unlock.help")) {
         var1.sendMessage(Messages.getRowMessage("General.PLAYER_NOT_PERMISSION"));
         return true;
      } else {
         this.sendHelp(var1, var2, var4, "Sync.Unlock");
         return true;
      }
   }
}
