package io.student.rangiffler.visual;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Verifies pixel accuracy and the diagnostic PNGs produced for mismatched screenshots. */
final class ScreenshotAssertionsTest {
  @Test
  @DisplayName("Обновление мобильного эталона не меняет десктопный снимок с тем же именем")
  void separatesViewports(@TempDir Path directory) throws IOException {
    BaselineStore desktop = new BaselineStore(directory, "macos", "chromium", 1920, 1080);
    BaselineStore mobile = new BaselineStore(directory, "macos", "chromium", 390, 844);
    byte[] wide = png(new BufferedImage(8, 4, BufferedImage.TYPE_INT_RGB));
    byte[] narrow = png(new BufferedImage(4, 8, BufferedImage.TYPE_INT_RGB));
    desktop.write("feed", wide);
    ScreenshotAssertions update = new ScreenshotAssertions(mobile, 0, true);
    assertThrows(BaselineWrittenException.class, () -> update.assertMatches("feed", narrow));
    assertAll("Эталоны ленты для разных размеров окна",
        () -> assertArrayEquals(wide, desktop.read("feed").orElseThrow()),
        () -> assertArrayEquals(narrow, mobile.read("feed").orElseThrow()),
        () -> assertArrayEquals(wide, Files.readAllBytes(directory.resolve("macos/chromium/1920x1080/feed.png"))),
        () -> assertArrayEquals(narrow, Files.readAllBytes(directory.resolve("macos/chromium/390x844/feed.png")))
    );
  }

  @Test
  @DisplayName("При нулевом допуске заметно изменение одного канала одного пикселя на единицу")
  void detectsSmallestColorChange(@TempDir Path directory) throws IOException {
    BaselineStore store = new BaselineStore(directory, "linux", "chromium");
    BufferedImage image = new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB);
    store.write("card", png(image));
    image.setRGB(3, 4, 1);
    byte[] actual = png(image);
    ScreenshotAssertions comparison = new ScreenshotAssertions(store, 0, false);
    ScreenshotMismatchError failure = assertThrows(ScreenshotMismatchError.class,
        () -> comparison.assertMatches("card", actual));
    assertArrayEquals(actual, failure.diff().actual());
  }

  @Test
  @DisplayName("При разных размерах видны добавленные, исчезнувшие и изменённые пиксели")
  void highlightsSizeDifferenceOnSharedCanvas(@TempDir Path directory) throws IOException {
    BaselineStore store = new BaselineStore(directory, "linux", "chromium");
    byte[] expected = png(new BufferedImage(8, 6, BufferedImage.TYPE_INT_RGB));
    store.write("feed", expected);
    BufferedImage image = new BufferedImage(6, 8, BufferedImage.TYPE_INT_RGB);
    image.setRGB(2, 2, Color.WHITE.getRGB());
    byte[] actual = png(image);
    ScreenshotAssertions comparison = new ScreenshotAssertions(store, 0, false);
    ScreenshotDiff diff = assertThrows(ScreenshotMismatchError.class,
        () -> comparison.assertMatches("feed", actual)).diff();
    BufferedImage mask = ImageIO.read(new ByteArrayInputStream(diff.diff()));
    assertAll("Разница снимков ленты",
        () -> assertArrayEquals(expected, diff.expected()),
        () -> assertArrayEquals(actual, diff.actual()),
        () -> assertEquals(8, mask.getWidth()),
        () -> assertEquals(8, mask.getHeight()),
        () -> assertEquals(0, mask.getRGB(0, 0)),
        () -> assertEquals(0, mask.getRGB(7, 7)),
        () -> assertEquals(Color.RED.getRGB(), mask.getRGB(2, 2)),
        () -> assertEquals(Color.ORANGE.getRGB(), mask.getRGB(7, 0)),
        () -> assertEquals(Color.BLUE.getRGB(), mask.getRGB(0, 7))
    );
  }

  private byte[] png(BufferedImage image) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    ImageIO.write(image, "png", bytes);
    return bytes.toByteArray();
  }
}
