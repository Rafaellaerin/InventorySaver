package cz.laerin.invsave.utils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

public final class BukkitCompat {
   private static boolean warnedSkullTextureFailure;

   private BukkitCompat() {
   }

   public static ItemStack createConfiguredItem(String materialName, int amount) {
      if (amount <= 0) {
         amount = 1;
      }

      if (materialName == null || materialName.trim().isEmpty()) {
         return new ItemStack(Material.AIR);
      }

      String[] parts = materialName.split(":", 2);
      String normalizedName = normalizeMaterialName(parts[0]);
      Material material = matchMaterial(normalizedName);
      if (material == null) {
         return new ItemStack(Material.AIR);
      }

      short data = 0;
      if (parts.length == 2) {
         try {
            data = Short.parseShort(parts[1]);
         } catch (NumberFormatException ignored) {
            data = 0;
         }
      } else if ("SKULL_ITEM".equals(material.name()) && "PLAYER_HEAD".equalsIgnoreCase(parts[0])) {
         data = 3;
      }

      return new ItemStack(material, amount, data);
   }

   public static boolean isPlayerHead(ItemStack itemStack) {
      return itemStack != null && isPlayerHead(itemStack.getType());
   }

   public static boolean isPlayerHead(Material material) {
      if (material == null) {
         return false;
      }

      String name = material.name();
      return "PLAYER_HEAD".equals(name) || "SKULL_ITEM".equals(name);
   }

   public static ItemStack createPlayerHead(int amount) {
      Material material = matchMaterial("PLAYER_HEAD");
      if (material != null) {
         return new ItemStack(material, amount);
      }

      Material legacyMaterial = matchMaterial("SKULL_ITEM");
      return legacyMaterial == null ? new ItemStack(Material.AIR) : new ItemStack(legacyMaterial, amount, (short)3);
   }

   public static void setSkullOwner(SkullMeta meta, String playerName) {
      if (meta == null || playerName == null || playerName.trim().isEmpty()) {
         return;
      }

      try {
         Method method = meta.getClass().getMethod("setOwner", String.class);
         method.invoke(meta, playerName);
      } catch (ReflectiveOperationException ignored) {
      }
   }

   public static void setSkullOwner(SkullMeta meta, UUID playerUuid) {
      if (meta == null || playerUuid == null) {
         return;
      }

      OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerUuid);
      try {
         Method method = meta.getClass().getMethod("setOwningPlayer", OfflinePlayer.class);
         method.invoke(meta, offlinePlayer);
      } catch (ReflectiveOperationException ignored) {
         setSkullOwner(meta, offlinePlayer.getName());
      }
   }

   public static void setSkullTexture(ItemStack itemStack, String texture) {
      if (itemStack == null || texture == null || texture.trim().isEmpty()) {
         return;
      }

      ItemMeta itemMeta = itemStack.getItemMeta();
      if (!(itemMeta instanceof SkullMeta)) {
         return;
      }

      try {
         SkullMeta skullMeta = (SkullMeta)itemMeta;
         boolean applied = applyModernProfile(skullMeta, texture) || applyGameProfileField(skullMeta, texture);
         itemStack.setItemMeta(skullMeta);
         if (!applied && !warnedSkullTextureFailure) {
            warnedSkullTextureFailure = true;
            Bukkit.getLogger().warning("[InventorySaver] Custom skull textures are not supported by this server API; using normal heads.");
         }
      } catch (Throwable var4) {
         if (!warnedSkullTextureFailure) {
            warnedSkullTextureFailure = true;
            Bukkit.getLogger().warning("[InventorySaver] Failed to apply custom skull texture safely: " + var4.getMessage());
         }
      }
   }

   public static Double getMaxHealth(Player player) {
      Object instance = getMaxHealthAttribute(player);
      if (instance == null) {
         return null;
      }

      if (instance instanceof Number) {
         return ((Number)instance).doubleValue();
      }

      try {
         Method method = instance.getClass().getMethod("getValue");
         return ((Number)method.invoke(instance)).doubleValue();
      } catch (ReflectiveOperationException ignored) {
         return null;
      }
   }

   public static void setMaxHealth(Player player, double maxHealth) {
      Object instance = getMaxHealthAttribute(player);
      if (instance == null) {
         return;
      }

      try {
         Method method = instance.getClass().getMethod("setBaseValue", double.class);
         method.invoke(instance, maxHealth);
      } catch (ReflectiveOperationException ignored) {
         try {
            player.getClass().getMethod("setMaxHealth", double.class).invoke(player, maxHealth);
         } catch (ReflectiveOperationException ignoredToo) {
         }
      }
   }

   private static Object getMaxHealthAttribute(Player player) {
      Object attribute = findAttribute("MAX_HEALTH", "GENERIC_MAX_HEALTH");
      if (attribute != null) {
         try {
            return player.getClass().getMethod("getAttribute", Attribute.class).invoke(player, attribute);
         } catch (Throwable ignored) {
         }
      }

      try {
         return player.getClass().getMethod("getMaxHealth").invoke(player);
      } catch (ReflectiveOperationException ignored) {
         return null;
      }
   }

   private static Object findAttribute(String... names) {
      for (String name : names) {
         try {
            return Enum.valueOf(Attribute.class, name);
         } catch (Throwable ignored) {
         }
      }

      return null;
   }

   private static boolean applyModernProfile(SkullMeta meta, String texture) {
      try {
         String url = extractTextureUrl(texture);
         if (url == null) {
            return false;
         }

         Object profile = createBukkitProfile();
         if (profile == null) {
            return false;
         }

         Object textures = invokeNoArg(profile, "getTextures");
         if (textures == null) {
            return false;
         }

         if (!invokeSingleArg(textures, "setSkin", new URL(url))) {
            return false;
         }

         invokeSingleArg(profile, "setTextures", textures);

         for (Method method : meta.getClass().getMethods()) {
            if (("setOwnerProfile".equals(method.getName()) || "setPlayerProfile".equals(method.getName()))
               && method.getParameterTypes().length == 1
               && method.getParameterTypes()[0].isAssignableFrom(profile.getClass())) {
               method.invoke(meta, profile);
               return true;
            }
         }
      } catch (Throwable ignored) {
      }

      return false;
   }

   private static Object createBukkitProfile() {
      UUID uuid = UUID.randomUUID();
      for (Method method : Bukkit.class.getMethods()) {
         if (("createPlayerProfile".equals(method.getName()) || "createProfile".equals(method.getName())) && method.getParameterTypes().length >= 1) {
            try {
               Class<?>[] parameterTypes = method.getParameterTypes();
               if (parameterTypes.length == 1 && UUID.class.equals(parameterTypes[0])) {
                  return method.invoke(null, uuid);
               }

               if (parameterTypes.length == 2 && UUID.class.equals(parameterTypes[0]) && String.class.equals(parameterTypes[1])) {
                  return method.invoke(null, uuid, "");
               }
            } catch (Throwable ignored) {
            }
         }
      }

      return null;
   }

   private static boolean applyGameProfileField(SkullMeta meta, String texture) {
      try {
         Field field = findField(meta.getClass(), "profile");
         if (field == null) {
            return false;
         }

         Object profile = createGameProfile(texture);
         if (profile == null || !field.getType().isAssignableFrom(profile.getClass())) {
            return false;
         }

         field.setAccessible(true);
         field.set(meta, profile);
         return true;
      } catch (Throwable ignored) {
         return false;
      }
   }

   private static Object createGameProfile(String texture) {
      try {
         Class<?> gameProfileClass = Class.forName("com.mojang.authlib.GameProfile");
         Constructor<?> constructor = gameProfileClass.getConstructor(UUID.class, String.class);
         Object profile = constructor.newInstance(UUID.randomUUID(), "");
         Object properties = invokeNoArg(profile, "getProperties");
         if (properties == null) {
            return null;
         }

         Class<?> propertyClass = Class.forName("com.mojang.authlib.properties.Property");
         Object property = createTextureProperty(propertyClass, texture);
         if (property == null) {
            return null;
         }

         return putTextureProperty(properties, property) ? profile : null;
      } catch (Throwable ignored) {
         return null;
      }
   }

   private static Object createTextureProperty(Class<?> propertyClass, String texture) {
      try {
         return propertyClass.getConstructor(String.class, String.class).newInstance("textures", texture);
      } catch (Throwable ignored) {
         try {
            return propertyClass.getConstructor(String.class, String.class, String.class).newInstance("textures", texture, null);
         } catch (Throwable ignoredToo) {
            return null;
         }
      }
   }

   private static boolean putTextureProperty(Object properties, Object property) {
      for (Method method : properties.getClass().getMethods()) {
         if ("put".equals(method.getName()) && method.getParameterTypes().length == 2) {
            try {
               method.invoke(properties, "textures", property);
               return true;
            } catch (Throwable ignored) {
            }
         }
      }

      return false;
   }

   private static Object invokeNoArg(Object target, String methodName) {
      try {
         return target.getClass().getMethod(methodName).invoke(target);
      } catch (Throwable ignored) {
         return null;
      }
   }

   private static boolean invokeSingleArg(Object target, String methodName, Object value) {
      for (Method method : target.getClass().getMethods()) {
         if (methodName.equals(method.getName())
            && method.getParameterTypes().length == 1
            && value != null
            && method.getParameterTypes()[0].isAssignableFrom(value.getClass())) {
            try {
               method.invoke(target, value);
               return true;
            } catch (Throwable ignored) {
            }
         }
      }

      return false;
   }

   private static Field findField(Class<?> type, String fieldName) {
      Class<?> current = type;
      while (current != null) {
         try {
            return current.getDeclaredField(fieldName);
         } catch (NoSuchFieldException ignored) {
            current = current.getSuperclass();
         }
      }

      return null;
   }

   private static String extractTextureUrl(String texture) {
      try {
         String json = new String(Base64.getDecoder().decode(texture), StandardCharsets.UTF_8);
         String key = "\"url\":\"";
         int start = json.indexOf(key);
         if (start < 0) {
            return null;
         }

         start += key.length();
         int end = json.indexOf('"', start);
         return end > start ? json.substring(start, end).replace("\\/", "/") : null;
      } catch (IllegalArgumentException ignored) {
         return null;
      }
   }

   private static String normalizeMaterialName(String materialName) {
      String name = materialName.trim().toUpperCase();
      if ("PLAYER_HEAD".equals(name) && matchMaterial("PLAYER_HEAD") == null) {
         return "SKULL_ITEM";
      }

      return name;
   }

   private static Material matchMaterial(String materialName) {
      try {
         return Material.matchMaterial(materialName);
      } catch (Throwable ignored) {
         try {
            return Material.valueOf(materialName);
         } catch (IllegalArgumentException ignoredToo) {
            return null;
         }
      }
   }
}
