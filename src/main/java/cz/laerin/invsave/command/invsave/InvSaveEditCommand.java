package cz.laerin.invsave.command.invsave;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.menu.inventory.InventoryManager;
import cz.laerin.invsave.utils.InvSavePlayer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class InvSaveEditCommand implements CommandExecutor {
   private final InventoryManager inventoryManager = InventorySaver.getInstance().getInventoryManager();

   InvSaveEditCommand() {
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player)) {
         var1.sendMessage(Messages.getRowMessage("General.PLAYER_ONLY_USE"));
         return true;
      }

      if (var4.length != 1 && var4.length != 2) {
         var1.sendMessage(Messages.getRowMessage("Commands.Invsave.Edit.HELP"));
         return true;
      }

      Player var5;
      try {
         var5 = Bukkit.getPlayer(var4[0]);
      } catch (Exception var7) {
         var1.sendMessage(Messages.getRowMessage("Inventory.Edit.PLAYER_NOT_ONLINE").replace("%error_message%", var7.getMessage()));
         return true;
      }

      if (var5 == null) {
         var1.sendMessage(Messages.getRowMessage("Inventory.Edit.PLAYER_NOT_FOUND").replace("%playerName%", var4[0]));
         return true;
      } else {
         InvSavePlayer var6 = InvSavePlayer.getPlayer((Player)var1);
         if (var6.getPlayer().getUniqueId().equals(var5.getUniqueId())) {
            var1.sendMessage(Messages.getRowMessage("Inventory.Edit.SAME_PLAYER_AS_VIEWER"));
            return true;
         } else if (var4.length == 2 && var4[1].equalsIgnoreCase("enderchest") && var1.hasPermission("invsave.command.invsave.edit.enderchest")) {
            this.inventoryManager.openPlayerOnlineEnderchestInventory(var6, var5);
            var1.sendMessage(Messages.getRowMessage("Inventory.Edit.OPEN_ENDERCHEST").replace("%playerName%", var5.getName()));
            return true;
         } else if (var4.length == 2) {
            var1.sendMessage(Messages.getRowMessage("Commands.Invsave.View.HELP"));
            return true;
         } else {
            this.inventoryManager.openPlayerOnlineInventory(var6, var5);
            var1.sendMessage(Messages.getRowMessage("Inventory.Edit.OPEN").replace("%playerName%", var5.getName()));
            return true;
         }
      }
   }
}
