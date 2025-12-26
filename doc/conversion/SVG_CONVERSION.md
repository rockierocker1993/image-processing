# SVG Conversion Documentation

## Overview
`SvgConversion` adalah class yang bertanggung jawab untuk mengkonversi gambar PBM (Portable Bitmap) ke format SVG (Scalable Vector Graphics) menggunakan tool eksternal **Potrace**. Class ini mengotomatisasi proses deteksi, eksekusi, dan manajemen output dari potrace executable.

## Package
```
id.rockierocker.imageprocessing.conversion
```

## Dependencies

### External Libraries
- `id.rockierocker.imageprocessing.config.AppConfig` - untuk konfigurasi aplikasi
- `id.rockierocker.imageprocessing.util.OutputDirectoryManager` - untuk manajemen direktori output
- `java.io.*` - untuk file dan stream handling
- `java.nio.file.Files` - untuk operasi file
- `java.util.ArrayList` - untuk manajemen list
- `java.util.List` - interface list
- `java.util.Objects` - untuk null checking
- `java.util.logging.Logger` - untuk logging

### External Tools
- **Potrace** - Command-line tool untuk tracing bitmap menjadi vector graphics
  - Download: http://potrace.sourceforge.net/
  - Versi minimum: 1.0+

## Class Structure

### Fields
| Field | Type | Access | Description |
|-------|------|--------|-------------|
| `log` | `Logger` | `private static final` | Logger instance untuk mencatat proses konversi |
| `outputDirectoryManager` | `OutputDirectoryManager` | `private static final` | Singleton instance untuk manajemen direktori output |

### Methods

#### 1. `process(File inputFile)`
Metode utama untuk mengkonversi file PBM ke SVG menggunakan potrace.

**Signature:**
```java
public File process(File inputFile) throws Exception
```

**Parameters:**
- `inputFile` (File) - File PBM yang akan dikonversi ke SVG

**Returns:**
- `File` - File SVG hasil konversi

**Throws:**
- `IllegalArgumentException` - Jika file input null atau tidak ada
- `IllegalStateException` - Jika potrace executable tidak ditemukan
- `IOException` - Jika gagal membaca/menulis file
- `RuntimeException` - Jika potrace gagal dengan exit code non-zero
- `Exception` - Exception umum lainnya

**Process Flow:**
1. **Validasi Input**
   - Memeriksa apakah file tidak null dan exists
   - Throw `IllegalArgumentException` jika validasi gagal

2. **Deteksi Potrace Path**
   - Membaca konfigurasi `potrace.location` dari AppConfig
   - Validasi path dengan `testPotraceCommand()`
   - Jika invalid atau null, jalankan `detectPotracePath()`
   - Throw `IllegalStateException` jika tidak ditemukan

3. **Persiapan Output**
   - Generate nama file output menggunakan `getOutputFileName()`
   - Buat file output menggunakan `OutputDirectoryManager`

4. **Eksekusi Potrace**
   - Build command: `potrace -s -o <output> <input>`
   - Jalankan proses menggunakan `ProcessBuilder`
   - Redirect error stream ke output stream

5. **Monitor Proses**
   - Baca output stream secara real-time
   - Log setiap line output
   - Tunggu hingga proses selesai

6. **Validasi Output**
   - Periksa exit code (harus 0)
   - Verifikasi file output exists dan tidak kosong
   - Throw exception jika ada kegagalan

7. **Return File**
   - Return file SVG yang berhasil dibuat
   - Log informasi cleanup jika menggunakan temporary directory

#### 2. `toByteArrayOutputStream(File file)`
Metode utility untuk mengkonversi File ke ByteArrayOutputStream.

**Signature:**
```java
public ByteArrayOutputStream toByteArrayOutputStream(File file) throws IOException
```

**Parameters:**
- `file` (File) - File yang akan dikonversi

**Returns:**
- `ByteArrayOutputStream` - Stream berisi data file

**Throws:**
- `IOException` - Jika gagal membaca file

**Usage:**
```java
File svgFile = svgConversion.process(pbmFile);
ByteArrayOutputStream stream = svgConversion.toByteArrayOutputStream(svgFile);
```

#### 3. `detectPotracePath()` (private)
Metode untuk mendeteksi lokasi potrace executable berdasarkan OS.

**Signature:**
```java
private String detectPotracePath()
```

**Returns:**
- `String` - Path ke potrace executable, atau null jika tidak ditemukan

**Detection Strategy:**

**Windows Paths (Prioritas):**
1. `potrace.exe` (current directory)
2. `data\potrace\src\potrace.exe` (relative path)
3. `..\..\data\potrace\src\potrace.exe` (parent relative)
4. `C:\Program Files\potrace\potrace.exe` (standard installation)
5. `%POTRACE_HOME%\potrace.exe` (environment variable)

**Linux/Mac Paths (Prioritas):**
1. `potrace` (current directory)
2. `/usr/bin/potrace` (system binary)
3. `/usr/local/bin/potrace` (local installation)
4. `data/potrace/src/potrace` (relative path)
5. `../../data/potrace/src/potrace` (parent relative)
6. `$POTRACE_HOME/potrace` (environment variable)

**Detection Process:**
- Iterasi setiap possible path
- Cek file exists dan canExecute()
- Test dengan `testPotraceCommand()` untuk PATH
- Return path pertama yang valid
- Log warning jika tidak ditemukan

#### 4. `testPotraceCommand(String command)` (private)
Metode untuk menguji apakah command potrace valid.

**Signature:**
```java
private boolean testPotraceCommand(String command)
```

**Parameters:**
- `command` (String) - Path atau command potrace untuk ditest

**Returns:**
- `boolean` - true jika command valid, false jika tidak

**Testing Method:**
- Eksekusi `potrace --version`
- Check exit code (0 atau 1 dianggap valid)
- Return false jika exception terjadi

#### 5. `getOutputFileName(String inputFileName)` (private)
Metode untuk generate nama file output dari input.

**Signature:**
```java
private String getOutputFileName(String inputFileName)
```

**Parameters:**
- `inputFileName` (String) - Nama file input

**Returns:**
- `String` - Nama file output dengan extension .svg

**Algorithm:**
- Cari posisi last dot (.)
- Extract base name (sebelum extension)
- Append `.svg` extension
- Contoh: `image.pbm` → `image.svg`

## Usage Examples

### Basic Usage
```java
SvgConversion svgConverter = new SvgConversion();
File pbmFile = new File("path/to/image.pbm");

try {
    File svgFile = svgConverter.process(pbmFile);
    System.out.println("SVG created: " + svgFile.getAbsolutePath());
} catch (IllegalArgumentException e) {
    System.err.println("Invalid input: " + e.getMessage());
} catch (IllegalStateException e) {
    System.err.println("Potrace not found: " + e.getMessage());
} catch (Exception e) {
    System.err.println("Conversion error: " + e.getMessage());
    e.printStackTrace();
}
```

### Complete Workflow (Image to SVG)
```java
// Step 1: Convert image to PBM
PbmConversion pbmConverter = new PbmConversion();
File inputImage = new File("input.jpg");
ByteArrayOutputStream pbmStream = pbmConverter.process(inputImage);

// Save PBM to temporary file
File pbmFile = File.createTempFile("temp", ".pbm");
try (FileOutputStream fos = new FileOutputStream(pbmFile)) {
    pbmStream.writeTo(fos);
}

// Step 2: Convert PBM to SVG
SvgConversion svgConverter = new SvgConversion();
File svgFile = svgConverter.process(pbmFile);

// Step 3: Use SVG file
System.out.println("Final SVG: " + svgFile.getAbsolutePath());

// Cleanup temporary PBM
pbmFile.delete();
```

### Get SVG as Stream
```java
SvgConversion svgConverter = new SvgConversion();
File pbmFile = new File("image.pbm");

try {
    // Convert to SVG file
    File svgFile = svgConverter.process(pbmFile);
    
    // Convert to stream for web response or further processing
    ByteArrayOutputStream svgStream = svgConverter.toByteArrayOutputStream(svgFile);
    
    // Use stream (e.g., send as HTTP response)
    byte[] svgData = svgStream.toByteArray();
    String svgContent = new String(svgData, StandardCharsets.UTF_8);
    
    System.out.println("SVG Content Length: " + svgData.length);
} catch (Exception e) {
    e.printStackTrace();
}
```

### Batch Conversion
```java
SvgConversion svgConverter = new SvgConversion();
File pbmDirectory = new File("pbm_files");
File[] pbmFiles = pbmDirectory.listFiles((dir, name) -> name.endsWith(".pbm"));

List<File> svgFiles = new ArrayList<>();

for (File pbmFile : pbmFiles) {
    try {
        File svgFile = svgConverter.process(pbmFile);
        svgFiles.add(svgFile);
        System.out.println("Converted: " + pbmFile.getName() + " -> " + svgFile.getName());
    } catch (Exception e) {
        System.err.println("Failed to convert " + pbmFile.getName() + ": " + e.getMessage());
    }
}

System.out.println("Total converted: " + svgFiles.size() + "/" + pbmFiles.length);
```

### With Custom Configuration
```java
// Set potrace location in configuration
AppConfig.setProperty("potrace.location", "C:\\Tools\\potrace\\potrace.exe");

// Set output directory
AppConfig.setProperty("output.directory", "D:\\output\\svg");

// Now use converter
SvgConversion svgConverter = new SvgConversion();
File svgFile = svgConverter.process(new File("input.pbm"));

System.out.println("Output: " + svgFile.getAbsolutePath());
```

## Configuration

### AppConfig Properties

| Property | Type | Description | Default |
|----------|------|-------------|---------|
| `potrace.location` | String | Path ke potrace executable | null (auto-detect) |
| `output.directory` | String | Direktori untuk output SVG | System temp directory |

### Configuration File Example
```properties
# config.properties
potrace.location=C:\\Program Files\\potrace\\potrace.exe
output.directory=D:\\output\\svg
```

### Environment Variables

| Variable | Description | Example |
|----------|-------------|---------|
| `POTRACE_HOME` | Home directory potrace installation | `C:\Program Files\potrace` |

**Usage:**
```bash
# Windows
set POTRACE_HOME=C:\Program Files\potrace

# Linux/Mac
export POTRACE_HOME=/usr/local/potrace
```

## Potrace Integration

### Potrace Command Structure
```bash
potrace -s -o output.svg input.pbm
```

**Options Used:**
- `-s` : SVG output format
- `-o <file>` : Output file path
- `<input>` : Input PBM file

### Additional Potrace Options (Future Enhancement)
```bash
# Optimization
potrace -s -o output.svg --turdsize 2 input.pbm

# Smoothing
potrace -s -o output.svg --alphamax 1.0 input.pbm

# Color
potrace -s -o output.svg --color "#FF0000" input.pbm
```

### Potrace Installation

#### Windows
1. Download from http://potrace.sourceforge.net/
2. Extract to `C:\Program Files\potrace\`
3. Add to PATH or set `POTRACE_HOME`

#### Linux (Ubuntu/Debian)
```bash
sudo apt-get update
sudo apt-get install potrace
```

#### Linux (Fedora/CentOS)
```bash
sudo yum install potrace
```

#### macOS (Homebrew)
```bash
brew install potrace
```

#### Compile from Source
```bash
# Download source
wget http://potrace.sourceforge.net/download/potrace-1.16.tar.gz
tar xzf potrace-1.16.tar.gz
cd potrace-1.16

# Compile
./configure
make
sudo make install
```

## Technical Details

### Process Execution
- **ProcessBuilder**: Digunakan untuk menjalankan potrace sebagai external process
- **Stream Redirection**: Error stream di-redirect ke output stream untuk unified logging
- **Output Reading**: Real-time reading menggunakan BufferedReader
- **Exit Code Handling**: Exit code 0 = success, non-zero = failure

### Output Management
- **OutputDirectoryManager**: Centralized output directory management
- **Temporary Files**: Support untuk temporary directory dengan auto-cleanup
- **File Naming**: Automatic extension replacement (.pbm → .svg)

### Error Handling Strategy
1. **Input Validation**: Early validation sebelum processing
2. **Path Detection**: Multiple fallback paths untuk flexibility
3. **Process Monitoring**: Real-time output reading untuk debugging
4. **Exit Code Check**: Strict validation untuk memastikan success
5. **Output Verification**: File existence dan size check

### Performance Considerations
- **External Process**: Overhead dari process creation dan IPC
- **File I/O**: Disk I/O untuk input/output files
- **Memory**: Minimal memory usage (stream-based processing)
- **Scalability**: Can process files in parallel with multiple instances

### Thread Safety
- **Singleton Manager**: OutputDirectoryManager adalah thread-safe singleton
- **No Shared State**: Tidak ada mutable shared state
- **Safe for Concurrent Use**: Multiple threads dapat menggunakan instance berbeda

## Logging

### Log Levels and Messages

#### INFO Level
```
"Converting PBM to SVG: [filename]"
"Found potrace at: [path]"
"Found potrace in PATH: [path]"
"SVG file created: [absolute_path]"
"File will be automatically cleaned up after configured time period"
```

#### WARNING Level
```
"potrace location is invalid: [path]"
"Attempting to detect potrace executable"
"Potrace executable not found. Install potrace or set POTRACE_HOME environment variable."
```

#### FINE Level
```
[potrace output lines]
```

### Log Configuration Example
```java
// Set log level
Logger logger = Logger.getLogger(PbmConversion.class.getName());
logger.setLevel(Level.FINE);

// Add console handler
ConsoleHandler handler = new ConsoleHandler();
handler.setLevel(Level.ALL);
handler.setFormatter(new SimpleFormatter());
logger.addHandler(handler);

// Add file handler
FileHandler fileHandler = new FileHandler("conversion.log");
fileHandler.setLevel(Level.INFO);
logger.addHandler(fileHandler);
```

## Error Handling

### Common Errors and Solutions

#### 1. Potrace Not Found
```
IllegalStateException: Potrace executable not found. Please install potrace or set path manually.
```
**Solutions:**
- Install potrace (see Installation section)
- Set `potrace.location` in config
- Set `POTRACE_HOME` environment variable
- Add potrace to system PATH

#### 2. Invalid Input File
```
IllegalArgumentException: PBM file does not exist: /path/to/file.pbm
```
**Solutions:**
- Verify file path is correct
- Check file exists
- Ensure proper file permissions

#### 3. Potrace Execution Failed
```
RuntimeException: Potrace failed with exit code 1
Output: [error message]
```
**Solutions:**
- Check input file is valid PBM format
- Verify potrace installation
- Check disk space for output
- Review potrace output message

#### 4. Empty Output File
```
IOException: Potrace did not create output file
```
**Solutions:**
- Check disk space
- Verify write permissions on output directory
- Check input file is not corrupted

#### 5. Permission Denied
```
IOException: Cannot write to output directory
```
**Solutions:**
- Check directory write permissions
- Verify output directory configuration
- Run with appropriate privileges

## Integration Examples

### REST API Integration
```java
@RestController
@RequestMapping("/api/convert")
public class ConversionController {
    
    private final SvgConversion svgConverter = new SvgConversion();
    private final PbmConversion pbmConverter = new PbmConversion();
    
    @PostMapping("/to-svg")
    public ResponseEntity<byte[]> convertToSvg(@RequestParam("file") MultipartFile file) {
        try {
            // Save uploaded file
            File tempFile = File.createTempFile("upload", ".tmp");
            file.transferTo(tempFile);
            
            // Convert to PBM
            ByteArrayOutputStream pbmStream = pbmConverter.process(tempFile);
            File pbmFile = File.createTempFile("pbm", ".pbm");
            try (FileOutputStream fos = new FileOutputStream(pbmFile)) {
                pbmStream.writeTo(fos);
            }
            
            // Convert to SVG - direct to stream
            ByteArrayOutputStream svgStream = svgConverter.processToByteArrayOutputStream(pbmFile);
            
            // Cleanup
            tempFile.delete();
            pbmFile.delete();
            
            // Return SVG
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("image/svg+xml"));
            headers.setContentDispositionFormData("attachment", "converted.svg");
            
            return new ResponseEntity<>(svgStream.toByteArray(), headers, HttpStatus.OK);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
```

### Spring Service Integration
```java
@Service
public class ImageConversionService {
    
    private final SvgConversion svgConverter;
    private final PbmConversion pbmConverter;
    
    @Autowired
    public ImageConversionService() {
        this.svgConverter = new SvgConversion();
        this.pbmConverter = new PbmConversion();
    }
    
    public File convertImageToSvg(File imageFile) throws Exception {
        // Convert to PBM first
        ByteArrayOutputStream pbmStream = pbmConverter.process(imageFile);
        
        // Save to temp file
        File pbmFile = Files.createTempFile("temp", ".pbm").toFile();
        try (FileOutputStream fos = new FileOutputStream(pbmFile)) {
            pbmStream.writeTo(fos);
        }
        
        try {
            // Convert to SVG
            return svgConverter.process(pbmFile);
        } finally {
            // Cleanup
            pbmFile.delete();
        }
    }
    
    @Async
    public CompletableFuture<File> convertImageToSvgAsync(File imageFile) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return convertImageToSvg(imageFile);
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        });
    }
}
```

### Command-Line Tool Integration
```java
public class ConversionCLI {
    
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java ConversionCLI <input-image> <output-svg>");
            System.exit(1);
        }
        
        File inputFile = new File(args[0]);
        String outputPath = args[1];
        
        try {
            // Convert to PBM
            PbmConversion pbmConverter = new PbmConversion();
            ByteArrayOutputStream pbmStream = pbmConverter.process(inputFile);
            
            File pbmFile = File.createTempFile("cli", ".pbm");
            try (FileOutputStream fos = new FileOutputStream(pbmFile)) {
                pbmStream.writeTo(fos);
            }
            
            // Convert to SVG
            SvgConversion svgConverter = new SvgConversion();
            File svgFile = svgConverter.process(pbmFile);
            
            // Copy to desired location
            Files.copy(svgFile.toPath(), Paths.get(outputPath), 
                      StandardCopyOption.REPLACE_EXISTING);
            
            // Cleanup
            pbmFile.delete();
            
            System.out.println("Conversion successful: " + outputPath);
            
        } catch (Exception e) {
            System.err.println("Conversion failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
```

## SVG Format Information

### What is SVG?
SVG (Scalable Vector Graphics) adalah format gambar berbasis XML yang mendefinisikan graphics menggunakan vectors. Tidak seperti raster images (PNG, JPG), SVG dapat di-scale ke ukuran berapa pun tanpa kehilangan kualitas.

### SVG Characteristics
- **Scalable**: Dapat di-resize tanpa loss of quality
- **Text-Based**: XML format, dapat diedit dengan text editor
- **Small File Size**: Efficient untuk simple graphics
- **CSS/JavaScript**: Dapat di-style dan di-animate
- **Searchable**: Text dalam SVG dapat di-index
- **Accessible**: Support untuk accessibility features

### SVG Structure Example
```xml
<?xml version="1.0" standalone="no"?>
<!DOCTYPE svg PUBLIC "-//W3C//DTD SVG 20010904//EN"
 "http://www.w3.org/TR/2001/REC-SVG-20010904/DTD/svg10.dtd">
<svg version="1.0" xmlns="http://www.w3.org/2000/svg"
 width="300" height="300" viewBox="0 0 300 300">
<path d="M150 0 L300 150 L150 300 L0 150 Z" fill="black"/>
</svg>
```

### Use Cases
- **Logo Design**: Scalable logos untuk berbagai ukuran
- **Icons**: Icon sets untuk web/mobile applications
- **Illustrations**: Vector illustrations untuk print/web
- **Data Visualization**: Charts, graphs, diagrams
- **Animations**: Animated graphics untuk web

## Future Enhancements

### Planned Improvements
1. **Custom Potrace Options**
   - Expose turdsize, alphamax, opticurve parameters
   - Allow custom color schemes
   - Support untuk different output modes

2. **Async Processing**
   - CompletableFuture support untuk non-blocking conversion
   - Progress callback untuk large files
   - Cancellation support

3. **Batch Processing**
   - Built-in batch conversion method
   - Parallel processing support
   - Progress reporting

4. **SVG Optimization**
   - Post-processing dengan SVGO
   - Size optimization
   - Clean up unnecessary attributes

5. **Caching**
   - Cache converted files
   - Checksum-based cache invalidation
   - Configurable cache size

### Example Enhanced API
```java
// Future API with options
public File process(File inputFile, SvgConversionOptions options) throws Exception {
    // options.setTurdSize(2)
    // options.setAlphaMax(1.0)
    // options.setColor("#FF0000")
    // options.setOptimize(true)
}

// Async API
public CompletableFuture<File> processAsync(File inputFile) {
    // Non-blocking conversion
}

// Batch API
public List<File> processBatch(List<File> inputFiles, BatchOptions options) {
    // Parallel batch processing
}
```

## Testing Recommendations

### Unit Test Cases

#### 1. Valid Input Test
```java
@Test
public void testValidPbmConversion() throws Exception {
    SvgConversion converter = new SvgConversion();
    File pbmFile = new File("test-resources/valid.pbm");
    
    File svgFile = converter.process(pbmFile);
    
    assertNotNull(svgFile);
    assertTrue(svgFile.exists());
    assertTrue(svgFile.length() > 0);
    assertTrue(svgFile.getName().endsWith(".svg"));
}
```

#### 2. Invalid Input Test
```java
@Test(expected = IllegalArgumentException.class)
public void testNullInput() throws Exception {
    SvgConversion converter = new SvgConversion();
    converter.process(null);
}

@Test(expected = IllegalArgumentException.class)
public void testNonExistentFile() throws Exception {
    SvgConversion converter = new SvgConversion();
    converter.process(new File("non-existent.pbm"));
}
```

#### 3. Potrace Detection Test
```java
@Test
public void testPotraceDetection() {
    SvgConversion converter = new SvgConversion();
    // Should not throw exception if potrace is installed
    // Will throw IllegalStateException if not found
}
```

#### 4. Output Verification Test
```java
@Test
public void testSvgOutput() throws Exception {
    SvgConversion converter = new SvgConversion();
    File pbmFile = new File("test-resources/simple.pbm");
    
    File svgFile = converter.process(pbmFile);
    
    // Read SVG content
    String content = new String(Files.readAllBytes(svgFile.toPath()));
    
    // Verify SVG structure
    assertTrue(content.contains("<?xml"));
    assertTrue(content.contains("<svg"));
    assertTrue(content.contains("</svg>"));
}
```

#### 5. Stream Conversion Test
```java
@Test
public void testToByteArrayOutputStream() throws Exception {
    File testFile = new File("test-resources/test.svg");
    SvgConversion converter = new SvgConversion();
    
    ByteArrayOutputStream stream = converter.toByteArrayOutputStream(testFile);
    
    assertNotNull(stream);
    assertTrue(stream.size() > 0);
    assertEquals(testFile.length(), stream.size());
}
```

### Integration Test Cases

#### 1. End-to-End Conversion
```java
@Test
public void testCompleteWorkflow() throws Exception {
    // Image -> PBM -> SVG
    PbmConversion pbmConverter = new PbmConversion();
    SvgConversion svgConverter = new SvgConversion();
    
    File inputImage = new File("test-resources/sample.jpg");
    
    // Convert to PBM
    ByteArrayOutputStream pbmStream = pbmConverter.process(inputImage);
    File pbmFile = File.createTempFile("test", ".pbm");
    try (FileOutputStream fos = new FileOutputStream(pbmFile)) {
        pbmStream.writeTo(fos);
    }
    
    // Convert to SVG
    File svgFile = svgConverter.process(pbmFile);
    
    assertNotNull(svgFile);
    assertTrue(svgFile.exists());
    
    // Cleanup
    pbmFile.delete();
}
```

#### 2. Performance Test
```java
@Test
public void testPerformance() throws Exception {
    SvgConversion converter = new SvgConversion();
    File pbmFile = new File("test-resources/medium.pbm");
    
    long startTime = System.currentTimeMillis();
    File svgFile = converter.process(pbmFile);
    long endTime = System.currentTimeMillis();
    
    long duration = endTime - startTime;
    System.out.println("Conversion time: " + duration + "ms");
    
    // Assert reasonable performance (adjust as needed)
    assertTrue(duration < 5000); // Should complete within 5 seconds
}
```

### Test Resources Required
```
test-resources/
    valid.pbm          - Valid PBM file
    simple.pbm         - Simple shape PBM
    medium.pbm         - Medium size PBM
    large.pbm          - Large PBM file
    sample.jpg         - Sample input image
    corrupted.pbm      - Corrupted PBM for error testing
    test.svg           - Sample SVG for stream test
```

## Troubleshooting Guide

### Problem: Potrace not found
**Symptoms:** `IllegalStateException: Potrace executable not found`

**Solutions:**
1. Install potrace using package manager
2. Download and extract to known location
3. Set `potrace.location` in configuration
4. Set `POTRACE_HOME` environment variable
5. Add potrace to system PATH

### Problem: Conversion produces empty file
**Symptoms:** `IOException: Potrace did not create output file`

**Possible Causes:**
- Invalid PBM input format
- Insufficient disk space
- Permission issues
- Potrace version incompatibility

**Solutions:**
1. Verify PBM file validity
2. Check available disk space
3. Verify write permissions
4. Update potrace to latest version

### Problem: Poor SVG quality
**Symptoms:** SVG looks pixelated or has too many nodes

**Solutions:**
1. Improve PBM quality before conversion
2. Use higher resolution input image
3. Adjust potrace parameters (future enhancement)
4. Post-process SVG with optimization tools

### Problem: Slow conversion
**Symptoms:** Conversion takes too long

**Solutions:**
1. Reduce input image resolution
2. Use SSD for temporary files
3. Process files in parallel (separate instances)
4. Consider caching for repeated conversions

## Best Practices

### Input Preparation
1. **Use high-quality PBM**: Better input = better output
2. **Appropriate resolution**: Balance between quality and performance
3. **Clean images**: Remove noise before conversion

### Error Handling
1. **Always catch exceptions**: Handle all potential errors
2. **Provide user feedback**: Clear error messages
3. **Log for debugging**: Use appropriate log levels
4. **Cleanup resources**: Delete temporary files

### Performance Optimization
1. **Batch processing**: Process multiple files together
2. **Parallel execution**: Use multiple instances for parallel processing
3. **Resource cleanup**: Delete temporary files promptly
4. **Monitor disk usage**: Ensure sufficient space

### Security Considerations
1. **Input validation**: Validate file types and sizes
2. **Path traversal**: Prevent directory traversal attacks
3. **Resource limits**: Limit file sizes and processing time
4. **Sandboxing**: Consider running potrace in sandbox

## Version History

| Version | Date | Changes |
|---------|------|---------|
| 1.0.0 | 2025-12-25 | Initial implementation with auto-detection |

## References

### Potrace
- [Potrace Homepage](http://potrace.sourceforge.net/)
- [Potrace Algorithm](http://potrace.sourceforge.net/potrace.pdf)
- [Potrace Documentation](http://potrace.sourceforge.net/potrace.html)

### SVG
- [SVG Specification](https://www.w3.org/TR/SVG/)
- [MDN SVG Tutorial](https://developer.mozilla.org/en-US/docs/Web/SVG/Tutorial)
- [SVG Optimization](https://github.com/svg/svgo)

### Java
- [ProcessBuilder Documentation](https://docs.oracle.com/javase/8/docs/api/java/lang/ProcessBuilder.html)
- [File I/O Guide](https://docs.oracle.com/javase/tutorial/essential/io/)

## Related Documentation
- [PBM_CONVERSION.md](PBM_CONVERSION.md) - PBM conversion documentation
- [OUTPUT_DIRECTORY_GUIDE.md](../OUTPUT_DIRECTORY_GUIDE.md) - Output directory management
- [COMMAND_PATTERN_GUIDE.md](../COMMAND_PATTERN_GUIDE.md) - Command pattern usage

## License
Refer to project license for usage terms.

## Contact & Support
For issues or questions, please refer to the main project documentation or create an issue in the project repository.

---
*Last Updated: December 25, 2025*

