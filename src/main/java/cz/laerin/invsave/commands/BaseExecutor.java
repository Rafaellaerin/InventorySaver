package cz.laerin.invsave.commands;

import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.utils.CommandUtil;
import cz.laerin.invsave.utils.HelpUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public abstract class BaseExecutor implements CommandExecutor {
   private final HashMap<String, CommandUtil> commands = new HashMap<>();
   private final List<HelpUtil> helpList = new ArrayList<>();

   public HashMap<String, CommandUtil> getCommands() {
      return this.commands;
   }

   protected void register(String[] var1, CommandExecutor var2, String var3) {
      for (String var7 : var1) {
         this.commands.put(var7.toLowerCase(), new CommandUtil(var2, var3));
      }

      this.helpList.add(new HelpUtil(var1, var3));
   }

   protected void register(String[] var1, CommandExecutor var2, String var3, HashMap<Integer, Set<String>> var4) {
      for (String var8 : var1) {
         this.commands.put(var8.toLowerCase(), new CommandUtil(var2, var3, var4));
      }

      this.helpList.add(new HelpUtil(var1, var3));
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var4.length == 0 || this.commands.get(var4[0].toLowerCase()) == null) {
         return this.executeCommand(var1, var2, var3, var4);
      }

      if (!var1.hasPermission(this.commands.get(var4[0].toLowerCase()).getPermission())) {
         return this.executeCommand(var1, var2, var3, var4);
      }

      CommandExecutor var5 = this.commands.get(var4[0].toLowerCase()).getCommandExecutor();
      return var5.onCommand(var1, var2, var3, Arrays.copyOfRange(var4, 1, var4.length));
   }

   protected void sendHelp(CommandSender var1, Command var2, String[] var3) {
      ArrayList var4 = new ArrayList();

      for (HelpUtil var6 : this.helpList) {
         if (var1.hasPermission(var6.getPermission())) {
            var4.add(var6);
         }
      }

      if (var4.isEmpty()) {
         var1.sendMessage(Messages.getRowMessage("CommandHelper.NO_PERMISSION"));
      } else {
         int var14 = 1;
         if (var3.length > 0) {
            try {
               var14 = Integer.parseInt(var3[0]);
               if (var14 == 0) {
                  var14 = 1;
               }
            } catch (NumberFormatException var13) {
            }
         }

         if (var14 * 10 > var4.size() + 10) {
            var14 = 1;
         }

         int var15 = var14 * 10;
         int var7 = var14 * 10 - 10;
         double var8 = var4.size() / 10;
         if (var8 % 1.0 <= 0.4) {
            var8++;
         }

         var1.sendMessage(
            Messages.getRowMessage("CommandHelper.HEADER")
               .replace("%command_name%", var2.getName())
               .replace("%page%", String.valueOf(var14))
               .replace("%max_page%", String.valueOf((int)var8))
         );

         for (int var10 = var7; var10 < var15 && var10 < var4.size(); var10++) {
            if (var1.hasPermission(((HelpUtil)var4.get(var10)).getPermission())) {
               String var11 = ((HelpUtil)var4.get(var10)).getArgs()[0].substring(0, 1).toUpperCase()
                  + ((HelpUtil)var4.get(var10)).getArgs()[0].substring(1).toLowerCase();
               String var12 = var2.getName().substring(0, 1).toUpperCase() + var2.getName().substring(1).toLowerCase();
               var1.sendMessage(
                  Messages.getRowMessage("Commands." + var12 + "." + var11 + ".ITEM")
                     .replace("%command_name%", var2.getName())
                     .replace("%command_arg%", ((HelpUtil)var4.get(var10)).getArgs()[0])
               );
            }
         }
      }
   }

   protected void sendHelp(CommandSender var1, Command var2, String[] var3, String var4) {
      ArrayList var5 = new ArrayList();

      for (HelpUtil var7 : this.helpList) {
         if (var1.hasPermission(var7.getPermission())) {
            var5.add(var7);
         }
      }

      if (var5.isEmpty()) {
         var1.sendMessage(Messages.getRowMessage("CommandHelper.NO_PERMISSION"));
      } else {
         int var15 = 1;
         if (var3.length > 0) {
            try {
               var15 = Integer.parseInt(var3[0]);
               if (var15 == 0) {
                  var15 = 1;
               }
            } catch (NumberFormatException var14) {
            }
         }

         if (var15 * 10 > var5.size() + 10) {
            var15 = 1;
         }

         int var16 = var15 * 10;
         int var8 = var15 * 10 - 10;
         double var9 = var5.size() / 10.0;
         if (var9 % 1.0 <= 0.4) {
            var9++;
         }

         var1.sendMessage(
            Messages.getRowMessage("CommandHelper.HEADER")
               .replace("%command_name%", var2.getName())
               .replace("%page%", String.valueOf(var15))
               .replace("%max_page%", String.valueOf((int)var9))
         );

         for (int var11 = var8; var11 < var16 && var11 < var5.size(); var11++) {
            if (var1.hasPermission(((HelpUtil)var5.get(var11)).getPermission())) {
               String var12 = ((HelpUtil)var5.get(var11)).getArgs()[0].substring(0, 1).toUpperCase()
                  + ((HelpUtil)var5.get(var11)).getArgs()[0].substring(1).toLowerCase();
               String var13 = var2.getName().substring(0, 1).toUpperCase() + var2.getName().substring(1).toLowerCase();
               var1.sendMessage(
                  Messages.getRowMessage("Commands." + var13 + "." + var4 + "." + var12 + ".ITEM")
                     .replace("%command_name%", var2.getName())
                     .replace("%command_arg%", var4.toLowerCase() + " " + ((HelpUtil)var5.get(var11)).getArgs()[0])
               );
            }
         }
      }
   }

   public abstract boolean executeCommand(CommandSender var1, Command var2, String var3, String[] var4);
}
