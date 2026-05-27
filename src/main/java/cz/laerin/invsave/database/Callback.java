package cz.laerin.invsave.database;

import org.bukkit.Bukkit;

public class Callback<V> {
   public void onSuccess(V var1) {
   }

   public void onSuccess() {
   }

   public void onError(V var1) {
   }

   public void onProgress(int var1, int var2, int var3) {
   }

   public void onError() {
      Bukkit.getLogger().warning("Ouch! There was an error occurred.");
   }

   public void onError(Exception var1) {
      Bukkit.getLogger().warning("Ouch! There was an error occurred. Maybe this helps you to solve this error: " + var1.getMessage());
      var1.printStackTrace();
   }
}
