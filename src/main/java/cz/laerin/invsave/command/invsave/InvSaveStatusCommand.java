package cz.laerin.invsave.command.invsave;

import cz.laerin.invsave.InventorySaver;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class InvSaveStatusCommand implements CommandExecutor {
   private final InventorySaver plugin = InventorySaver.getInstance();

   @Override
   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      sender.sendMessage(color("&8&m----------------&r &6InventorySaver Status &8&m----------------"));
      sender.sendMessage(color("&ePlugin: &f" + this.plugin.getDescription().getVersion() + " &7by Laerin"));
      sender.sendMessage(color("&eServer: &f" + Bukkit.getName() + " " + Bukkit.getBukkitVersion()));
      sender.sendMessage(color("&eOnline players: &f" + Bukkit.getOnlinePlayers().size()));
      sender.sendMessage(color("&eHistory database: &f" + this.plugin.getConfig().getString("Database.engine", "sqllite")
         + " &7connected=&f" + this.plugin.getDBManager().isConnected()));
      sender.sendMessage(color("&eHistory prefix: &f" + this.plugin.getDBManager().getPrefix()));
      sender.sendMessage(color("&eSync: &f" + this.plugin.isSyncEnabled()
         + " &7connected=&f" + (this.plugin.getSyncDBManager() != null && this.plugin.getSyncDBManager().isConnected())));
      sender.sendMessage(color("&eVault economy: &f" + this.plugin.isEconomyEnabled()));
      sender.sendMessage(color("&eScheduled backups: &f" + this.plugin.getBackupManager().isScheduled()
         + " &7keep=&f" + this.plugin.getConfig().getInt("Maintenance.Backup.keep", 10)));
      sender.sendMessage(color("&eData folder: &f" + this.plugin.getDataFolder().getAbsolutePath()));
      sender.sendMessage(color("&8&m----------------------------------------------------"));
      return true;
   }

   private static String color(String message) {
      return ChatColor.translateAlternateColorCodes('&', message);
   }
}
