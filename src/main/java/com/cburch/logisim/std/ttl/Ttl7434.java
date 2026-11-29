/*
 * This file is part of logisim-evolution.
 *
 * Logisim-evolution is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by the
 * Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 *
 * Logisim-evolution is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * for more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with logisim-evolution. If not, see <http://www.gnu.org/licenses/>.
 *
 * Original code by Marcin Orlowski (http://MarcinOrlowski.com), 2021
 */

package com.cburch.logisim.std.ttl;

import com.cburch.logisim.data.Direction;
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.instance.InstanceState;
import com.cburch.logisim.util.LineBuffer;

/** TTL 74x34: hex buffer gate */
public class Ttl7434 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "7434";

  private static class BufferGateHdlGeneratorFactory extends AbstractGateHdlGenerator {

    public BufferGateHdlGeneratorFactory() {
      super(true);
    }

    @Override
    public LineBuffer getLogicFunction(int index) {
      return LineBuffer.getHdlBuffer().add("{{assign}}gateO{{1}}{{=}}gateA{{1}};", index);
    }
  }

  private static final byte pinCount = 14;
  private static final byte[] outPins = {2, 4, 6, 8, 10, 12};

  public Ttl7434() {
    super(_ID, pinCount, outPins, true, new BufferGateHdlGeneratorFactory());
  }

  public Ttl7434(String name) {
    super(name, pinCount, outPins, true, new BufferGateHdlGeneratorFactory());
  }

  @Override
  public void paintInternal(
      InstancePainter painter, int x, int y, int height, boolean isUpOriented) {
    final var g = painter.getGraphics();
    final var yOut = y + (isUpOriented ? 20 : 40);
    final var pinY = y + (isUpOriented ? AbstractTtlGate.PIN_HEIGHT : height - AbstractTtlGate.PIN_HEIGHT);
    final var outPin = x + 30;
    final var depth = 10;
    final var outX = outPin - 6;
    IecDiagram.buffer(g, outX, yOut, depth, 12, Direction.EAST);
    IecDiagram.wire(g, x + 10, pinY, x + 10, yOut, outX - depth, yOut);
    IecDiagram.wire(g, outX, yOut, outPin, yOut, outPin, pinY);
  }

  @Override
  public void propagateTtl(InstanceState state) {
    for (var i = 1; i < 6; i += 2) {
      state.setPort(i, state.getPortValue(i - 1), 1);
    }
    for (var i = 6; i < 12; i += 2) {
      state.setPort(i, state.getPortValue(i + 1), 1);
    }
  }
}
