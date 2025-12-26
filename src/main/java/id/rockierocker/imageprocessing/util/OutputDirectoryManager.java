package id.rockierocker.imageprocessing.util;

import id.rockierocker.imageprocessing.config.AppConfig;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages output directory for processed files with automatic cleanup
 * Supports both configured directory and system temporary directory
 */
public class OutputDirectoryManager {

    private static final Logger LOGGER = Logger.getLogger(OutputDirectoryManager.class.getName());
    private static OutputDirectoryManager instance;

    private final Path outputDirectory;
    private final boolean isTemporary;
    private final ScheduledExecutorService cleanupScheduler;

    private OutputDirectoryManager() {
        // Load configuration
        String configuredPath = AppConfig.getProperty("output.directory");

        if (configuredPath != null && !configuredPath.trim().isEmpty()) {
            // Use configured directory
            this.outputDirectory = Paths.get(configuredPath.trim());
            this.isTemporary = false;
            LOGGER.info("Using configured output directory: " + outputDirectory);
        } else {
            // Use system temporary directory
            String tempDir = System.getProperty("java.io.tmpdir");
            this.outputDirectory = Paths.get(tempDir, "image-processing-output");
            this.isTemporary = true;
            LOGGER.info("Using temporary output directory: " + outputDirectory);
        }

        // Create directory if it doesn't exist
        try {
            Files.createDirectories(outputDirectory);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to create output directory", e);
            throw new RuntimeException("Cannot create output directory: " + outputDirectory, e);
        }

        // Initialize cleanup scheduler for temporary files
        if (isTemporary && AppConfig.getBooleanProperty("temp.file.auto.cleanup.enabled", true)) {
            int intervalMinutes = AppConfig.getIntProperty("temp.file.cleanup.interval.minutes", 60);
            cleanupScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread thread = new Thread(r, "TempFileCleanup");
                thread.setDaemon(true);
                return thread;
            });

            cleanupScheduler.scheduleAtFixedRate(
                this::cleanupOldFiles,
                intervalMinutes,
                intervalMinutes,
                TimeUnit.MINUTES
            );

            LOGGER.info("Automatic cleanup scheduled every " + intervalMinutes + " minutes");
        } else {
            cleanupScheduler = null;
        }

        // Register shutdown hook to cleanup scheduler
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));
    }

    /**
     * Get singleton instance
     */
    public static synchronized OutputDirectoryManager getInstance() {
        if (instance == null) {
            instance = new OutputDirectoryManager();
        }
        return instance;
    }

    /**
     * Get the output directory path
     */
    public Path getOutputDirectory() {
        return outputDirectory;
    }

    /**
     * Check if using temporary directory
     */
    public boolean isTemporary() {
        return isTemporary;
    }

    /**
     * Create a new file in the output directory with given name
     */
    public File createOutputFile(String fileName) throws IOException {
        Path filePath = outputDirectory.resolve(fileName);
        return filePath.toFile();
    }

    /**
     * Create a unique temporary file in the output directory
     */
    public File createTempFile(String prefix, String suffix) throws IOException {
        return Files.createTempFile(outputDirectory, prefix, suffix).toFile();
    }

    /**
     * Clean up old files from temporary directory
     */
    public void cleanupOldFiles() {
        if (!isTemporary) {
            return; // Only cleanup temporary directories
        }

        int maxAgeHours = AppConfig.getIntProperty("temp.file.max.age.hours", 24);
        long maxAgeMillis = TimeUnit.HOURS.toMillis(maxAgeHours);
        long cutoffTime = System.currentTimeMillis() - maxAgeMillis;

        LOGGER.info("Starting cleanup of files older than " + maxAgeHours + " hours");

        try {
            Files.walk(outputDirectory)
                .filter(Files::isRegularFile)
                .forEach(path -> {
                    try {
                        BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
                        Instant creationTime = attrs.creationTime().toInstant();

                        if (creationTime.toEpochMilli() < cutoffTime) {
                            Files.delete(path);
                            LOGGER.fine("Deleted old file: " + path.getFileName());
                        }
                    } catch (IOException e) {
                        LOGGER.log(Level.WARNING, "Failed to delete file: " + path, e);
                    }
                });

            LOGGER.info("Cleanup completed");
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Error during cleanup", e);
        }
    }

    /**
     * Manually trigger cleanup (useful for testing or manual cleanup)
     */
    public void forceCleanup() {
        cleanupOldFiles();
    }

    /**
     * Shutdown cleanup scheduler
     */
    private void shutdown() {
        if (cleanupScheduler != null && !cleanupScheduler.isShutdown()) {
            LOGGER.info("Shutting down cleanup scheduler");
            cleanupScheduler.shutdown();
            try {
                if (!cleanupScheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    cleanupScheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                cleanupScheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Get directory size in bytes
     */
    public long getDirectorySize() {
        try {
            return Files.walk(outputDirectory)
                .filter(Files::isRegularFile)
                .mapToLong(path -> {
                    try {
                        return Files.size(path);
                    } catch (IOException e) {
                        return 0;
                    }
                })
                .sum();
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to calculate directory size", e);
            return 0;
        }
    }

    /**
     * Get number of files in directory
     */
    public long getFileCount() {
        try (var pathStream = Files.walk(outputDirectory)) {
            return pathStream
                .filter(Files::isRegularFile)
                .count();
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to count files", e);
            return 0;
        }
    }
}

