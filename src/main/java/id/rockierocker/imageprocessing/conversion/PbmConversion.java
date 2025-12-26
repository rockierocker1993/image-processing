package id.rockierocker.imageprocessing.conversion;

import id.rockierocker.imageprocessing.util.OutputDirectoryManager;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.logging.Logger;

public class PbmConversion{

    private static final Logger log = Logger.getLogger(PbmConversion.class.getName());

    public ByteArrayOutputStream process(File inputFile) throws Exception {
        if (inputFile == null || !inputFile.exists()) {
            throw new IllegalArgumentException("Image file does not exist: " + inputFile);
        }

        log.info("Converting image to PBM: " + inputFile.getName());

        // Read source image
        BufferedImage srcImage = ImageIO.read(inputFile);
        if (srcImage == null) {
            throw new IOException("Failed to read image file: " + inputFile);
        }

        // Convert to black and white (binary)
        log.info("Converting to black and white...");
        BufferedImage bw = new BufferedImage(
                srcImage.getWidth(),
                srcImage.getHeight(),
                BufferedImage.TYPE_BYTE_BINARY
        );

        Graphics2D g = bw.createGraphics();
        g.drawImage(srcImage, 0, 0, null);
        g.dispose();

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(bw, "pbm", output);
        log.info("Conversion to PBM completed: " + inputFile.getName());
        return output;
    }
}
