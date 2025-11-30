package org.codecraft.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.ColorConvertOp;
import java.awt.image.AffineTransformOp;
import java.awt.geom.AffineTransform;
import java.awt.image.WritableRaster;
import java.awt.image.DataBufferByte;
import java.util.Arrays;
import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import org.codecraft.model.OcrResult;

@ApplicationScoped
public class TesseractOCRService {

    @Inject
    private Tesseract tesseract;

    public String recognizeText(InputStream inputStream) throws IOException {
        return recognizeTextWithDebug(inputStream, false).getText();
    }

    public OcrResult recognizeTextWithDebug(InputStream inputStream, boolean includeDebugImage) throws IOException {
        BufferedImage image = ImageIO.read(inputStream);
        if (image == null) {
            return new OcrResult("failed", null);
        }

        // Preprocess image to improve OCR accuracy
        BufferedImage pre = preprocessForOCR(image);

        String text = "failed";
        try {
            text = tesseract.doOCR(pre);
        } catch (TesseractException e) {
            e.printStackTrace();
        }

        String debugB64 = null;
        if (includeDebugImage) {
            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                ImageIO.write(pre, "png", baos);
                debugB64 = Base64.getEncoder().encodeToString(baos.toByteArray());
            }
        }

        return new OcrResult(text, debugB64);
    }

    // Preprocessing pipeline: grayscale -> upscale if small -> autocontrast -> median denoise -> Otsu binarize
    private BufferedImage preprocessForOCR(BufferedImage src) {
        // 1. Convert to grayscale
        BufferedImage gray = toGray(src);

        // 2. If image is small, upscale to improve recognition (aim width ~1200px)
        int targetWidth = 1200;
        if (gray.getWidth() < targetWidth) {
            gray = resize(gray, targetWidth);
        }

        // 3. Improve contrast
        gray = autoContrast(gray);

        // 4. Median filter to reduce salt-and-pepper noise
        gray = medianFilter(gray);

        // 5. Binarize using Otsu's threshold
        BufferedImage bin = otsuBinarize(gray);

        return bin;
    }

    private BufferedImage toGray(BufferedImage src) {
        BufferedImage gray = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        ColorConvertOp op = new ColorConvertOp(src.getColorModel().getColorSpace(), gray.getColorModel().getColorSpace(), null);
        op.filter(src, gray);
        return gray;
    }

    private BufferedImage resize(BufferedImage src, int targetWidth) {
        double scale = targetWidth / (double) src.getWidth();
        int targetHeight = (int) Math.round(src.getHeight() * scale);
        BufferedImage dest = new BufferedImage(targetWidth, targetHeight, src.getType() == 0 ? BufferedImage.TYPE_BYTE_GRAY : src.getType());
        AffineTransform at = AffineTransform.getScaleInstance(scale, scale);
        AffineTransformOp ato = new AffineTransformOp(at, AffineTransformOp.TYPE_BICUBIC);
        return ato.filter(src, dest);
    }

    private BufferedImage autoContrast(BufferedImage img) {
        // Works on TYPE_BYTE_GRAY
        if (img.getType() != BufferedImage.TYPE_BYTE_GRAY) {
            img = toGray(img);
        }
        WritableRaster raster = img.getRaster();
        int w = img.getWidth();
        int h = img.getHeight();
        int[] pixels = new int[w * h];
        raster.getPixels(0, 0, w, h, pixels);
        int min = 255, max = 0;
        for (int p : pixels) {
            if (p < min) min = p;
            if (p > max) max = p;
        }
        if (max == min) return img;
        float scale = 255f / (max - min);
        for (int i = 0; i < pixels.length; i++) {
            int v = Math.round((pixels[i] - min) * scale);
            if (v < 0) v = 0; else if (v > 255) v = 255;
            pixels[i] = v;
        }
        raster.setPixels(0, 0, w, h, pixels);
        return img;
    }

    private BufferedImage otsuBinarize(BufferedImage gray) {
        if (gray.getType() != BufferedImage.TYPE_BYTE_GRAY) {
            gray = toGray(gray);
        }
        byte[] data = ((DataBufferByte) gray.getRaster().getDataBuffer()).getData();
        int[] hist = new int[256];
        for (int i = 0; i < data.length; i++) {
            int v = data[i] & 0xFF;
            hist[v]++;
        }
        int total = data.length;
        float sum = 0;
        for (int t = 0; t < 256; t++) sum += t * hist[t];
        float sumB = 0;
        int wB = 0;
        int wF = 0;
        float varMax = 0;
        int threshold = 0;
        for (int t = 0; t < 256; t++) {
            wB += hist[t];
            if (wB == 0) continue;
            wF = total - wB;
            if (wF == 0) break;
            sumB += (float) (t * hist[t]);
            float mB = sumB / wB;
            float mF = (sum - sumB) / wF;
            float varBetween = (float) wB * (float) wF * (mB - mF) * (mB - mF);
            if (varBetween > varMax) {
                varMax = varBetween;
                threshold = t;
            }
        }

        BufferedImage binary = new BufferedImage(gray.getWidth(), gray.getHeight(), BufferedImage.TYPE_BYTE_BINARY);
        WritableRaster srcRaster = gray.getRaster();
        WritableRaster dstRaster = binary.getRaster();
        int w = gray.getWidth();
        int h = gray.getHeight();
        int[] pixels = new int[w];
        for (int y = 0; y < h; y++) {
            srcRaster.getPixels(0, y, w, 1, pixels);
            for (int x = 0; x < w; x++) {
                pixels[x] = (pixels[x] & 0xFF) > threshold ? 255 : 0;
            }
            dstRaster.setPixels(0, y, w, 1, pixels);
        }
        return binary;
    }

    private BufferedImage medianFilter(BufferedImage img) {
        if (img.getType() != BufferedImage.TYPE_BYTE_GRAY) {
            img = toGray(img);
        }
        byte[] pixels = ((DataBufferByte) img.getRaster().getDataBuffer()).getData();
        int w = img.getWidth();
        int h = img.getHeight();
        byte[] out = new byte[pixels.length];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int[] window = new int[9];
                int idx = 0;
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dx = -1; dx <= 1; dx++) {
                        int nx = x + dx;
                        int ny = y + dy;
                        if (nx < 0) nx = 0;
                        if (ny < 0) ny = 0;
                        if (nx >= w) nx = w - 1;
                        if (ny >= h) ny = h - 1;
                        window[idx++] = pixels[ny * w + nx] & 0xFF;
                    }
                }
                Arrays.sort(window);
                out[y * w + x] = (byte) window[4];
            }
        }
        System.arraycopy(out, 0, pixels, 0, pixels.length);
        return img;
    }

}
