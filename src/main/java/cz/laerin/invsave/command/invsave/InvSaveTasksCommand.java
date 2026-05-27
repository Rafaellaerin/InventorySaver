package cz.laerin.invsave.command.invsave;

import cz.laerin.invsave.command.invsave.tasks.TasksListCommand;
import cz.laerin.invsave.command.invsave.tasks.TasksStopCommand;
import cz.laerin.invsave.commands.BaseExecutor;
import cz.laerin.invsave.configuration.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

public class InvSaveTasksCommand extends BaseExecutor {
   public InvSaveTasksCommand() {
      this.register(new String[]{"stop"}, new TasksStopCommand(), "invsave.command.invsave.tasks.stop");
      this.register(new String[]{"list"}, new TasksListCommand(), "invsave.command.invsave.tasks.list");
   }

   @Override
   public boolean executeCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!var1.hasPermission("invsave.command.invsave.tasks.help")) {
         var1.sendMessage(Messages.getRowMessage("General.PLAYER_NOT_PERMISSION"));
         return true;
      } else {
         this.sendHelp(var1, var2, var4, "Tasks");
         return true;
      }
   }
}
