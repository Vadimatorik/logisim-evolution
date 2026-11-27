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
import java.awt.Color;
import java.awt.Graphics;

/**
 * TTL 74x365: hex non-inverting buffer/line driver with three-state outputs.
 *
 * <p>Model based on the
 * <a href="https://assets.nexperia.com/documents/data-sheet/74HC_HCT365.pdf">Nexperia
 * 74HC365/74HCT365 datasheet</a>. {@code nOE1} and {@code nOE2} are active low and common to all
 * six buffers. While both are low, each output follows its data input. A high level on either
 * enable releases every output. The 74x367 is a different device: its two enables split the six
 * buffers into groups of four and two. High-impedance is represented as {@link Value#UNKNOWN}.
 * Nanosecond delays are not modeled.
 *
 * <p>An unknown or error value on either enable releases every output. While the device is
 * enabled, an unknown or error data input is copied to that channel only.
 */
public class Ttl74365 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "74365";

  public static final int DELAY = 1;

  // IC pin indices as specified in the datasheet.
  public static final byte OE1 = 1;
  public static final byte A1 = 2;
  public static final byte Y1 = 3;
  public static final byte A2 = 4;
  public static final byte Y2 = 5;
  public static final byte A3 = 6;
  public static final byte Y3 = 7;
  public static final byte GND = 8;
  public static final byte Y4 = 9;
  public static final byte A4 = 10;
  public static final byte Y5 = 11;
  public static final byte A5 = 12;
  public static final byte Y6 = 13;
  public static final byte A6 = 14;
  public static final byte OE2 = 15;
  public static final byte VCC = 16;

  private static final int AND_DEPTH = 16;
  private static final int AND_SPAN = 16;
  private static final int INPUT_OFFSET = 5;
  private static final int OUTPUT_STUB = 4;
  /** Catalog controlled-buffer triangle, shrunk to the 20px pin pitch. Depth 12, half-height 5. */
  private static final int TRIANGLE_DEPTH = 12;

  private static final int TRIANGLE_HALF = 5;

  /** Data inputs in channel order. */
  private static final byte[] INPUTS = {A1, A2, A3, A4, A5, A6};

  /** Data outputs in channel order. */
  private static final byte[] OUTPUTS = {Y1, Y2, Y3, Y4, Y5, Y6};

  private static final String[] PORT_NAMES = {
    "nOE1 Output enable 1 (active low)",
    "1A",
    "1Y",
    "2A",
    "2Y",
    "3A",
    "3Y",
    "4Y",
    "4A",
    "5Y",
    "5A",
    "6Y",
    "6A",
    "nOE2 Output enable 2 (active low)"
  };

  /** Creates a 74365 hex buffer/line driver with three-state outputs. */
  public Ttl74365() {
    super(_ID, (byte) 16, OUTPUTS, PORT_NAMES, new Ttl74365HdlGenerator());
  }

  /**
   * Converts a 1-based datasheet pin number to a 0-based Logisim port index.
   *
   * <p>Power pins are omitted from the port list.
   *
   * @param dsPinNr datasheet pin number
   * @return port number
   */
  static byte pinNrToPortNr(byte dsPinNr) {
    return (byte) ((dsPinNr <= GND) ? dsPinNr - 1 : dsPinNr - 2);
  }

  /**
   * Six non-inverting buffers. Both active-low enables enter one AND on its left face. The AND
   * output is the shared enable and meets the slant of each triangle that faces the rail.
   */
  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    final var g = painter.getGraphics();
    super.paintBase(painter, false, false);
    g.setColor(Color.BLACK);
    final var pinTop = y + PIN_HEIGHT;
    final var pinBottom = y + height - PIN_HEIGHT;
    final var railY = y + height / 2;
    final var gateOut = x + 32;
    final var inputSide = gateOut - AND_DEPTH;
    final var upperY = railY - INPUT_OFFSET;
    final var lowerY = railY + INPUT_OFFSET;
    final var bubbleX = inputSide - IecDiagram.MARK / 2;
    final var bubbleOuter = inputSide - IecDiagram.MARK;
    IecDiagram.and(g, gateOut, railY, AND_DEPTH, AND_SPAN, Direction.EAST, false);
    IecDiagram.bubble(g, bubbleX, upperY);
    IecDiagram.bubble(g, bubbleX, lowerY);

    final var elbowY = railY - AND_SPAN / 2 - 6;
    IecDiagram.wire(g, x + 30, pinTop, x + 30, elbowY, x + 10, elbowY, x + 10, upperY);
    IecDiagram.wire(g, x + 10, upperY, bubbleOuter, upperY);
    IecDiagram.wire(g, x + 10, pinBottom, x + 10, lowerY, bubbleOuter, lowerY);

    final var bottomY = pinBottom - 12;
    final var topY = pinTop + 12;
    drawBuffer(g, x + 30, x + 50, pinBottom, bottomY, railY);
    drawBuffer(g, x + 70, x + 90, pinBottom, bottomY, railY);
    drawBuffer(g, x + 110, x + 130, pinBottom, bottomY, railY);
    drawBuffer(g, x + 50, x + 70, pinTop, topY, railY);
    drawBuffer(g, x + 90, x + 110, pinTop, topY, railY);
    drawBuffer(g, x + 130, x + 150, pinTop, topY, railY);
    IecDiagram.wire(g, gateOut, railY, x + 140, railY);
    IecDiagram.node(g, x + 40, railY);
    IecDiagram.node(g, x + 60, railY);
    IecDiagram.node(g, x + 80, railY);
    IecDiagram.node(g, x + 100, railY);
    IecDiagram.node(g, x + 120, railY);
  }

  /**
   * One buffer, the catalog triangle: point at the output, base at the input. The enable meets the
   * slant that faces the rail.
   */
  private static void drawBuffer(Graphics g, int inputX, int outputX, int pinY, int midY, int railY) {
    final var tipX = outputX - OUTPUT_STUB;
    final var baseX = tipX - TRIANGLE_DEPTH;
    final var towardRail = Integer.signum(railY - midY);
    IecDiagram.triangle(g, tipX, midY, TRIANGLE_DEPTH, TRIANGLE_HALF, Direction.EAST);
    IecDiagram.wire(g, inputX, pinY, inputX, midY, baseX, midY);
    IecDiagram.wire(g, tipX, midY, outputX, midY, outputX, pinY);
    final var tapX = baseX + TRIANGLE_DEPTH / 2;
    final var slantY = midY + towardRail * (TRIANGLE_HALF / 2 + 1);
    IecDiagram.wire(g, tapX, railY, tapX, slantY);
  }

  @Override
  public void propagateTtl(InstanceState state) {
    final var outputEnable1 = state.getPortValue(pinNrToPortNr(OE1));
    final var outputEnable2 = state.getPortValue(pinNrToPortNr(OE2));
    final var enabled = outputEnable1 == Value.FALSE && outputEnable2 == Value.FALSE;
    for (var index = 0; index < OUTPUTS.length; index++) {
      final var value =
          enabled ? state.getPortValue(pinNrToPortNr(INPUTS[index])) : Value.UNKNOWN;
      state.setPort(pinNrToPortNr(OUTPUTS[index]), value, DELAY);
    }
  }

}
