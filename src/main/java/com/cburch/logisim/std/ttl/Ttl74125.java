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
    // Same triangle as 74365: depth 12, half-height 5. Local −Y is the upper slant.
    final var depth = 12;
    final var span = 10;
    final var upperSlant = false;
    IecDiagram.controlledBuffer(
        g, outPin, yOut, depth, span, Direction.EAST, upperSlant, true);
    final var base = IecDiagram.baseCenter(outPin, yOut, depth, Direction.EAST);
    final var lead =
        IecDiagram.leadEnd(outPin, yOut, depth, span, Direction.EAST, upperSlant, true);
    IecDiagram.wire(g, x + 30, pinY, x + 30, yOut, base[0], base[1]);
    IecDiagram.wire(g, outPin, yOut, outPin, pinY);
    IecDiagram.wire(g, x + 10, pinY, x + 10, lead[1], lead[0], lead[1]);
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
