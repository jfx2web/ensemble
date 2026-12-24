package jfx2web.ensemble.check;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.List;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

/**
 * Every sample alone at 800x600 beside JavaFX's own picture of it (see src/reference): {@code Pairs <folder of JavaFX's pictures> [text]}.
 * Sheets of twelve pairs go to target/pairs, the largest difference first. The number is the share of points that differ
 * clearly: it says where to look, not what is wrong.
 */
final class Pairs {
    private static final int W = 400, H = 300, ROWS = 4, ACROSS = 3;

    record Pair(String path, double differs, BufferedImage web, BufferedImage fx) {}

    public static void main(String[] args) throws Exception {
        var wanted = Pattern.compile(args.length < 2 ? "" : args[1]);
        var paths = new ConcurrentLinkedQueue<>(Files.readAllLines(Path.of("target/built.txt")).stream().filter(p -> !p.isBlank() && wanted.matcher(p).find()).toList());
        var pairs = new ConcurrentLinkedQueue<Pair>();
        var site = new Server(Path.of("target/site"), 0).address;
        try (var chrome = new Chrome(); var pool = Executors.newFixedThreadPool(6)) {
            for (var i = 0; i < 6; i++) pool.submit(() -> {
                for (String path; (path = paths.poll()) != null;) try (var tab = chrome.tab()) {
                    tab.size(800, 600, false);
                    tab.open(site + "sample/" + path + ".html");
                    tab.until("!!document.body && !!(document.body.dataset.playing || document.body.dataset.error)", 15000);
                    Tab.sleep(2000);
                    var file = Path.of("target/alone", path.replace('/', '_') + ".png");
                    tab.picture(file);
                    var reference = Path.of(args[0], path.replace('/', '_') + ".png").toFile();
                    if (!reference.exists()) { System.out.println("no picture by JavaFX: " + path); continue; }
                    var web = ImageIO.read(file.toFile());
                    var fx = ImageIO.read(reference);
                    pairs.add(new Pair(path, differs(web, fx), web, fx));
                } catch (Exception e) { System.out.println(path + ": " + e); }
            });
            pool.shutdown();
            pool.awaitTermination(15, TimeUnit.MINUTES);
        }
        var all = new ArrayList<>(pairs);
        all.sort(Comparator.comparingDouble(Pair::differs).reversed());
        var text = new ArrayList<String>();
        for (var pair : all) text.add(Math.round(pair.differs * 1000) / 10.0 + "\t" + pair.path);
        Files.write(Path.of("target/pairs.txt"), text);
        for (var i = 0; i < all.size(); i += ROWS * ACROSS) sheet(all.subList(i, Math.min(all.size(), i + ROWS * ACROSS)), i / (ROWS * ACROSS));
        System.out.println(all.size() + " pairs in target/pairs");
        System.exit(0);
    }

    private static double differs(BufferedImage a, BufferedImage b) {
        var count = 0;
        int w = Math.min(a.getWidth(), b.getWidth()), h = Math.min(a.getHeight(), b.getHeight());
        for (var y = 0; y < h; y++) for (var x = 0; x < w; x++) {
            int p = a.getRGB(x, y), q = b.getRGB(x, y);
            if (Math.abs((p >> 16 & 255) - (q >> 16 & 255)) + Math.abs((p >> 8 & 255) - (q >> 8 & 255)) + Math.abs((p & 255) - (q & 255)) > 120) count++;
        }
        return (double) count / (w * h);
    }

    private static void sheet(List<Pair> pairs, int number) throws Exception {
        var sheet = new BufferedImage(ACROSS * (2 * W + 12), ROWS * (H + 24), BufferedImage.TYPE_INT_RGB);
        var pen = sheet.createGraphics();
        pen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        pen.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        for (var i = 0; i < pairs.size(); i++) {
            int x = i % ACROSS * (2 * W + 12), y = i / ACROSS * (H + 24);
            pen.drawString(pairs.get(i).path + "  " + Math.round(pairs.get(i).differs * 1000) / 10.0 + "%   (left: web, right: JavaFX)", x + 4, y + 17);
            pen.drawImage(pairs.get(i).web, x, y + 24, W, H, null);
            pen.drawImage(pairs.get(i).fx, x + W + 2, y + 24, W, H, null);
        }
        Files.createDirectories(Path.of("target/pairs"));
        ImageIO.write(sheet, "png", Path.of("target/pairs/sheet" + number + ".png").toFile());
    }
}
