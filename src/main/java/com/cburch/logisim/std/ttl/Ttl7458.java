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

public class Ttl7458 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "7458";

  public Ttl7458() {
    super(
        _ID,
        (byte) 14,
        new byte[] {6, 8},
        new String[] {"A0", "A1", "B1", "C1", "D1", "Y1", "Y0", "D0", "E0", "F0", "B0", "C0"},
        new Ttl7458HdlGenerator());
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    super.paintBase(painter, false, false);
    final var gfx = painter.getGraphics();
    final var pinTop = y + AbstractTtlGate.PIN_HEIGHT;
    final var pinBot = y + height - AbstractTtlGate.PIN_HEIGHT;

    // Each AND column shares the input edge of its OR, as on the 7464.
    final var lowOrX = x + 104;
    final var lowAndX = lowOrX - 10;
    final var lowIn = lowAndX - 10;
    IecDiagram.or(gfx, lowOrX, y + 39, 10, 20, Direction.EAST, false);
    IecDiagram.and(gfx, lowAndX, y + 34, 10, 10, Direction.EAST, false);
    IecDiagram.and(gfx, lowAndX, y + 44, 10, 10, Direction.EAST, false);
    IecDiagram.wire(gfx, lowOrX, y + 39, x + 110, y + 39, x + 110, pinBot);
    for (var i = 0; i < 3; i++) {
      final var lane = y + 32 + i * 5;
      IecDiagram.wire(gfx, x + 30 + i * 20, pinBot, x + 30 + i * 20, lane, lowIn, lane);
    }
    IecDiagram.wire(
        gfx, lowIn, y + 47, lowIn - 3, y + 47, lowIn - 3, y + 51, x + 90, y + 51, x + 90, pinBot);

    final var upOrX = x + 127;
    final var upAndX = upOrX - 10;
    final var upIn = upAndX - 10;
    IecDiagram.or(gfx, upOrX, y + 21, 10, 20, Direction.EAST, false);
    IecDiagram.and(gfx, upAndX, y + 16, 10, 10, Direction.EAST, false);
    IecDiagram.and(gfx, upAndX, y + 26, 10, 10, Direction.EAST, false);
    IecDiagram.wire(gfx, upOrX, y + 21, x + 130, y + 21, x + 130, pinTop);
    for (var i = 0; i < 5; i++) {
      final var lane = y + (i == 0 ? 27 : 28 - i * 3);
      IecDiagram.wire(
          gfx, x + 10 + i * 20, i == 0 ? pinBot : pinTop, x + 10 + i * 20, lane, upIn, lane);
    }
    IecDiagram.wire(
        gfx, upIn, y + 13, upIn - 3, y + 13, upIn - 3, y + 9, x + 110, y + 9, x + 110, pinTop);
  }

  @Override
  public void propagateTtl(InstanceState state) {
    var val1 = state.getPortValue(1).and(state.getPortValue(2));
    var val2 = state.getPortValue(3).and(state.getPortValue(4));
    state.setPort(5, val1.or(val2), 5);
    val1 = state.getPortValue(0).and(state.getPortValue(11).and(state.getPortValue(10)));
    val2 = state.getPortValue(9).and(state.getPortValue(8).and(state.getPortValue(7)));
    state.setPort(6, val1.or(val2), 5);
  }
}
