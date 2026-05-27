package cz.laerin.invsave.menu.inventory;

import cz.laerin.invsave.InventorySaver;
import cz.laerin.invsave.configuration.Messages;
import cz.laerin.invsave.database.Callback;
import cz.laerin.invsave.database.UUIDManager;
import cz.laerin.invsave.database.managers.DBManager;
import cz.laerin.invsave.helpers.GeneralHelper;
import cz.laerin.invsave.utils.InvSavePlayer;
import cz.laerin.invsave.utils.InventoryInfo;
import cz.laerin.invsave.utils.InventorySaveCause;
import cz.laerin.invsave.utils.ItemCreator;
import cz.laerin.invsave.utils.MenuType;
import cz.laerin.invsave.utils.Replacer;
import cz.laerin.invsave.utils.database.DBInventory;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.Map.Entry;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class InventoryManager {
   private SimpleDateFormat dateFormat;
   private DBManager dbManager;
   private int seconds;
   private FileConfiguration config;
   private MenuManager menuManager;
   private HashMap<InvSavePlayer, Player> watchers = new HashMap<>();
   private HashMap<InvSavePlayer, Player> enderchestWatchers = new HashMap<>();
   private DecimalFormat decimalFormat;
   SimpleDateFormat formatter = new SimpleDateFormat(GeneralHelper.DATE_FORMAT);

   public InventoryManager() {
      this.config = InventorySaver.getInstance().getConfig();
      this.dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
      this.seconds = this.config.getInt("Inventory.Autosave.interval");
      this.menuManager = InventorySaver.getInstance().getMenuManager();
      this.dbManager = InventorySaver.getInstance().getDBManager();
      DecimalFormatSymbols var1 = new DecimalFormatSymbols(Locale.ENGLISH);
      var1.setDecimalSeparator('.');
      this.decimalFormat = new DecimalFormat("##.00", var1);
      this.runAutoSaver();
   }

   public void runAutoSaver() {
      if (this.config.getBoolean("Inventory.Save.autosave")) {
         (new BukkitRunnable() {
            public void run() {
               for (Player var2 : Bukkit.getOnlinePlayers()) {
                  InventoryManager.this.saveInventory(var2, var2.getInventory(), InventorySaveCause.AUTO_UPDATE, false, new Callback());
               }
            }
         }).runTaskTimerAsynchronously(InventorySaver.getInstance(), 0L, this.seconds * 20);
      }

      if (this.config.getBoolean("Enderchest.Save.autosave")) {
         (new BukkitRunnable() {
            public void run() {
               for (Player var2 : Bukkit.getOnlinePlayers()) {
                  InventoryManager.this.saveEnderchestInventory(var2, var2.getEnderChest(), InventorySaveCause.AUTO_UPDATE, false, new Callback());
               }
            }
         }).runTaskTimerAsynchronously(InventorySaver.getInstance(), 0L, this.seconds * 20);
      }
   }

   public void openPlayerInventory(final InvSavePlayer var1, final UUID var2, final InventoryInfo var3, final HistoryMenu var4) {
      final ArrayList var5 = new ArrayList();
      UUIDManager.getNameFromUUID(
         var2,
         new Callback<String>() {
            public void onSuccess(String var1x) {
               String var2x = "inv-history-player";
               var5.add(new Replacer("playerName", var1x));
               var5.add(new Replacer("inventoryId", String.valueOf(var3.getId())));
               var5.add(new Replacer("world", String.valueOf(var3.getDbPlayer().getWorld())));
               var5.add(new Replacer("block_x", String.valueOf(var3.getDbPlayer().getLocation().getBlockX())));
               var5.add(new Replacer("loc_x", String.valueOf(var3.getDbPlayer().getLocation().getX())));
               var5.add(new Replacer("loc_x_short", String.valueOf(InventoryManager.this.decimalFormat.format(var3.getDbPlayer().getLocation().getX()))));
               var5.add(new Replacer("block_y", String.valueOf(var3.getDbPlayer().getLocation().getBlockY())));
               var5.add(new Replacer("loc_y", String.valueOf(var3.getDbPlayer().getLocation().getY())));
               var5.add(new Replacer("loc_y_short", String.valueOf(InventoryManager.this.decimalFormat.format(var3.getDbPlayer().getLocation().getY()))));
               var5.add(new Replacer("block_z", String.valueOf(var3.getDbPlayer().getLocation().getBlockZ())));
               var5.add(new Replacer("loc_z", String.valueOf(var3.getDbPlayer().getLocation().getZ())));
               var5.add(new Replacer("loc_z_short", String.valueOf(InventoryManager.this.decimalFormat.format(var3.getDbPlayer().getLocation().getZ()))));
               var5.add(new Replacer("pitch", String.valueOf(var3.getDbPlayer().getLocation().getPitch())));
               var5.add(new Replacer("pitch_short", String.valueOf(InventoryManager.this.decimalFormat.format(var3.getDbPlayer().getLocation().getPitch()))));
               var5.add(new Replacer("yaw", String.valueOf(var3.getDbPlayer().getLocation().getYaw())));
               var5.add(new Replacer("yaw_short", String.valueOf(InventoryManager.this.decimalFormat.format(var3.getDbPlayer().getLocation().getYaw()))));
               var5.add(new Replacer("health", String.valueOf(var3.getDbPlayer().getHealth())));
               var5.add(new Replacer("fly", String.valueOf(var3.getDbPlayer().isFly())));
               var5.add(new Replacer("food", String.valueOf(var3.getDbPlayer().getFood())));
               var5.add(new Replacer("xp_level", String.valueOf(var3.getDbPlayer().getXpLevel())));
               var5.add(new Replacer("xp", String.valueOf(var3.getDbPlayer().getXp())));
               var5.add(new Replacer("server", var3.getServer()));
               var5.add(new Replacer("gamemode", var3.getDbPlayer().getGameMode().name()));
               var5.add(new Replacer("time", InventoryManager.this.dateFormat.format(var3.getCreatedAt())));
               var5.add(new Replacer("cause", String.valueOf(var3.getDbPlayer().getDeathCause())));
               final Inventory var3x = InventoryManager.this.menuManager.getMenu(var2x, var5);

               for (int var4x = 0; var4x < 41; var4x++) {
                  var3x.setItem(var4x, var3.getInventory().getContents()[var4x]);
               }

               if (!var1.getPlayer().hasPermission("invsave.command.invsave.load.admin")) {
                  var3x.setItem(48, null);
               }

               InventoryManager.this.dbManager
                  .getPlayerPreviousInventory(
                     var3.getId(),
                     var2,
                     new Callback<DBInventory>() {
                        public void onSuccess(DBInventory var1x) {
                           InventoryInfo var2xx = new InventoryInfo(
                              var1x.getId(),
                              var1x.getInventory(),
                              var2,
                              var1x.getPlayer(),
                              var1x.getCreatedAt(),
                              InventoryManager.this.config.getString("General.server")
                           );
                           var3.setPreviousInventoryInfo(var2xx);
                        }

                        @Override
                        public void onSuccess() {
                           (new BukkitRunnable() {
                              public void run() {
                                 var3x.setItem(46, new ItemStack(Material.AIR));
                              }
                           }).runTask(InventorySaver.getInstance());
                        }
                     }
                  );
               InventoryManager.this.dbManager
                  .getPlayerNextInventory(
                     var3.getId(),
                     var2,
                     new Callback<DBInventory>() {
                        public void onSuccess(DBInventory var1x) {
                           InventoryInfo var2x = new InventoryInfo(
                              var1x.getId(),
                              var1x.getInventory(),
                              var2,
                              var1x.getPlayer(),
                              var1x.getCreatedAt(),
                              InventoryManager.this.config.getString("General.server")
                           );
                           var3.setNextInventoryInfo(var2x);
                        }

                        @Override
                        public void onSuccess() {
                           (new BukkitRunnable() {
                              public void run() {
                                 var3x.setItem(52, new ItemStack(Material.AIR));
                              }
                           }).runTask(InventorySaver.getInstance());
                        }
                     }
                  );
               InventoryPlayerMenu var5x = new InventoryPlayerMenu(var2x, MenuType.INVENTORY_HISTORY_PLAYER, var3x, var4, var3);
               var1.setMenu(var5x);
               var1.getPlayer().openInventory(var3x);
            }
         }
      );
   }

   public void openPlayerDetailInventory(final InvSavePlayer var1, UUID var2, final InventoryInfo var3, final HistoryMenu var4) {
      final ArrayList var5 = new ArrayList();
      UUIDManager.getNameFromUUID(var2, new Callback<String>() {
         public void onSuccess(String var1x) {
            String var2x = "inv-history-player-detail";
            var5.add(new Replacer("playerName", var1x));
            var5.add(new Replacer("playerViewer", var1.getPlayer().getName()));
            var5.add(new Replacer("inventoryId", String.valueOf(var3.getId())));
            var5.add(new Replacer("world", String.valueOf(var3.getDbPlayer().getWorld())));
            var5.add(new Replacer("block_x", String.valueOf(var3.getDbPlayer().getLocation().getBlockX())));
            var5.add(new Replacer("loc_x", String.valueOf(var3.getDbPlayer().getLocation().getX())));
            var5.add(new Replacer("loc_x_short", String.valueOf(InventoryManager.this.decimalFormat.format(var3.getDbPlayer().getLocation().getX()))));
            var5.add(new Replacer("block_y", String.valueOf(var3.getDbPlayer().getLocation().getBlockY())));
            var5.add(new Replacer("loc_y", String.valueOf(var3.getDbPlayer().getLocation().getY())));
            var5.add(new Replacer("loc_y_short", String.valueOf(InventoryManager.this.decimalFormat.format(var3.getDbPlayer().getLocation().getY()))));
            var5.add(new Replacer("block_z", String.valueOf(var3.getDbPlayer().getLocation().getBlockZ())));
            var5.add(new Replacer("loc_z", String.valueOf(var3.getDbPlayer().getLocation().getZ())));
            var5.add(new Replacer("loc_z_short", String.valueOf(InventoryManager.this.decimalFormat.format(var3.getDbPlayer().getLocation().getZ()))));
            var5.add(new Replacer("pitch", String.valueOf(var3.getDbPlayer().getLocation().getPitch())));
            var5.add(new Replacer("pitch_short", String.valueOf(InventoryManager.this.decimalFormat.format(var3.getDbPlayer().getLocation().getPitch()))));
            var5.add(new Replacer("yaw", String.valueOf(var3.getDbPlayer().getLocation().getYaw())));
            var5.add(new Replacer("yaw_short", String.valueOf(InventoryManager.this.decimalFormat.format(var3.getDbPlayer().getLocation().getYaw()))));
            var5.add(new Replacer("health", String.valueOf(var3.getDbPlayer().getHealth())));
            var5.add(new Replacer("fly", String.valueOf(var3.getDbPlayer().isFly())));
            var5.add(new Replacer("food", String.valueOf(var3.getDbPlayer().getFood())));
            var5.add(new Replacer("xp_level", String.valueOf(var3.getDbPlayer().getXpLevel())));
            var5.add(new Replacer("xp", String.valueOf(var3.getDbPlayer().getXp())));
            var5.add(new Replacer("server", var3.getServer()));
            var5.add(new Replacer("gamemode", var3.getDbPlayer().getGameMode().name()));
            var5.add(new Replacer("time", InventoryManager.this.dateFormat.format(var3.getCreatedAt())));
            var5.add(new Replacer("cause", String.valueOf(var3.getDbPlayer().getDeathCause())));
            Inventory var3x = InventoryManager.this.menuManager.getMenu(var2x, var5);
            InventoryPlayerMenu var4x = new InventoryPlayerMenu(var2x, MenuType.INVENTORY_HISTORY_PLAYER_DETAIL, var3x, var5, var4, var3);
            var1.setMenu(var4x);
            var1.getPlayer().openInventory(var3x);
         }
      });
   }

   public void openPlayerEnderchestInventory(final InvSavePlayer var1, final UUID var2, final InventoryInfo var3, final HistoryMenu var4) {
      final ArrayList var5 = new ArrayList();
      UUIDManager.getNameFromUUID(
         var2,
         new Callback<String>() {
            public void onSuccess(String var1x) {
               String var2x = "inv-enderchest-history-player";
               var5.add(new Replacer("playerName", var1x));
               var5.add(new Replacer("inventoryId", String.valueOf(var3.getId())));
               var5.add(new Replacer("server", String.valueOf(var3.getServer())));
               final Inventory var3x = InventoryManager.this.menuManager.getMenu(var2x, var5);

               for (int var4x = 0; var4x < 45; var4x++) {
                  var3x.setItem(var4x, var3.getInventory().getContents()[var4x]);
               }

               if (!var1.getPlayer().hasPermission("invsave.command.invsave.load.admin")) {
                  var3x.setItem(48, null);
               }

               InventoryManager.this.dbManager
                  .getPlayerPreviousEnderchestInventory(
                     var3.getId(),
                     var2,
                     new Callback<DBInventory>() {
                        public void onSuccess(DBInventory var1x) {
                           InventoryInfo var2xx = new InventoryInfo(
                              var1x.getId(),
                              var1x.getInventory(),
                              var2,
                              var1x.getPlayer(),
                              var1x.getCreatedAt(),
                              InventoryManager.this.config.getString("General.server")
                           );
                           var3.setPreviousInventoryInfo(var2xx);
                        }

                        @Override
                        public void onSuccess() {
                           (new BukkitRunnable() {
                              public void run() {
                                 var3x.setItem(46, new ItemStack(Material.AIR));
                              }
                           }).runTask(InventorySaver.getInstance());
                        }
                     }
                  );
               InventoryManager.this.dbManager
                  .getPlayerNextEnderchestInventory(
                     var3.getId(),
                     var2,
                     new Callback<DBInventory>() {
                        public void onSuccess(DBInventory var1x) {
                           InventoryInfo var2x = new InventoryInfo(
                              var1x.getId(),
                              var1x.getInventory(),
                              var2,
                              var1x.getPlayer(),
                              var1x.getCreatedAt(),
                              InventoryManager.this.config.getString("General.server")
                           );
                           var3.setNextInventoryInfo(var2x);
                        }

                        @Override
                        public void onSuccess() {
                           (new BukkitRunnable() {
                              public void run() {
                                 var3x.setItem(52, new ItemStack(Material.AIR));
                              }
                           }).runTask(InventorySaver.getInstance());
                        }
                     }
                  );
               InventoryPlayerMenu var5x = new InventoryPlayerMenu(var2x, MenuType.INVENTORY_HISTORY_PLAYER_ENDERCHEST, var3x, var4, var3);
               var1.setMenu(var5x);
               var1.getPlayer().openInventory(var3x);
            }
         }
      );
   }

   public void openInventory(final InvSavePlayer var1, final UUID var2, final int var3) {
      final int var4 = var3 * 45 - 45;
      final int var5 = var3 * 45;
      UUIDManager.getNameFromUUID(
         var2,
         new Callback<String>() {
            public void onSuccess(final String var1x) {
               ArrayList var2x = new ArrayList();
               String var3x = "inv-history";
               var2x.add(new Replacer("playerName", var1x));
               var2x.add(new Replacer("page", String.valueOf(var3)));
               final Inventory var4x = InventoryManager.this.menuManager.getMenu(var3x, var2x);
               final HistoryMenu var5x = new HistoryMenu(var3x, MenuType.INVENTORY_HISTORY, var4x, var2, var3);
               InventoryManager.this.dbManager
                  .getPlayerInventories(
                     var2,
                     var4,
                      new Callback<List<DBInventory>>() {
                         public void onSuccess(final List<DBInventory> var1xx) {
                            (new BukkitRunnable() {
                              public void run() {
                            int var2xx = 0;
                            int var3xx = var4;

                           for (DBInventory var5xx : var1xx) {
                              if (++var3xx >= var4 && var2xx + var4 < var5) {
                                 ItemStack var6 = ItemCreator.generatePlayerHead(var1x, 1);
                                 switch (var5xx.getCause()) {
                                    case LOGIN:
                                       var6 = ItemCreator.generateItem("Inventory.Menu.History.Cause.Login", InventoryManager.this.config, var2);
                                       break;
                                    case LOGOUT:
                                       var6 = ItemCreator.generateItem("Inventory.Menu.History.Cause.Logout", InventoryManager.this.config, var2);
                                       break;
                                    case DEATH:
                                       var6 = ItemCreator.generateItem("Inventory.Menu.History.Cause.Death", InventoryManager.this.config, var2);
                                       break;
                                    case MANUAL:
                                       var6 = ItemCreator.generateItem("Inventory.Menu.History.Cause.Manual", InventoryManager.this.config, var2);
                                       break;
                                    case AUTO_UPDATE:
                                       var6 = ItemCreator.generateItem("Inventory.Menu.History.Cause.AutoSave", InventoryManager.this.config, var2);
                                       break;
                                    case WORLD_CHANGE:
                                       var6 = ItemCreator.generateItem("Inventory.Menu.History.Cause.WorldChange", InventoryManager.this.config, var2);
                                 }

                                 ItemCreator.setDisplayName(
                                    var6,
                                    Messages.getRowMessage("Inventory.History.Item.TITLE")
                                       .replace("%time%", InventoryManager.this.dateFormat.format(var5xx.getCreatedAt()))
                                 );
                                 List var7;
                                 if (var5xx.getCause() == InventorySaveCause.DEATH) {
                                    var7 = Messages.getListMessage("Inventory.History.Item.LORE_DEATH");
                                 } else {
                                    var7 = Messages.getListMessage("Inventory.History.Item.LORE");
                                 }

                                 for (int var8 = 0; var8 < var7.size(); var8++) {
                                    var7.set(
                                       var8,
                                       ((String)var7.get(var8))
                                          .replace("%block_x%", String.valueOf(var5xx.getPlayer().getLocation().getBlockX()))
                                          .replace("%loc_x%", String.valueOf(var5xx.getPlayer().getLocation().getX()))
                                          .replace(
                                             "%loc_x_short%",
                                             String.valueOf(InventoryManager.this.decimalFormat.format(var5xx.getPlayer().getLocation().getX()))
                                          )
                                          .replace("%block_y%", String.valueOf(var5xx.getPlayer().getLocation().getBlockY()))
                                          .replace("%loc_y%", String.valueOf(var5xx.getPlayer().getLocation().getY()))
                                          .replace(
                                             "%loc_y_short%",
                                             String.valueOf(InventoryManager.this.decimalFormat.format(var5xx.getPlayer().getLocation().getY()))
                                          )
                                          .replace("%block_z%", String.valueOf(var5xx.getPlayer().getLocation().getBlockZ()))
                                          .replace("%loc_z%", String.valueOf(var5xx.getPlayer().getLocation().getZ()))
                                          .replace(
                                             "%loc_z_short%",
                                             String.valueOf(InventoryManager.this.decimalFormat.format(var5xx.getPlayer().getLocation().getZ()))
                                          )
                                          .replace("%yaw%", String.valueOf(var5xx.getPlayer().getLocation().getYaw()))
                                          .replace(
                                             "%yaw_short%",
                                             String.valueOf(InventoryManager.this.decimalFormat.format(var5xx.getPlayer().getLocation().getYaw()))
                                          )
                                          .replace("%pitch%", String.valueOf(var5xx.getPlayer().getLocation().getPitch()))
                                          .replace(
                                             "%pitch_short%",
                                             String.valueOf(InventoryManager.this.decimalFormat.format(var5xx.getPlayer().getLocation().getPitch()))
                                          )
                                          .replace("%food%", String.valueOf(var5xx.getPlayer().getFood()))
                                          .replace("%health%", String.valueOf(var5xx.getPlayer().getHealth()))
                                          .replace("%fly%", String.valueOf(var5xx.getPlayer().isFly()))
                                          .replace("%xp_level%", String.valueOf(var5xx.getPlayer().getXpLevel()))
                                          .replace("%xp%", String.valueOf(var5xx.getPlayer().getXp()))
                                          .replace("%server%", var5xx.getServer())
                                          .replace("%gamemode%", var5xx.getPlayer().getGameMode().name())
                                          .replace("%world%", var5xx.getPlayer().getWorld())
                                          .replace("%id%", String.valueOf(var5xx.getId()))
                                          .replace("%time%", InventoryManager.this.dateFormat.format(var5xx.getCreatedAt()))
                                          .replace("%cause%", var5xx.getCause().name())
                                    );
                                    if (var5xx.getCause() == InventorySaveCause.DEATH) {
                                       if (var5xx.getPlayer().getDeathCause() == null) {
                                          var7.set(
                                             var8,
                                             ((String)var7.get(var8))
                                                .replace("%death_cause%", Messages.getRowMessage("Inventory.History.Item.UNKNOWN_DEATH_REASON"))
                                          );
                                       } else {
                                          var7.set(var8, ((String)var7.get(var8)).replace("%death_cause%", var5xx.getPlayer().getDeathCause()));
                                       }
                                    }

                                    var7.set(var8, (String)var7.get(var8));
                                 }

                                 ItemCreator.setLore(var6, var7);
                                 var4x.setItem(var2xx, var6);
                                 var5x.getInventories()
                                    .put(
                                       var2xx,
                                       new InventoryInfo(
                                          var5xx.getId(),
                                          var5xx.getInventory(),
                                          var5xx.getPlayer().getUuid(),
                                          var5xx.getPlayer(),
                                          var5xx.getCreatedAt(),
                                          InventoryManager.this.config.getString("General.server")
                                       )
                                    );
                                 var2xx++;
                              }
                           }

                           if (var3xx < var5) {
                              var4x.setItem(53, new ItemStack(Material.AIR, 1));
                           }

                           if (var3xx < var4 || var3 == 1) {
                              var4x.setItem(45, new ItemStack(Material.AIR, 1));
                           }

                            var1.setMenu(var5x);
                            var1.getPlayer().openInventory(var4x);
                              }
                           }).runTask(InventorySaver.getInstance());
                         }
                      }
                   );
            }
         }
      );
   }

   public void openEnderchestInventory(final InvSavePlayer var1, final UUID var2, final int var3) {
      final int var4 = var3 * 45 - 45;
      final int var5 = var3 * 45;
      UUIDManager.getNameFromUUID(
         var2,
         new Callback<String>() {
            public void onSuccess(final String var1x) {
               ArrayList var2x = new ArrayList();
               String var3x = "inv-enderchest-history";
               var2x.add(new Replacer("playerName", var1x));
               var2x.add(new Replacer("page", String.valueOf(var3)));
               final Inventory var4x = InventoryManager.this.menuManager.getMenu(var3x, var2x);
               final HistoryMenu var5x = new HistoryMenu(var3x, MenuType.INVENTORY_HISTORY_ENDERCHEST, var4x, var2, var3);
               InventoryManager.this.dbManager
                  .getPlayerEnderchestInventories(
                     var2,
                     var4,
                      new Callback<List<DBInventory>>() {
                         public void onSuccess(final List<DBInventory> var1xx) {
                            (new BukkitRunnable() {
                              public void run() {
                            int var2xx = 0;
                            int var3xx = var4;

                           for (DBInventory var5xx : var1xx) {
                              if (++var3xx >= var4 && var2xx + var4 < var5) {
                                 ItemStack var6 = ItemCreator.generatePlayerHead(var1x, 1);
                                 switch (var5xx.getCause()) {
                                    case LOGIN:
                                       var6 = ItemCreator.generateItem("Enderchest.Menu.History.Cause.Login", InventoryManager.this.config, var2);
                                       break;
                                    case LOGOUT:
                                       var6 = ItemCreator.generateItem("Enderchest.Menu.History.Cause.Logout", InventoryManager.this.config, var2);
                                       break;
                                    case DEATH:
                                       var6 = ItemCreator.generateItem("Enderchest.Menu.History.Cause.Death", InventoryManager.this.config, var2);
                                       break;
                                    case MANUAL:
                                       var6 = ItemCreator.generateItem("Enderchest.Menu.History.Cause.Manual", InventoryManager.this.config, var2);
                                       break;
                                    case AUTO_UPDATE:
                                       var6 = ItemCreator.generateItem("Enderchest.Menu.History.Cause.AutoSave", InventoryManager.this.config, var2);
                                       break;
                                    case WORLD_CHANGE:
                                       var6 = ItemCreator.generateItem("Enderchest.Menu.History.Cause.WorldChange", InventoryManager.this.config, var2);
                                 }

                                 ItemCreator.setDisplayName(
                                    var6,
                                    Messages.getRowMessage("Inventory.History.Item.TITLE")
                                       .replace("%time%", InventoryManager.this.dateFormat.format(var5xx.getCreatedAt()))
                                 );
                                 List var7 = Messages.getListMessage("Inventory.History.Item.ENDERCHEST_LORE");

                                 for (int var8 = 0; var8 < var7.size(); var8++) {
                                    var7.set(
                                       var8,
                                       ((String)var7.get(var8))
                                          .replace("%world%", var5xx.getPlayer().getWorld())
                                          .replace("%id%", String.valueOf(var5xx.getId()))
                                          .replace("%time%", InventoryManager.this.dateFormat.format(var5xx.getCreatedAt()))
                                          .replace("%server%", var5xx.getServer())
                                          .replace("%cause%", var5xx.getCause().name())
                                    );
                                    var7.set(var8, (String)var7.get(var8));
                                 }

                                 ItemCreator.setLore(var6, var7);
                                 var4x.setItem(var2xx, var6);
                                 var5x.getInventories()
                                    .put(
                                       var2xx,
                                       new InventoryInfo(
                                          var5xx.getId(),
                                          var5xx.getInventory(),
                                          var5xx.getPlayer().getUuid(),
                                          var5xx.getPlayer(),
                                          var5xx.getCreatedAt(),
                                          InventoryManager.this.config.getString("General.server")
                                       )
                                    );
                                 var2xx++;
                              }
                           }

                           if (var3xx < var5) {
                              var4x.setItem(53, new ItemStack(Material.AIR, 1));
                           }

                           if (var3xx < var4 || var3 == 1) {
                              var4x.setItem(45, new ItemStack(Material.AIR, 1));
                           }

                            var1.setMenu(var5x);
                            var1.getPlayer().openInventory(var4x);
                              }
                           }).runTask(InventorySaver.getInstance());
                         }
                      }
                   );
            }
         }
      );
   }

   public void saveInventory(Player var1, Inventory var2, InventorySaveCause var3, boolean var4, Callback var5) {
      List var6 = this.config.getStringList("Inventory.disabled-worlds");
      if (var4 || !var6.contains(var1.getWorld().getName())) {
         this.dbManager.saveInventory(var1, var2, var3, this.config.getString("General.server"), var5);
      }
   }

   public void saveEnderchestInventory(Player var1, Inventory var2, InventorySaveCause var3, boolean var4, Callback var5) {
      List var6 = this.config.getStringList("Enderchest.disabled-worlds");
      if (var4 || !var6.contains(var1.getWorld().getName())) {
         if (!this.isInventoryEmpty(var2) || this.config.getBoolean("Enderchest.Save.saveEmpty") || var4) {
            this.dbManager.saveEnderchestInventory(var1, var2, var3, this.config.getString("General.server"), var5);
         }
      }
   }

   private boolean isInventoryEmpty(Inventory var1) {
      if (var1 == null) {
         return true;
      }

      for (ItemStack var3 : var1.getContents()) {
         if (var3 != null && var3.getType() != Material.AIR) {
            return false;
         }
      }

      return true;
   }

   public void savePlayer(Player var1, Callback var2) {
      this.dbManager.savePlayer(var1, var2);
   }

   public void deleteInventory(Integer var1, Callback<Boolean> var2) {
      this.dbManager.deleteInventory(var1, var2);
   }

   public void deleteEnderchestInventory(Integer var1, Callback<Boolean> var2) {
      this.dbManager.deleteEnderchestInventory(var1, var2);
   }

   public void setInventoryToViewer(InvSavePlayer var1) {
      int var2 = var1.getOpenMenu().getInventory().getSize();
      if (var2 > var1.getPlayer().getInventory().getSize()) {
         var2 = var1.getPlayer().getInventory().getSize();
      }

      for (int var3 = 0; var3 < var2; var3++) {
         var1.getPlayer().getInventory().setItem(var3, var1.getOpenMenu().getInventory().getItem(var3));
      }
   }

   public void setInventoryToPlayer(InvSavePlayer var1, InventoryPlayerMenu var2) {
      Player var3 = Bukkit.getPlayer(var2.getPlayerUUID());
      if (var3 == null) {
         var1.getPlayer().sendMessage(Messages.getRowMessage("General.PLAYER_NOT_ONLINE"));
      } else {
         int var4 = var1.getOpenMenu().getInventory().getSize();
         if (var4 > var3.getInventory().getSize()) {
            var4 = var3.getInventory().getSize();
         }

         for (int var5 = 0; var5 < var4; var5++) {
            var3.getInventory().setItem(var5, var1.getOpenMenu().getInventory().getItem(var5));
         }

         SimpleDateFormat var6 = new SimpleDateFormat(GeneralHelper.DATE_FORMAT);
         var3.sendMessage(Messages.getRowMessage("Notify.INVENTORY_RESTORE").replace("%time%", var6.format(var2.getCreatedAt())));
      }
   }

   public void setXpLevelToPlayer(InvSavePlayer var1, InventoryPlayerMenu var2) {
      Player var3 = Bukkit.getPlayer(var2.getPlayerUUID());
      if (var3 == null) {
         var1.getPlayer().sendMessage(Messages.getRowMessage("General.PLAYER_NOT_ONLINE"));
      } else {
         var3.setExp(var2.getDbPlayer().getXp());
         var3.setLevel(var2.getDbPlayer().getXpLevel());
      }
   }

   public void setEnderchestToPlayer(InvSavePlayer var1, Inventory var2, UUID var3) {
      Player var4 = Bukkit.getPlayer(var3);
      if (var4 == null) {
         var1.getPlayer().sendMessage(Messages.getRowMessage("General.PLAYER_NOT_ONLINE"));
      } else {
         int var5 = var2.getSize();
         if (var5 > var4.getEnderChest().getSize()) {
            var5 = var4.getEnderChest().getSize();
         }

         for (int var6 = 0; var6 < var5; var6++) {
            var4.getEnderChest().setItem(var6, var2.getItem(var6));
         }
      }
   }

   public void getPlayerInventory(Integer var1, Callback<Inventory> var2) {
      this.dbManager.getPlayerInventory(var1, var2);
   }

   public void getPlayerEnderchestInventory(Integer var1, Callback<Inventory> var2) {
      this.dbManager.getPlayerInventory(var1, var2);
   }

   public void openPlayerOfflineInventory(InvSavePlayer var1, Player var2) {
      ArrayList var3 = new ArrayList();
      var3.add(new Replacer("playerName", var2.getName()));
      String var4 = "inv-offline";
      Inventory var5 = this.menuManager.getMenu(var4, var3);
      InventoryPlayerMenu var6 = new InventoryPlayerMenu(var4, MenuType.INVENTORY_OFFLINE, var5, null, var2.getUniqueId(), null);

      for (int var7 = 0; var7 < var2.getInventory().getContents().length; var7++) {
         if (var2.getInventory().getItem(var7) != null) {
            var5.setItem(var7, var2.getInventory().getItem(var7));
         }
      }

      var1.setMenu(var6);
      var1.setInventory(var5);
      var1.getPlayer().openInventory(var6.getInventory());
   }

   public void openPlayerOfflineEnderInventory(InvSavePlayer var1, Player var2) {
      ArrayList var3 = new ArrayList();
      var3.add(new Replacer("playerName", var2.getName()));
      String var4 = "inv-offline-ender";
      Inventory var5 = this.menuManager.getMenu(var4, var3);
      InventoryPlayerMenu var6 = new InventoryPlayerMenu(var4, MenuType.INVENTORY_OFFLINE_ENDERCHEST, var5, null, var2.getUniqueId(), null);

      for (int var7 = 0; var7 < 27; var7++) {
         if (var2.getEnderChest().getItem(var7) != null) {
            var5.setItem(var7, var2.getEnderChest().getItem(var7));
         }
      }

      var1.setMenu(var6);
      var1.setInventory(var5);
      var1.getPlayer().openInventory(var6.getInventory());
   }

   public void openPlayerOnlineInventory(final InvSavePlayer var1, final Player var2) {
      final ArrayList var3 = new ArrayList();
      String var4 = "inv-edit-player";
      var3.add(new Replacer("playerName", var2.getName()));
      final Inventory var5 = this.menuManager.getMenu(var4, var3);

      for (int var6 = 0; var6 < var2.getInventory().getContents().length; var6++) {
         if (var2.getInventory().getContents()[var6] != null) {
            var5.setItem(var6, var2.getInventory().getContents()[var6]);
         }
      }

      InventoryPlayerMenu var7 = new InventoryPlayerMenu(var4, MenuType.INVENTORY_ACTUAL_PLAYER, var5, null, var1.getPlayer().getUniqueId(), null);
      var1.setMenu(var7);
      var1.getPlayer().openInventory(var5);
      (new BukkitRunnable() {
         public void run() {
            ItemStack var1x = var5.getItem(48);
            var3.clear();
            var3.add(new Replacer("playerName", var2.getName()));
            var3.add(new Replacer("world", String.valueOf(var2.getLocation().getWorld().getName())));
            var3.add(new Replacer("block_x", String.valueOf(var2.getLocation().getBlockX())));
            var3.add(new Replacer("loc_x", String.valueOf(var2.getLocation().getX())));
            var3.add(new Replacer("loc_x_short", String.valueOf(InventoryManager.this.decimalFormat.format(var2.getLocation().getX()))));
            var3.add(new Replacer("block_y", String.valueOf(var2.getLocation().getBlockY())));
            var3.add(new Replacer("loc_y", String.valueOf(var2.getLocation().getY())));
            var3.add(new Replacer("loc_y_short", String.valueOf(InventoryManager.this.decimalFormat.format(var2.getLocation().getY()))));
            var3.add(new Replacer("block_z", String.valueOf(var2.getLocation().getBlockZ())));
            var3.add(new Replacer("loc_z", String.valueOf(var2.getLocation().getZ())));
            var3.add(new Replacer("loc_z_short", String.valueOf(InventoryManager.this.decimalFormat.format(var2.getLocation().getZ()))));
            var3.add(new Replacer("pitch", String.valueOf(var2.getLocation().getPitch())));
            var3.add(new Replacer("pitch_short", String.valueOf(InventoryManager.this.decimalFormat.format(var2.getLocation().getPitch()))));
            var3.add(new Replacer("yaw", String.valueOf(var2.getLocation().getYaw())));
            var3.add(new Replacer("yaw_short", String.valueOf(InventoryManager.this.decimalFormat.format(var2.getLocation().getYaw()))));
            var3.add(new Replacer("health", String.valueOf(var2.getHealth())));
            var3.add(new Replacer("healthMax", String.valueOf(var2.getHealthScale())));
            var3.add(new Replacer("fly", String.valueOf(var2.isFlying())));
            var3.add(new Replacer("sleep", String.valueOf(var2.isSleeping())));
            var3.add(new Replacer("food", String.valueOf(var2.getFoodLevel())));
            var3.add(new Replacer("xp_level", String.valueOf(var2.getLevel())));
            var3.add(new Replacer("xp", String.valueOf(var2.getExp())));
            var3.add(new Replacer("gamemode", String.valueOf(var2.getGameMode().name())));
            ItemCreator.setLore(var1x, "Items.item-48", MenuManager.getMenuConfig("inv-edit-player"), var3);
            var5.setItem(48, var1x);
            if (!InventoryManager.this.watchers.containsKey(var1)) {
               this.cancel();
            }
         }
      }).runTaskTimer(InventorySaver.getInstance(), 0L, 1L);
      (new BukkitRunnable() {
         int lastCount = -1;

         public void run() {
            if (!InventoryManager.this.watchers.containsKey(var1)) {
               this.cancel();
            }

            int var1x = 0;

            for (ItemStack var5 : var2.getInventory().getContents()) {
               if (var5 != null) {
                  var1x += var5.getAmount();
               }
            }

            if (this.lastCount != -1 && this.lastCount != var1x) {
               InventoryManager.this.setInventoryToWatchersFromPlayers(var2);
            }

            this.lastCount = var1x;
         }
      }).runTaskTimer(InventorySaver.getInstance(), 0L, 3L);
      this.watchers.put(var1, var2);
   }

   public void openPlayerOnlineEnderchestInventory(final InvSavePlayer var1, final Player var2) {
      final ArrayList var3 = new ArrayList();
      String var4 = "inv-enderchest-edit-player";
      var3.add(new Replacer("playerName", var2.getName()));
      final Inventory var5 = this.menuManager.getMenu(var4, var3);

      for (int var6 = 0; var6 < var2.getEnderChest().getContents().length; var6++) {
         if (var2.getEnderChest().getContents()[var6] != null) {
            var5.setItem(var6, var2.getEnderChest().getContents()[var6]);
         }
      }

      InventoryPlayerMenu var7 = new InventoryPlayerMenu(var4, MenuType.ENDERCHEST_ACTUAL_PLAYER, var5, null, var1.getPlayer().getUniqueId(), null);
      var1.setMenu(var7);
      var1.getPlayer().openInventory(var5);
      (new BukkitRunnable() {
         public void run() {
            ItemStack var1x = var5.getItem(30);
            var3.clear();
            var3.add(new Replacer("playerName", var2.getName()));
            var3.add(new Replacer("world", String.valueOf(var2.getLocation().getWorld().getName())));
            var3.add(new Replacer("block_x", String.valueOf(var2.getLocation().getBlockX())));
            var3.add(new Replacer("loc_x", String.valueOf(var2.getLocation().getX())));
            var3.add(new Replacer("loc_x_short", String.valueOf(InventoryManager.this.decimalFormat.format(var2.getLocation().getX()))));
            var3.add(new Replacer("block_y", String.valueOf(var2.getLocation().getBlockY())));
            var3.add(new Replacer("loc_y", String.valueOf(var2.getLocation().getY())));
            var3.add(new Replacer("loc_y_short", String.valueOf(InventoryManager.this.decimalFormat.format(var2.getLocation().getY()))));
            var3.add(new Replacer("block_z", String.valueOf(var2.getLocation().getBlockZ())));
            var3.add(new Replacer("loc_z", String.valueOf(var2.getLocation().getZ())));
            var3.add(new Replacer("loc_z_short", String.valueOf(InventoryManager.this.decimalFormat.format(var2.getLocation().getZ()))));
            var3.add(new Replacer("pitch", String.valueOf(var2.getLocation().getPitch())));
            var3.add(new Replacer("pitch_short", String.valueOf(InventoryManager.this.decimalFormat.format(var2.getLocation().getPitch()))));
            var3.add(new Replacer("yaw", String.valueOf(var2.getLocation().getYaw())));
            var3.add(new Replacer("yaw_short", String.valueOf(InventoryManager.this.decimalFormat.format(var2.getLocation().getYaw()))));
            var3.add(new Replacer("health", String.valueOf(var2.getHealth())));
            var3.add(new Replacer("healthMax", String.valueOf(var2.getHealthScale())));
            var3.add(new Replacer("fly", String.valueOf(var2.isFlying())));
            var3.add(new Replacer("sleep", String.valueOf(var2.isSleeping())));
            var3.add(new Replacer("food", String.valueOf(var2.getFoodLevel())));
            var3.add(new Replacer("xp_level", String.valueOf(var2.getLevel())));
            var3.add(new Replacer("xp", String.valueOf(var2.getExp())));
            var3.add(new Replacer("gamemode", String.valueOf(var2.getGameMode().name())));
            ItemCreator.setLore(var1x, "Items.item-30", MenuManager.getMenuConfig("inv-enderchest-edit-player"), var3);
            var5.setItem(30, var1x);
            if (!InventoryManager.this.watchers.containsKey(var1)) {
               this.cancel();
            }
         }
      }).runTaskTimer(InventorySaver.getInstance(), 0L, 20L);
      this.enderchestWatchers.put(var1, var2);
   }

   public void setInventoryToWatchersFromPlayers(Player var1) {
      for (Entry var3 : this.watchers.entrySet()) {
         if (((Player)var3.getValue()).equals(var1)) {
            InvSavePlayer var4 = (InvSavePlayer)var3.getKey();

            for (int var5 = 0; var5 < 41; var5++) {
               if (var1.getInventory().getContents()[var5] != null) {
                  var4.getOpenMenu().getInventory().setItem(var5, var1.getInventory().getContents()[var5]);
               } else {
                  var4.getOpenMenu().getInventory().setItem(var5, new ItemStack(Material.AIR));
               }
            }
         }
      }
   }

   public void setInventoryToPlayersFromWatchers(final InvSavePlayer var1) {
      final Player var2 = this.watchers.get(var1);
      if (var2 != null) {
         for (int var3 = 0; var3 < 41; var3++) {
            if (var1.getOpenMenu().getInventory().getContents()[var3] != null) {
               var2.getInventory().setItem(var3, var1.getOpenMenu().getInventory().getContents()[var3]);
            } else {
               var2.getInventory().setItem(var3, new ItemStack(Material.AIR));
            }
         }

         (new BukkitRunnable() {
            public void run() {
               if (!InventoryManager.this.isSame(var2.getInventory(), var1.getOpenMenu().getInventory())) {
                  InventoryManager.this.setInventoryToPlayersFromWatchers(var1);
               }
            }
         }).runTaskLater(InventorySaver.getInstance(), 20L);
      }
   }

   private boolean isSame(Inventory var1, Inventory var2) {
      boolean var3 = true;

      for (int var4 = 0; var4 < 40; var4++) {
         if (var1.getContents()[var4] == null && var2.getContents()[var4] != null) {
            var3 = false;
         }

         if (var1.getContents()[var4] != null && var2.getContents()[var4] != null && !var1.getContents()[var4].equals(var2.getContents()[var4])) {
            var3 = false;
         }
      }

      return var3;
   }

   public boolean isWatching(Player var1) {
      for (Entry var3 : this.watchers.entrySet()) {
         if (((Player)var3.getValue()).equals(var1)) {
            return true;
         }
      }

      return false;
   }

   public void removeWatcher(InvSavePlayer var1) {
      this.watchers.remove(var1);
   }

   public boolean isWatcher(InvSavePlayer var1) {
      return this.watchers.containsKey(var1);
   }

   public void setEnderchestToWatchersFromPlayers(Player var1) {
      for (Entry var3 : this.enderchestWatchers.entrySet()) {
         if (((Player)var3.getValue()).equals(var1)) {
            InvSavePlayer var4 = (InvSavePlayer)var3.getKey();

            for (int var5 = 0; var5 < 27; var5++) {
               if (var1.getEnderChest().getContents()[var5] != null) {
                  var4.getOpenMenu().getInventory().setItem(var5, var1.getEnderChest().getContents()[var5]);
               } else {
                  var4.getOpenMenu().getInventory().setItem(var5, new ItemStack(Material.AIR));
               }
            }
         }
      }
   }

   public void setEnderchestToPlayersFromWatchers(final InvSavePlayer var1) {
      final Player var2 = this.enderchestWatchers.get(var1);
      if (var2 != null) {
         for (int var3 = 0; var3 < 27; var3++) {
            if (var1.getOpenMenu().getInventory().getContents()[var3] != null) {
               var2.getEnderChest().setItem(var3, var1.getOpenMenu().getInventory().getContents()[var3]);
            } else {
               var2.getEnderChest().setItem(var3, new ItemStack(Material.AIR));
            }
         }

         (new BukkitRunnable() {
            public void run() {
               if (!InventoryManager.this.isSameEnderchest(var2.getEnderChest(), var1.getOpenMenu().getInventory())) {
                  InventoryManager.this.setEnderchestToPlayersFromWatchers(var1);
               }
            }
         }).runTaskLater(InventorySaver.getInstance(), 20L);
      }
   }

   private boolean isSameEnderchest(Inventory var1, Inventory var2) {
      boolean var3 = true;

      for (int var4 = 0; var4 < 27; var4++) {
         if (var1.getContents()[var4] == null && var2.getContents()[var4] != null) {
            var3 = false;
         }

         if (var1.getContents()[var4] != null && var2.getContents()[var4] != null && !var1.getContents()[var4].equals(var2.getContents()[var4])) {
            var3 = false;
         }
      }

      return var3;
   }

   public boolean isEnderchestWatching(Player var1) {
      for (Entry var3 : this.enderchestWatchers.entrySet()) {
         if (((Player)var3.getValue()).equals(var1)) {
            return true;
         }
      }

      return false;
   }

   public void removeEnderchestWatcher(InvSavePlayer var1) {
      this.enderchestWatchers.remove(var1);
   }

   public boolean isEnderchestWatcher(InvSavePlayer var1) {
      return this.enderchestWatchers.containsKey(var1);
   }
}
