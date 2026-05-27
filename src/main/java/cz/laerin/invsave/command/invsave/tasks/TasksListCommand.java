package cz.laerin.invsave.command.invsave.tasks;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scheduler.BukkitWorker;

public class TasksListCommand implements CommandExecutor {
   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      var1.sendMessage(Messages.getRowMessage("Inventory.Tasks.List.HEADER_ACTIVE"));

      for (BukkitWorker var6 : Bukkit.getScheduler().getActiveWorkers()) {
         if (var6.getOwner() == InventorySaver.getInstance()) {
            var1.sendMessage(
               Messages.getRowMessage("Inventory.Tasks.List.ITEM_ACTIVE")
                  .replace("%id%", String.valueOf(var6.getTaskId()))
                  .replace("%thread%", var6.getThread().getName())
            );
         }
      }

      var1.sendMessage(Messages.getRowMessage("Inventory.Tasks.List.HEADER_PENDING"));

      for (BukkitTask var8 : Bukkit.getScheduler().getPendingTasks()) {
         if (var8.getOwner() == InventorySaver.getInstance()) {
            var1.sendMessage(Messages.getRowMessage("Inventory.Tasks.List.ITEM_PENDING").replace("%id%", String.valueOf(var8.getTaskId())));
         }
      }

      return true;
   }
}
