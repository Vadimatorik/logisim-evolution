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

import com.cburch.logisim.data.Direction;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/**
 * Draws the IEC symbol sheet used to review {@link IecDiagram}. The picture is written under
 * {@code build/reports} so it can be copied to {@code docs/ttl-iec-symbols/sheet.png}. The test
 * checks that the sheet has ink; it does not compare pixels, because font metrics differ by host.
 */
class IecDiagramCatalogTest {
  private static final int SCALE = 3;
  private static final int CELL_W = 168;
  private static final int GAP = 12;
  private static final int MARGIN = 20;
  private static final int COLUMNS = 6;
  private static final int CAPTION = 22;
  private static final int HEADER = 28;
  private static final int LARGE_DEPTH = 28;
  private static final int LARGE_SPAN = 20;
  private static final int BLOCK_W = 32;
  private static final int BLOCK_H = 20;
  private static final int INPUT_DEPTH = 20;

  @Test
  void sheetHasInk() throws IOException {
    final var image = render();
    final var report = Path.of("build/reports/ttl-iec-symbols/sheet.png");
    Files.createDirectories(report.getParent());
    ImageIO.write(image, "png", report.toFile());

    assertTrue(image.getWidth() > 500);
    assertTrue(image.getHeight() > 500);
    assertTrue(ink(image) > 1000, "symbol sheet should contain drawn marks");
  }

  @Test
  void symbolsDrawInEveryDirection() {
    final var image = new BufferedImage(80, 80, BufferedImage.TYPE_INT_RGB);
    final var g = image.createGraphics();
    g.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
    for (final var direction : Direction.cardinals) {
      IecDiagram.and(g, 40, 40, Ttl7405.GATE_DEPTH, Ttl7405.GATE_SPAN, direction, false);
      IecDiagram.and(g, 40, 40, Ttl7405.GATE_DEPTH, Ttl7405.GATE_SPAN, direction, true);
      IecDiagram.or(g, 40, 40, LARGE_DEPTH, LARGE_SPAN, direction, false);
      IecDiagram.or(g, 40, 40, LARGE_DEPTH, LARGE_SPAN, direction, true);
      IecDiagram.xor(g, 40, 40, LARGE_DEPTH, LARGE_SPAN, direction, false);
      IecDiagram.xor(g, 40, 40, LARGE_DEPTH, LARGE_SPAN, direction, true);
      IecDiagram.buffer(g, 40, 40, Ttl7405.GATE_DEPTH, Ttl7405.GATE_SPAN, direction);
      IecDiagram.inverter(g, 40, 40, Ttl7405.GATE_DEPTH, Ttl7405.GATE_SPAN, direction);
      IecDiagram.triangle(g, 40, 40, 12, 5, direction);
      IecDiagram.openCollector(g, 40, 40, direction);
      IecDiagram.dynamicInput(g, 40, 40, direction);
    }
    IecDiagram.bubble(g, 10, 10);
    IecDiagram.node(g, 20, 20);
    IecDiagram.wire(g, 0, 0, 30, 0, 30, 20);
    IecDiagram.block(g, 8, 48, BLOCK_W, BLOCK_H, "1D");
    IecDiagram.block(g, 8, 48, BLOCK_W, BLOCK_H, "");
    IecDiagram.mux(g, 8, 50, 48, 16, 8, 3, Direction.SOUTH);
    IecDiagram.mux(g, 20, 8, 14, 48, 2, 1, Direction.EAST);
    Ttl7405.paintInverterCell(g, 0, 0, AbstractTtlGate.DEFAULT_HEIGHT, false);
    Ttl7405.paintInverterCell(g, 0, 0, AbstractTtlGate.DEFAULT_HEIGHT, true);
    g.dispose();
    assertTrue(ink(image) > 20);
  }

  @Test
  void narrowInputGridMatchesTheCatalogPitch() {
    assertEquals(-10, IecDiagram.inputOffset(0, 2));
    assertEquals(10, IecDiagram.inputOffset(1, 2));
    assertEquals(-10, IecDiagram.inputOffset(0, 3));
    assertEquals(0, IecDiagram.inputOffset(1, 3));
    assertEquals(10, IecDiagram.inputOffset(2, 3));
    assertEquals(-20, IecDiagram.inputOffset(0, 4));
    assertEquals(-10, IecDiagram.inputOffset(1, 4));
    assertEquals(10, IecDiagram.inputOffset(2, 4));
    assertEquals(20, IecDiagram.inputOffset(3, 4));
  }

  private static BufferedImage render() {
    final var bands = bands();
    final var width = MARGIN * 2 + COLUMNS * CELL_W + (COLUMNS - 1) * GAP;
    var height = MARGIN;
    for (final var band : bands) {
      height += bandHeight(band.symbolPx());
    }
    height += MARGIN;
    final var image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    final var g = image.createGraphics();
    g.setColor(Color.WHITE);
    g.fillRect(0, 0, width, height);
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
    g.setColor(Color.BLACK);
    var top = MARGIN;
    for (final var band : bands) {
      top = paintBand(g, top, band);
    }
    g.dispose();
    return image;
  }

  private static List<Band> bands() {
    final var depth = Ttl7405.GATE_DEPTH;
    final var span = Ttl7405.GATE_SPAN;
    final var bands = new ArrayList<Band>();
    bands.add(
        new Band(
            "Internal size "
                + Ttl7405.GATE_DEPTH
                + "×"
                + Ttl7405.GATE_SPAN
                + ", output east",
            120,
            List.of(
                cell("and", (g, w, h) -> east(g, w, h, depth, span, false, Kind.AND)),
                cell("or", (g, w, h) -> east(g, w, h, depth, span, false, Kind.OR)),
                cell("xor", (g, w, h) -> east(g, w, h, depth, span, false, Kind.XOR)),
                cell("buffer", (g, w, h) -> east(g, w, h, depth, span, false, Kind.BUFFER)),
                cell("inverter", (g, w, h) -> east(g, w, h, depth, span, false, Kind.INVERTER)))));
    bands.add(
        new Band(
            "Larger 28×20, output east",
            120,
            List.of(
                cell("and", (g, w, h) -> east(g, w, h, LARGE_DEPTH, LARGE_SPAN, false, Kind.AND)),
                cell("or", (g, w, h) -> east(g, w, h, LARGE_DEPTH, LARGE_SPAN, false, Kind.OR)),
                cell("xor", (g, w, h) -> east(g, w, h, LARGE_DEPTH, LARGE_SPAN, false, Kind.XOR)),
                cell(
                    "buffer",
                    (g, w, h) -> east(g, w, h, LARGE_DEPTH, LARGE_SPAN, false, Kind.BUFFER)),
                cell(
                    "inverter",
                    (g, w, h) -> east(g, w, h, LARGE_DEPTH, LARGE_SPAN, false, Kind.INVERTER)))));
    bands.add(
        new Band(
            "Negated output",
            120,
            List.of(
                cell("and", (g, w, h) -> east(g, w, h, LARGE_DEPTH, LARGE_SPAN, true, Kind.AND)),
                cell("or", (g, w, h) -> east(g, w, h, LARGE_DEPTH, LARGE_SPAN, true, Kind.OR)),
                cell("xor", (g, w, h) -> east(g, w, h, LARGE_DEPTH, LARGE_SPAN, true, Kind.XOR)))));
    bands.add(
        new Band(
            "Inverter facing",
            120,
            List.of(
                cell("north", (g, w, h) -> facing(g, w, h, Direction.NORTH)),
                cell("east", (g, w, h) -> facing(g, w, h, Direction.EAST)),
                cell("south", (g, w, h) -> facing(g, w, h, Direction.SOUTH)),
                cell("west", (g, w, h) -> facing(g, w, h, Direction.WEST)))));
    bands.add(
        new Band(
            "Marks",
            120,
            List.of(
                cell("bubble", (g, w, h) -> IecDiagram.bubble(g, w / 2, h / 2)),
                cell("node", (g, w, h) -> IecDiagram.node(g, w / 2, h / 2)),
                cell("openCollector east", (g, w, h) -> collector(g, w, h, Direction.EAST)),
                cell("openCollector north", (g, w, h) -> collector(g, w, h, Direction.NORTH)),
                cell("openCollector south", (g, w, h) -> collector(g, w, h, Direction.SOUTH)),
                cell("openCollector west", (g, w, h) -> collector(g, w, h, Direction.WEST)))));
    bands.add(
        new Band(
            "Wire",
            120,
            List.of(
                cell(
                    "wire",
                    (g, w, h) -> {
                      IecDiagram.wire(g, 8, h / 2, 8, 12, w / 2, 12, w / 2, h - 12, w - 8, h - 12);
                      IecDiagram.node(g, w / 2, 12);
                    }),
                cell(
                    "bus",
                    (g, w, h) -> {
                      final var left = 16;
                      final var right = w - 16;
                      final var mid = h / 2;
                      final var rightTapX = right - IecDiagram.BUS_TAP;
                      IecDiagram.bus(
                          g,
                          left - IecDiagram.BUS_OVERHANG,
                          mid,
                          rightTapX + IecDiagram.BUS_OVERHANG,
                          mid);
                      final var leftTap = IecDiagram.busTap(g, left, mid, Direction.SOUTH, true);
                      IecDiagram.wire(g, leftTap[0], leftTap[1], leftTap[0], h - 12);
                      final var rightTap = IecDiagram.busTap(g, rightTapX, mid, Direction.SOUTH, false);
                      IecDiagram.wire(g, rightTap[0], rightTap[1], right, h - 12);
                    }))));
    bands.add(
        new Band(
            "Block",
            120,
            List.of(
                cell("block D", (g, w, h) -> labeledBlock(g, w, h, "D")),
                cell("block JK", (g, w, h) -> labeledBlock(g, w, h, "JK")),
                cell("block C1", (g, w, h) -> labeledBlock(g, w, h, "C1")),
                cell("block 1D", (g, w, h) -> labeledBlock(g, w, h, "1D")))));
    bands.add(
        new Band(
            "Mux",
            156,
            List.of(
                cell("north", (g, w, h) -> mux(g, w, h, Direction.NORTH, 4, 2)),
                cell("east", (g, w, h) -> mux(g, w, h, Direction.EAST, 4, 2)),
                cell("south", (g, w, h) -> mux(g, w, h, Direction.SOUTH, 4, 2)),
                cell("west", (g, w, h) -> mux(g, w, h, Direction.WEST, 4, 2)),
                cell("2×1", (g, w, h) -> mux(g, w, h, Direction.SOUTH, 2, 1)),
                cell("4×2", (g, w, h) -> mux(g, w, h, Direction.SOUTH, 4, 2)))));
    bands.add(
        new Band(
            "Dynamic input",
            120,
            List.of(
                cell("dynamicInput east", (g, w, h) -> clocked(g, w, h, Direction.EAST)),
                cell("dynamicInput north", (g, w, h) -> clocked(g, w, h, Direction.NORTH)),
                cell("dynamicInput south", (g, w, h) -> clocked(g, w, h, Direction.SOUTH)),
                cell("dynamicInput west", (g, w, h) -> clocked(g, w, h, Direction.WEST)))));
    bands.add(
        new Band(
            "Triangle",
            120,
            List.of(
                cell(
                    "triangle east",
                    (g, w, h) -> IecDiagram.triangle(g, w - 24, h / 2, 12, 5, Direction.EAST)),
                cell(
                    "triangle north",
                    (g, w, h) -> IecDiagram.triangle(g, w / 2, 16, 12, 5, Direction.NORTH)),
                cell(
                    "triangle south",
                    (g, w, h) -> IecDiagram.triangle(g, w / 2, h - 16, 12, 5, Direction.SOUTH)),
                cell(
                    "triangle west",
                    (g, w, h) -> IecDiagram.triangle(g, 24, h / 2, 12, 5, Direction.WEST)))));
    bands.add(
        new Band(
            "Controlled buffer",
            140,
            List.of(
                cell(
                    "controlledBuffer",
                    (g, w, h) -> {
                      final var outX = w - 24;
                      final var outY = h / 2;
                      IecDiagram.controlledBuffer(g, outX, outY, 28, 24, Direction.EAST, true);
                      IecDiagram.wire(g, 12, outY, outX - 28, outY);
                      IecDiagram.wire(g, outX - 14, outY + 12, outX - 14, h - 16);
                    }))));
    bands.add(
        new Band(
            "Pulse",
            120,
            List.of(
                cell(
                    "pulse",
                    (g, w, h) ->
                        IecDiagram.pulse(g, 16, 28, w - 36, w - 16, h / 2 + 8, h / 2 - 10)))));
    bands.add(
        new Band(
            "2 inputs, pitch 10",
            150,
            List.of(
                cell("and", (g, w, h) -> inputs(g, w, h, 2, 0, Kind.AND)),
                cell("or", (g, w, h) -> inputs(g, w, h, 2, 0, Kind.OR)),
                cell("xor", (g, w, h) -> inputs(g, w, h, 2, 0, Kind.XOR)))));
    bands.add(
        new Band(
            "3 inputs, pitch 10",
            150,
            List.of(
                cell("and", (g, w, h) -> inputs(g, w, h, 3, 0, Kind.AND)),
                cell("or", (g, w, h) -> inputs(g, w, h, 3, 0, Kind.OR)))));
    bands.add(
        new Band(
            "4 inputs, pitch 10",
            180,
            List.of(cell("and", (g, w, h) -> inputs(g, w, h, 4, 0, Kind.AND)))));
    bands.add(
        new Band(
            "Negated inputs",
            150,
            List.of(
                cell("and, upper", (g, w, h) -> inputs(g, w, h, 2, 0b01, Kind.AND)),
                cell("and, both", (g, w, h) -> inputs(g, w, h, 2, 0b11, Kind.AND)))));
    bands.add(
        new Band(
            "7405 inverter cell",
            180,
            List.of(
                cell(
                    "7405 down",
                    (g, w, h) ->
                        Ttl7405.paintInverterCell(
                            g, (w - 30) / 2 - 10, 0, AbstractTtlGate.DEFAULT_HEIGHT, false)),
                cell(
                    "7405 up",
                    (g, w, h) ->
                        Ttl7405.paintInverterCell(
                            g, (w - 30) / 2 - 10, 0, AbstractTtlGate.DEFAULT_HEIGHT, true)))));
    return bands;
  }

  /** Body height for {@code count} inputs: 10 times the count rounded up to an odd number. */
  private static int inputSpan(int count) {
    final var rounded = (count % 2 == 0) ? count + 1 : count;
    return IecDiagram.INPUT_PITCH * rounded;
  }

  private static void inputs(
      Graphics2D g, int w, int h, int count, int negatedMask, Kind kind) {
    final var span = inputSpan(count);
    final var outX = w - 6;
    final var outY = h / 2;
    switch (kind) {
      case AND -> IecDiagram.and(g, outX, outY, INPUT_DEPTH, span, Direction.EAST, false);
      case OR -> IecDiagram.or(g, outX, outY, INPUT_DEPTH, span, Direction.EAST, false);
      case XOR -> IecDiagram.xor(g, outX, outY, INPUT_DEPTH, span, Direction.EAST, false);
      case BUFFER -> IecDiagram.buffer(g, outX, outY, INPUT_DEPTH, span, Direction.EAST);
      case INVERTER -> IecDiagram.inverter(g, outX, outY, INPUT_DEPTH, span, Direction.EAST);
    }
    final var side = outX - INPUT_DEPTH;
    for (var index = 0; index < count; index++) {
      final var y = outY + IecDiagram.inputOffset(index, count);
      if ((negatedMask & (1 << index)) != 0) {
        final var bubbleX = side - IecDiagram.MARK / 2;
        IecDiagram.bubble(g, bubbleX, y);
        IecDiagram.wire(g, bubbleX - 8, y, bubbleX - IecDiagram.MARK / 2, y);
      } else {
        IecDiagram.wire(g, side - 8, y, side, y);
      }
    }
  }

  private static void east(
      Graphics2D g, int w, int h, int depth, int span, boolean negated, Kind kind) {
    final var outX = w - 8;
    final var outY = h / 2;
    switch (kind) {
      case AND -> IecDiagram.and(g, outX, outY, depth, span, Direction.EAST, negated);
      case OR -> IecDiagram.or(g, outX, outY, depth, span, Direction.EAST, negated);
      case XOR -> IecDiagram.xor(g, outX, outY, depth, span, Direction.EAST, negated);
      case BUFFER -> IecDiagram.buffer(g, outX, outY, depth, span, Direction.EAST);
      case INVERTER -> IecDiagram.inverter(g, outX, outY, depth, span, Direction.EAST);
    }
  }

  private static void facing(Graphics2D g, int w, int h, Direction output) {
    final var margin = 8;
    final int x;
    final int y;
    if (output == Direction.WEST) {
      x = margin;
      y = h / 2;
    } else if (output == Direction.NORTH) {
      x = w / 2;
      y = margin;
    } else if (output == Direction.SOUTH) {
      x = w / 2;
      y = h - margin;
    } else {
      x = w - margin;
      y = h / 2;
    }
    IecDiagram.inverter(g, x, y, LARGE_DEPTH, LARGE_SPAN, output);
  }

  private static void collector(Graphics2D g, int w, int h, Direction output) {
    IecDiagram.openCollector(g, w / 2, h / 2, output);
  }

  private static void labeledBlock(Graphics2D g, int w, int h, String label) {
    IecDiagram.block(g, (w - BLOCK_W) / 2, (h - BLOCK_H) / 2, BLOCK_W, BLOCK_H, label);
  }

  /** Long side on the inputs, so a north or south output uses a wide box and an east or west output a tall one. */
  private static void mux(
      Graphics2D g, int w, int h, Direction output, int inputs, int selects) {
    final var along = 44;
    final var depth = 16;
    final var vertical = output == Direction.NORTH || output == Direction.SOUTH;
    final var width = vertical ? along : depth;
    final var height = vertical ? depth : along;
    IecDiagram.mux(
        g, (w - width) / 2, (h - height) / 2, width, height, inputs, selects, output);
  }

  private static void clocked(Graphics2D g, int w, int h, Direction into) {
    final var left = (w - BLOCK_W) / 2;
    final var top = (h - BLOCK_H) / 2;
    IecDiagram.block(g, left, top, BLOCK_W, BLOCK_H, "");
    final int x;
    final int y;
    if (into == Direction.EAST) {
      x = left;
      y = top + BLOCK_H / 2;
    } else if (into == Direction.WEST) {
      x = left + BLOCK_W;
      y = top + BLOCK_H / 2;
    } else if (into == Direction.NORTH) {
      x = left + BLOCK_W / 2;
      y = top + BLOCK_H;
    } else {
      x = left + BLOCK_W / 2;
      y = top;
    }
    IecDiagram.dynamicInput(g, x, y, into);
  }

  private static int paintBand(Graphics2D g, int top, Band band) {
    g.setColor(Color.BLACK);
    g.setFont(new Font(Font.DIALOG, Font.BOLD, 14));
    g.drawString(band.header(), MARGIN, top + 16);
    final var rowTop = top + HEADER;
    final var logicalW = CELL_W / SCALE;
    final var logicalH = band.symbolPx() / SCALE;
    for (var i = 0; i < band.cells().size(); i++) {
      final var cell = band.cells().get(i);
      final var x = MARGIN + i * (CELL_W + GAP);
      final var clip = g.getClip();
      final var transform = g.getTransform();
      final var font = g.getFont();
      g.setColor(new Color(0xF4F4F4));
      g.fillRect(x, rowTop, CELL_W, band.symbolPx());
      g.setColor(new Color(0xCCCCCC));
      g.drawRect(x, rowTop, CELL_W, band.symbolPx());
      g.setClip(x, rowTop, CELL_W, band.symbolPx());
      g.translate(x, rowTop);
      g.scale(SCALE, SCALE);
      g.setColor(Color.BLACK);
      g.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
      cell.painter().paint(g, logicalW, logicalH);
      g.setTransform(transform);
      g.setClip(clip);
      g.setFont(font);
      g.setColor(Color.BLACK);
      g.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
      final var metrics = g.getFontMetrics();
      final var captionX = x + (CELL_W - metrics.stringWidth(cell.caption())) / 2;
      g.drawString(cell.caption(), Math.max(x, captionX), rowTop + band.symbolPx() + 16);
    }
    return rowTop + band.symbolPx() + CAPTION + 16;
  }

  private static int bandHeight(int symbolPx) {
    return HEADER + symbolPx + CAPTION + 16;
  }

  private static Cell cell(String caption, Painter painter) {
    return new Cell(caption, painter);
  }

  private static int ink(BufferedImage image) {
    var count = 0;
    for (var y = 0; y < image.getHeight(); y++) {
      for (var x = 0; x < image.getWidth(); x++) {
        if ((image.getRGB(x, y) & 0xFFFFFF) != 0xFFFFFF) count++;
      }
    }
    return count;
  }

  private enum Kind {
    AND,
    OR,
    XOR,
    BUFFER,
    INVERTER
  }

  @FunctionalInterface
  private interface Painter {
    void paint(Graphics2D g, int width, int height);
  }

  private record Band(String header, int symbolPx, List<Cell> cells) {}

  private record Cell(String caption, Painter painter) {}
}
