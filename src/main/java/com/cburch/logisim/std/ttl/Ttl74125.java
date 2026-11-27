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

public class Ttl74125 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "74125";

  public Ttl74125() {
    super(_ID, (byte) 14, new byte[] {3, 6, 8, 11}, true, null);
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    final var g = painter.getGraphics();
    final var yOut = y + (up ? 20 : 40);
    final var pinY = y + (up ? AbstractTtlGate.PIN_HEIGHT : height - AbstractTtlGate.PIN_HEIGHT);
    final var outPin = x + 50;
    final var depth = 16;
    final var span = 16;
    IecDiagram.controlledBuffer(g, outPin, yOut, depth, span, Direction.EAST, !up);
    IecDiagram.wire(g, x + 30, pinY, x + 30, yOut, outPin - depth, yOut);
    IecDiagram.wire(g, outPin, yOut, outPin, pinY);
    final var edgeY = up ? yOut - span / 2 : yOut + span / 2;
    final var bubbleY = up ? edgeY - IecDiagram.MARK / 2 : edgeY + IecDiagram.MARK / 2;
    final var railX = outPin - depth / 2;
    IecDiagram.wire(g, x + 10, pinY, x + 10, bubbleY, railX, bubbleY);
    IecDiagram.bubble(g, railX, bubbleY);
  }

  @Override
  public void propagateTtl(InstanceState state) {
    for (var i = 2; i < 6; i += 3) {

      if (state.getPortValue(i - 2) == Value.TRUE) state.setPort(i, Value.UNKNOWN, 1);
      else state.setPort(i, state.getPortValue(i - 1), 1);
    }
    for (var i = 6; i < 11; i += 3) {
      if (state.getPortValue(i + 2) == Value.TRUE) state.setPort(i, Value.UNKNOWN, 1);
      else state.setPort(i, state.getPortValue(i + 1), 1);
    }
  }
}
