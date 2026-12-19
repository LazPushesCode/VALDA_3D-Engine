import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.Arrays;

import javax.swing.JPanel;

public class PixelPanel extends JPanel {
    private final BufferedImage image;
    final int[] pixels;
    private final int width;

    // Live (0.5s rolling) FPS tracking
    public boolean showFpsHud = true;
    private long windowStartTime = System.nanoTime();
    private int windowFrames = 0;
    private double currentFps = 0.0;
    private double currentMs = 0.0;

    // Cumulative Average FPS tracking (skips first 100 frames for JIT warmup)
    private static final int WARMUP_FRAMES = 100;
    private int totalFrames = 0;
    private long benchmarkStartTime = 0L;
    private double averageFps = 0.0;
    private double averageMs = 0.0;

    public PixelPanel(int width, int length) {
        image = new BufferedImage(width, length, BufferedImage.TYPE_INT_ARGB);
        pixels = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
        this.width = width;
        setPreferredSize(new Dimension(width, length));
    }

    public void setPixel(int x, int y, int argb) {
        if (x < 0 || x >= image.getWidth() || y < 0 || y >= image.getHeight()) return;
        pixels[y * width + x] = argb;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(image, 0, 0, null);

        if (showFpsHud) {
            updateFpsStats();
            drawFpsHud(g);
        }
    }

    private void updateFpsStats() {
        long now = System.nanoTime();
        totalFrames++;
        windowFrames++;

        // 1. Live FPS (updates every 500 ms)
        long windowElapsed = now - windowStartTime;
        if (windowElapsed >= 500_000_000L) {
            currentFps = windowFrames / (windowElapsed / 1_000_000_000.0);
            currentMs = (windowElapsed / 1_000_000.0) / windowFrames;
            windowFrames = 0;
            windowStartTime = now;
        }

        // 2. Average FPS (starts measuring after WARMUP_FRAMES)
        if (totalFrames == WARMUP_FRAMES) {
            benchmarkStartTime = now;
        } else if (totalFrames > WARMUP_FRAMES) {
            int measuredFrames = totalFrames - WARMUP_FRAMES;
            long totalElapsed = now - benchmarkStartTime;
            if (totalElapsed > 0) {
                averageFps = measuredFrames / (totalElapsed / 1_000_000_000.0);
                averageMs = (totalElapsed / 1_000_000.0) / measuredFrames;
            }
        }
    }

    private void drawFpsHud(Graphics g) {
        g.setFont(new Font("Monospaced", Font.BOLD, 15));

        String liveText = String.format("Live: %.1f FPS (%.2f ms)", currentFps, currentMs);
        String avgText = (totalFrames <= WARMUP_FRAMES)
                ? String.format("Avg:  Warming up (%d/%d)...", totalFrames, WARMUP_FRAMES)
                : String.format("Avg:  %.1f FPS (%.2f ms)", averageFps, averageMs);

        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(10, 10, 295, 48);

        g.setColor(Color.GREEN);
        g.drawString(liveText, 18, 29);

        g.setColor(Color.CYAN);
        g.drawString(avgText, 18, 49);
    }

    // Call this if you switch test scenes at runtime without restarting the program
    public void resetBenchmarkStats() {
        totalFrames = 0;
        benchmarkStartTime = 0L;
        averageFps = 0.0;
        averageMs = 0.0;
    }

    public void clear(int argb) {
        Arrays.fill(pixels, argb);
    }
}