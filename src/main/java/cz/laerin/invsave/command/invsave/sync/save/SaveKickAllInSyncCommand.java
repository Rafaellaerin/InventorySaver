package cz.laerin.invsave.command.invsave.sync.save;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.manager.InventorySyncManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SaveKickAllInSyncCommand implements CommandExecutor {
   private final InventorySyncManager inventorySyncManager = InventorySaver.getInstance().getInventorySyncManager();

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!InventorySaver.getInstance().isSyncEnabled()) {
         var1.sendMessage(Messages.getRowMessage("General.SYNC_NOT_ENABLED"));
         return true;
      }

      String var5 = String.valueOf(Bukkit.getOnlinePlayers().size());
      var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Save.KickAllInSync.SAVING").replace("%players%", var5));
      this.inventorySyncManager.saveAllPlayers();

      for (Player var7 : Bukkit.getOnlinePlayers()) {
         var7.kickPlayer(Messages.getRowMessage("Kick.SAVE_ALL_IN_SYNC"));
      }

      var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Save.KickAllInSync.SAVED").replace("%players%", var5));
      return true;
   }
}
