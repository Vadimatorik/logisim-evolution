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
import java.awt.Graphics;

public class Ttl7451 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "7451";

  public Ttl7451() {
    super(
        _ID,
        (byte) 14,
        new byte[] {6, 8},
        new byte[] {11, 12},
        new String[] {"A1", "A2", "B2", "C2", "D2", "Y2", "Y1", "C1", "D1", "B1"},
        new Ttl7451HdlGenerator());
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    super.paintBase(painter, false, false);
    final var gfx = painter.getGraphics();
    IecDiagram.and(gfx, x + 50, y + 24, 10, 10, Direction.EAST, false);
    IecDiagram.and(gfx, x + 50, y + 36, 10, 10, Direction.EAST, false);
    IecDiagram.or(gfx, x + 70, y + 30, 10, 12, Direction.EAST, true);

    IecDiagram.and(gfx, x + 100, y + 24, 10, 10, Direction.EAST, false);
    IecDiagram.and(gfx, x + 100, y + 36, 10, 10, Direction.EAST, false);
    IecDiagram.or(gfx, x + 120, y + 30, 10, 12, Direction.EAST, true);

    final var offset = 4;

    var posX = new int[] {x + 50, x + 53 + offset / 2, x + 53 + offset / 2, x + 56 + offset};
    var posY = new int[] {y + 24, y + 24, y + 26 + offset / 2, y + 26 + offset / 2};
    wire(gfx, posX, posY);
    for (var i = 0; i < 4; i++) {
      posX[i] += 50;
    }
    wire(gfx, posX, posY);
    posY[0] = posY[1] = y + 36;
    posY[2] = posY[3] = y + 34 - offset / 2;
    wire(gfx, posX, posY);
    for (var i = 0; i < 4; i++) {
      posX[i] -= 50;
    }
    wire(gfx, posX, posY);
    posX = new int[] {x + 10, x + 10, x + 40};
    posY = new int[] {y + height - AbstractTtlGate.PIN_HEIGHT, y + 39, y + 39};
    wire(gfx, posX, posY);
    posX = new int[] {x + 30, x + 30, x + 40};
    posY = new int[] {y + AbstractTtlGate.PIN_HEIGHT, y + 33, y + 33};
    wire(gfx, posX, posY);
    posX = new int[] {x + 90, x + 90, x + 33, x + 33, x + 40};
    posY = new int[] {y + AbstractTtlGate.PIN_HEIGHT, y + 10, y + 10, y + 27, y + 27};
    wire(gfx, posX, posY);
    posX = new int[] {x + 110, x + 110, x + 36, x + 36, x + 40};
    posY = new int[] {y + AbstractTtlGate.PIN_HEIGHT, y + 13, y + 13, y + 21, y + 21};
    wire(gfx, posX, posY);
    posX = new int[] {x + 130, x + 130, x + 75, x + 75, x + 70 + IecDiagram.MARK / 2};
    posY = new int[] {y + AbstractTtlGate.PIN_HEIGHT, y + 16, y + 16, y + 30, y + 30};
    wire(gfx, posX, posY);
    posX = new int[] {x + 30, x + 30, x + 78, x + 78, x + 90};
    posY = new int[] {y + height - AbstractTtlGate.PIN_HEIGHT, y + 44, y + 44, y + 21, y + 21};
    wire(gfx, posX, posY);
    posX = new int[] {x + 50, x + 50, x + 81, x + 81, x + 90};
    posY = new int[] {y + height - AbstractTtlGate.PIN_HEIGHT, y + 47, y + 47, y + 27, y + 27};
    wire(gfx, posX, posY);
    posX = new int[] {x + 70, x + 70, x + 84, x + 84, x + 90};
    posY = new int[] {y + height - AbstractTtlGate.PIN_HEIGHT, y + 50, y + 50, y + 33, y + 33};
    wire(gfx, posX, posY);
    posX = new int[] {x + 90, x + 90, x + 87, x + 87, x + 90};
    posY = new int[] {y + height - AbstractTtlGate.PIN_HEIGHT, y + 50, y + 50, y + 39, y + 39};
    wire(gfx, posX, posY);
    posX = new int[] {x + 110, x + 110, x + 126, x + 126, x + 120 + IecDiagram.MARK / 2};
    posY = new int[] {y + height - AbstractTtlGate.PIN_HEIGHT, y + 40, y + 40, y + 30, y + 30};
    wire(gfx, posX, posY);
  }

  private static void wire(Graphics g, int[] xs, int[] ys) {
    final var points = new int[xs.length * 2];
    for (var i = 0; i < xs.length; i++) {
      points[i * 2] = xs[i];
      points[i * 2 + 1] = ys[i];
    }
    IecDiagram.wire(g, points);
  }

  @Override
  public void propagateTtl(InstanceState state) {
    var val1 = state.getPortValue(1).and(state.getPortValue(2));
    var val2 = state.getPortValue(3).and(state.getPortValue(4));
    state.setPort(5, val1.or(val2).not(), 3);
    val1 = state.getPortValue(0).and(state.getPortValue(9));
    val2 = state.getPortValue(7).and(state.getPortValue(8));
    state.setPort(6, val1.or(val2).not(), 3);
  }
}
