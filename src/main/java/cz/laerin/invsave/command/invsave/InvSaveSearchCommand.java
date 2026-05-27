package cz.laerin.invsave.command.invsave;

import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.manager.SearchManager;
import cz.laerin.invsave.utils.SearchType;
import cz.laerin.invsave.utils.SearchUtil;
import java.util.Set;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.HoverEvent.Action;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class InvSaveSearchCommand implements CommandExecutor {
   public boolean onCommand(final CommandSender var1, Command var2, String var3, String[] var4) {
      if (var4.length >= 2 && var4.length <= 5) {
         final SearchUtil var5 = new SearchUtil();
         if (var4[0].equalsIgnoreCase("offline")) {
            var5.setSearchType(SearchType.OFFLINE);
         } else {
            var5.setSearchType(SearchType.ONLINE);
         }

         if (var4[1].equalsIgnoreCase("item")) {
            if (!(var1 instanceof Player)) {
               var1.sendMessage(Messages.getRowMessage("General.PLAYER_ONLY_USE"));
               return true;
            }

            Player var6 = (Player)var1;
            var5.setItemStack(var6.getInventory().getItemInMainHand());
         } else {
            if (var4.length < 3) {
               var1.sendMessage(Messages.getRowMessage("Commands.Invsave.Search.HELP"));
               return true;
            }

            Material var7 = Material.getMaterial(var4[2].toUpperCase().replace("minecraft:", ""));
            if (var7 == null) {
               var1.sendMessage(Messages.getRowMessage("Inventory.Search.WRONG_MATERIAL"));
               return true;
            }

            var5.setMaterial(var7);
         }

         if (var4.length == 3 && var4[2].equalsIgnoreCase("enderchest") || var4.length == 4 && var4[3].equalsIgnoreCase("enderchest")) {
            var5.setEnderchest(true);
         }

         if (var5.isEnderchest()) {
            var1.sendMessage(Messages.getRowMessage("Inventory.Search.STARTED_ENDERCHEST"));
         } else {
            var1.sendMessage(Messages.getRowMessage("Inventory.Search.STARTED"));
         }

         SearchManager var8 = new SearchManager(var5);
         var8.search(
            new Callback<Set<Player>>() {
               @Override
               public void onProgress(int var1x, int var2x, int var3x) {
                  var1.sendMessage(
                     Messages.getRowMessage("Inventory.Search.PROGRESS")
                        .replace("%count%", String.valueOf(var1x))
                        .replace("%remain%", String.valueOf(var2x))
                        .replace("%percentage%", String.valueOf(var3x))
                  );
               }

               public void onSuccess(Set<Player> var1x) {
                  if (var1x.isEmpty()) {
                     if (var5.isEnderchest()) {
                        var1.sendMessage(Messages.getRowMessage("Inventory.Search.RESULT_EMPTY_ENDERCHEST"));
                     } else {
                        var1.sendMessage(Messages.getRowMessage("Inventory.Search.RESULT_EMPTY"));
                     }
                  } else {
                     var1.sendMessage(Messages.getRowMessage("Inventory.Search.RESULT").replace("%playerCount%", String.valueOf(var1x.size())));
                     TextComponent var2x = new TextComponent();
                     int var3x = 0;

                     for (Player var5x : var1x) {
                        TextComponent var6 = new TextComponent(Messages.getRowMessage("Inventory.Search.RESULT_ITEM").replace("%playerName%", var5x.getName()));
                        var6.setHoverEvent(
                           new HoverEvent(
                              Action.SHOW_TEXT,
                              new ComponentBuilder(Messages.getRowMessage("Inventory.Search.RESULT_ITEM_HOVER").replace("%playerName%", var5x.getName()))
                                 .create()
                           )
                        );
                        if (var5.isEnderchest()) {
                           if (var5x.isOnline()) {
                              var6.setClickEvent(
                                 new ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/invsave edit " + var5x.getName() + " enderchest")
                              );
                           } else {
                              var6.setClickEvent(
                                 new ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/invsave view " + var5x.getName() + " enderchest")
                              );
                           }
                        } else if (var5x.isOnline()) {
                           var6.setClickEvent(new ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/invsave edit " + var5x.getName()));
                        } else {
                           var6.setClickEvent(new ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/invsave view " + var5x.getName()));
                        }

                        TextComponent var7 = new TextComponent(Messages.getRowMessage("Inventory.Search.RESULT_ITEM_SPACE"));
                        var2x.addExtra(var6);
                        if (++var3x != var1x.size()) {
                           var2x.addExtra(var7);
                        }
                     }

                     var1.spigot().sendMessage(var2x);
                  }
               }
            }
         );
         return true;
      } else {
         var1.sendMessage(Messages.getRowMessage("Commands.Invsave.Search.HELP"));
         return true;
      }
   }
}
