package cz.laerin.invsave.command.invsave;

import cz.laerin.invsave.command.invsave.sync.SyncEditCommand;
import cz.laerin.invsave.command.invsave.sync.SyncImportCommand;
import cz.laerin.invsave.command.invsave.sync.SyncLocksCommand;
import cz.laerin.invsave.command.invsave.sync.SyncMigrateCommand;
import cz.laerin.invsave.command.invsave.sync.SyncSaveCommand;
import cz.laerin.invsave.command.invsave.sync.SyncUnlockCommand;
import cz.laerin.invsave.commands.BaseExecutor;
import cz.laerin.invsave.configuration.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

public class InvSaveSyncCommand extends BaseExecutor {
   public InvSaveSyncCommand() {
      this.register(new String[]{"save"}, new SyncSaveCommand(), "invsave.command.invsave.sync.save");
      this.register(new String[]{"edit"}, new SyncEditCommand(), "invsave.command.invsave.sync.edit");
      this.register(new String[]{"locks"}, new SyncLocksCommand(), "invsave.command.invsave.sync.locks");
      this.register(new String[]{"unlock"}, new SyncUnlockCommand(), "invsave.command.invsave.sync.unlock");
      this.register(new String[]{"import"}, new SyncImportCommand(), "invsave.command.invsave.sync.import");
      this.register(new String[]{"migrate"}, new SyncMigrateCommand(), "invsave.command.invsave.sync.migrate");
   }

   @Override
   public boolean executeCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!var1.hasPermission("invsave.command.invsave.sync.help")) {
         var1.sendMessage(Messages.getRowMessage("General.PLAYER_NOT_PERMISSION"));
         return true;
      } else {
         this.sendHelp(var1, var2, var4, "Sync");
         return true;
      }
   }
}
