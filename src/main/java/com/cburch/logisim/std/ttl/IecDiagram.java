/*
 * Logisim-evolution - digital logic design tool and simulator
 * Copyright by the Logisim-evolution developers
 *
 * https://github.com/logisim-evolution/
 *
 * This is free software released under GNU GPLv3 license
 */

package com.cburch.logisim.std.ttl;

import com.cburch.logisim.data.Direction;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;

/**
 * IEC symbols for a TTL internal diagram.
 *
 * <p>The output point is {@code (outX, outY)}. {@code width} runs from that point back to the
 * inputs, and {@code height} is the input side. A negation bubble is centered on the output and
 * stays outside the rectangle. The qualifier stays upright and is shrunk until it fits. Qualifiers
 * are {@code &}, {@code ≥1}, {@code =1}, and {@code 1}. The gate-shape preference is ignored.
 */
final class IecDiagram {
  /** Diameter of a negation bubble and of a junction dot. */
  static final int MARK = 4;

  /**
   * Input pitch of a narrow gate. This is the 10px canvas grid used by {@code AbstractGate} when
   * the gate size is below 40.
   */
  static final int INPUT_PITCH = 10;

  private static final String AND = "&";
  private static final String OR = "≥1";
  private static final String XOR = "=1";
  private static final String BUFFER = "1";
  private static final float MIN_QUALIFIER_SIZE = 2.5f;

  private IecDiagram() {}

  /** IEC AND. Pass {@code negated} for NAND. */
  static void and(
      Graphics g, int outX, int outY, int width, int height, Direction output, boolean negated) {
    gate(g, AND, outX, outY, width, height, output, negated);
  }

  /** IEC OR. Pass {@code negated} for NOR. */
  static void or(
      Graphics g, int outX, int outY, int width, int height, Direction output, boolean negated) {
    gate(g, OR, outX, outY, width, height, output, negated);
  }

  /** IEC XOR. Pass {@code negated} for XNOR. */
  static void xor(
      Graphics g, int outX, int outY, int width, int height, Direction output, boolean negated) {
    gate(g, XOR, outX, outY, width, height, output, negated);
  }

  /** IEC buffer, qualifier {@code 1}, no bubble. */
  static void buffer(Graphics g, int outX, int outY, int width, int height, Direction output) {
    gate(g, BUFFER, outX, outY, width, height, output, false);
  }

  /** IEC inverter: buffer with the negation bubble on the output. */
  static void inverter(Graphics g, int outX, int outY, int width, int height, Direction output) {
    gate(g, BUFFER, outX, outY, width, height, output, true);
  }

  /**
   * Y of input {@code index} on the narrow grid, relative to the output axis. An even count skips
   * the center: two inputs are at −10 and +10, three at −10, 0 and +10, four at −20, −10, +10 and
   * +20.
   */
  static int inputOffset(int index, int count) {
    if (count <= 0 || index < 0 || index >= count) return 0;
    final var skipStart = -INPUT_PITCH / 2;
    if ((count & 1) == 1) return skipStart * (count - 1) + INPUT_PITCH * index;
    var offset = skipStart * count + INPUT_PITCH * index;
    if (index >= count / 2) offset += INPUT_PITCH;
    return offset;
  }

  /** Negation circle centered on {@code (x, y)}. */
  static void bubble(Graphics g, int x, int y) {
    g.drawOval(x - MARK / 2, y - MARK / 2, MARK, MARK);
  }

  /** Filled junction centered on {@code (x, y)}. */
  static void node(Graphics g, int x, int y) {
    g.fillOval(x - MARK / 2, y - MARK / 2, MARK, MARK);
  }

  /** Orthogonal wire through the given points. One call is one net. */
  static void wire(Graphics g, int... points) {
    final var count = points.length / 2;
    if (count < 2) return;
    final var xs = new int[count];
    final var ys = new int[count];
    for (var i = 0; i < count; i++) {
      xs[i] = points[2 * i];
      ys[i] = points[2 * i + 1];
    }
    g.drawPolyline(xs, ys, count);
  }

  /**
   * Open-collector diamond. {@code (x, y)} is the point where the wire meets the mark, and the
   * diamond extends in {@code output}.
   */
  static void openCollector(Graphics g, int x, int y, Direction output) {
    inOutputFrame(g, x, y, output, () -> paintOpenCollector((Graphics2D) g));
  }

  /**
   * Labeled rectangle for a flip-flop or counter. {@code (left, top)} is the top-left corner.
   * An empty label draws the rectangle only.
   */
  static void block(Graphics g, int left, int top, int width, int height, String label) {
    if (width <= 0 || height <= 0) return;
    g.drawRect(left, top, width, height);
    if (label == null || label.isEmpty() || !(g instanceof Graphics2D g2)) return;
    paintQualifier(g2, label, left, top, width, height);
  }

  /**
   * IEC dynamic (edge-triggered) input. {@code (x, y)} is the middle of the block edge, and {@code
   * into} points from that edge into the block. The triangle sits on the edge.
   */
  static void dynamicInput(Graphics g, int x, int y, Direction into) {
    inOutputFrame(g, x, y, into, () -> paintDynamicInput((Graphics2D) g));
  }

  private static void gate(
      Graphics g,
      String qualifier,
      int outX,
      int outY,
      int width,
      int height,
      Direction output,
      boolean negated) {
    if (!(g instanceof Graphics2D g2) || width <= 0 || height <= 0 || output == null) return;
    final var gap = negated ? MARK / 2 : 0;
    final var rectWidth = Math.max(1, width - gap);
    final var rectLeft = -width;
    inOutputFrame(
        g2,
        outX,
        outY,
        output,
        () -> {
          g2.drawRect(rectLeft, -height / 2, rectWidth, height);
          if (negated) bubble(g2, 0, 0);
        });
    final var theta = -output.toRadians();
    final var localCenter = rectLeft + rectWidth / 2.0;
    final var centerX = outX + localCenter * Math.cos(theta);
    final var centerY = outY + localCenter * Math.sin(theta);
    final var vertical = output == Direction.NORTH || output == Direction.SOUTH;
    final var boxWidth = vertical ? height : rectWidth;
    final var boxHeight = vertical ? rectWidth : height;
    paintQualifier(
        g2,
        qualifier,
        (int) Math.round(centerX - boxWidth / 2.0),
        (int) Math.round(centerY - boxHeight / 2.0),
        boxWidth,
        boxHeight);
  }

  private static void paintOpenCollector(Graphics2D g) {
    g.drawPolyline(new int[] {0, 3, 6, 3, 0}, new int[] {0, 3, 0, -3, 0}, 5);
    g.drawLine(0, 3, 6, 3);
  }

  private static void paintDynamicInput(Graphics2D g) {
    g.drawPolygon(new int[] {0, 5, 0}, new int[] {-4, 0, 4}, 3);
  }

  /**
   * Centers the painted ink of the qualifier in the rectangle, horizontally and vertically. Font
   * metrics include empty space above a digit, so the size comes from the glyph outline instead.
   */
  private static void paintQualifier(
      Graphics2D g, String label, int left, int top, int boxWidth, int boxHeight) {
    if (boxWidth < 2 || boxHeight < 2 || label == null || label.isEmpty()) return;
    final var pad = Math.min(1, Math.min(boxWidth, boxHeight) / 4);
    final var maxWidth = Math.max(1, boxWidth - pad * 2);
    final var maxHeight = Math.max(1, boxHeight - pad * 2);
    var size = Math.min(boxWidth, boxHeight) * 0.72f;
    var font = g.getFont().deriveFont(Font.PLAIN, Math.max(size, 1f));
    var ink = visualBounds(font, label);
    while ((ink.getWidth() > maxWidth || ink.getHeight() > maxHeight) && size > MIN_QUALIFIER_SIZE) {
      size *= 0.85f;
      font = g.getFont().deriveFont(Font.PLAIN, Math.max(size, 1f));
      ink = visualBounds(font, label);
    }
    if (ink.getWidth() <= 0 || ink.getHeight() <= 0) return;
    final var previous = g.getFont();
    g.setFont(font);
    final var x = left + (boxWidth - (float) ink.getWidth()) / 2f - (float) ink.getX();
    final var baseline = top + (boxHeight - (float) ink.getHeight()) / 2f - (float) ink.getY();
    g.drawString(label, x, baseline);
    g.setFont(previous);
  }

  /** Glyph outline in user space, so a zoom on {@code g} does not inflate the measurement. */
  private static Rectangle2D visualBounds(Font font, String label) {
    final var context = new FontRenderContext(new AffineTransform(), true, true);
    return font.createGlyphVector(context, label).getVisualBounds();
  }

  private static void inOutputFrame(Graphics g, int x, int y, Direction output, Runnable paint) {
    if (!(g instanceof Graphics2D g2)) return;
    final var previous = g2.getTransform();
    g2.translate(x, y);
    if (output != Direction.EAST) g2.rotate(-output.toRadians());
    try {
      paint.run();
    } finally {
      g2.setTransform(previous);
    }
  }
}
