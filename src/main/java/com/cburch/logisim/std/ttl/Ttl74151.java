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

import java.awt.Graphics2D;

/**
 * TTL 74x151: 8-line to 1-line data selector
 * Model based on <a href="https://www.ti.com/lit/ds/symlink/sn74ls151.pdf">74LS151 datasheet</a>.
 */
public class Ttl74151 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files.
   * Do NOT change as it will prevent project files from loading.
   * Identifier value MUST be unique string among all tools.
   */
  public static final String _ID = "74151";

  public static final int DELAY = 1;

  // IC pin indices as specified in the datasheet

  // Inputs
  public static final byte A = 11;
  public static final byte B = 10;
  public static final byte C = 9;

  public static final byte G = 7;

  public static final byte D0 = 4;
  public static final byte D1 = 3;
  public static final byte D2 = 2;
  public static final byte D3 = 1;
  public static final byte D4 = 15;
  public static final byte D5 = 14;
  public static final byte D6 = 13;
  public static final byte D7 = 12;

  // Outputs
  public static final byte Y = 5;
  public static final byte W = 6;

  // Power supply
  public static final byte GND = 8;
  public static final byte VCC = 16;

  private static final byte[] INPUTS = new byte[] { D0, D1, D2, D3, D4, D5, D6, D7 };

  public Ttl74151() {
    super(
            _ID,
            (byte) 16,
            new byte[] {
              Y, W
            },
            new String[] {
              "D3", "D2", "D1", "D0", "Y", "W", "nG",
              "C", "B", "A", "D7", "D6", "D5", "D4"
            },
            null);
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    super.paintBase(painter, false, false);

    final var g = (Graphics2D) painter.getGraphics();
    final var pinTop = y + PIN_HEIGHT;
    final var pinBot = y + height - PIN_HEIGHT;

    // Narrower than the old 90×15 block and lifted off the bottom pins, so the leads
    // clear columns 1, 10 and 12 and the inverted output can stub away from the wall.
    final var bodyLeft = x + 42;
    final var bodyTop = y + 27;
    final var bodyWidth = 76;
    final var bodyHeight = 13;
    final var bodyRight = bodyLeft + bodyWidth;
    final var bodyBottom = bodyTop + bodyHeight;
    // Same inset mux() uses for eight inputs: 10/20 of the depth.
    final var lean = 10 * bodyHeight / 20;
    final var inX = new int[8];
    for (var i = 0; i < inX.length; i++) inX[i] = x + 48 + i * 8;

    // Tracks step by 2. A horizontal stays above every stub it crosses.
    // D7..D4 drop from the top pins, D3 and D2 rise from the bottom.
    lead(g, x + 90, pinTop, y + 10, inX[7], bodyTop);
    lead(g, x + 70, pinTop, y + 12, inX[6], bodyTop);
    lead(g, x + 50, pinTop, y + 14, inX[5], bodyTop);
    lead(g, x + 30, pinTop, y + 16, inX[4], bodyTop);
    lead(g, x + 10, pinBot, y + 18, inX[3], bodyTop);
    lead(g, x + 30, pinBot, y + 20, inX[2], bodyTop);

    // D1 is the outer lane, D0 the inner one. The outer lead turns lower, so it
    // passes under the inner lane instead of landing on it.
    final var lane1 = x + 34;
    final var lane0 = x + 38;
    IecDiagram.wire(
        g, x + 50, pinBot, x + 50, y + 50, lane1, y + 50, lane1, y + 22, inX[1], y + 22, inX[1], bodyTop);
    IecDiagram.wire(
        g, x + 70, pinBot, x + 70, y + 48, lane0, y + 48, lane0, y + 24, inX[0], y + 24, inX[0], bodyTop);

    final var busY = y + 11;
    IecDiagram.bus(g, x + 112, busY, x + 148, busY);
    IecDiagram.wire(g, x + 110, pinTop, x + 110, y + 9, x + 112, busY);
    IecDiagram.wire(g, x + 130, pinTop, x + 130, y + 9, x + 132, busY);
    IecDiagram.wire(g, x + 150, pinTop, x + 150, y + 9, x + 148, busY);

    IecDiagram.mux(g, bodyLeft, bodyTop, bodyWidth, bodyHeight, 8, 3, Direction.SOUTH);

    final var row = bodyTop + 6;
    for (var i = 0; i < inX.length; i++) drawCentered(g, Integer.toString(i), inX[i], row);
    final var select = drawInsideRight(g, "S", bodyRight, bodyTop, lean, bodyHeight, row);
    final var enable = drawInsideRight(g, "E", bodyRight, bodyTop, lean, bodyHeight, bodyBottom - 1);

    // After the outline, so the branch crosses the slant. One pixel into the glyph, so the
    // thick stroke meets S instead of stopping on the empty side of the letter.
    IecDiagram.bus(g, x + 134, busY, x + 134, select[1], select[0] - 1, select[1]);

    final var stubY = y + 45;
    final var trueX = x + 80;
    IecDiagram.wire(g, trueX, bodyBottom, trueX, stubY, x + 90, stubY, x + 90, pinBot);

    // Inverted output. The bubble is the usual mark; the stub turns aside and only then drops to pin 6.
    final var invertX = x + 98;
    IecDiagram.bubble(g, invertX, bodyBottom + IecDiagram.MARK / 2);
    IecDiagram.wire(
        g, invertX, bodyBottom + IecDiagram.MARK, invertX, stubY, x + 110, stubY, x + 110, pinBot);

    // Active-low enable, pin 7. The bubble sits outside the slant, on the wire into E.
    final var enableEdge = rightSlant(bodyRight, bodyTop, lean, bodyHeight, enable[1]);
    IecDiagram.bubble(g, enableEdge + IecDiagram.MARK / 2, enable[1]);
    IecDiagram.wire(g, x + 130, pinBot, x + 130, enable[1], enableEdge + IecDiagram.MARK, enable[1]);
  }

  /** Pin to a horizontal track, then into the top of the multiplexer. */
  private static void lead(Graphics2D g, int pinX, int pinY, int trackY, int inputX, int bodyTop) {
    IecDiagram.wire(g, pinX, pinY, pinX, trackY, inputX, trackY, inputX, bodyTop);
  }

  /** X of the right slant at {@code py}. {@code edge} is the top-right corner. */
  private static int rightSlant(int edge, int top, int lean, int height, int py) {
    return edge - lean * (py - top) / height;
  }

  /** Centers the glyph on {@code centerX}. */
  private static void drawCentered(Graphics2D g, String label, int centerX, int baseline) {
    final var ink = g.getFont().createGlyphVector(g.getFontRenderContext(), label).getVisualBounds();
    g.drawString(label, (int) Math.round(centerX - ink.getX() - ink.getWidth() / 2.0), baseline);
  }

  /**
   * Draws {@code label} just inside the right slant.
   *
   * @return the visual right edge and the vertical center, where a lead into the label stops
   */
  private static int[] drawInsideRight(
      Graphics2D g, String label, int edge, int top, int lean, int height, int baseline) {
    final var ink = g.getFont().createGlyphVector(g.getFontRenderContext(), label).getVisualBounds();
    final var glyphTop = baseline + (int) Math.floor(ink.getY());
    final var limit =
        Math.min(rightSlant(edge, top, lean, height, glyphTop), rightSlant(edge, top, lean, height, baseline));
    final var drawX = (int) Math.floor(limit - 1 - ink.getX() - ink.getWidth());
    g.drawString(label, drawX, baseline);
    final var right = (int) Math.round(drawX + ink.getX() + ink.getWidth());
    final var midY = baseline + (int) Math.round(ink.getY() + ink.getHeight() / 2.0);
    return new int[] {right, midY};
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
      var inputs = new boolean[INPUTS.length];

      for (var i = 0; i < inputs.length; i++) {
        inputs[i] = getPort(INPUTS[i]);
      }

      final int select = (getPort(C) ? 4 : 0) + (getPort(B) ? 2 : 0) + (getPort(A) ? 1 : 0);

      setPort(Y, !getPort(G) &&  inputs[select]);
      setPort(W,  getPort(G) || !inputs[select]);
    }
  }

  @Override
  public void propagateTtl(InstanceState state) {
    new LogicScope(state).propagate();
  }
}
