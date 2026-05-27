package cz.laerin.invsave.utils;

public class HelpUtil {
   private String permission;
   private String[] args;

   public HelpUtil(String[] var1, String var2) {
      this.permission = var2;
      this.args = var1;
   }

   public String[] getArgs() {
      return this.args;
   }

   public String getPermission() {
      return this.permission;
   }
}
