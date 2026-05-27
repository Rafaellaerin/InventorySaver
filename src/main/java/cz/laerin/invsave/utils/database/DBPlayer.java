package cz.laerin.invsave.utils.database;

import java.util.UUID;
import org.bukkit.GameMode;
import org.bukkit.Location;

public class DBPlayer {
   private UUID uuid;
   private String world;
   private Location location;
   private GameMode gameMode;
   private double health;
   private double food;
   private boolean isFly;
   private int xpLevel;
   private float xp;
   private String deathCause;

   public DBPlayer(UUID var1, String var2, Location var3, GameMode var4, double var5, double var7, boolean var9, int var10, float var11, String var12) {
      this.uuid = var1;
      this.world = var2;
      this.location = var3;
      this.gameMode = var4;
      this.health = var5;
      this.food = var7;
      this.isFly = var9;
      this.xpLevel = var10;
      this.xp = var11;
      this.deathCause = var12;
   }

   public DBPlayer(UUID var1, String var2) {
      this.uuid = var1;
      this.world = var2;
   }

   public UUID getUuid() {
      return this.uuid;
   }

   public String getWorld() {
      return this.world == null ? "Unknown" : this.world;
   }

   public Location getLocation() {
      return this.location;
   }

   public GameMode getGameMode() {
      return this.gameMode;
   }

   public double getHealth() {
      return this.health;
   }

   public double getFood() {
      return this.food;
   }

   public boolean isFly() {
      return this.isFly;
   }

   public int getXpLevel() {
      return this.xpLevel;
   }

   public float getXp() {
      return this.xp;
   }

   public String getDeathCause() {
      return this.deathCause;
   }
}
