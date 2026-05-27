package cz.laerin.invsave.command.invsave;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.helpers.GeneralHelper;
import cz.laerin.invsave.menu.inventory.MenuManager;
import java.util.TimeZone;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class InvSaveReloadCommand implements CommandExecutor {
   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      InventorySaver.getInstance().getConfiguration().loadDefaultConfig();
      InventorySaver.getInstance().getMessages().loadGeneralMessages();
      MenuManager.clearCache();
      if (InventorySaver.getInstance().getBackupManager() != null) {
         InventorySaver.getInstance().getBackupManager().reload();
      }

      new GeneralHelper();
      String var5 = InventorySaver.getInstance().getConfig().getString("General.timezone", "default");
      if (!var5.equalsIgnoreCase("default")) {
         TimeZone.setDefault(TimeZone.getTimeZone(var5));
         InventorySaver.getInstance()
            .getLogger()
            .info(String.format("%s use different timezone (%s), please restart the server to take effect.", InventorySaver.getInstance().getName(), var5));
      }

      var1.sendMessage(Messages.getRowMessage("Inventory.Reload.RELOADED"));
      return true;
   }
}
