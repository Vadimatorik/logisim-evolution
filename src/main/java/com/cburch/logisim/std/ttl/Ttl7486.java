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
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.instance.InstanceState;
import com.cburch.logisim.util.LineBuffer;

public class Ttl7486 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "7486";

  private static class XorGateHdlGeneratorFactory extends AbstractGateHdlGenerator {

    @Override
    public LineBuffer getLogicFunction(int index) {
      return LineBuffer.getHdlBuffer()
          .add("{{assign}}gateO{{1}}{{=}}gateA{{1}}{{xor}}gateB{{1}};", index);
    }
  }

  public Ttl7486() {
    super(_ID, (byte) 14, new byte[] {3, 6, 8, 11}, true, new XorGateHdlGeneratorFactory());
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    final var g = painter.getGraphics();
    final var yOut = y + (up ? 20 : 40);
    final var pinY = y + (up ? AbstractTtlGate.PIN_HEIGHT : height - AbstractTtlGate.PIN_HEIGHT);
    final var outPin = x + 50;
    final var depth = 12;
    final var outX = outPin - 4;
    IecDiagram.xor(g, outX, yOut, depth, 16, Direction.EAST, false);
    final var inEdge = outX - depth;
    final var farY = up ? yOut + 5 : yOut - 5;
    final var nearY = up ? yOut - 5 : yOut + 5;
    IecDiagram.wire(g, x + 10, pinY, x + 10, farY, inEdge, farY);
    IecDiagram.wire(g, x + 30, pinY, x + 30, nearY, inEdge, nearY);
    IecDiagram.wire(g, outX, yOut, outPin, yOut, outPin, pinY);
  }

  @Override
  public void propagateTtl(InstanceState state) {
    for (var i = 2; i < 6; i += 3) {
      state.setPort(i, state.getPortValue(i - 1).xor(state.getPortValue(i - 2)), 1);
    }
    for (var i = 6; i < 12; i += 3) {
      state.setPort(i, state.getPortValue(i + 1).xor(state.getPortValue(i + 2)), 1);
    }
  }
}
