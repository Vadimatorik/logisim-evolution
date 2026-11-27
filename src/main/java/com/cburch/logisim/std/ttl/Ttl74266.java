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

/**
 * TTL 74x266: quad 2-input XNOR gate (open-collector).
 *
 * <p>Pinout follows the SN74HC266 functional diagram: outputs are 1Y, 2Y, 3Y and 4Y on pins 3, 4,
 * 10 and 11.
 */
public class Ttl74266 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "74266";

  /** Distance from the bubble center back to the input side. */
  private static final int GATE_DEPTH = 14;

  /** Length of the input side. */
  private static final int GATE_SPAN = 16;

  /** Inputs sit this far off the output axis, inside the rectangle. */
  private static final int INPUT_OFFSET = 5;

  /** Bubble center back from the output-pin column. The outgoing wire starts at the bubble edge. */
  private static final int OUTPUT_STUB = 4;

  private static final String[] PORT_NAMES = {
    "1A", "1B", "1Y", "2Y", "2A", "2B", "3A", "3B", "3Y", "4Y", "4A", "4B"
  };

  public Ttl74266() {
    super(_ID, (byte) 14, new byte[] {3, 4, 10, 11}, PORT_NAMES, null);
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    final var g = painter.getGraphics();
    super.paintBase(painter, false, false);
    drawXnor(g, x + 50, x + 30, x + 10, y, height, false, true);
    drawXnor(g, x + 70, x + 90, x + 110, y, height, false, false);
    drawXnor(g, x + 70, x + 50, x + 30, y, height, true, true);
    drawXnor(g, x + 90, x + 110, x + 130, y, height, true, false);
  }

  /**
   * One open-collector XNOR. {@code nearX} is the input pin closer to {@code outX}. The output
   * faces that pin. The diamond sits beside the bend into the pin, and no wire is drawn out to it.
   */
  private static void drawXnor(
      Graphics g,
      int outX,
      int nearX,
      int farX,
      int y,
      int height,
      boolean up,
      boolean outputRight) {
    final var cy = y + (up ? 21 : height - 21);
    final var pinY = y + (up ? PIN_HEIGHT : height - PIN_HEIGHT);
    final var towardPin = outputRight ? 1 : -1;
    final var output = outputRight ? Direction.EAST : Direction.WEST;
    final var bubbleX = outX - towardPin * OUTPUT_STUB;
    IecDiagram.xor(g, bubbleX, cy, GATE_DEPTH, GATE_SPAN, output, true);
    final var bubbleEdge = bubbleX + towardPin * IecDiagram.MARK / 2;
    IecDiagram.wire(g, bubbleEdge, cy, outX, cy, outX, pinY);
    // Diamond points right and sits on its own output column. Upper marks drop toward the gate;
    // lower marks rise off the pin line.
    final var collectorX = outX + (outputRight ? 2 : -6);
    final var gateOuter = cy + (up ? -GATE_SPAN / 2 : GATE_SPAN / 2);
    final var collectorY = up ? gateOuter + 3 : gateOuter + 1;
    IecDiagram.openCollector(g, collectorX, collectorY, Direction.EAST);

    final var inputSide = bubbleX - towardPin * GATE_DEPTH;
    final var farY = up ? cy + INPUT_OFFSET : cy - INPUT_OFFSET;
    final var nearY = up ? cy - INPUT_OFFSET : cy + INPUT_OFFSET;
    IecDiagram.wire(g, farX, pinY, farX, farY, inputSide, farY);
    IecDiagram.wire(g, nearX, pinY, nearX, nearY, inputSide, nearY);
  }

  @Override
  public void propagateTtl(InstanceState state) {
    state.setPort(2, openCollectorXnor(state.getPortValue(0), state.getPortValue(1)), 1);
    state.setPort(3, openCollectorXnor(state.getPortValue(4), state.getPortValue(5)), 1);
    state.setPort(8, openCollectorXnor(state.getPortValue(6), state.getPortValue(7)), 1);
    state.setPort(9, openCollectorXnor(state.getPortValue(10), state.getPortValue(11)), 1);
  }

  /** Open-collector XNOR: drives low when the inputs differ and releases otherwise. */
  private static Value openCollectorXnor(Value a, Value b) {
    return a.xor(b).not() == Value.TRUE ? Value.UNKNOWN : Value.FALSE;
  }
}
