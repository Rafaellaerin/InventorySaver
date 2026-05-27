package cz.laerin.invsave.utils;

import cz.laerin.invsave.InventorySaver;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.yaml.snakeyaml.external.biz.base64Coder.Base64Coder;

public class InventoryToBase64 {
   public static String toBase64(Player var0) {
      try {
         ByteArrayOutputStream var1 = new ByteArrayOutputStream();
         BukkitObjectOutputStream var2 = new BukkitObjectOutputStream(var1);
         var2.writeInt(var0.getInventory().getSize() + 4);

         for (int var3 = 0; var3 < var0.getInventory().getSize(); var3++) {
            var2.writeObject(var0.getInventory().getItem(var3));
         }

         for (int var5 = 0; var5 < 4; var5++) {
            var2.writeObject(var0.getInventory().getArmorContents()[var5]);
         }

         var2.close();
         return Base64Coder.encodeLines(var1.toByteArray());
      } catch (Exception var4) {
         throw new IllegalStateException("Unable to save item stacks.", var4);
      }
   }

   public static String toBase64(Collection<PotionEffect> var0) {
      try {
         ByteArrayOutputStream var1 = new ByteArrayOutputStream();
         BukkitObjectOutputStream var2 = new BukkitObjectOutputStream(var1);
         if (var0 == null) {
            var2.writeInt(0);
            var2.close();
            return Base64Coder.encodeLines(var1.toByteArray());
         }

         var2.writeInt(var0.size());
         Iterator var3 = var0.iterator();

         for (int var4 = 0; var4 < var0.size(); var4++) {
            PotionEffect var5 = (PotionEffect)var3.next();
            var2.writeObject(var5);
         }

         var2.close();
         return Base64Coder.encodeLines(var1.toByteArray());
      } catch (Exception var6) {
         throw new IllegalStateException("Unable to save potion effects.", var6);
      }
   }

   public static String toBase64(Inventory var0) {
      try {
         ByteArrayOutputStream var1 = new ByteArrayOutputStream();
         BukkitObjectOutputStream var2 = new BukkitObjectOutputStream(var1);
         var2.writeInt(var0.getSize());

         for (int var3 = 0; var3 < var0.getSize(); var3++) {
            var2.writeObject(var0.getItem(var3));
         }

         var2.close();
         return Base64Coder.encodeLines(var1.toByteArray());
      } catch (Exception var4) {
         throw new IllegalStateException("Unable to save item stacks.", var4);
      }
   }

   public static Inventory fromBase64(String var0) {
      try {
         ByteArrayInputStream var1 = new ByteArrayInputStream(Base64Coder.decodeLines(var0));
         BukkitObjectInputStream var2 = new BukkitObjectInputStream(var1);
         Inventory var3 = Bukkit.getServer().createInventory(null, 54);
         int var4 = var2.readInt();

         for (int var5 = 0; var5 < var4; var5++) {
            try {
               var3.setItem(var5, (ItemStack)var2.readObject());
            } catch (Exception var7) {
               InventorySaver.getInstance()
                  .getLogger()
                  .warning(String.format("Failed to load item from inventory on slot %d, skipping this item. This can be due to the wrong saved item data.", var5));
               var7.printStackTrace();
            }
         }

         var2.close();
         return var3;
      } catch (IOException var8) {
         throw new IllegalStateException("Unable to load item stacks.", var8);
      }
   }

   public static Collection<PotionEffect> fromBase64PotionEffects(String var0) throws IOException {
      try {
         ByteArrayInputStream var1 = new ByteArrayInputStream(Base64Coder.decodeLines(var0));
         BukkitObjectInputStream var2 = new BukkitObjectInputStream(var1);
         ArrayList var3 = new ArrayList();
         int var4 = var2.readInt();

         for (int var5 = 0; var5 < var4; var5++) {
            PotionEffect var6 = (PotionEffect)var2.readObject();
            var3.add(var6);
         }

         var2.close();
         return var3;
      } catch (ClassNotFoundException var7) {
         throw new IOException("Unable to decode class type.", var7);
      }
   }

   public static String toBase64Enderchest(Inventory var0) {
      try {
         ByteArrayOutputStream var1 = new ByteArrayOutputStream();
         BukkitObjectOutputStream var2 = new BukkitObjectOutputStream(var1);
         var2.writeInt(var0.getSize());

         for (int var3 = 0; var3 < var0.getSize(); var3++) {
            var2.writeObject(var0.getItem(var3));
         }

         var2.close();
         return Base64Coder.encodeLines(var1.toByteArray());
      } catch (Exception var4) {
         throw new IllegalStateException("Unable to save item stacks.", var4);
      }
   }
}
