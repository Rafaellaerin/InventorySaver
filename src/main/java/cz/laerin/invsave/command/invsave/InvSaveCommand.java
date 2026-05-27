package cz.laerin.invsave.command.invsave;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.commands.BaseExecutor;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.utils.CommandUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public class InvSaveCommand extends BaseExecutor implements TabCompleter {
   private final List<OfflinePlayer> offlinePlayersCache = new ArrayList<>();
   private final boolean useOfflinePlayers = InventorySaver.getInstance().getConfig().getBoolean("General.useOfflinePlayers");

   public InvSaveCommand() {
      if (this.useOfflinePlayers) {
         for (OfflinePlayer offlinePlayer : Bukkit.getOfflinePlayers()) {
            this.offlinePlayersCache.add(offlinePlayer);
         }
      }

      this.register(new String[]{"history"}, new InvSaveHistoryCommand(), "invsave.command.invsave.history", this.getHistoryTabs());
      this.register(new String[]{"save"}, new InvSaveSaveCommand(), "invsave.command.invsave.save", this.getSaveTabs());
      this.register(new String[]{"saveall"}, new InvSaveSaveAllCommand(), "invsave.command.invsave.saveall", this.getSaveAllTabs());
      this.register(new String[]{"clear"}, new InvSaveClearCommand(), "invsave.command.invsave.clear", this.getClearTabs());
      this.register(new String[]{"reload"}, new InvSaveReloadCommand(), "invsave.command.invsave.reload");
      this.register(new String[]{"status"}, new InvSaveStatusCommand(), "invsave.command.invsave.status");
      this.register(new String[]{"backup"}, new InvSaveBackupCommand(), "invsave.command.invsave.backup");
      this.register(new String[]{"cleanup"}, new InvSaveCleanupCommand(), "invsave.command.invsave.cleanup");
      this.register(new String[]{"view"}, new InvSaveViewCommand(), "invsave.command.invsave.view", this.getViewTabs());
      this.register(new String[]{"edit"}, new InvSaveEditCommand(), "invsave.command.invsave.edit", this.getEditTabs());
      this.register(new String[]{"load"}, new InvSaveLoadCommand(), "invsave.command.invsave.load", this.getLoadTabs());
      this.register(new String[]{"delete"}, new InvSaveDeleteCommand(), "invsave.command.invsave.delete", this.getDeleteTabs());
      this.register(new String[]{"search"}, new InvSaveSearchCommand(), "invsave.command.invsave.search", this.getSearchTabs());
      this.register(new String[]{"tasks"}, new InvSaveTasksCommand(), "invsave.command.invsave.tasks", this.getStopTabs());
      this.register(new String[]{"sync"}, new InvSaveSyncCommand(), "invsave.command.invsave.sync", this.getSyncTabs());
   }

   @Override
   public boolean executeCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!var1.hasPermission("invsave.command.invsave.help")) {
         var1.sendMessage(Messages.getRowMessage("General.PLAYER_NOT_PERMISSION"));
         return true;
      } else {
         this.sendHelp(var1, var2, var4);
         return true;
      }
   }

   public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
      ArrayList<String> var5 = new ArrayList<>();
      ArrayList<String> var6 = new ArrayList<>();
      if (var4.length == 1) {
         for (Entry var8 : this.getCommands().entrySet()) {
            if (var1.hasPermission(((CommandUtil)var8.getValue()).getPermission())) {
               var5.add((String)var8.getKey());
            }
         }

         if (!var4[0].equals("")) {
            for (String var20 : var5) {
               if (var20.toLowerCase().startsWith(var4[0].toLowerCase())) {
                  var6.add(var20);
               }
            }

            Collections.sort(var6);
            return var6;
         }
      }

      if (var4.length < 2) {
         Collections.sort(var5);
         return var5;
      }

      CommandUtil var16 = null;

      for (Entry var9 : this.getCommands().entrySet()) {
         if (((String)var9.getKey()).equals(var4[0]) && var1.hasPermission(((CommandUtil)var9.getValue()).getPermission())) {
            var16 = (CommandUtil)var9.getValue();
         }
      }

      if (var16 != null && var16.getArgs() != null && var16.getArgs().size() > var4.length - 2) {
         int var19 = var4.length - 2;
         String var21 = var4[var4.length - 1].toLowerCase();

         for (String var11 : var16.getArgs().get(var19)) {
            switch (var11) {
               case "online-players":
                  for (Player var27 : Bukkit.getOnlinePlayers()) {
                     if (var27.getName().toLowerCase().startsWith(var21)) {
                        var6.add(var27.getName());
                     }
                  }
                  break;
               case "offline-players":
                  if (this.useOfflinePlayers) {
                     for (OfflinePlayer var26 : this.offlinePlayersCache) {
                        if (var26.getName() != null && var26.getName().toLowerCase().startsWith(var21)) {
                           var6.add(var26.getName());
                        }
                     }
                  }
                  break;
               case "all-players":
                  for (Player var15 : Bukkit.getOnlinePlayers()) {
                     if (var15.getName().toLowerCase().startsWith(var21)) {
                        var6.add(var15.getName());
                     }
                  }

                  if (this.useOfflinePlayers) {
                     for (OfflinePlayer var25 : this.offlinePlayersCache) {
                        if (var25.getName() != null && var25.getName().toLowerCase().startsWith(var21)) {
                           var6.add(var25.getName());
                        }
                     }
                  }
                  break;
               default:
                  if (var11.toLowerCase().startsWith(var21)) {
                     var6.add(var11);
                  }
            }
         }
      }

      Collections.sort(var6);
      return var6;
   }

   public HashMap<Integer, Set<String>> getSearchTabs() {
      HashMap var1 = new HashMap();
      HashSet var2 = new HashSet();
      var2.add("online");
      var2.add("offline");
      var1.put(0, var2);
      HashSet var3 = new HashSet();
      var3.add("material");
      var3.add("item");
      var1.put(1, var3);
      return var1;
   }

   public HashMap<Integer, Set<String>> getStopTabs() {
      HashMap var1 = new HashMap();
      HashSet var2 = new HashSet();
      var2.add("stop");
      var2.add("list");
      var1.put(0, var2);
      return var1;
   }

   public HashMap<Integer, Set<String>> getSyncTabs() {
      HashMap var1 = new HashMap();
      HashSet var2 = new HashSet();
      var2.add("edit");
      var2.add("import");
      var2.add("migrate");
      var2.add("save");
      var2.add("unlock");
      var1.put(0, var2);
      return var1;
   }

   public HashMap<Integer, Set<String>> getLoadTabs() {
      HashMap var1 = new HashMap();
      HashSet var2 = new HashSet();
      HashSet var3 = new HashSet();
      var2.add("online-players");
      var3.add("enderchest");
      var1.put(0, var2);
      var1.put(1, var3);
      return var1;
   }

   public HashMap<Integer, Set<String>> getDeleteTabs() {
      HashMap var1 = new HashMap();
      HashSet var2 = new HashSet();
      HashSet var3 = new HashSet();
      var2.add("");
      var3.add("enderchest");
      var1.put(0, var2);
      var1.put(1, var3);
      return var1;
   }

   public HashMap<Integer, Set<String>> getViewTabs() {
      HashMap var1 = new HashMap();
      HashSet var2 = new HashSet();
      var2.add("all-players");
      var1.put(0, var2);
      HashSet var3 = new HashSet();
      var3.add("enderchest");
      var1.put(1, var3);
      return var1;
   }

   public HashMap<Integer, Set<String>> getEditTabs() {
      HashMap var1 = new HashMap();
      HashSet var2 = new HashSet();
      var2.add("online-players");
      var1.put(0, var2);
      return var1;
   }

   public HashMap<Integer, Set<String>> getHistoryTabs() {
      HashMap var1 = new HashMap();
      HashSet var2 = new HashSet();
      var2.add("online-players");
      var1.put(0, var2);
      HashSet var3 = new HashSet();
      var3.add("enderchest");
      var1.put(1, var3);
      return var1;
   }

   public HashMap<Integer, Set<String>> getSaveTabs() {
      HashMap var1 = new HashMap();
      HashSet var2 = new HashSet();
      var2.add("online-players");
      var1.put(0, var2);
      HashSet var3 = new HashSet();
      var3.add("enderchest");
      var1.put(1, var3);
      return var1;
   }

   public HashMap<Integer, Set<String>> getSaveAllTabs() {
      HashMap var1 = new HashMap();
      HashSet var2 = new HashSet();
      var2.add("all");
      var2.add("inventory");
      var2.add("enderchest");
      var1.put(0, var2);
      return var1;
   }

   public HashMap<Integer, Set<String>> getClearTabs() {
      HashMap var1 = new HashMap();
      HashSet var2 = new HashSet();
      var2.add("online-players");
      var1.put(0, var2);
      HashSet var3 = new HashSet();
      var3.add("enderchest");
      var3.add("confirm");
      var1.put(1, var3);
      HashSet var4 = new HashSet();
      var4.add("confirm");
      var1.put(2, var4);
      return var1;
   }
}
