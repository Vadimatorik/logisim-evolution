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
import java.awt.Graphics;

public class Ttl7402 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "7402";

  private static class NorGateHdlGeneratorFactory extends AbstractGateHdlGenerator {
    @Override
    public LineBuffer getLogicFunction(int index) {
      return LineBuffer.getHdlBuffer()
          .add("{{assign}}gateO{{1}}{{=}}{{not}}(gateA{{1}}{{or}}gateB{{1}});", index);
    }
  }

  private static final byte portCount = 14;
  private static final byte[] outPorts = {1, 4, 10, 13};

  public Ttl7402() {
    super(_ID, portCount, outPorts, true, new NorGateHdlGeneratorFactory());
  }

  public Ttl7402(String name) {
    super(name, portCount, outPorts, true, new NorGateHdlGeneratorFactory());
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    final var g = painter.getGraphics();
    final var yOut = y + (up ? 20 : 40);
    final var pinY = y + (up ? AbstractTtlGate.PIN_HEIGHT : height - AbstractTtlGate.PIN_HEIGHT);
    final var outPin = x + 10;
    final var depth = 11;
    final var outX = outPin + 4 + IecDiagram.MARK / 2;
    IecDiagram.or(g, outX, yOut, depth, 16, Direction.WEST, true);
    final var inEdge = outX + depth;
    final var nearY = up ? yOut - 5 : yOut + 5;
    final var farY = up ? yOut + 5 : yOut - 5;
    IecDiagram.wire(g, outPin, pinY, outPin, yOut, outX - IecDiagram.MARK / 2, yOut);
    IecDiagram.wire(g, x + 30, pinY, x + 30, nearY, inEdge, nearY);
    IecDiagram.wire(g, x + 50, pinY, x + 50, farY, inEdge, farY);
  }

  @Override
  public void propagateTtl(InstanceState state) {
    for (var i = 0; i < 6; i += 3) {
      state.setPort(i, (state.getPortValue(i + 1).or(state.getPortValue(i + 2)).not()), 1);
    }
    for (var i = 8; i < 12; i += 3) {
      state.setPort(i, (state.getPortValue(i - 1).or(state.getPortValue(i - 2)).not()), 1);
    }
  }
}
