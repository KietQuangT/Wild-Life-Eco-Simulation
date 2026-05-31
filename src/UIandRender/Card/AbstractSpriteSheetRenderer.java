package UIandRender.Card;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.imageio.ImageIO;

abstract class AbstractSpriteSheetRenderer {
    protected static final String SPRITE_ROOT = "/images/";
    protected static final int ALPHA_THRESHOLD = 10;
    protected static final int MIN_FRAME_PIXELS = 500;
    protected static final int FRAME_PADDING = 8;
    protected static final int ROW_SORT_TOLERANCE = 35;

    private final Map<String, BufferedImage> imageCache = new HashMap<>();
    private final Map<String, List<SpriteFrame>> frameCache = new HashMap<>();
    private final Set<String> missingSprites = new HashSet<>();

    protected List<SpriteFrame> loadFrames(SpriteSpec spec) {
        if (spec == null) {
            return Collections.emptyList();
        }

        String cacheKey = spec.getCacheKey();
        if (frameCache.containsKey(cacheKey)) {
            return frameCache.get(cacheKey);
        }
        if (missingSprites.contains(cacheKey)) {
            return Collections.emptyList();
        }

        BufferedImage image = loadImage(spec.fileName);
        if (image == null) {
            missingSprites.add(cacheKey);
            return Collections.emptyList();
        }

        List<SpriteFrame> frames = spec.manualFrames == null
                ? extractAutoFrames(image)
                : extractManualFrames(image, spec.manualFrames, spec.trimManualFrames);

        if (spec.firstFrameOnly && !frames.isEmpty()) {
            frames = Collections.singletonList(frames.get(0));
        }

        if (frames.isEmpty()) {
            missingSprites.add(cacheKey);
            return Collections.emptyList();
        }

        frameCache.put(cacheKey, frames);
        return frames;
    }

    protected void drawFrameCentered(Graphics2D g2, double centerX, double centerY, int drawLongSide, SpriteFrame frame) {
        drawFrameCentered(g2, centerX, centerY, drawLongSide, frame, false);
    }

    protected void drawFrameCentered(Graphics2D g2, double centerX, double centerY, int drawLongSide, SpriteFrame frame,
                                     boolean flipHorizontal) {
        DrawDimensions dimensions = computeDrawDimensions(drawLongSide, frame);
        int drawX = (int) Math.round(centerX - dimensions.drawWidth / 2.0);
        int drawY = (int) Math.round(centerY - dimensions.drawHeight / 2.0);
        drawFrameAt(g2, drawX, drawY, dimensions, frame, flipHorizontal);
    }

    protected void drawFrameBottomCentered(Graphics2D g2, double centerX, double bottomY, int drawLongSide, SpriteFrame frame) {
        DrawDimensions dimensions = computeDrawDimensions(drawLongSide, frame);
        int drawX = (int) Math.round(centerX - dimensions.drawWidth / 2.0);
        int drawY = (int) Math.round(bottomY - dimensions.drawHeight);
        drawFrameAt(g2, drawX, drawY, dimensions, frame, false);
    }

    private DrawDimensions computeDrawDimensions(int drawLongSide, SpriteFrame frame) {
        int drawWidth;
        int drawHeight;
        if (frame.width >= frame.height) {
            drawWidth = drawLongSide;
            drawHeight = Math.max(1, (int) Math.round(drawLongSide * (frame.height / (double) frame.width)));
        } else {
            drawHeight = drawLongSide;
            drawWidth = Math.max(1, (int) Math.round(drawLongSide * (frame.width / (double) frame.height)));
        }
        return new DrawDimensions(drawWidth, drawHeight);
    }

    private void drawFrameAt(Graphics2D g2, int drawX, int drawY, DrawDimensions dimensions, SpriteFrame frame,
                             boolean flipHorizontal) {
        Graphics2D spriteGraphics = (Graphics2D) g2.create();
        try {
            spriteGraphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            if (flipHorizontal) {
                spriteGraphics.drawImage(frame.image,
                        drawX + dimensions.drawWidth, drawY, drawX, drawY + dimensions.drawHeight,
                        0, 0, frame.width, frame.height,
                        null);
            } else {
                spriteGraphics.drawImage(frame.image,
                        drawX, drawY, drawX + dimensions.drawWidth, drawY + dimensions.drawHeight,
                        0, 0, frame.width, frame.height,
                        null);
            }
        } finally {
            spriteGraphics.dispose();
        }
    }

    protected static Rectangle rect(int x, int y, int width, int height) {
        return new Rectangle(x, y, width, height);
    }

    private BufferedImage loadImage(String fileName) {
        if (imageCache.containsKey(fileName)) {
            return imageCache.get(fileName);
        }

        try {
            URL resource = getClass().getResource(SPRITE_ROOT + fileName);
            BufferedImage image = resource != null ? ImageIO.read(resource) : null;
            if (image == null) {
                File file = new File("src/images", fileName);
                if (file.isFile()) {
                    image = ImageIO.read(file);
                }
            }

            if (image != null) {
                imageCache.put(fileName, image);
            }
            return image;
        } catch (IOException ex) {
            return null;
        }
    }

    private List<SpriteFrame> extractManualFrames(BufferedImage image, List<Rectangle> rectangles,
                                                  boolean trimTransparentBounds) {
        List<SpriteFrame> frames = new ArrayList<>();
        for (Rectangle rectangle : rectangles) {
            Rectangle bounded = rectangle.intersection(new Rectangle(0, 0, image.getWidth(), image.getHeight()));
            if (bounded.width <= 0 || bounded.height <= 0) {
                continue;
            }
            SpriteFrame frame = trimTransparentBounds
                    ? cropTransparentBounds(image, bounded)
                    : new SpriteFrame(image.getSubimage(bounded.x, bounded.y, bounded.width, bounded.height));
            if (frame != null) {
                frames.add(frame);
            }
        }
        return frames;
    }

    private List<SpriteFrame> extractAutoFrames(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int[] pixels = image.getRGB(0, 0, width, height, null, 0, width);
        boolean[] visited = new boolean[pixels.length];
        int[] queue = new int[pixels.length];
        List<Rectangle> bounds = new ArrayList<>();

        for (int index = 0; index < pixels.length; index++) {
            if (visited[index]) {
                continue;
            }

            if (alphaAt(pixels, index) <= ALPHA_THRESHOLD) {
                visited[index] = true;
                continue;
            }

            Rectangle rectangle = floodFillBounds(pixels, visited, queue, width, height, index);
            int area = rectangle.width * rectangle.height;
            if (area >= MIN_FRAME_PIXELS) {
                bounds.add(expandRectangle(rectangle, FRAME_PADDING, width, height));
            }
        }

        bounds.sort((a, b) -> {
            if (Math.abs(a.y - b.y) > ROW_SORT_TOLERANCE) {
                return Integer.compare(a.y, b.y);
            }
            return Integer.compare(a.x, b.x);
        });

        List<SpriteFrame> frames = new ArrayList<>();
        for (Rectangle rectangle : bounds) {
            SpriteFrame frame = cropTransparentBounds(image, rectangle);
            if (frame != null) {
                frames.add(frame);
            }
        }
        return frames;
    }

    private Rectangle floodFillBounds(int[] pixels, boolean[] visited, int[] queue,
                                      int width, int height, int startIndex) {
        int head = 0;
        int tail = 0;
        queue[tail++] = startIndex;
        visited[startIndex] = true;

        int startX = startIndex % width;
        int startY = startIndex / width;
        int minX = startX;
        int maxX = startX;
        int minY = startY;
        int maxY = startY;

        while (head < tail) {
            int index = queue[head++];
            int x = index % width;
            int y = index / width;

            if (x < minX) minX = x;
            if (x > maxX) maxX = x;
            if (y < minY) minY = y;
            if (y > maxY) maxY = y;

            tail = addNeighbor(pixels, visited, queue, width, height, tail, x + 1, y);
            tail = addNeighbor(pixels, visited, queue, width, height, tail, x - 1, y);
            tail = addNeighbor(pixels, visited, queue, width, height, tail, x, y + 1);
            tail = addNeighbor(pixels, visited, queue, width, height, tail, x, y - 1);
        }

        return new Rectangle(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    private int addNeighbor(int[] pixels, boolean[] visited, int[] queue,
                            int width, int height, int tail, int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return tail;
        }

        int index = y * width + x;
        if (visited[index]) {
            return tail;
        }

        visited[index] = true;
        if (alphaAt(pixels, index) > ALPHA_THRESHOLD) {
            queue[tail++] = index;
        }
        return tail;
    }

    private static int alphaAt(int[] pixels, int index) {
        return (pixels[index] >>> 24) & 0xff;
    }

    private Rectangle expandRectangle(Rectangle rectangle, int padding, int imageWidth, int imageHeight) {
        int x = Math.max(0, rectangle.x - padding);
        int y = Math.max(0, rectangle.y - padding);
        int right = Math.min(imageWidth, rectangle.x + rectangle.width + padding);
        int bottom = Math.min(imageHeight, rectangle.y + rectangle.height + padding);
        return new Rectangle(x, y, right - x, bottom - y);
    }

    private SpriteFrame cropTransparentBounds(BufferedImage image, Rectangle area) {
        int minX = area.x + area.width;
        int minY = area.y + area.height;
        int maxX = area.x - 1;
        int maxY = area.y - 1;

        for (int y = area.y; y < area.y + area.height; y++) {
            for (int x = area.x; x < area.x + area.width; x++) {
                int alpha = (image.getRGB(x, y) >>> 24) & 0xff;
                if (alpha > ALPHA_THRESHOLD) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (maxX < minX || maxY < minY) {
            return null;
        }

        Rectangle content = expandRectangle(
                new Rectangle(minX, minY, maxX - minX + 1, maxY - minY + 1),
                FRAME_PADDING,
                image.getWidth(),
                image.getHeight());
        return new SpriteFrame(image.getSubimage(content.x, content.y, content.width, content.height));
    }

    protected static class SpriteSpec {
        private final String fileName;
        private final boolean firstFrameOnly;
        private final List<Rectangle> manualFrames;
        private final boolean trimManualFrames;

        private SpriteSpec(String fileName, boolean firstFrameOnly, List<Rectangle> manualFrames,
                           boolean trimManualFrames) {
            this.fileName = fileName;
            this.firstFrameOnly = firstFrameOnly;
            this.manualFrames = manualFrames;
            this.trimManualFrames = trimManualFrames;
        }

        protected static SpriteSpec auto(String fileName) {
            return new SpriteSpec(fileName, false, null, true);
        }

        protected static SpriteSpec auto(String fileName, boolean firstFrameOnly) {
            return new SpriteSpec(fileName, firstFrameOnly, null, true);
        }

        protected static SpriteSpec manual(String fileName, Rectangle... rectangles) {
            return manual(fileName, true, rectangles);
        }

        protected static SpriteSpec fixed(String fileName, Rectangle... rectangles) {
            return manual(fileName, false, rectangles);
        }

        private static SpriteSpec manual(String fileName, boolean trimManualFrames, Rectangle... rectangles) {
            List<Rectangle> manualFrames = new ArrayList<>();
            Collections.addAll(manualFrames, rectangles);
            return new SpriteSpec(fileName, false, manualFrames, trimManualFrames);
        }

        private String getCacheKey() {
            StringBuilder builder = new StringBuilder(fileName)
                    .append("|first=").append(firstFrameOnly)
                    .append("|trim=").append(trimManualFrames)
                    .append("|manual=");
            if (manualFrames != null) {
                for (Rectangle rectangle : manualFrames) {
                    builder.append(rectangle.x).append(',')
                            .append(rectangle.y).append(',')
                            .append(rectangle.width).append(',')
                            .append(rectangle.height).append(';');
                }
            }
            return builder.toString();
        }
    }

    protected static class SpriteFrame {
        private final BufferedImage image;
        private final int width;
        private final int height;

        private SpriteFrame(BufferedImage image) {
            this.image = image;
            this.width = image.getWidth();
            this.height = image.getHeight();
        }
    }

    private static class DrawDimensions {
        private final int drawWidth;
        private final int drawHeight;

        private DrawDimensions(int drawWidth, int drawHeight) {
            this.drawWidth = drawWidth;
            this.drawHeight = drawHeight;
        }
    }
}
