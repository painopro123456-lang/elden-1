package dev.nova;

import java.awt.Image;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import javax.imageio.ImageIO;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

/** Copies a newly saved Minecraft screenshot to the desktop image clipboard. */
public final class NovaClipboardScreenshot {
    private static final long TIMEOUT_MILLIS = 15_000L;
    private static boolean pending;
    private static long requestedAt;
    private static Path previousLatest;
    private static long previousModified;

    private NovaClipboardScreenshot() {}

    public static boolean request() {
        if (pending) return false;
        Path latest = findLatestScreenshot();
        previousLatest = latest;
        previousModified = modified(latest);
        requestedAt = System.currentTimeMillis();
        pending = true;
        Screenshot.grab(Minecraft.getInstance(), false);
        return true;
    }

    public static void tick() {
        if (!pending) return;
        if (System.currentTimeMillis() - requestedAt > TIMEOUT_MILLIS) {
            pending = false;
            System.err.println("[Nova] Screenshot clipboard copy timed out.");
            return;
        }

        Path latest = findLatestScreenshot();
        if (latest == null) return;
        long modified = modified(latest);
        boolean isNewFile = !latest.equals(previousLatest);
        boolean isNewerWrite = modified > previousModified && modified >= requestedAt - 1_000L;
        if (!isNewFile && !isNewerWrite) return;

        try {
            BufferedImage image = ImageIO.read(latest.toFile());
            if (image == null) throw new IOException("Screenshot image could not be decoded.");
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new ImageTransferable(image), null);
            pending = false;
            System.out.println("[Nova] Screenshot copied to the system clipboard.");
        } catch (Exception exception) {
            pending = false;
            System.err.println("[Nova] Could not copy screenshot to clipboard: " + exception.getMessage());
        }
    }

    private static Path findLatestScreenshot() {
        Path folder = FabricLoader.getInstance().getGameDir().resolve("screenshots");
        if (!Files.isDirectory(folder)) return null;
        try (var files = Files.list(folder)) {
            return files.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase().endsWith(".png"))
                    .max(Comparator.comparingLong(NovaClipboardScreenshot::modified))
                    .orElse(null);
        } catch (IOException exception) {
            return null;
        }
    }

    private static long modified(Path file) {
        if (file == null) return -1L;
        try {
            return Files.getLastModifiedTime(file).toMillis();
        } catch (IOException exception) {
            return -1L;
        }
    }

    private static final class ImageTransferable implements Transferable {
        private final Image image;
        private ImageTransferable(Image image) { this.image = image; }

        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{DataFlavor.imageFlavor};
        }

        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return DataFlavor.imageFlavor.equals(flavor);
        }

        @Override
        public Object getTransferData(DataFlavor flavor)
                throws UnsupportedFlavorException, IOException {
            if (!isDataFlavorSupported(flavor)) throw new UnsupportedFlavorException(flavor);
            return image;
        }
    }
}
