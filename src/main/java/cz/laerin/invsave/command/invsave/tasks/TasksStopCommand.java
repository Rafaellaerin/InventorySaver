package cz.laerin.invsave.command.invsave.tasks;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class TasksStopCommand implements CommandExecutor {
   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      Bukkit.getScheduler().cancelTasks(InventorySaver.getInstance());
      var1.sendMessage(Messages.getRowMessage("Inventory.Tasks.Stop.STOPPED"));
      return true;
   }
}
