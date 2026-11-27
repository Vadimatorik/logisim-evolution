/*
 * Logisim-evolution - digital logic design tool and simulator
 * Copyright by the Logisim-evolution developers
 *
 * https://github.com/logisim-evolution/
 *
 * This is free software released under GNU GPLv3 license
 */

package com.cburch.logisim.std.ttl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/** Checks that a diagram PNG has the review-sheet proportions and contains ink. */
class TtlDiagramRenderTest {

  @Test
  void fourteenPinSheetMatchesTheReviewFrame() throws Exception {
    final var dir = Files.createTempDirectory("ttl-diagrams");
    try {
      TtlDiagramRenderer.render(dir, 2, List.of(new Ttl7405()));
      final var image = ImageIO.read(dir.resolve("7405.png").toFile());
      assertEquals((140 + TtlDiagramRenderer.MARGIN * 2) * 2, image.getWidth());
      assertEquals((AbstractTtlGate.DEFAULT_HEIGHT + TtlDiagramRenderer.MARGIN * 2) * 2, image.getHeight());
      var ink = 0;
      for (var y = 0; y < image.getHeight(); y++) {
        for (var x = 0; x < image.getWidth(); x++) {
          if ((image.getRGB(x, y) & 0xFFFFFF) != 0xFFFFFF) ink++;
        }
      }
      assertTrue(ink > 100);
    } finally {
      try (var files = Files.list(dir)) {
        files.forEach(path -> path.toFile().delete());
      }
      Files.deleteIfExists(dir);
    }
  }
}
