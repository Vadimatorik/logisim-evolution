/*
 * Logisim-evolution - digital logic design tool and simulator
 * Copyright by the Logisim-evolution developers
 *
 * https://github.com/logisim-evolution/
 *
 * This is free software released under GNU GPLv3 license
 */

package com.cburch.logisim.std.ttl;

import com.cburch.logisim.data.Value;
import com.cburch.logisim.instance.Instance;
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.instance.InstanceState;
import com.cburch.logisim.std.plexers.PlexersLibrary;
import java.awt.Color;
import java.awt.Graphics;
import java.util.Map;

public class Ttl7447 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "7447";

  public static final int PORT_INDEX_B = 0;
  public static final int PORT_INDEX_C = 1;
  public static final int PORT_INDEX_LT = 2;
  public static final int PORT_INDEX_BI_RBO = 3;
  public static final int PORT_INDEX_RBI = 4;
  public static final int PORT_INDEX_D = 5;
  public static final int PORT_INDEX_A = 6;
  public static final int PORT_INDEX_QE = 7;
  public static final int PORT_INDEX_QD = 8;
  public static final int PORT_INDEX_QC = 9;
  public static final int PORT_INDEX_QB = 10;
  public static final int PORT_INDEX_QA = 11;
  public static final int PORT_INDEX_QG = 12;
  public static final int PORT_INDEX_QF = 13;

  public Ttl7447() {
    super(
        _ID,
        (byte) 16,
        new byte[] {9, 10, 11, 12, 13, 14, 15}, // Inputs
        new byte[] {}, // Unused
        new byte[] {4}, // Input/Output
        new String[] {"B", "C", "LT", "BI/RBO", "RBI", "D", "A", "e", "d", "c", "b", "a", "g", "f"},
        new Ttl7447HdlGenerator());
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    final var g = painter.getGraphics();
    super.paintBase(painter, false, false);
    g.setColor(Color.BLACK);
    drawStructure(g, x, y, height);
  }

  /**
   * Logic diagram of the '46A, '47A and 'LS47. Seven independent AND-OR-INVERT gates decode the
   * same BCD rails A, B, C and D into segments f, g, a, b, c, d and e. Each output is active low:
   * the wire stops on the far side of the bubble and runs straight to the pin. LT, RBI and BI/RBO
   * meet a separate blanking gate and do not tie the segment gates together.
   */
  private static void drawStructure(Graphics g, int x, int y, int height) {
    final int pinTop = y + PIN_HEIGHT;
    final int pinBot = y + height - PIN_HEIGHT;
    // One block-height below the pins, so the stub to each bubble stays visible.
    final int gateTop = y + 15;
    final int gateBottom = y + 25;
    // Lowest rail stays put. The other three move toward it at half the old pitch.
    final int yA = y + 30;
    final int yB = y + 33;
    final int yC = y + 36;
    final int yD = y + 39;
    final int[] segmentX = {30, 50, 70, 90, 110, 130, 150};
    final String[] segment = {"f", "g", "a", "b", "c", "d", "e"};

    for (var i = 0; i < segmentX.length; i++) {
      final int p = x + segmentX[i];
      IecDiagram.block(g, p - 8, gateTop, 16, 10, segment[i]);
      IecDiagram.bubble(g, p, gateTop - IecDiagram.MARK / 2);
      IecDiagram.wire(g, p, pinTop, p, gateTop - IecDiagram.MARK);
    }

    IecDiagram.wire(g, x + 24, yA, x + 144, yA);
    IecDiagram.wire(g, x + 10, yB, x + 148, yB);
    IecDiagram.wire(g, x + 30, yC, x + 152, yC);
    IecDiagram.wire(g, x + 36, yD, x + 156, yD);
    for (final int segmentPin : segmentX) {
      final int p = x + segmentPin;
      IecDiagram.wire(g, p - 6, gateBottom, p - 6, segmentPin - 6 == 124 ? y + 46 : yA);
      IecDiagram.wire(g, p - 2, gateBottom, p - 2, yB);
      IecDiagram.wire(g, p + 2, gateBottom, p + 2, yC);
      IecDiagram.wire(g, p + 6, gateBottom, p + 6, yD);
    }

    IecDiagram.wire(g, x + 10, pinBot, x + 10, yB);
    IecDiagram.wire(g, x + 30, pinBot, x + 30, yC);
    IecDiagram.wire(g, x + 110, pinBot, x + 110, yD);
    IecDiagram.wire(g, x + 130, pinBot, x + 130, y + 46);
    IecDiagram.wire(g, x + 124, y + 46, x + 130, y + 46);

    // Blanking gate between the BI and RBI pins. It does not feed the segment gates.
    // Raised off the package floor. Bubbles sit half a diameter into the outline.
    final int biLeft = x + 74;
    final int biTop = y + 40;
    final int biRight = biLeft + 10;
    IecDiagram.block(g, biLeft, biTop, 10, 10, "BI");
    final int biUpper = biTop + 2;
    final int biLower = biTop + 8;
    final int biMid = biTop + 5;
    IecDiagram.bubble(g, biLeft - IecDiagram.MARK / 2, biUpper);
    IecDiagram.bubble(g, biLeft - IecDiagram.MARK / 2, biLower);
    IecDiagram.bubble(g, biRight + IecDiagram.MARK / 2, biMid);
    IecDiagram.wire(g, x + 50, pinBot, x + 50, biUpper, biLeft - IecDiagram.MARK, biUpper);
    IecDiagram.wire(g, x + 70, pinBot, x + 70, biLower, biLeft - IecDiagram.MARK, biLower);
    IecDiagram.wire(g, x + 90, pinBot, x + 90, biMid, biRight + IecDiagram.MARK, biMid);

    for (final int px : new int[] {44, 64, 84, 104, 124}) {
      IecDiagram.node(g, x + px, yA);
    }
    for (final int px : new int[] {28, 48, 68, 88, 108, 128}) {
      IecDiagram.node(g, x + px, yB);
    }
    for (final int px : new int[] {32, 52, 72, 92, 112, 132}) {
      IecDiagram.node(g, x + px, yC);
    }
    for (final int px : new int[] {56, 76, 96, 110, 116, 136}) {
      IecDiagram.node(g, x + px, yD);
    }
  }

  @Override
  protected void configureNewInstance(Instance instance) {
    super.configureNewInstance(instance);
    instance.getComponent().setPullPorts(Map.of(PORT_INDEX_BI_RBO, Value.TRUE));
  }

  @Override
  public void propagateTtl(InstanceState state) {
    var inputValue = DisplayDecoder.getdecval(state, false, 0, PORT_INDEX_A, PORT_INDEX_B, PORT_INDEX_C, PORT_INDEX_D);
    final var blankZero = state.getPortValue(PORT_INDEX_RBI) == Value.FALSE && inputValue == 0;
    DisplayDecoder.computeDisplayDecoderOutputs(
        state,
        inputValue,
        PORT_INDEX_QA,
        PORT_INDEX_QB,
        PORT_INDEX_QC,
        PORT_INDEX_QD,
        PORT_INDEX_QE,
        PORT_INDEX_QF,
        PORT_INDEX_QG,
        PORT_INDEX_LT,
        PORT_INDEX_BI_RBO,
        PORT_INDEX_RBI);
    final var value = (blankZero && state.getPortValue(PORT_INDEX_LT) != Value.FALSE) ? Value.FALSE : Value.UNKNOWN;
    state.setPort(PORT_INDEX_BI_RBO, value, PlexersLibrary.DELAY);
  }
}
