import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.multi.GenericMultipleBarcodeReader;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.geom.AffineTransform;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

/**
 * Scans images for QR codes, Data Matrix codes, and various barcode formats.
 * Uses the ZXing library to detect and decode barcodes from image files.
 * Supports multiple image rotations to improve detection accuracy.
 */
public class QRCodeScanner {

    /**
     * Main method that scans all images in the SneakerQR folder for barcodes.
     * Writes detected barcode information to QRResults.txt.
     * Supports QR codes, Data Matrix, UPC, and EAN formats.
     *
     * @param args command line arguments (not used)
     * @throws Exception if folder reading or file writing fails
     */
    public static void main(String[] args) throws Exception {

        File folder = new File("SneakerQR");
        File output = new File("QRResults.txt");

        File[] images = folder.listFiles((dir, name) ->
                name.toLowerCase().endsWith(".jpeg") ||
                        name.toLowerCase().endsWith(".jpg") ||
                        name.toLowerCase().endsWith(".png"));

        if (images == null) {
            throw new IOException("Could not read image folder.");
        }

        // Tell ZXing which barcode formats to recognize.
        Map<DecodeHintType, Object> hints =
                new EnumMap<>(DecodeHintType.class);

        hints.put(
                DecodeHintType.POSSIBLE_FORMATS,
                Arrays.asList(
                        BarcodeFormat.QR_CODE,
                        BarcodeFormat.DATA_MATRIX,
                        BarcodeFormat.UPC_A,
                        BarcodeFormat.UPC_E,
                        BarcodeFormat.EAN_13,
                        BarcodeFormat.EAN_8
                )
        );

        hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);

        try (FileWriter writer = new FileWriter(output)) {

            int totalCodes = 0;

            for (File image : images) {

                BufferedImage original = ImageIO.read(image);

                writer.write("\nImage: " + image.getName() + "\n");

                if (original == null) {
                    writer.write("Could not read image.\n");
                    continue;
                }

                int count = 0;

                // Try original image and rotated versions.
                for (int angle : new int[]{0, 90, 180, 270}) {

                    BufferedImage currentImage =
                            rotateImage(original, angle);

                    BinaryBitmap bitmap = new BinaryBitmap(
                            new HybridBinarizer(
                                    new BufferedImageLuminanceSource(
                                            currentImage)));

                    MultiFormatReader reader = new MultiFormatReader();
                    reader.setHints(hints);

                    GenericMultipleBarcodeReader multipleReader =
                            new GenericMultipleBarcodeReader(reader);

                    try {

                        Result[] results =
                                multipleReader.decodeMultiple(bitmap, hints);

                        for (Result result : results) {

                            String qrText = result.getText();

                            writer.write("Barcode " + (count + 1) + "\n");

                            writer.write(
                                    "Format: " +
                                            result.getBarcodeFormat() + "\n"
                            );

                            if (qrText.startsWith("http://") ||
                                    qrText.startsWith("https://")) {

                                writer.write("Type: Website URL\n");
                                writer.write("Website: " + qrText + "\n");

                            } else {

                                writer.write("Type: Text Information\n");
                                writer.write("Information: " + qrText + "\n");
                            }

                            count++;
                        }

                        if (count > 0) {
                            break;
                        }

                    } catch (NotFoundException e) {
                        // Try the next image rotation.
                    }
                }

                if (count == 0) {
                    writer.write("No QR codes or Data Matrix codes detected.\n");
                }

                writer.write("Total Codes: " + count + "\n");
                writer.write("----------------------\n");

                totalCodes += count;
            }

            // Inspect using IntelliJ debugger.
            int totalImages = images.length;
        }
    }

    /**
     * Rotates an image by the specified angle to improve barcode detection.
     * Supports 0, 90, 180, and 270 degree rotations.
     *
     * @param image the image to rotate
     * @param angle the rotation angle in degrees (0, 90, 180, or 270)
     * @return the rotated image
     */
    public static BufferedImage rotateImage(
            BufferedImage image, int angle) {

        if (angle == 0) {
            return image;
        }

        int width = image.getWidth();
        int height = image.getHeight();

        int newWidth = (angle == 90 || angle == 270)
                ? height : width;

        int newHeight = (angle == 90 || angle == 270)
                ? width : height;

        BufferedImage rotated = new BufferedImage(
                newWidth,
                newHeight,
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D graphics = rotated.createGraphics();

        AffineTransform transform = new AffineTransform();

        transform.translate(newWidth / 2.0, newHeight / 2.0);
        transform.rotate(Math.toRadians(angle));
        transform.translate(-width / 2.0, -height / 2.0);

        graphics.drawImage(image, transform, null);
        graphics.dispose();

        return rotated;
    }
}
