package cz.laerin.invsave.database.managers.sync;

import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.connectors.DBConnector;
import cz.laerin.invsave.database.models.SyncInventory;
import java.util.List;
import java.util.UUID;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitTask;

public interface SyncDBManager extends DBConnector {
   void createTables();

   void createPlayersTable();

   void createLocksTable();

   void createInventoriesTable();

   void createEnderchestInventoriesTable();

   void createVaultTable();

   BukkitTask hasLock(UUID var1, Callback<Boolean> var2);

   BukkitTask addLock(UUID var1, Callback<UUID> var2);

   BukkitTask removeLock(UUID var1, Callback<UUID> var2);

   BukkitTask removeAllLocks(Callback<Void> var1);

   List<UUID> getLocks();

   BukkitTask getLocks(Callback<List<UUID>> var1);

   BukkitTask loadPlayerData(UUID var1, World var2, Callback<SyncInventory> var3);

   BukkitTask loadInventory(UUID var1, World var2, Callback<SyncInventory> var3);

   BukkitTask loadEnderchest(UUID var1, World var2, Callback<SyncInventory> var3);

   BukkitTask loadEconomyAccount(UUID var1, World var2, Callback<SyncInventory> var3);

   BukkitTask savePlayerData(SyncInventory var1, World var2, Callback var3);

   BukkitTask saveInventory(SyncInventory var1, World var2, Callback var3);

   BukkitTask saveEnderchest(SyncInventory var1, World var2, Callback var3);

   BukkitTask saveEconomyAccount(SyncInventory var1, World var2, Callback var3);

   void saveAllData(SyncInventory var1, World var2);

   BukkitTask getPlayerData(String var1, Callback<SyncInventory> var2);

   BukkitTask getInventory(UUID var1, Callback<SyncInventory> var2);

   BukkitTask getEnderchest(UUID var1, Callback<SyncInventory> var2);

   void setup();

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
