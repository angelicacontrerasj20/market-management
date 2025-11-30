package org.codecraft.config;

import net.sourceforge.tess4j.Tesseract;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class TesseractConfig {

    private static final Logger LOG = Logger.getLogger(TesseractConfig.class.getName());

    @Produces
    @ApplicationScoped
    public Tesseract tesseract() {
        Tesseract tesseract = new Tesseract();

        // Try to locate tessdata in the classpath (src/main/resources/tessdata when running from IDE)
        String datapath = null;
        URL resource = Thread.currentThread().getContextClassLoader().getResource("tessdata");
        if (resource != null) {
            try {
                if ("file".equals(resource.getProtocol())) {
                    // regular file system resource (IDE, exploded jar)
                    File tessdataDir = new File(resource.toURI());
                    datapath = tessdataDir.getAbsolutePath();
                } else if ("jar".equals(resource.getProtocol())) {
                    // resource is inside a jar -> extract tessdata to a temp dir
                    datapath = extractTessdataFromJar(resource);
                } else {
                    // Other protocols (e.g., jrt, vfs) - try URI -> File may fail if not hierarchical
                    try {
                        File tessdataDir = new File(resource.toURI());
                        datapath = tessdataDir.getAbsolutePath();
                    } catch (IllegalArgumentException | URISyntaxException e) {
                        LOG.log(Level.WARNING, "Resource URI is not hierarchical, extracting tessdata to temp directory", e);
                        try {
                            datapath = extractTessdataToTemp(resource);
                        } catch (IOException io) {
                            LOG.log(Level.SEVERE, "Failed to extract tessdata resource", io);
                        }
                    }
                }
            } catch (URISyntaxException e) {
                LOG.log(Level.WARNING, "URISyntaxException while resolving tessdata resource, trying fallback", e);
                try {
                    datapath = new File(resource.getPath()).getAbsolutePath();
                } catch (Exception ex) {
                    LOG.log(Level.SEVERE, "Failed to resolve tessdata path", ex);
                }
            } catch (IOException e) {
                LOG.log(Level.SEVERE, "IOException while extracting tessdata", e);
            }
        }

        if (datapath == null || datapath.isBlank()) {
            // Fallback to relative path used in examples
            datapath = "src/main/resources/tessdata";
        }

        tesseract.setDatapath(datapath);
        LOG.info("Tesseract datapath set to: " + datapath);
        return tesseract;
    }

    private String extractTessdataFromJar(URL resource) throws IOException {
        // resource example: jar:file:/path/to/app.jar!/tessdata
        String urlStr = resource.toString();
        int idx = urlStr.indexOf("!/");
        if (idx == -1) {
            throw new IOException("Jar URL does not contain '!/': " + urlStr);
        }
        String jarUrlPart = urlStr.substring(0, idx);
        // jarUrlPart like "jar:file:/path/to/app.jar"
        int fileIdx = jarUrlPart.indexOf("file:");
        String jarFilePath;
        if (fileIdx != -1) {
            String fileUrl = jarUrlPart.substring(fileIdx);
            try {
                jarFilePath = new File(new URL(fileUrl).toURI()).getAbsolutePath();
            } catch (URISyntaxException e) {
                jarFilePath = new URL(fileUrl).getPath();
            }
        } else {
            // fallback: remove leading "jar:"
            jarFilePath = jarUrlPart.replaceFirst("^jar:", "");
        }

        Path tempDir = Files.createTempDirectory("tessdata-");
        try (JarFile jarFile = new JarFile(jarFilePath)) {
            Enumeration<JarEntry> entries = jarFile.entries();
            String prefix = "tessdata/";
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                if (!name.startsWith(prefix) || entry.isDirectory()) {
                    continue;
                }
                String relativeName = name.substring(prefix.length());
                Path outPath = tempDir.resolve(relativeName);
                Files.createDirectories(outPath.getParent() == null ? tempDir : outPath.getParent());
                try (InputStream is = jarFile.getInputStream(entry);
                     OutputStream os = Files.newOutputStream(outPath)) {
                    is.transferTo(os);
                }
            }
        }
        // return the tempDir absolute path
        return tempDir.toAbsolutePath().toString();
    }

    private String extractTessdataToTemp(URL resource) throws IOException {
        // Generic extraction: attempt to list entries by using the resource URL as a directory listing is not possible
        // So try to find tessdata files by loading known patterns or a single resource file. Here we try to copy the resource root
        Path tempDir = Files.createTempDirectory("tessdata-");
        // Try to copy individual files if we can enumerate via the jar (delegate to extractTessdataFromJar when possible)
        String protocol = resource.getProtocol();
        if ("jar".equals(protocol)) {
            return extractTessdataFromJar(resource);
        }
        // Fallback: try to copy a single resource stream (this will fail to copy nested files)
        try (InputStream is = resource.openStream()) {
            // If resource is a file-like stream, write it as-is into temp (not ideal)
            Path out = tempDir.resolve("tessdata");
            Files.createDirectories(out);
            // write content to a file named "resource"
            Path fileOut = tempDir.resolve("tessdata_resource");
            try (OutputStream os = Files.newOutputStream(fileOut)) {
                is.transferTo(os);
            }
        }
        return tempDir.toAbsolutePath().toString();
    }

}
