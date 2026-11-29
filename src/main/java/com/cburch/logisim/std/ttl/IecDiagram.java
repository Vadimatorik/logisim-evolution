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
import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Arrays;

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
  static final int MARK = 2;

  /** How far a bus runs past its outermost tap, so the thick stroke covers the joint. */
  static final int BUS_OVERHANG = 1;

  /** Length of each axis of a 45° entry onto a bus. */
  static final int BUS_TAP = 4;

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
   * Shaped buffer triangle. {@code (outX, outY)} is the tip. {@code depth} runs back to the base
   * and {@code halfHeight} is half the base. The sides are straight, so a wire can stop on a slant.
   */
  static void triangle(Graphics g, int outX, int outY, int depth, int halfHeight, Direction output) {
    if (!(g instanceof Graphics2D g2) || depth <= 0 || halfHeight <= 0 || output == null) return;
    inOutputFrame(
        g2,
        outX,
        outY,
        output,
        () -> g2.drawPolygon(new int[] {0, -depth, -depth}, new int[] {0, -halfHeight, halfHeight}, 3));
  }

  /**
   * Triangle buffer with a direct control lead. See {@link #controlledBuffer(Graphics, int, int,
   * int, int, Direction, boolean, boolean)} to put a negation bubble on that lead.
   */
  static void controlledBuffer(
      Graphics g,
      int outX,
      int outY,
      int depth,
      int span,
      Direction output,
      boolean controlPositive) {
    controlledBuffer(g, outX, outY, depth, span, output, controlPositive, false);
  }

  /**
   * Triangle buffer. The tip is the output, and the base is the data input. The control lead
   * leaves the middle of one slant — not the base and not the tip — and ends at local
   * {@code (-depth/2, ±span/2)}. {@code controlPositive} selects the local +Y slant; otherwise
   * the lead is on the local −Y slant. When {@code controlNegated} is set, a negation bubble sits
   * on the lead just outside that end, clear of the slant. The lead stops on the inner side of
   * the bubble. The caller stops the enable wire on {@link #leadEnd}: the end of the lead, or the
   * outer side of the bubble when the control is inverted.
   */
  static void controlledBuffer(
      Graphics g,
      int outX,
      int outY,
      int depth,
      int span,
      Direction output,
      boolean controlPositive,
      boolean controlNegated) {
    if (!(g instanceof Graphics2D g2) || depth <= 0 || span <= 0 || output == null) return;
    final var half = span / 2;
    final var sign = controlPositive ? 1 : -1;
    final var along = sign * half;
    inOutputFrame(
        g2,
        outX,
        outY,
        output,
        () -> {
          g2.drawPolygon(new int[] {0, -depth, -depth}, new int[] {0, -half, half}, 3);
          g2.drawLine(-depth / 2, sign * half / 2, -depth / 2, along);
          if (controlNegated) bubble(g2, -depth / 2, along + sign * (MARK / 2));
        });
  }

  /**
   * {@link #controlledBuffer} with the negation bubble outside the tip. The bubble touches the tip
   * and lies entirely on the output side. The output wire starts at {@link #outputContact} for a
   * negated output and does not cross the triangle.
   */
  static void controlledInverter(
      Graphics g,
      int outX,
      int outY,
      int depth,
      int span,
      Direction output,
      boolean controlPositive) {
    if (!(g instanceof Graphics2D) || depth <= 0 || span <= 0 || output == null) return;
    controlledBuffer(g, outX, outY, depth, span, output, controlPositive);
    final var center = toScreen(outX, outY, output, MARK / 2, 0);
    bubble(g, center[0], center[1]);
  }

  /**
   * Screen point where a direct enable wire stops. See {@link #leadEnd(int, int, int, int,
   * Direction, boolean, boolean)} when the control lead carries a negation bubble.
   */
  static int[] leadEnd(
      int outX, int outY, int depth, int span, Direction output, boolean controlPositive) {
    return leadEnd(outX, outY, depth, span, output, controlPositive, false);
  }

  /**
   * Screen point where the enable wire stops. Direct control ends at local {@code (-depth/2,
   * ±span/2)}, the outer end of the lead. Inverted control ends one bubble-diameter further out,
   * on the outer side of the bubble drawn by {@code controlledBuffer}.
   */
  static int[] leadEnd(
      int outX,
      int outY,
      int depth,
      int span,
      Direction output,
      boolean controlPositive,
      boolean controlNegated) {
    if (depth <= 0 || span <= 0 || output == null) return new int[] {outX, outY};
    final var sign = controlPositive ? 1 : -1;
    final var along = sign * (span / 2);
    final var y = controlNegated ? along + sign * MARK : along;
    return toScreen(outX, outY, output, -depth / 2, y);
  }

  /** Middle of the base, where the data wire stops. */
  static int[] baseCenter(int outX, int outY, int depth, Direction output) {
    if (depth <= 0 || output == null) return new int[] {outX, outY};
    return toScreen(outX, outY, output, -depth, 0);
  }

  /**
   * Where the output wire starts. A negated output places this on the far side of the bubble drawn
   * by {@link #controlledInverter}.
   */
  static int[] outputContact(int outX, int outY, Direction output, boolean outputNegated) {
    if (output == null) return new int[] {outX, outY};
    if (!outputNegated) return new int[] {outX, outY};
    return toScreen(outX, outY, output, MARK, 0);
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
   * Bus through the given points, drawn two pixels wide. Same path as {@link #wire}, including a
   * diagonal: one call is one bus, so a corner stays joined. A right angle is cut by {@link
   * #busBend}. Extend the run {@link #BUS_OVERHANG} past an outermost tap. A thin wire meets the
   * bus through {@link #busTap}, not at a right angle.
   */
  static void bus(Graphics g, int... points) {
    if (!(g instanceof Graphics2D g2)) {
      wire(g, points);
      return;
    }
    final var previous = g2.getStroke();
    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
    try {
      wire(g2, points);
    } finally {
      g2.setStroke(previous);
    }
  }

  /**
   * 45° entry onto a bus. {@code (x, y)} is the point on the bus axis, and {@code from} points
   * from that point toward the incoming wire. The diagonal moves {@link #BUS_TAP} along {@code
   * from} and the same distance clockwise. The returned point is the outer end, where the thin
   * orthogonal wire stops.
   */
  static int[] busTap(Graphics g, int x, int y, Direction from) {
    return busTap(g, x, y, from, true);
  }

  /**
   * Same entry with the slant chosen explicitly. {@code clockwise} uses {@code from.getRight()};
   * otherwise the diagonal uses {@code from.getLeft()}. An end tap slants inward, so the bus
   * stops short of the outer pin instead of running past it.
   */
  static int[] busTap(Graphics g, int x, int y, Direction from, boolean clockwise) {
    if (from == null) return new int[] {x, y};
    final var across = clockwise ? from.getRight() : from.getLeft();
    final var endX = x + stepX(from) * BUS_TAP + stepX(across) * BUS_TAP;
    final var endY = y + stepY(from) * BUS_TAP + stepY(across) * BUS_TAP;
    wire(g, x, y, endX, endY);
    return new int[] {endX, endY};
  }

  /**
   * 45° bend that replaces a right-angle corner at {@code (x, y)}. {@code into} is the direction
   * of arrival and {@code out} is the direction of departure; the two are perpendicular. The
   * diagonal covers {@link #BUS_TAP} on each axis and cuts off the corner. The result is {@code
   * [x0, y0, x1, y1]}, the start of the diagonal on the incoming run and its end on the outgoing
   * run, ready to splice into {@link #bus}.
   */
  static int[] busBend(int x, int y, Direction into, Direction out) {
    if (into == null || out == null || into == out || into == out.reverse()) {
      return new int[] {x, y, x, y};
    }
    return new int[] {
      x - stepX(into) * BUS_TAP,
      y - stepY(into) * BUS_TAP,
      x + stepX(out) * BUS_TAP,
      y + stepY(out) * BUS_TAP
    };
  }

  private static int stepX(Direction direction) {
    if (direction == Direction.EAST) return 1;
    if (direction == Direction.WEST) return -1;
    return 0;
  }

  private static int stepY(Direction direction) {
    if (direction == Direction.SOUTH) return 1;
    if (direction == Direction.NORTH) return -1;
    return 0;
  }

  /**
   * Open-collector diamond. {@code (x, y)} is the point where the wire meets the mark, and the
   * diamond extends in {@code output}.
   */
  static void openCollector(Graphics g, int x, int y, Direction output) {
    inOutputFrame(g, x, y, output, () -> paintOpenCollector((Graphics2D) g));
  }

  /**
   * One wire meeting a block edge. {@code (x, y)} is the point on the outline. {@code label} is
   * drawn inside the rectangle, centered on that point along the edge. An empty label draws no
   * text.
   */
  static record Contact(int x, int y, String label) {}

  /**
   * Labeled rectangle for a flip-flop or counter. {@code (left, top)} is the top-left corner.
   * An empty label draws the rectangle only. Contacts stay unlabeled.
   */
  static void block(Graphics g, int left, int top, int width, int height, String label) {
    block(g, left, top, width, height, label, (Contact[]) null);
  }

  /**
   * Rectangle with a center label and optional contact labels. Each {@link Contact} is the point
   * where a wire meets an edge. Its text is drawn inside, centered on that point, in the band
   * along the edge. The band is half the side perpendicular to the edge, or a third when an
   * adjacent edge has contacts too. Every contact label on the block shares the narrowest box
   * and keeps the font style already set on {@code g}. The center label keeps the rectangle
   * those bands leave. With no contacts the center label fills the whole rectangle. A null
   * contact or an empty label draws no text.
   */
  static void block(
      Graphics g, int left, int top, int width, int height, String label, Contact... contacts) {
    if (width <= 0 || height <= 0) return;
    g.drawRect(left, top, width, height);
    if (!(g instanceof Graphics2D g2)) return;
    final var pins = contacts == null ? new Contact[0] : contacts;
    final var north = along(pins, left, top, width, height, Direction.NORTH, true);
    final var south = along(pins, left, top, width, height, Direction.SOUTH, true);
    final var west = along(pins, left, top, width, height, Direction.WEST, false);
    final var east = along(pins, left, top, width, height, Direction.EAST, false);
    final var crossed =
        (north.length > 0 || south.length > 0) && (west.length > 0 || east.length > 0);
    final var bandY = crossed ? height / 3 : height / 2;
    final var bandX = crossed ? width / 3 : width / 2;
    if (label != null && !label.isEmpty()) {
      paintCenter(g2, label, left, top, width, height, bandX, bandY, north, south, west, east);
    }
    final var slots = new ArrayList<ContactSlot>();
    addSlots(slots, north, true, left, left + width, top, bandY);
    addSlots(slots, south, true, left, left + width, top + height - bandY, bandY);
    addSlots(slots, west, false, top, top + height, left, bandX);
    addSlots(slots, east, false, top, top + height, left + width - bandX, bandX);
    var side = Integer.MAX_VALUE;
    for (final var slot : slots) side = Math.min(side, Math.min(slot.w(), slot.h()));
    if (side < 2) return;
    final var style = g2.getFont().getStyle();
    for (final var slot : slots) {
      paintFitted(
          g2,
          slot.label(),
          slot.x() + (slot.w() - side) / 2,
          slot.y() + (slot.h() - side) / 2,
          side,
          side,
          style);
    }
  }

  /** One contact's cell before the shared size is applied. {@code (x, y)} is the cell's top-left. */
  private record ContactSlot(int x, int y, int w, int h, String label) {}

  /**
   * Center label in the rectangle the contact bands leave. No labeled contact leaves the whole
   * rectangle, which is how {@link #block(Graphics, int, int, int, int, String)} paints.
   */
  private static void paintCenter(
      Graphics2D g,
      String label,
      int left,
      int top,
      int width,
      int height,
      int bandX,
      int bandY,
      Contact[] north,
      Contact[] south,
      Contact[] west,
      Contact[] east) {
    final var bandTop = north.length > 0 ? bandY : 0;
    final var bandBottom = south.length > 0 ? bandY : 0;
    final var bandLeft = west.length > 0 ? bandX : 0;
    final var bandRight = east.length > 0 ? bandX : 0;
    paintQualifier(
        g,
        label,
        left + bandLeft,
        top + bandTop,
        width - bandLeft - bandRight,
        height - bandTop - bandBottom);
  }

  /** Cells along one edge. Each cell is centered on its contact and stays inside the band. */
  private static void addSlots(
      ArrayList<ContactSlot> slots,
      Contact[] pins,
      boolean horizontal,
      int origin,
      int limit,
      int band,
      int bandExtent) {
    if (bandExtent < 2) return;
    for (var i = 0; i < pins.length; i++) {
      final var pin = pins[i];
      final var at = horizontal ? pin.x() : pin.y();
      final var previous =
          i == 0 ? at - origin : gap(at, horizontal ? pins[i - 1].x() : pins[i - 1].y());
      final var next =
          i == pins.length - 1
              ? limit - at
              : gap(horizontal ? pins[i + 1].x() : pins[i + 1].y(), at);
      final var half = Math.min(Math.max(previous, 0), Math.max(next, 0));
      if (half < 1) continue;
      if (horizontal) slots.add(new ContactSlot(at - half, band, half * 2, bandExtent, pin.label()));
      else slots.add(new ContactSlot(band, at - half, bandExtent, half * 2, pin.label()));
    }
  }

  private static int gap(int farther, int nearer) {
    return (farther - nearer) / 2;
  }

  private static boolean labeled(Contact contact) {
    return contact != null && contact.label() != null && !contact.label().isEmpty();
  }

  /** Contacts on {@code edge}, ordered along it. The returned array is a copy. */
  private static Contact[] along(
      Contact[] contacts,
      int left,
      int top,
      int width,
      int height,
      Direction edge,
      boolean horizontal) {
    var count = 0;
    for (final var contact : contacts) {
      if (labeled(contact) && contactEdge(left, top, width, height, contact) == edge) count++;
    }
    final var pins = new Contact[count];
    var index = 0;
    for (final var contact : contacts) {
      if (labeled(contact) && contactEdge(left, top, width, height, contact) == edge) {
        pins[index++] = contact;
      }
    }
    Arrays.sort(
        pins, (a, b) -> Integer.compare(horizontal ? a.x() : a.y(), horizontal ? b.x() : b.y()));
    return pins;
  }

  /**
   * Nearest edge of the rectangle. A corner, where both distances are equal, belongs to the
   * horizontal edge.
   */
  private static Direction contactEdge(int left, int top, int width, int height, Contact contact) {
    final var dx = Math.min(Math.abs(contact.x() - left), Math.abs(contact.x() - (left + width)));
    final var dy = Math.min(Math.abs(contact.y() - top), Math.abs(contact.y() - (top + height)));
    if (dy <= dx) {
      return Math.abs(contact.y() - top) <= Math.abs(contact.y() - (top + height))
          ? Direction.NORTH
          : Direction.SOUTH;
    }
    return Math.abs(contact.x() - left) <= Math.abs(contact.x() - (left + width))
        ? Direction.WEST
        : Direction.EAST;
  }

  /**
   * Multiplexer trapezoid. {@code (left, top)} is the top-left of the bounding box, as with
   * {@link #block}. The wide side is the data inputs. The short side faces {@code output}.
   *
   * <p>{@code inputs} is the data-input count and {@code selects} is the control-line count. The
   * short side is inset by the fraction the narrow placeable multiplexer uses on its 20px body:
   * {@code 7/20} of the depth for two inputs and one control line, and {@code 10/20} otherwise.
   * The depth is {@code height} when the output is north or south, and {@code width} otherwise.
   * The inset is at least 1 unless that would close the short side. No label is drawn.
   */
  static void mux(
      Graphics g,
      int left,
      int top,
      int width,
      int height,
      int inputs,
      int selects,
      Direction output) {
    if (width <= 0 || height <= 0 || output == null || inputs <= 0 || selects <= 0) return;
    final var vertical = output == Direction.NORTH || output == Direction.SOUTH;
    final var depth = vertical ? height : width;
    final var span = vertical ? width : height;
    final var lean = muxLean(depth, span, inputs, selects);
    final var x0 = left;
    final var y0 = top;
    final var x1 = left + width;
    final var y1 = top + height;
    final var xp = new int[] {x0, x1, x1, x0};
    final var yp = new int[] {y0, y0, y1, y1};
    if (output == Direction.WEST) {
      yp[0] += lean;
      yp[3] -= lean;
    } else if (output == Direction.NORTH) {
      xp[0] += lean;
      xp[1] -= lean;
    } else if (output == Direction.SOUTH) {
      xp[2] -= lean;
      xp[3] += lean;
    } else {
      yp[1] += lean;
      yp[2] -= lean;
    }
    g.drawPolygon(xp, yp, 4);
  }

  /**
   * Inset of the multiplexer output edge. {@code depth} is the body along the output and {@code
   * span} is the input side. The reference insets, 7 and 10, belong to the 20px narrow body.
   */
  private static int muxLean(int depth, int span, int inputs, int selects) {
    final var reference = (inputs <= 2 && selects <= 1) ? 7 : 10;
    var lean = Math.max(1, reference * depth / 20);
    final var room = (span - 1) / 2;
    if (lean > room) lean = Math.max(0, room);
    return lean;
  }

  /**
   * IEC dynamic (edge-triggered) input. {@code (x, y)} is the middle of a block edge, and {@code
   * into} points from that edge into the block. The triangle sits on the edge. Only the clock
   * wire ends on this point.
   */
  static void dynamicInput(Graphics g, int x, int y, Direction into) {
    inOutputFrame(g, x, y, into, () -> paintDynamicInput((Graphics2D) g));
  }

  /**
   * Pulse shelf drawn inside a monostable. The low shelves sit on {@code baseline}; the high
   * shelf is {@code top}.
   */
  static void pulse(Graphics g, int left, int rise, int fall, int right, int baseline, int top) {
    wire(g, left, baseline, rise, baseline, rise, top, fall, top, fall, baseline, right, baseline);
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
    g.drawPolygon(new int[] {0, 3, 0}, new int[] {-2, 0, 2}, 3);
  }

  /**
   * Centers the painted ink of the qualifier in the rectangle, horizontally and vertically. Font
   * metrics include empty space above a digit, so the size comes from the glyph outline instead.
   */
  private static void paintQualifier(
      Graphics2D g, String label, int left, int top, int boxWidth, int boxHeight) {
    paintFitted(g, label, left, top, boxWidth, boxHeight, Font.PLAIN);
  }

  /**
   * Same centering as {@link #paintQualifier}. {@code style} is the font style, so a contact
   * label can keep the bold face the package already set.
   */
  private static void paintFitted(
      Graphics2D g, String label, int left, int top, int boxWidth, int boxHeight, int style) {
    if (boxWidth < 2 || boxHeight < 2 || label == null || label.isEmpty()) return;
    final var pad = Math.min(1, Math.min(boxWidth, boxHeight) / 4);
    final var maxWidth = Math.max(1, boxWidth - pad * 2);
    final var maxHeight = Math.max(1, boxHeight - pad * 2);
    var size = Math.min(boxWidth, boxHeight) * 0.72f + 2f;
    var font = g.getFont().deriveFont(style, Math.max(size, 1f));
    var ink = visualBounds(font, label);
    while ((ink.getWidth() > maxWidth || ink.getHeight() > maxHeight) && size > MIN_QUALIFIER_SIZE) {
      size *= 0.85f;
      font = g.getFont().deriveFont(style, Math.max(size, 1f));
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

  /** Applies the same translation and rotation as {@link #inOutputFrame}. */
  private static int[] toScreen(int outX, int outY, Direction output, int localX, int localY) {
    final var xform = new AffineTransform();
    xform.translate(outX, outY);
    if (output != Direction.EAST) xform.rotate(-output.toRadians());
    final var point = new Point2D.Double(localX, localY);
    xform.transform(point, point);
    return new int[] {(int) Math.round(point.getX()), (int) Math.round(point.getY())};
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
