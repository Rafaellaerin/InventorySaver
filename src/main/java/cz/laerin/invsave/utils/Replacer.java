package cz.laerin.invsave.utils;

public class Replacer {
   private String key;
   private String data;

   public Replacer(String var1, String var2) {
      this.key = "%" + var1 + "%";
      this.data = var2;
   }

   public String getKey() {
      return this.key;
   }

   public void setKey(String var1) {
      this.key = var1;
   }

   public String getData() {
      return this.data;
   }

   public void setData(String var1) {
      this.data = var1;
   }
}
