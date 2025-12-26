# PBM Conversion Documentation

## Overview
`PbmConversion` adalah class yang bertanggung jawab untuk mengkonversi gambar dari berbagai format ke format PBM (Portable Bitmap). Class ini melakukan konversi gambar berwarna atau grayscale menjadi gambar hitam-putih binary (1-bit).

## Package
```
id.rockierocker.imageprocessing.conversion
```

## Dependencies
- `javax.imageio.ImageIO` - untuk membaca dan menulis gambar
- `java.awt.Graphics2D` - untuk rendering gambar
- `java.awt.image.BufferedImage` - untuk manipulasi gambar
- `java.io.ByteArrayOutputStream` - untuk output stream
- `java.io.File` - untuk file handling
- `java.util.logging.Logger` - untuk logging

## Class Structure

### Fields
| Field | Type | Access | Description |
|-------|------|--------|-------------|
| `log` | `Logger` | `private static final` | Logger instance untuk mencatat proses konversi |

### Methods

#### `process(File inputFile)`
Metode utama untuk mengkonversi gambar ke format PBM.

**Signature:**
```java
public ByteArrayOutputStream process(File inputFile) throws Exception
```

**Parameters:**
- `inputFile` (File) - File gambar input yang akan dikonversi

**Returns:**
- `ByteArrayOutputStream` - Stream berisi data gambar PBM hasil konversi

**Throws:**
- `IllegalArgumentException` - Jika file input null atau tidak ada
- `IOException` - Jika gagal membaca file gambar
- `Exception` - Exception umum untuk error lainnya

**Process Flow:**
1. **Validasi Input**
   - Memeriksa apakah file tidak null
   - Memverifikasi keberadaan file
   - Throw `IllegalArgumentException` jika validasi gagal

2. **Membaca Gambar Sumber**
   - Menggunakan `ImageIO.read()` untuk membaca file gambar
   - Mendukung berbagai format gambar (PNG, JPG, BMP, dll.)
   - Throw `IOException` jika gagal membaca gambar

3. **Konversi ke Binary (Hitam-Putih)**
   - Membuat `BufferedImage` baru dengan tipe `TYPE_BYTE_BINARY`
   - Menggunakan `Graphics2D` untuk menggambar gambar sumber ke buffer binary
   - Konversi otomatis mengubah warna menjadi hitam atau putih

4. **Generate Output PBM**
   - Menulis gambar binary ke `ByteArrayOutputStream`
   - Format output: PBM (Portable Bitmap)
   - Mengembalikan stream untuk digunakan lebih lanjut

## Usage Example

### Basic Usage
```java
PbmConversion converter = new PbmConversion();
File inputFile = new File("path/to/image.jpg");

try {
    ByteArrayOutputStream pbmOutput = converter.process(inputFile);
    // Gunakan pbmOutput sesuai kebutuhan
    // Misalnya: simpan ke file atau proses lebih lanjut
} catch (IllegalArgumentException e) {
    System.err.println("Invalid input file: " + e.getMessage());
} catch (IOException e) {
    System.err.println("Failed to read image: " + e.getMessage());
} catch (Exception e) {
    System.err.println("Conversion error: " + e.getMessage());
}
```

### Save to File
```java
PbmConversion converter = new PbmConversion();
File inputFile = new File("input.png");
File outputFile = new File("output.pbm");

try {
    ByteArrayOutputStream pbmOutput = converter.process(inputFile);
    
    // Simpan ke file
    try (FileOutputStream fos = new FileOutputStream(outputFile)) {
        pbmOutput.writeTo(fos);
    }
    
    System.out.println("Conversion successful!");
} catch (Exception e) {
    e.printStackTrace();
}
```

### Batch Conversion
```java
PbmConversion converter = new PbmConversion();
File[] imageFiles = new File("images").listFiles();

for (File imageFile : imageFiles) {
    if (imageFile.isFile()) {
        try {
            ByteArrayOutputStream pbmOutput = converter.process(imageFile);
            String outputPath = "output/" + imageFile.getName().replaceFirst("[.][^.]+$", ".pbm");
            
            try (FileOutputStream fos = new FileOutputStream(outputPath)) {
                pbmOutput.writeTo(fos);
            }
            
            System.out.println("Converted: " + imageFile.getName());
        } catch (Exception e) {
            System.err.println("Failed to convert " + imageFile.getName() + ": " + e.getMessage());
        }
    }
}
```

## Technical Details

### Image Conversion Algorithm
1. **Type Conversion**: Menggunakan `BufferedImage.TYPE_BYTE_BINARY` yang secara otomatis melakukan thresholding
2. **Threshold Default**: Java menggunakan threshold default (biasanya 128 pada skala 0-255)
3. **Output Format**: PBM Plain atau Raw format tergantung implementasi ImageIO

### Performance Considerations
- **Memory Usage**: Memuat seluruh gambar ke memory, tidak ideal untuk gambar sangat besar
- **Processing Speed**: Cepat untuk gambar ukuran normal (<10MB)
- **Thread Safety**: Class tidak memiliki state, aman untuk penggunaan multi-threaded

### Limitations
1. **Threshold Fixed**: Tidak ada kontrol threshold kustom
2. **No Dithering**: Tidak menggunakan dithering untuk konversi yang lebih halus
3. **Memory Intensive**: Membutuhkan memory untuk memuat gambar lengkap

## PBM Format Information

### What is PBM?
PBM (Portable Bitmap) adalah format gambar monokrom (hitam-putih) yang merupakan bagian dari keluarga Netpbm. Format ini sangat sederhana dan hanya menggunakan 1 bit per pixel.

### PBM Characteristics
- **Color Depth**: 1-bit (monokrom)
- **Compression**: Tidak ada (plain text atau binary)
- **Use Cases**: Dokumen scan, gambar line art, persiapan untuk vector tracing
- **File Extension**: `.pbm`

### PBM Format Types
1. **P1 (ASCII)**: Format teks, mudah dibaca manusia
2. **P4 (Binary)**: Format binary, lebih efisien

## Logging

Class ini menggunakan Java Util Logging untuk mencatat aktivitas:

### Log Levels
- **INFO**: Informasi proses normal
  - "Converting image to PBM: [filename]"
  - "Converting to black and white..."
  - "Conversion to PBM completed: [filename]"

### Log Configuration
```java
// Untuk mengubah log level
Logger logger = Logger.getLogger(PbmConversion.class.getName());
logger.setLevel(Level.FINE);

// Untuk menambahkan custom handler
ConsoleHandler handler = new ConsoleHandler();
handler.setLevel(Level.ALL);
logger.addHandler(handler);
```

## Error Handling

### Common Errors

#### 1. File Not Found
```
IllegalArgumentException: Image file does not exist: /path/to/file.jpg
```
**Solution**: Pastikan path file benar dan file exists

#### 2. Unsupported Format
```
IOException: Failed to read image file: /path/to/file.xyz
```
**Solution**: Gunakan format yang didukung (JPG, PNG, BMP, GIF, dll.)

#### 3. Corrupted Image
```
IOException: Failed to read image file: /path/to/corrupted.jpg
```
**Solution**: Periksa integritas file gambar

## Integration with Other Components

### OutputDirectoryManager
Meskipun import ada, class ini saat ini tidak menggunakan `OutputDirectoryManager`. Untuk integrasi:

```java
public File processToFile(File inputFile, String outputDir) throws Exception {
    OutputDirectoryManager dirManager = new OutputDirectoryManager();
    File outputDirectory = dirManager.getOrCreateDirectory(outputDir);
    
    ByteArrayOutputStream pbmOutput = process(inputFile);
    
    String outputFileName = inputFile.getName().replaceFirst("[.][^.]+$", ".pbm");
    File outputFile = new File(outputDirectory, outputFileName);
    
    try (FileOutputStream fos = new FileOutputStream(outputFile)) {
        pbmOutput.writeTo(fos);
    }
    
    return outputFile;
}
```

## Future Enhancements

### Potential Improvements
1. **Custom Threshold**: Tambahkan parameter untuk threshold kustom
2. **Dithering Options**: Implementasi Floyd-Steinberg atau ordered dithering
3. **Progress Callback**: Untuk monitoring progress pada gambar besar
4. **Streaming**: Proses gambar secara streaming untuk efisiensi memory
5. **Adaptive Threshold**: Gunakan adaptive thresholding untuk hasil lebih baik

### Example Enhanced Method
```java
public ByteArrayOutputStream process(File inputFile, int threshold, boolean useDithering) throws Exception {
    // Enhanced implementation with custom threshold and dithering
}
```

## Testing Recommendations

### Unit Test Cases
1. **Valid Input**: Test dengan berbagai format gambar valid
2. **Null Input**: Verify exception handling
3. **Non-existent File**: Test error handling
4. **Corrupted File**: Test robustness
5. **Large Images**: Performance testing
6. **Output Verification**: Verify PBM format correctness

### Sample Test
```java
@Test
public void testPbmConversion() throws Exception {
    PbmConversion converter = new PbmConversion();
    File testImage = new File("test-resources/sample.jpg");
    
    ByteArrayOutputStream result = converter.process(testImage);
    
    assertNotNull(result);
    assertTrue(result.size() > 0);
    
    // Verify PBM header
    byte[] data = result.toByteArray();
    assertTrue(data[0] == 'P'); // PBM magic number
}
```

## Version History

| Version | Date | Changes |
|---------|------|---------|
| 1.0.0 | 2025-12-25 | Initial implementation |

## References

- [Netpbm Format Specification](http://netpbm.sourceforge.net/doc/pbm.html)
- [Java ImageIO Documentation](https://docs.oracle.com/javase/8/docs/api/javax/imageio/ImageIO.html)
- [BufferedImage Types](https://docs.oracle.com/javase/8/docs/api/java/awt/image/BufferedImage.html)

## License
Refer to project license for usage terms.

## Contact & Support
For issues or questions, please refer to the main project documentation.

---
*Last Updated: December 25, 2025*

