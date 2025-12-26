# Image Processing - Output Directory Management

Sistem manajemen output directory dengan automatic cleanup untuk temporary files.

## 🎯 Fitur Utama

### 1. **Flexible Output Directory**
- ✅ Konfigurasi path via `application.properties`
- ✅ Fallback otomatis ke system temp directory
- ✅ Support Windows dan Linux

### 2. **Automatic Cleanup untuk Temporary Files**
- ✅ Scheduled cleanup dengan ScheduledExecutorService
- ✅ Konfigurable max age (default: 24 jam)
- ✅ Konfigurable interval (default: 60 menit)
- ✅ Bisa di-enable/disable via config

### 3. **Cross-Platform Support**
- ✅ Windows: `C:\Users\<user>\AppData\Local\Temp\image-processing-output`
- ✅ Linux: `/tmp/image-processing-output`
- ✅ Custom: Sesuai konfigurasi

## ⚙️ Konfigurasi

### application.properties

```properties
# Output directory configuration
# Jika kosong atau tidak diset, akan menggunakan system temp directory
output.directory=

# Contoh Windows:
# output.directory=C:/temp/image-processing
# output.directory=D:/output/images

# Contoh Linux:
# output.directory=/var/tmp/image-processing
# output.directory=/home/user/output

# Maximum age of temporary files in hours (default: 24)
temp.file.max.age.hours=24

# Enable/disable automatic cleanup
temp.file.auto.cleanup.enabled=true

# Cleanup interval in minutes (default: 60)
temp.file.cleanup.interval.minutes=60
```

## 🚀 Cara Pakai

### 1. Basic Usage

```java
import id.rockierocker.imageprocessing.util.OutputDirectoryManager;

// Get singleton instance
OutputDirectoryManager manager = OutputDirectoryManager.getInstance();

// Get output directory
Path outputDir = manager.getOutputDirectory();
System.out.println("Output: " + outputDir);

// Check if temporary
if (manager.isTemporary()) {
    System.out.println("Using temporary directory with auto-cleanup");
}
```

### 2. Create Output File

```java
// Create file with specific name
File outputFile = manager.createOutputFile("result.svg");

// Create temporary file
File tempFile = manager.createTempFile("temp_", ".pbm");
```

### 3. Image Conversion Pipeline

```java
import id.rockierocker.imageprocessing.conversion.PbmConversionBak;
import id.rockierocker.imageprocessing.conversion.PbmConvertion;
import id.rockierocker.imageprocessing.conversion.Bak;
import id.rockierocker.imageprocessing.conversion.SvgConvertion;

// Convert image to PBM
PbmConversionBak pbmConverter = new PbmConversionBak();
        File pbmFile = pbmConverter.process(new File("input.jpg"));

        // Convert PBM to SVG
        Bak svgConverter = new Bak();
        File svgFile = svgConverter.process(pbmFile);

System.out.

        println("SVG created: "+svgFile.getAbsolutePath());
```

### 4. Manual Cleanup

```java
// Force immediate cleanup (useful for testing)
manager.forceCleanup();

// Get statistics
System.out.println("Files: " + manager.getFileCount());
System.out.println("Size: " + manager.getDirectorySize() + " bytes");
```

### 5. Command Line Usage

```bash
# Dengan configured directory
java -Doutput.directory=/path/to/output Application input.jpg

# Dengan temporary directory (default)
java Application input.jpg

# Dengan custom cleanup interval
java -Dtemp.file.cleanup.interval.minutes=30 Application input.jpg
```

## 🔧 Implementasi Detail

### OutputDirectoryManager

**Singleton Pattern:**
- Thread-safe initialization
- Lazy loading

**Automatic Cleanup:**
```java
// Cleanup scheduler berjalan di background thread (daemon)
cleanupScheduler.scheduleAtFixedRate(
    this::cleanupOldFiles,
    intervalMinutes,
    intervalMinutes,
    TimeUnit.MINUTES
);
```

**File Age Detection:**
```java
// Menggunakan file creation time
BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
Instant creationTime = attrs.creationTime().toInstant();

if (creationTime.toEpochMilli() < cutoffTime) {
    Files.delete(path); // Delete old file
}
```

**Graceful Shutdown:**
```java
// Shutdown hook untuk cleanup scheduler
Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));
```

## 📊 Monitoring & Statistics

### Get Directory Info

```java
OutputDirectoryManager manager = OutputDirectoryManager.getInstance();

// File count
long fileCount = manager.getFileCount();

// Total size
long sizeBytes = manager.getDirectorySize();
double sizeMB = sizeBytes / (1024.0 * 1024.0);

// Display info
System.out.printf("Files: %d, Size: %.2f MB%n", fileCount, sizeMB);
```

### Logging

Class menggunakan `java.util.logging.Logger` dengan level:

- **INFO**: Normal operations (file created, cleanup started)
- **FINE**: Detailed operations (individual file deletions)
- **WARNING**: Non-fatal errors (failed to delete file)
- **SEVERE**: Fatal errors (cannot create directory)

**Enable detailed logging:**
```java
Logger logger = Logger.getLogger(OutputDirectoryManager.class.getName());
logger.setLevel(Level.FINE);
```

## 🧪 Testing

### Run Tests

```bash
mvn test
```

### Test Coverage

- Directory creation
- File creation (output file, temp file)
- File counting
- Size calculation
- Singleton pattern
- Cleanup functionality

### Manual Testing

```bash
# 1. Run application
java Application test.jpg

# 2. Check output directory
ls -la /tmp/image-processing-output  # Linux
dir %TEMP%\image-processing-output   # Windows

# 3. Check logs for cleanup activity
# Files older than configured time will be deleted automatically
```

## 🔄 Cleanup Behavior

### Automatic Cleanup

**Trigger:** Scheduled task setiap N menit (konfigurable)

**Kondisi penghapusan:**
- File creation time > max age (default: 24 jam)
- Hanya berlaku untuk temporary directory
- Configured directory TIDAK di-cleanup

**Example Timeline:**
```
00:00 - File created
24:00 - File eligible for deletion
24:00-25:00 - Cleanup scheduler runs, file deleted
```

### Manual Cleanup

```java
// Force cleanup immediately
manager.forceCleanup();

// Useful for:
// - Testing
// - Maintenance tasks
// - Before shutdown
```

## ⚠️ Catatan Penting

### 1. Configured vs Temporary Directory

| Aspek | Configured Directory | Temporary Directory |
|-------|---------------------|---------------------|
| Auto-cleanup | ❌ TIDAK | ✅ YA |
| Persistent | ✅ YA | ⚠️ Bisa dihapus OS |
| Use case | Production output | Development/testing |

### 2. File Locking

Files yang sedang dibuka/digunakan akan gagal dihapus:
- IOException akan di-log tapi tidak throw
- File akan dicoba lagi di cleanup cycle berikutnya

### 3. Performance

- Cleanup berjalan di background thread (daemon)
- Tidak block main application
- Files.walk() efficient untuk directory traversal

### 4. Thread Safety

- Singleton initialization: Thread-safe
- File operations: Thread-safe (java.nio.file)
- Scheduler: Single thread executor

## 📝 Best Practices

### 1. Configuration

```properties
# Production: Set explicit directory
output.directory=/var/app/image-processing/output
temp.file.auto.cleanup.enabled=false

# Development: Use temp directory
output.directory=
temp.file.auto.cleanup.enabled=true
temp.file.max.age.hours=1
```

### 2. Error Handling

```java
try {
    File output = manager.createOutputFile("result.svg");
    // Process...
} catch (IOException e) {
    // Handle error
    logger.log(Level.SEVERE, "Failed to create output file", e);
}
```

### 3. Resource Management

```java
// Files created by manager are regular files
// Clean up manually if needed before application exit
File tempFile = manager.createTempFile("temp_", ".tmp");
try {
    // Use file...
} finally {
    Files.deleteIfExists(tempFile.toPath());
}
```

## 🐛 Troubleshooting

### Issue: Directory not created

**Cause:** Permission denied

**Solution:**
```bash
# Linux: Check permissions
ls -ld /tmp/image-processing-output

# Windows: Run as Administrator or use user directory
output.directory=%USERPROFILE%/image-processing
```

### Issue: Files not cleaned up

**Check:**
1. Cleanup enabled? `temp.file.auto.cleanup.enabled=true`
2. Using temporary directory? `manager.isTemporary()` returns true
3. Files old enough? Check `temp.file.max.age.hours`
4. Scheduler running? Check logs

**Debug:**
```java
// Force cleanup to test
manager.forceCleanup();

// Check file age
BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
System.out.println("Created: " + attrs.creationTime());
```

### Issue: OutOfMemoryError during cleanup

**Cause:** Too many files in directory

**Solution:**
```properties
# Reduce max age
temp.file.max.age.hours=6

# Increase cleanup frequency
temp.file.cleanup.interval.minutes=30
```

## 📚 Reference

### Java Version

- Minimum: Java 8
- Recommended: Java 11+
- Uses: java.nio.file, ScheduledExecutorService

### Dependencies

- No external dependencies (pure Java)
- JUnit 5 untuk testing (test scope)

### Related Classes

- `AppConfig.java` - Configuration loader
- `PbmConvertion.java` - Uses OutputDirectoryManager
- `SvgConvertion.java` - Uses OutputDirectoryManager

---

## 🎉 Summary

Sistem output directory management ini menyediakan:

✅ **Flexible configuration** - Properties or temp directory  
✅ **Automatic cleanup** - Scheduled GC untuk temporary files  
✅ **Cross-platform** - Windows dan Linux support  
✅ **Thread-safe** - Safe untuk concurrent usage  
✅ **Monitoring** - Statistics dan logging  
✅ **Testable** - Full unit test coverage  

**Perfect untuk production dan development environment!** 🚀

