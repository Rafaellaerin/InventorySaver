package cz.laerin.invsave.manager;

import cz.laerin.invsave.InventorySaver;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class BackupManager {
   private final InventorySaver plugin;
   private BukkitTask backupTask;

   public BackupManager(InventorySaver plugin) {
      this.plugin = plugin;
   }

   public void start() {
      if (!this.plugin.getConfig().getBoolean("Maintenance.Backup.enabled", false)) {
         return;
      }

      long intervalMinutes = Math.max(1L, this.plugin.getConfig().getLong("Maintenance.Backup.interval-minutes", 360L));
      long intervalTicks = intervalMinutes * 60L * 20L;
      this.backupTask = new BukkitRunnable() {
         @Override
         public void run() {
            try {
               BackupManager.this.createBackup("scheduled");
            } catch (IOException var2) {
               BackupManager.this.plugin.getLogger().warning("Failed to create scheduled backup: " + var2.getMessage());
            }
         }
      }.runTaskTimerAsynchronously(this.plugin, intervalTicks, intervalTicks);
   }

   public void reload() {
      this.stop();
      this.start();
   }

   public void stop() {
      if (this.backupTask != null) {
         this.backupTask.cancel();
         this.backupTask = null;
      }
   }

   public boolean isScheduled() {
      return this.backupTask != null;
   }

   public File getBackupDirectory() {
      return new File(this.plugin.getDataFolder(), "backups");
   }

   public File createBackup(String reason) throws IOException {
      File dataFolder = this.plugin.getDataFolder();
      if (!dataFolder.exists()) {
         dataFolder.mkdirs();
      }

      File backupDirectory = this.getBackupDirectory();
      if (!backupDirectory.exists()) {
         backupDirectory.mkdirs();
      }

      String timestamp = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
      String cleanReason = reason == null ? "manual" : reason.replaceAll("[^a-zA-Z0-9_-]", "_");
      File backupFile = new File(backupDirectory, "InventorySaver-" + cleanReason + "-" + timestamp + ".zip");
      this.zipDataFolder(dataFolder.toPath(), backupDirectory.toPath(), backupFile);
      this.pruneOldBackups();
      return backupFile;
   }

   public void pruneOldBackups() {
      int keep = this.plugin.getConfig().getInt("Maintenance.Backup.keep", 10);
      if (keep <= 0) {
         return;
      }

      File[] backups = this.getBackupDirectory().listFiles((dir, name) -> name.toLowerCase().endsWith(".zip"));
      if (backups == null || backups.length <= keep) {
         return;
      }

      Arrays.sort(backups, Comparator.comparingLong(File::lastModified).reversed());
      for (int index = keep; index < backups.length; index++) {
         if (!backups[index].delete()) {
            this.plugin.getLogger().warning("Failed to delete old backup: " + backups[index].getName());
         }
      }
   }

   private void zipDataFolder(Path dataFolder, Path backupDirectory, File backupFile) throws IOException {
      boolean includeSQLite = this.plugin.getConfig().getBoolean("Maintenance.Backup.include-sqlite", true);
      try (ZipOutputStream zipOutputStream = new ZipOutputStream(new FileOutputStream(backupFile));
         Stream<Path> stream = Files.walk(dataFolder)) {
         stream.filter(Files::isRegularFile).forEach(path -> {
            try {
               if (path.startsWith(backupDirectory)) {
                  return;
               }

               if (!includeSQLite && path.getFileName().toString().toLowerCase().endsWith(".db")) {
                  return;
               }

               String entryName = dataFolder.relativize(path).toString().replace(File.separatorChar, '/');
               zipOutputStream.putNextEntry(new ZipEntry(entryName));
               Files.copy(path, zipOutputStream);
               zipOutputStream.closeEntry();
            } catch (IOException var6) {
               throw new BackupException(var6);
            }
         });
      } catch (BackupException var5) {
         throw var5.getCause();
      }
   }

   private static class BackupException extends RuntimeException {
      BackupException(IOException cause) {
         super(cause);
      }

      @Override
      public synchronized IOException getCause() {
         return (IOException)super.getCause();
      }
   }
}
