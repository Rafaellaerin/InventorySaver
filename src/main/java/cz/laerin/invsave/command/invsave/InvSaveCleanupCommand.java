package cz.laerin.invsave.command.invsave;

import cz.laerin.invsave.InventorySaver;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class InvSaveCleanupCommand implements CommandExecutor {
   private final InventorySaver plugin = InventorySaver.getInstance();

   @Override
   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      this.plugin.getDBManager().runDeletes();
      this.plugin.getBackupManager().pruneOldBackups();
      sender.sendMessage(color("&8[&6InventorySaver&8] &aCleanup started. Old history rows and backup files will be pruned by config."));
      return true;
   }

   private static String color(String message) {
      return ChatColor.translateAlternateColorCodes('&', message);
   }
}
