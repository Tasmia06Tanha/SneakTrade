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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Scans image files for QR codes and supported barcode formats using ZXing.
 *
 * <p>The scanner processes JPEG and PNG images in a configured folder, attempts
 * barcode detection at four rotations, and writes human-readable results to an
 * output file. Detected values are returned as {@link ScannedBarcode} objects for
 * use by the SneakTrade application.</p>
 */
public class QRCodeScanner {

    /**
     * Stores the source image name and decoded value for a scanned barcode.
     */
    public static class ScannedBarcode {

        /** The name of the image file from which the barcode was decoded. */
        private String imageName;

        /** The decoded text contained in the barcode. */
        private String barcodeText;

        /** The ZXing format detected for the barcode. */
        private BarcodeFormat format;

        /**
         * Creates a scanned barcode result.
         *
         * @param imageName the name of the source image file
         * @param barcodeText the decoded barcode text
         * @param format the detected {@link BarcodeFormat}
         */
        public ScannedBarcode(String imageName,
                              String barcodeText,
                              BarcodeFormat format) {

            this.imageName = imageName;
            this.barcodeText = barcodeText;
            this.format = format;
        }

        /**
         * Returns the name of the image file that produced this result.
         *
         * @return the source image name
         */
        public String getImageName() {
            return imageName;
        }

        /**
         * Returns the decoded barcode text.
         *
         * @return the barcode contents
         */
        public String getBarcodeText() {
            return barcodeText;
        }

        /**
         * Returns the detected barcode format.
         *
         * @return the {@link BarcodeFormat} reported by ZXing
         */
        public BarcodeFormat getFormat() {
            return format;
        }
    }

    /**
     * Runs the barcode scanner against the default SneakerQR image folder.
     *
     * @param args command-line arguments; not used by this utility
     * @throws Exception if scanning or result-file creation fails
     */
    public static void main(String[] args) throws Exception {

        File folder = new File("SneakerQR");
        File output = new File("QRResults.txt");

        List<ScannedBarcode> scannedBarcodes =
                scanFolder(folder, output);

        // Inspect scannedBarcodes using the IntelliJ debugger.
        int totalScanned = scannedBarcodes.size();
    }

    /**
     * Scans supported images in a folder and writes decoded barcode details to an
     * output file.
     *
     * <p>The method recognizes QR codes, UPC-A, EAN-13, and EAN-8 barcodes. Each
     * image is checked at rotations of 0, 90, 180, and 270 degrees until a barcode
     * is detected.</p>
     *
     * @param folder the directory containing JPEG, JPG, or PNG images to scan
     * @param output the file to which human-readable scan results are written
     * @return a list of all successfully decoded {@link ScannedBarcode} results
     * @throws IOException if the image folder cannot be listed, an image cannot
     *         be read, or the output file cannot be written
     */
    public static List<ScannedBarcode> scanFolder(
            File folder, File output) throws IOException {

        List<ScannedBarcode> scannedBarcodes = new ArrayList<>();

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
                        BarcodeFormat.UPC_A,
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

                    Result[] results = null;

                    // Attempt to detect multiple barcodes.
                    try {
                        results = multipleReader.decodeMultiple(bitmap, hints);
                    } catch (NotFoundException e) {
                        // Multiple barcode detection failed.
                    }

                    // If multiple detection fails, try a single barcode.
                    if (results == null || results.length == 0) {

                        try {

                            reader.reset();

                            Result singleResult = reader.decode(bitmap, hints);

                            results = new Result[]{singleResult};

                        } catch (NotFoundException e) {
                            // Single barcode detection failed.
                        }
                    }

                    // Process detected barcode results.
                    if (results != null) {

                        for (Result result : results) {

                            String barcodeText = result.getText();

                            ScannedBarcode scannedBarcode =
                                    new ScannedBarcode(
                                            image.getName(),
                                            barcodeText,
                                            result.getBarcodeFormat()
                                    );

                            scannedBarcodes.add(scannedBarcode);

                            writer.write("Barcode " + (count + 1) + "\n");

                            writer.write(
                                    "Format: " +
                                            result.getBarcodeFormat() + "\n"
                            );

                            writer.write(
                                    "Information: " +
                                            barcodeText + "\n"
                            );

                            count++;
                        }
                    }

                    // Stop rotating if barcodes were detected.
                    if (count > 0) {
                        break;
                    }
                }

                if (count == 0) {
                    writer.write("No supported barcode detected.\n");
                }

                writer.write("Total Codes: " + count + "\n");
                writer.write("----------------------\n");

                totalCodes += count;
            }

            // Inspect using the debugger.
            int totalImages = images.length;
        }

        return scannedBarcodes;
    }

    /**
     * Rotates an image to assist barcode recognition at different orientations.
     *
     * @param image the source image to rotate
     * @param angle the rotation angle in degrees; supported values are 0, 90,
     *        180, and 270
     * @return the rotated image, or the original image when {@code angle} is 0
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
