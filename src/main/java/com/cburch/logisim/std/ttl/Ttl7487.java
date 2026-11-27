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
import java.awt.Graphics;

/*
 * Class simulates a TTL7487 IC
 * It takes a 4 bit input (A1-A4) and performs one of the following oppertations based on inputs B and c to produce outputs Y1-Y4
 *   B=0, C=0 output complement of A
 *   B=0, C=1 output A unchanged
 *   B=1, C=0 output all High
 *   B=1, C=1 output all Low
 * Likely use is before an adder to give control for addition/subtraction along with increment/decrement/transparent in conjunction with the adder's carry in bit
 * Datasheet: https://archive.org/details/bitsavers_tidataBookVol2_45945352/page/n404/mode/1up?view=theater
 * Alternative source (page 3-354, pdf page 405): http://bitsavers.org/components/ti/_dataBooks/1985_TI_The_TTL_Data_Book_Vol_2.pdf
 */
public class Ttl7487 extends AbstractTtlGate {

  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "7487";

  // input data (port number)
  public static final byte A1 = 1;
  public static final byte A2 = 3;
  public static final byte A3 = 7;
  public static final byte A4 = 9;
  // input control (port number)
  public static final byte B = 5;
  public static final byte C = 0;

  // output (port number)
  public static final byte Y1 = 2;
  public static final byte Y2 = 4;
  public static final byte Y3 = 6;
  public static final byte Y4 = 8;

  // No Connect (datasheet pins)
  public static final byte NC1 = 4;
  public static final byte NC2 = 11;

  public static final byte DELAY = 1;

  public Ttl7487() {
    super(
        _ID,
        (byte) 14,
        new byte[] {3, 6, 9, 12},
        new byte[] {NC1, NC2},
        new String[] {"C", "A1", "Y1", "A2", "Y2", "B", "Y3", "A3", "Y4", "A4"},
        null);
  }

  /**
   * TI logic diagram: B and C each go through one inverter. Every channel NANDs its A input with
   * inverted B, inverts inverted C again, and XORs those two results onto Y.
   */
  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    final var g = painter.getGraphics();
    super.paintBase(painter, false, false);
    drawSchematic(g, x, y);
  }

  /**
   * Two rows of channels. Shared inverters on pins 1 and 8 feed every channel: /B into the NAND,
   * /C into the second inverter. Each NAND output and that inverter meet in an XOR.
   */
  private static void drawSchematic(Graphics g, int x, int y) {
    // NAND and the following inverter are the same 10×8 rectangle. Both channels sit low enough
    // that each output meets the XOR on its left face, clear of the corners.
    drawNand(g, x, y, 36, 10, 10, 8);
    drawNot(g, x, y, 36, 20, 10, 8);
    drawXor(g, x, y, 56, 12, 10, 16);
    drawNand(g, x, y, 36, 34, 10, 8);
    drawNot(g, x, y, 36, 43, 10, 8);
    drawXor(g, x, y, 56, 36, 10, 14);
    drawNand(g, x, y, 92, 10, 10, 8);
    drawNot(g, x, y, 92, 20, 10, 8);
    drawXor(g, x, y, 108, 12, 10, 16);
    drawNand(g, x, y, 92, 34, 10, 8);
    drawNot(g, x, y, 92, 43, 10, 8);
    drawXor(g, x, y, 108, 36, 10, 14);
    drawNotDown(g, x, y, 126, 11, 8, 10);
    drawNotUp(g, x, y, 6, 39, 8, 10);

    wire(g, x, y, 30, 7, 30, 12, 36, 12);
    wire(g, x, y, 90, 7, 90, 12, 92, 12);
    wire(g, x, y, 30, 53, 30, 36, 36, 36);
    wire(g, x, y, 90, 53, 90, 36, 92, 36);
    wire(g, x, y, 66, 20, 68, 20, 68, 8, 50, 8, 50, 7);
    wire(g, x, y, 66, 43, 68, 43, 68, 52, 50, 52, 50, 53);
    wire(g, x, y, 118, 20, 120, 20, 120, 8, 110, 8, 110, 7);
    wire(g, x, y, 118, 43, 120, 43, 120, 52, 110, 52, 110, 53);
    wire(g, x, y, 48, 14, 56, 14);
    wire(g, x, y, 48, 24, 56, 24);
    wire(g, x, y, 48, 38, 56, 38);
    wire(g, x, y, 48, 47, 56, 47);
    wire(g, x, y, 104, 14, 108, 14);
    wire(g, x, y, 104, 24, 108, 24);
    wire(g, x, y, 104, 38, 108, 38);
    wire(g, x, y, 104, 47, 108, 47);
    wire(g, x, y, 130, 7, 130, 11);
    // /B from pin 8. The two distribution lines are a pitch of 3 apart.
    wire(g, x, y, 130, 22, 130, 30, 24, 30);
    wire(g, x, y, 24, 16, 24, 40);
    wire(g, x, y, 24, 16, 36, 16);
    wire(g, x, y, 24, 40, 36, 40);
    wire(g, x, y, 84, 16, 84, 40);
    wire(g, x, y, 84, 16, 92, 16);
    wire(g, x, y, 84, 40, 92, 40);
    wire(g, x, y, 10, 53, 10, 49);
    // /C from pin 1, one step below /B.
    wire(g, x, y, 10, 38, 10, 33, 78, 33);
    wire(g, x, y, 20, 24, 36, 24);
    wire(g, x, y, 20, 47, 36, 47);
    wire(g, x, y, 20, 24, 20, 47);
    wire(g, x, y, 78, 24, 78, 47);
    wire(g, x, y, 78, 24, 92, 24);
    wire(g, x, y, 78, 47, 92, 47);

    join(g, x, y, 24, 30);
    join(g, x, y, 84, 30);
    join(g, x, y, 20, 33);
    join(g, x, y, 78, 33);
  }

  private static void drawNand(Graphics g, int x, int y, int left, int top, int width, int height) {
    final var midY = y + top + height / 2;
    final var face = x + left + width;
    IecDiagram.and(g, face + IecDiagram.MARK / 2, midY, width + IecDiagram.MARK / 2, height, Direction.EAST, true);
  }

  /** Same rectangle as {@link #drawNand}: the bubble sits outside the given width. */
  private static void drawNot(Graphics g, int x, int y, int left, int top, int width, int height) {
    final var midY = y + top + height / 2;
    final var face = x + left + width;
    IecDiagram.inverter(
        g, face + IecDiagram.MARK / 2, midY, width + IecDiagram.MARK / 2, height, Direction.EAST);
  }

  /** Inverter on a bottom pin: output and bubble point up. */
  private static void drawNotUp(Graphics g, int x, int y, int left, int top, int width, int height) {
    final var midX = x + left + width / 2;
    IecDiagram.inverter(g, midX, y + top, height, width, Direction.NORTH);
  }

  /** Inverter under a top pin: output and bubble point down. */
  private static void drawNotDown(Graphics g, int x, int y, int left, int top, int width, int height) {
    final var midX = x + left + width / 2;
    IecDiagram.inverter(g, midX, y + top + height, height, width, Direction.SOUTH);
  }

  /** XOR. The output point is the right edge of the old box. */
  private static void drawXor(Graphics g, int x, int y, int left, int top, int width, int height) {
    final var midY = y + top + height / 2;
    IecDiagram.xor(g, x + left + width, midY, width, height, Direction.EAST, false);
  }

  private static void wire(Graphics g, int x, int y, int... pts) {
    final var points = new int[pts.length];
    for (var i = 0; i < pts.length; i += 2) {
      points[i] = x + pts[i];
      points[i + 1] = y + pts[i + 1];
    }
    IecDiagram.wire(g, points);
  }

  private static void join(Graphics g, int x, int y, int px, int py) {
    IecDiagram.node(g, x + px, y + py);
  }

  @Override
  public void propagateTtl(InstanceState state) {
    if (state.getPortValue(B) == Value.TRUE) {
      // High or low output
      state.setPort(Y1, state.getPortValue(C).not(), DELAY);
      state.setPort(Y2, state.getPortValue(C).not(), DELAY);
      state.setPort(Y3, state.getPortValue(C).not(), DELAY);
      state.setPort(Y4, state.getPortValue(C).not(), DELAY);
    } else if (state.getPortValue(B) == Value.FALSE) {
      if (state.getPortValue(C) == Value.TRUE) {
        // not inverted
        state.setPort(Y1, state.getPortValue(A1), DELAY);
        state.setPort(Y2, state.getPortValue(A2), DELAY);
        state.setPort(Y3, state.getPortValue(A3), DELAY);
        state.setPort(Y4, state.getPortValue(A4), DELAY);
      } else if (state.getPortValue(C) == Value.FALSE) {
        // inverted
        state.setPort(Y1, state.getPortValue(A1).not(), DELAY);
        state.setPort(Y2, state.getPortValue(A2).not(), DELAY);
        state.setPort(Y3, state.getPortValue(A3).not(), DELAY);
        state.setPort(Y4, state.getPortValue(A4).not(), DELAY);
      } else {
        state.setPort(Y1, Value.ERROR, DELAY);
        state.setPort(Y2, Value.ERROR, DELAY);
        state.setPort(Y3, Value.ERROR, DELAY);
        state.setPort(Y4, Value.ERROR, DELAY);
      }
    } else {
      state.setPort(Y1, Value.ERROR, DELAY);
      state.setPort(Y2, Value.ERROR, DELAY);
      state.setPort(Y3, Value.ERROR, DELAY);
      state.setPort(Y4, Value.ERROR, DELAY);
    }

  }
}
