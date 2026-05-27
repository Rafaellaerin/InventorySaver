package cz.laerin.invsave.helpers;

import cz.laerin.invsave.InventorySaver;
import org.bukkit.configuration.file.FileConfiguration;

public class GeneralHelper {
   public static String DATE_FORMAT;

   public GeneralHelper() {
      FileConfiguration var1 = InventorySaver.getInstance().getConfig();
      DATE_FORMAT = var1.getString("General.dateTimeFormat");
   }
}
