package cz.laerin.invsave.command.invsave.sync;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.manager.InventorySyncManager;
import cz.laerin.invsave.versions.NMSPlayer;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class SyncImportCommand implements CommandExecutor {
   private final InventorySyncManager inventorySyncManager = InventorySaver.getInstance().getInventorySyncManager();

   public boolean onCommand(final CommandSender var1, Command var2, String var3, String[] var4) {
      if (!InventorySaver.getInstance().isSyncEnabled()) {
         var1.sendMessage(Messages.getRowMessage("General.SYNC_NOT_ENABLED"));
         return true;
      } else if (var1 instanceof Player) {
         var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Import.CONSOLE_USE_ONLY"));
         return true;
      } else if (Bukkit.getOnlinePlayers().size() != 0) {
         var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Import.NEED_EMPTY_SERVER"));
         return true;
      } else {
         final int var5 = Bukkit.getOfflinePlayers().length;
         var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Import.STARTED").replace("%players%", String.valueOf(var5)));
         (new BukkitRunnable() {
               int counter = 0;
               long lastTimeMs = System.currentTimeMillis();

               public void run() {
                  int var1x = this.counter + 10;
                  if (var1x > var5) {
                     var1x = var5;
                  }

                  for (int var2x = this.counter; var2x < var1x; var2x++) {
                     final OfflinePlayer var3x = Bukkit.getOfflinePlayers()[var2x];
                     this.counter++;

                     try {
                        NMSPlayer.getOfflinePlayer(var3x.getName(), var3x.getUniqueId(), new Callback<Player>() {
                           public void onSuccess(Player var1x) {
                              SyncImportCommand.this.importPlayer(var1, var3x, var1x);
                           }

                           @Override
                           public void onError() {
                              var1.sendMessage(Messages.getRowMessage("General.PLAYER_UUID_NOT_FOUND"));
                           }
                        });
                     } catch (Exception var5x) {
                        var1.sendMessage(Messages.getRowMessage("Inventory.Load.UNKNOWN_ERROR_MESSAGE").replace("%error_message%", var5x.getMessage()));
                        var5x.printStackTrace();
                     }

                     if (this.counter == var5) {
                        var1.sendMessage(Messages.getRowMessage("Inventory.Sync.Import.FINISHED").replace("%players%", String.valueOf(this.counter)));
                        this.cancel();
                        return;
                     }

                     if (System.currentTimeMillis() > this.lastTimeMs + 10000L) {
                        this.lastTimeMs = System.currentTimeMillis();
                        var1.sendMessage(
                           Messages.getRowMessage("Inventory.Sync.Import.PARTLY_FINISHED")
                              .replace("%players%", String.valueOf(this.counter))
                              .replace("%totalPlayers%", String.valueOf(var5))
                        );
                        var1.sendMessage(String.format("Saved %d of %d players.", this.counter, var5));
                     }
                  }
               }
            })
            .runTaskTimer(InventorySaver.getInstance(), 0L, 20L);
         return true;
      }
   }

   private void importPlayer(final CommandSender var1, final OfflinePlayer var2, Player var3) {
      if (var3 == null) {
         var1.sendMessage(String.format(Messages.getRowMessage("Inventory.Sync.Import.FAILED_TO_LOAD_PLAYER"), var2.getName()));
      } else {
         World var4 = null;
         if (InventorySaver.getInstance().getConfig().getBoolean("Sync.General.perWorld")) {
            var4 = var3.getWorld();
         }

         this.inventorySyncManager.saveAll(var3, var4, new Callback<Void>() {
            @Override
            public void onError() {
               super.onError();
               var1.sendMessage(String.format(Messages.getRowMessage("Inventory.Sync.Import.FAILED_TO_SAVE_PLAYER"), var2.getName()));
            }

            @Override
            public void onError(Exception var1x) {
               super.onError(var1x);
               var1.sendMessage(String.format(Messages.getRowMessage("Inventory.Sync.Import.FAILED_TO_SAVE_PLAYER"), var2.getName()));
            }

            public void onError(Void var1x) {
               super.onError(var1x);
               var1.sendMessage(String.format(Messages.getRowMessage("Inventory.Sync.Import.FAILED_TO_SAVE_PLAYER"), var2.getName()));
            }
         });
      }
   }
}
