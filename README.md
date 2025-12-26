# Image Processing - Potrace Compilation & Conversion Project


### **Image Conversion Pipeline**
- ✅ Image → PBM (Portable Bitmap)
- ✅ PBM → SVG (Scalable Vector Graphics)
- ✅ Support berbagai format input (JPG, PNG, BMP, etc)

### 3. **Smart Output Directory Management**
- ✅ Configurable output path via `application.properties`
- ✅ Automatic fallback ke system temp directory
- ✅ Scheduled cleanup untuk temporary files
- ✅ Cross-platform (Windows & Linux)

### application.properties

```properties
# Active Profile (optional)
# Options: dev, prod, test, or custom
app.profile=

# Output directory (optional)
# Jika tidak diset, akan menggunakan system temp directory
output.directory=

# Windows example:
# output.directory=C:/temp/image-processing

# Linux example:
# output.directory=/var/tmp/image-processing

# Cleanup configuration (untuk temporary directory)
temp.file.max.age.hours=24
temp.file.auto.cleanup.enabled=true
temp.file.cleanup.interval.minutes=60

# Potrace configuration
potrace.location=
```

### Profile-Specific Configurations

#### Development (application-dev.properties)
- Auto cleanup: **disabled** (for debugging)
- Max age: **1 hour**
- Cleanup interval: **10 minutes**
- Debug: **enabled**

#### Production (application-prod.properties)
- Auto cleanup: **enabled**
- Max age: **48 hours**
- Cleanup interval: **120 minutes**
- Debug: **disabled**

#### Testing (application-test.properties)
- Auto cleanup: **enabled**
- Max age: **0 hours** (immediate)
- Cleanup interval: **5 minutes**
- Test mode: **enabled**

## 📁 Struktur Project

```
image-processing/
├── pom.xml                        # Maven configuration
├── README.md                      # This file

└── src/
    ├── main/
    │   ├── java/
    │   │   └── id/rockierocker/imageprocessing/
    │   │       ├── Application.java              # Main class
    │   │       ├── config/
    │   │       │   └── AppConfig.java            # Config loader
    │   │       ├── convertion/
    │   │       │   ├── PbmConvertion.java        # Image to PBM
    │   │       │   └── SvgConvertion.java        # PBM to SVG
    │   │       └── util/
    │   │           └── OutputDirectoryManager.java # Output mgmt
    │   └── resources/
    │       └── application.properties             # Configuration
    └── test/
        └── java/                                  # Unit tests
```


