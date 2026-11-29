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
import com.cburch.logisim.data.Value;
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.instance.InstanceState;

import java.awt.BasicStroke;
import java.awt.Graphics2D;

/**
 * TTL 74x153: Dual 4-line to 1-line data selector
 * Model based on <a href="https://www.ti.com/lit/ds/symlink/sn74ls153.pdf">74LS153 datasheet</a>.
 */
public class Ttl74153 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files.
   * Do NOT change as it will prevent project files from loading.
   * Identifier value MUST be unique string among all tools.
   */
  public static final String _ID = "74153";

  public static final int DELAY = 1;

  // IC pin indices as specified in the datasheet

  // Inputs
  public static final byte S0 = 14;
  public static final byte S1 = 2;

  public static final byte L1_En = 1;
  public static final byte L1_D0 = 6;
  public static final byte L1_D1 = 5;
  public static final byte L1_D2 = 4;
  public static final byte L1_D3 = 3;

  public static final byte L2_En = 15;
  public static final byte L2_D0 = 10;
  public static final byte L2_D1 = 11;
  public static final byte L2_D2 = 12;
  public static final byte L2_D3 = 13;

  // Outputs
  public static final byte L1_Y = 7;
  public static final byte L2_Y = 9;

  // Power supply
  public static final byte GND = 8;
  public static final byte VCC = 16;

  public Ttl74153() {
    super(
            _ID,
            (byte) 16,
            new byte[] {
              L1_Y, L2_Y
            },
            new String[] {
              "n1E", "S1", "1D3", "1D2", "1D1", "1D0", "1Y",
              "2Y", "2D0", "2D1", "2D2", "2D3", "S0", "n2E"
            },
            80,
            null);
  }

  /**
   * One multiplexer trapezoid, its input numbers, and the S and E marks.
   *
   * @param x left of the bounding box
   * @param y bottom of the box when {@code direction} is north, top when it is south
   * @param top top edge of the package
   * @param bottom bottom edge of the package
   * @param direction output direction, north or south
   */
  private void drawMux(Graphics2D graphics, int x, int y, int top, int bottom, Direction direction) {
    final var g = (Graphics2D) graphics.create();
    final var metrics = g.getFontMetrics();
    final var bodyHeight = 18;
    final var lean = 10 * bodyHeight / 20;
    final var bodyTop = direction == Direction.NORTH ? y - bodyHeight : y;
    IecDiagram.mux(g, x, bodyTop, 80, bodyHeight, 4, 2, direction);

    final var ascent = metrics.getAscent();
    final var numberBaseline = direction == Direction.NORTH ? y - 1 : y + ascent - 1;

    for (var i = 0; i < 4; i++) {
      final var str = Integer.toString(3 - i);
      final var pinX = x + 10 + i * 20;
      if (direction == Direction.NORTH) {
        IecDiagram.wire(g, pinX, bottom - AbstractTtlGate.PIN_HEIGHT, pinX, y + 1);
      } else {
        IecDiagram.wire(g, pinX, top + AbstractTtlGate.PIN_HEIGHT, pinX, y - 1);
      }
      g.drawString(str, pinX - metrics.stringWidth(str) / 2, numberBaseline);
    }

    // S shares the input-number row and stays just inside the slant, left of input 3.
    g.drawString(
        "S", labelX(g, "S", x, y, lean, bodyHeight, direction, numberBaseline), numberBaseline);
    if (direction == Direction.NORTH) {
      final var eBaseline = y - 14 + ascent / 2;
      g.drawString("E", labelX(g, "E", x, y, lean, bodyHeight, direction, eBaseline), eBaseline);
      openBubble(g, leftEdge(x, y, lean, bodyHeight, direction, y - 13), y - 13);
      IecDiagram.wire(g, x + 40, y - 19, x + 40, y - 22);
    } else {
      final var eBaseline = y + 8 + ascent;
      g.drawString("E", labelX(g, "E", x, y, lean, bodyHeight, direction, eBaseline), eBaseline);
      openBubble(g, leftEdge(x, y, lean, bodyHeight, direction, y + 13), y + 13);
      IecDiagram.wire(g, x + 40, y + 19, x + 40, y + 22);
    }
  }

  /** Diameter of an inverter circle. Wide enough that the stroke leaves a hollow center. */
  private static final int BUBBLE = 4;

  /** Open inverter circle outside the body. {@code edgeX} is the slant, and the circle sits to its left. */
  private static void openBubble(Graphics2D g, int edgeX, int y) {
    g.drawOval(edgeX - BUBBLE, y - BUBBLE / 2, BUBBLE, BUBBLE);
  }

  /** X of the left slant at {@code py}. {@code y} is the wide-side coordinate passed to {@link #drawMux}. */
  private static int leftEdge(int x, int y, int lean, int bodyHeight, Direction direction, int py) {
    if (direction == Direction.NORTH) return x + lean * (y - py) / bodyHeight;
    return x + lean * (py - y) / bodyHeight;
  }

  /**
   * Draw position whose painted glyph stays just inside the left slant. The slant is steeper toward
   * the output, so the limit is the glyph end on that side.
   */
  private static int labelX(
      Graphics2D g, String label, int x, int y, int lean, int bodyHeight, Direction direction, int baseline) {
    final var ink =
        g.getFont().createGlyphVector(g.getFontRenderContext(), label).getVisualBounds();
    final var top = baseline + (int) Math.floor(ink.getY());
    final var edge =
        Math.max(
            leftEdge(x, y, lean, bodyHeight, direction, top),
            leftEdge(x, y, lean, bodyHeight, direction, baseline));
    return (int) Math.ceil(edge - ink.getX());
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    super.paintBase(painter, false, false);

    final var g = (Graphics2D) painter.getGraphics();

    // Bus entries for S0, S1
    IecDiagram.wire(g, x + 30, y + height - AbstractTtlGate.PIN_HEIGHT, x + 30, y + 68, x + 33, y + 65);
    IecDiagram.wire(g, x + 50, y + AbstractTtlGate.PIN_HEIGHT, x + 50, y + 12, x + 53, y + 15);

    // The bus stops on the slant. A butt cap does not run into the body, and the trapezoids
    // painted next keep their outline in front of the joint.
    final var previous = g.getStroke();
    g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
    IecDiagram.wire(g, x + 33, y + 65, x + 33, y + 40, x + 53, y + 40, x + 53, y + 15);
    IecDiagram.wire(g, x + 33, y + height - 22, x + 43, y + height - 22);
    IecDiagram.wire(g, x + 53, y + 22, x + 62, y + 22);
    g.setStroke(previous);

    drawMux(g, x + 40, y + 65, y, y + height, Direction.NORTH);
    // Y1
    IecDiagram.wire(g, x + 80, y + height - 37, x + 130, y + height - 37, x + 130, y + height - AbstractTtlGate.PIN_HEIGHT);
    // E1 stops on the outer side of the inverter circle.
    IecDiagram.wire(g, x + 10, y + height - AbstractTtlGate.PIN_HEIGHT, x + 10, y + height - 28, x + 42, y + height - 28);

    drawMux(g, x + 60, y + 15, y, y + height, Direction.SOUTH);
    // Y2
    IecDiagram.wire(g, x + 100, y + 37, x + 150, y + 37, x + 150, y + AbstractTtlGate.PIN_HEIGHT);
    // E2
    IecDiagram.wire(g, x + 30, y + AbstractTtlGate.PIN_HEIGHT, x + 30, y + 28, x + 62, y + 28);
  }

  private record LogicScope(InstanceState state) {
    /**
     * IC pin indices are datasheet based (1-indexed), but ports are 0-indexed
     *
     * @param dsPinNr datasheet pin number
     * @return port number
     */
    private byte pinNrToPortNr(byte dsPinNr) {
      return (byte) ((dsPinNr <= GND) ? dsPinNr - 1 : dsPinNr - 2);
    }

    /**
     * Gets the current state of the specified pin
     *
     * @param dsPinNr datasheet pin number
     * @return true if the specified pin has a logic high level
     */
    private boolean getPort(byte dsPinNr) {
      return state.getPortValue(pinNrToPortNr(dsPinNr)) == Value.TRUE;
    }

    /**
     * Sets the specified pin to the specified level
     *
     * @param dsPinNr datasheet pin number
     * @param b       the logic level for the pin
     */
    private void setPort(byte dsPinNr, boolean b) {
      state.setPort(pinNrToPortNr(dsPinNr), b ? Value.TRUE : Value.FALSE, DELAY);
    }

    public void propagate() {
      final boolean[] data1 = {getPort(L1_D0), getPort(L1_D1), getPort(L1_D2), getPort(L1_D3)};
      final boolean[] data2 = {getPort(L2_D0), getPort(L2_D1), getPort(L2_D2), getPort(L2_D3)};
      final int select = (getPort(S1) ? 2 : 0) + (getPort(S0) ? 1 : 0);

      setPort(L1_Y, !getPort(L1_En) && data1[select]);
      setPort(L2_Y, !getPort(L2_En) && data2[select]);
    }
  }

  @Override
  public void propagateTtl(InstanceState state) {
    new LogicScope(state).propagate();
  }
}
