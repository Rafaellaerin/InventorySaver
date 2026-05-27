package cz.laerin.invsave.database.managers;

import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.connectors.DBConnector;
import cz.laerin.invsave.utils.InventorySaveCause;
import cz.laerin.invsave.utils.database.DBInventory;
import java.util.List;
import java.util.UUID;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public interface DBManager extends DBConnector {
   void getPlayerInventories(UUID var1, int var2, Callback<List<DBInventory>> var3);

   void getPlayerEnderchestInventories(UUID var1, int var2, Callback<List<DBInventory>> var3);

   void saveInventory(Player var1, Inventory var2, InventorySaveCause var3, String var4, Callback var5);

   void saveEnderchestInventory(Player var1, Inventory var2, InventorySaveCause var3, String var4, Callback var5);

   void getPlayerInventory(Integer var1, Callback<Inventory> var2);

   void getPlayerEnderchestInventory(Integer var1, Callback<Inventory> var2);

   void savePlayer(Player var1, Callback var2);

   void setup();

   void deleteInventory(Integer var1, Callback<Boolean> var2);

   void deleteEnderchestInventory(Integer var1, Callback<Boolean> var2);

   void getPlayerPreviousInventory(Integer var1, UUID var2, Callback<DBInventory> var3);

   void getPlayerNextInventory(Integer var1, UUID var2, Callback<DBInventory> var3);

   void getPlayerPreviousEnderchestInventory(Integer var1, UUID var2, Callback<DBInventory> var3);

   void getPlayerNextEnderchestInventory(Integer var1, UUID var2, Callback<DBInventory> var3);

   String getPrefix();

   void runDeletes();

   void createTables();

   void deleteAutosaveData();

   void deleteLoginData();

   void deleteLogoutData();

   void deleteManualData();

   void deleteDeathData();

   void deleteWorldChangeData();

   void createAccountsTable();

   void createInventoriesTable();

   void createEnderchestInventoriesTable();

   void createWorldsTable();

   void createDeathReasonsTable();

   void createPlayerInformationTable();

   void createPlayerDeathReasonsTable();

   default GameMode getGamemode(int gamemode) {
      switch (gamemode) {
         case 0:
            return GameMode.SURVIVAL;
         case 1:
            return GameMode.CREATIVE;
         case 2:
            return GameMode.ADVENTURE;
         case 3:
            return GameMode.SPECTATOR;
         default:
            return null;
      }
   }
}
