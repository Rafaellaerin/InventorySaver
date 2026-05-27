package cz.laerin.invsave.database.models;

import java.util.Collection;
import java.util.UUID;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.inventory.Inventory;
import org.bukkit.potion.PotionEffect;

public class SyncInventory {
   private UUID uuid;
   private String name;
   private Inventory inventory;
   private Inventory enderchest;
   private Location location;
   private Location bedLocation;
   private Location compassLocation;
   private GameMode gameMode;
   private float xp;
   private int xpLevel;
   private int food;
   private double health;
   private double maxHealth;
   private int saturation;
   private int flySpeed;
   private int walkSpeed;
   private boolean flying;
   private boolean sneaking;
   private Collection<PotionEffect> potionEffects;
   private double balance;
   private int hotBarSlot;

   public UUID getUuid() {
      return this.uuid;
   }

   public void setUuid(UUID var1) {
      this.uuid = var1;
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public void setInventory(Inventory var1) {
      this.inventory = var1;
   }

   public Inventory getEnderchest() {
      return this.enderchest;
   }

   public void setEnderchest(Inventory var1) {
      this.enderchest = var1;
   }

   public Location getLocation() {
      return this.location;
   }

   public void setLocation(Location var1) {
      this.location = var1;
   }

   public Location getBedLocation() {
      return this.bedLocation;
   }

   public void setBedLocation(Location var1) {
      this.bedLocation = var1;
   }

   public Location getCompassLocation() {
      return this.compassLocation;
   }

   public void setCompassLocation(Location var1) {
      this.compassLocation = var1;
   }

   public GameMode getGameMode() {
      return this.gameMode;
   }

   public void setGameMode(GameMode var1) {
      this.gameMode = var1;
   }

   public float getXp() {
      return this.xp;
   }

   public void setXp(float var1) {
      this.xp = var1;
   }

   public int getXpLevel() {
      return this.xpLevel;
   }

   public void setXpLevel(int var1) {
      this.xpLevel = var1;
   }

   public int getFood() {
      return this.food;
   }

   public void setFood(int var1) {
      this.food = var1;
   }

   public double getHealth() {
      return this.health;
   }

   public void setHealth(double var1) {
      this.health = var1;
   }

   public int getSaturation() {
      return this.saturation;
   }

   public void setSaturation(int var1) {
      this.saturation = var1;
   }

   public int getFlySpeed() {
      return this.flySpeed;
   }

   public void setFlySpeed(int var1) {
      this.flySpeed = var1;
   }

   public int getWalkSpeed() {
      return this.walkSpeed;
   }

   public void setWalkSpeed(int var1) {
      this.walkSpeed = var1;
   }

   public boolean isFlying() {
      return this.flying;
   }

   public void setFlying(boolean var1) {
      this.flying = var1;
   }

   public boolean isSneaking() {
      return this.sneaking;
   }

   public void setSneaking(boolean var1) {
      this.sneaking = var1;
   }

   public Collection<PotionEffect> getPotionEffects() {
      return this.potionEffects;
   }

   public void setPotionEffects(Collection<PotionEffect> var1) {
      this.potionEffects = var1;
   }

   public double getBalance() {
      return this.balance;
   }

   public void setBalance(double var1) {
      this.balance = var1;
   }

   public double getMaxHealth() {
      return this.maxHealth;
   }

   public void setMaxHealth(double var1) {
      this.maxHealth = var1;
   }

   public String getName() {
      return this.name;
   }

   public void setName(String var1) {
      this.name = var1;
   }

   public int getHotBarSlot() {
      return this.hotBarSlot;
   }

   public void setHotBarSlot(int var1) {
      this.hotBarSlot = var1;
   }

   @Override
   public String toString() {
      return "SyncInventory{uuid="
         + this.uuid
         + ", name='"
         + this.name
         + '\''
         + ", inventory="
         + this.inventory
         + ", enderchest="
         + this.enderchest
         + ", location="
         + this.location
         + ", bedLocation="
         + this.bedLocation
         + ", compassLocation="
         + this.compassLocation
         + ", gameMode="
         + this.gameMode
         + ", xp="
         + this.xp
         + ", xpLevel="
         + this.xpLevel
         + ", food="
         + this.food
         + ", health="
         + this.health
         + ", maxHealth="
         + this.maxHealth
         + ", saturation="
         + this.saturation
         + ", flySpeed="
         + this.flySpeed
         + ", walkSpeed="
         + this.walkSpeed
         + ", flying="
         + this.flying
         + ", sneaking="
         + this.sneaking
         + ", potionEffects="
         + this.potionEffects
         + ", balance="
         + this.balance
         + '}';
   }
}
