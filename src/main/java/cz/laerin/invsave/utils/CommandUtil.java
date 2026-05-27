package cz.laerin.invsave.utils;

import java.util.HashMap;
import java.util.Set;
import org.bukkit.command.CommandExecutor;

public class CommandUtil {
   private CommandExecutor commandExecutor;
   private String permission;
   private HashMap<Integer, Set<String>> args;

   public CommandUtil(CommandExecutor var1, String var2) {
      this.commandExecutor = var1;
      this.permission = var2;
   }

   public CommandUtil(CommandExecutor var1, String var2, HashMap<Integer, Set<String>> var3) {
      this.commandExecutor = var1;
      this.permission = var2;
      this.args = var3;
   }

   public CommandExecutor getCommandExecutor() {
      return this.commandExecutor;
   }

   public String getPermission() {
      return this.permission;
   }

   public HashMap<Integer, Set<String>> getArgs() {
      return this.args;
   }

   public void setArgs(HashMap<Integer, Set<String>> var1) {
      this.args = var1;
   }
}
