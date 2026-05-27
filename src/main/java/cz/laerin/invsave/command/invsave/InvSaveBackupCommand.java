package cz.laerin.invsave.command.invsave;

import cz.laerin.invsave.InventorySaver;
import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.scheduler.BukkitRunnable;

public class InvSaveBackupCommand implements CommandExecutor {
   private static final DecimalFormat SIZE_FORMAT = new DecimalFormat("#0.00");
   private final InventorySaver plugin = InventorySaver.getInstance();

   @Override
   public boolean onCommand(final CommandSender sender, Command command, String label, String[] args) {
      sender.sendMessage(color("&8[&6InventorySaver&8] &7Creating backup..."));
      new BukkitRunnable() {
         @Override
         public void run() {
            try {
               final File backup = InvSaveBackupCommand.this.plugin.getBackupManager().createBackup("manual");
               Bukkit.getScheduler().runTask(InvSaveBackupCommand.this.plugin, () -> sender.sendMessage(
                  color(
                     "&8[&6InventorySaver&8] &aBackup created: &f"
                        + backup.getName()
                        + " &7("
                        + SIZE_FORMAT.format(backup.length() / 1024.0D / 1024.0D)
                        + " MB)"
                  )
               ));
            } catch (final IOException var2) {
               Bukkit.getScheduler().runTask(InvSaveBackupCommand.this.plugin, () -> sender.sendMessage(
                  color("&8[&6InventorySaver&8] &cBackup failed: &f" + var2.getMessage())
               ));
            }
         }
      }.runTaskAsynchronously(this.plugin);
      return true;
   }

   private static String color(String message) {
      return ChatColor.translateAlternateColorCodes('&', message);
   }
}
