package cz.laerin.invsave.command.invsave;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.menu.inventory.InventoryManager;
import cz.laerin.invsave.utils.InvSavePlayer;
import cz.laerin.invsave.utils.InventorySaveCause;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;

public class InvSaveSaveCommand implements CommandExecutor {
   private final InventoryManager inventoryManager = InventorySaver.getInstance().getInventoryManager();

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var4.length != 1 && var4.length != 2) {
         var1.sendMessage(Messages.getRowMessage("Commands.Invsave.Save.HELP"));
         return true;
      }

      InvSavePlayer var5 = InvSavePlayer.getPlayer(var4[0]);
      if (var5 == null) {
         var1.sendMessage(Messages.getRowMessage("Inventory.Save.PLAYER_NOT_ONLINE").replace("%playerName%", var4[0]));
         return true;
      }

      if (var4.length == 1) {
         Inventory var6 = Bukkit.createInventory(var5.getPlayer(), InventoryType.PLAYER);
         var6.setContents(var5.getPlayer().getInventory().getContents());
         this.inventoryManager.saveInventory(var5.getPlayer(), var6, InventorySaveCause.MANUAL, true, new Callback());
         var1.sendMessage(Messages.getRowMessage("Inventory.Save.SAVED").replace("%playerName%", var4[0]));
      } else if (var4[1].equalsIgnoreCase("enderchest") && var1.hasPermission("invsave.command.invsave.save.enderchest")) {
         Inventory var7 = Bukkit.createInventory(var5.getPlayer(), InventoryType.ENDER_CHEST);
         var7.setContents(var5.getPlayer().getEnderChest().getContents());
         this.inventoryManager.saveEnderchestInventory(var5.getPlayer(), var5.getPlayer().getEnderChest(), InventorySaveCause.MANUAL, true, new Callback());
         var1.sendMessage(Messages.getRowMessage("Inventory.Save.ENDERCHEST_SAVED").replace("%playerName%", var4[0]));
      }

      return true;
   }
}
