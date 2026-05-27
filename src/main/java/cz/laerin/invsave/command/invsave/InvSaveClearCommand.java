package cz.laerin.invsave.command.invsave;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.UUIDManager;
import cz.laerin.invsave.menu.inventory.InventoryManager;
import cz.laerin.invsave.utils.InventorySaveCause;
import cz.laerin.invsave.versions.NMSPlayer;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class InvSaveClearCommand implements CommandExecutor {
   public boolean onCommand(final CommandSender var1, Command var2, String var3, final String[] var4) {
      if (!this.isValidArguments(var4)) {
         var1.sendMessage(Messages.getRowMessage("Commands.Invsave.Clear.HELP"));
         return true;
      } else if (InventorySaver.getInstance().getConfig().getBoolean("Safety.require-clear-confirm", true) && !this.isConfirmed(var4)) {
         var1.sendMessage(Messages.getRowMessage("Inventory.Clear.CONFIRM_REQUIRED"));
         return true;
      } else {
         UUIDManager.getUUIDFromName(var4[0], new Callback<UUID>() {
            public void onSuccess(UUID var1x) {
               Player var2x = Bukkit.getPlayer(var4[0]);
               if (var2x == null) {
                  try {
                     NMSPlayer.getOfflinePlayer(var4[0], var1x, new Callback<Player>() {
                        public void onSuccess(Player var1x) {
                           InvSaveClearCommand.this.clearInventory(var1, var4, var1x, true);
                        }

                        @Override
                        public void onError() {
                           var1.sendMessage(Messages.getRowMessage("General.PLAYER_UUID_NOT_FOUND"));
                        }
                     });
                  } catch (Exception var4x) {
                     var1.sendMessage(Messages.getRowMessage("Inventory.Load.UNKNOWN_ERROR_MESSAGE").replace("%error_message%", var4x.getMessage()));
                     var4x.printStackTrace();
                  }
               } else {
                  InvSaveClearCommand.this.clearInventory(var1, var4, var2x, false);
               }
            }

            @Override
            public void onSuccess() {
               var1.sendMessage(Messages.getRowMessage("General.PLAYER_UUID_NOT_FOUND"));
            }

            @Override
            public void onError() {
               var1.sendMessage(Messages.getRowMessage("General.PLAYER_UUID_ERROR"));
            }
         });
         return true;
      }
   }

   private void clearInventory(CommandSender var1, String[] var2, Player var3, boolean var4) {
      if (var3 == null) {
         var1.sendMessage(Messages.getRowMessage("Inventory.Clear.OFFLINE_PLAYER_NOT_FOUND").replace("%playerName%", var2[0]));
      } else {
         boolean var5 = this.isEnderchest(var2);
         if (var5 && !var1.hasPermission("invsave.command.invsave.clear.enderchest")) {
            var1.sendMessage(Messages.getRowMessage("General.PLAYER_NOT_PERMISSION"));
            return;
         }

         if (InventorySaver.getInstance().getConfig().getBoolean("Safety.backup-before-clear", true)) {
            this.backupAndClear(var1, var2, var3, var4, var5);
         } else {
            this.performClear(var1, var2, var3, var4, var5);
         }
      }
   }

   private void backupAndClear(final CommandSender var1, final String[] var2, final Player var3, final boolean var4, final boolean var5) {
      final InventorySaver var6 = InventorySaver.getInstance();
      final InventoryManager var7 = var6.getInventoryManager();
      var7.savePlayer(var3, new Callback<Object>() {
         @Override
         public void onSuccess() {
            Callback<Object> var1x = new Callback<Object>() {
               private boolean failed;

               @Override
               public void onError(Exception var1xx) {
                  this.failed = true;
               }

               @Override
               public void onError() {
                  this.failed = true;
               }

               @Override
               public void onSuccess() {
                  Bukkit.getScheduler().runTask(var6, () -> {
                     if (this.failed) {
                        var1.sendMessage(Messages.getRowMessage("Inventory.Clear.BACKUP_FAILED").replace("%playerName%", var2[0]));
                     } else {
                        InvSaveClearCommand.this.performClear(var1, var2, var3, var4, var5);
                     }
                  });
               }
            };

            if (var5) {
               var7.saveEnderchestInventory(var3, var3.getEnderChest(), InventorySaveCause.MANUAL, true, var1x);
            } else {
               var7.saveInventory(var3, var3.getInventory(), InventorySaveCause.MANUAL, true, var1x);
            }
         }
      });
   }

   private void performClear(CommandSender var1, String[] var2, Player var3, boolean var4, boolean var5) {
      if (var5) {
         var3.getEnderChest().clear();
         if (var4) {
            var3.saveData();
            var1.sendMessage(Messages.getRowMessage("Inventory.Clear.ENDERCHEST_CLEARED_OFFLINE").replace("%playerName%", var2[0]));
         } else {
            var1.sendMessage(Messages.getRowMessage("Inventory.Clear.ENDERCHEST_CLEARED_ONLINE").replace("%playerName%", var2[0]));
         }
      } else {
         var3.getInventory().clear();
         if (var4) {
            var3.saveData();
            var1.sendMessage(Messages.getRowMessage("Inventory.Clear.CLEARED_OFFLINE").replace("%playerName%", var2[0]));
         } else {
            var1.sendMessage(Messages.getRowMessage("Inventory.Clear.CLEARED_ONLINE").replace("%playerName%", var2[0]));
         }
      }
   }

   private boolean isValidArguments(String[] var1) {
      if (var1.length < 1 || var1.length > 3) {
         return false;
      }

      if (var1.length == 1) {
         return true;
      }

      if (var1.length == 2) {
         return var1[1].equalsIgnoreCase("enderchest") || var1[1].equalsIgnoreCase("confirm");
      }

      return this.isEnderchest(var1) && this.isConfirmed(var1);
   }

   private boolean isEnderchest(String[] var1) {
      for (int var2 = 1; var2 < var1.length; var2++) {
         if (var1[var2].equalsIgnoreCase("enderchest")) {
            return true;
         }
      }

      return false;
   }

   private boolean isConfirmed(String[] var1) {
      for (int var2 = 1; var2 < var1.length; var2++) {
         if (var1[var2].equalsIgnoreCase("confirm")) {
            return true;
         }
      }

      return false;
   }
}
