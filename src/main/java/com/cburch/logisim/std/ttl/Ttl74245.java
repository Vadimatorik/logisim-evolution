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
 * TTL 74x245 octal bus transceivers with three-state outputs
 * Model based on https://www.ti.com/product/SN74LS245 datasheet.
 */
public class Ttl74245 extends AbstractTtlGate {

  /**
   * Unique identifier of the tool, used as reference in project files.
   * Do NOT change as it will prevent project files from loading.
   *
   * Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "74245";

  public Ttl74245() {
    super(
        _ID,
        (byte) 20,
        new byte [] {}, // output ports
        new byte [] {}, // not used ports
        new byte[] { 2, 3, 4, 5, 6, 7, 8, 9, 11, 12, 13, 14, 15, 16, 17, 18 }, // inout ports
        new String[] {
          "DIR", "A1", "A2", "A3", "A4", "A5", "A6", "A7", "A8",
          "B8", "B7", "B6", "B5", "B4", "B3", "B2", "B1", "nOE",
        },
        null);
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    final var g = painter.getGraphics();
    super.paintBase(painter, false, false);
    drawBuffers(g, x, y, height);
  }

  @Override
  public void propagateTtl(InstanceState state) {
    if (state.getPortValue(17) == Value.TRUE) {
      // Output disabled
      state.setPort(1, Value.UNKNOWN, 1);
      state.setPort(2, Value.UNKNOWN, 1);
      state.setPort(3, Value.UNKNOWN, 1);
      state.setPort(4, Value.UNKNOWN, 1);
      state.setPort(5, Value.UNKNOWN, 1);
      state.setPort(6, Value.UNKNOWN, 1);
      state.setPort(7, Value.UNKNOWN, 1);
      state.setPort(8, Value.UNKNOWN, 1);
      state.setPort(9, Value.UNKNOWN, 1);
      state.setPort(10, Value.UNKNOWN, 1);
      state.setPort(11, Value.UNKNOWN, 1);
      state.setPort(12, Value.UNKNOWN, 1);
      state.setPort(13, Value.UNKNOWN, 1);
      state.setPort(14, Value.UNKNOWN, 1);
      state.setPort(15, Value.UNKNOWN, 1);
      state.setPort(16, Value.UNKNOWN, 1);
    } else if (state.getPortValue(0) == Value.TRUE) {
      // DIR HIGH = A->B
      state.setPort(1, Value.UNKNOWN, 1);
      state.setPort(2, Value.UNKNOWN, 1);
      state.setPort(3, Value.UNKNOWN, 1);
      state.setPort(4, Value.UNKNOWN, 1);
      state.setPort(5, Value.UNKNOWN, 1);
      state.setPort(6, Value.UNKNOWN, 1);
      state.setPort(7, Value.UNKNOWN, 1);
      state.setPort(8, Value.UNKNOWN, 1);
      state.setPort(9, state.getPortValue(8), 1);
      state.setPort(10, state.getPortValue(7), 1);
      state.setPort(11, state.getPortValue(6), 1);
      state.setPort(12, state.getPortValue(5), 1);
      state.setPort(13, state.getPortValue(4), 1);
      state.setPort(14, state.getPortValue(3), 1);
      state.setPort(15, state.getPortValue(2), 1);
      state.setPort(16, state.getPortValue(1), 1);
    } else {
      // DIR LOW = B->A
      state.setPort(1, state.getPortValue(16), 1);
      state.setPort(2, state.getPortValue(15), 1);
      state.setPort(3, state.getPortValue(14), 1);
      state.setPort(4, state.getPortValue(13), 1);
      state.setPort(5, state.getPortValue(12), 1);
      state.setPort(6, state.getPortValue(11), 1);
      state.setPort(7, state.getPortValue(10), 1);
      state.setPort(8, state.getPortValue(9), 1);
      state.setPort(9, Value.UNKNOWN, 1);
      state.setPort(10, Value.UNKNOWN, 1);
      state.setPort(11, Value.UNKNOWN, 1);
      state.setPort(12, Value.UNKNOWN, 1);
      state.setPort(13, Value.UNKNOWN, 1);
      state.setPort(14, Value.UNKNOWN, 1);
      state.setPort(15, Value.UNKNOWN, 1);
      state.setPort(16, Value.UNKNOWN, 1);
    }
  }

  private void drawBuffers(Graphics g, int x, int y, int height) {
    final var top = y + AbstractTtlGate.PIN_HEIGHT;
    final var bottom = y + height - AbstractTtlGate.PIN_HEIGHT;
    final var aRail = y + height - 28;
    final var bRail = y + 28;
    IecDiagram.wire(g, x + 10, bottom, x + 10, y + 14);
    IecDiagram.bubble(g, x + 17, y + 14);
    IecDiagram.wire(g, x + 10, y + height - 10, x + 17, y + height - 14);
    IecDiagram.node(g, x + 10, y + height - 11);
    IecDiagram.wire(g, x + 30, top, x + 30, y + height - 13, x + 23, y + height - 13);
    IecDiagram.bubble(g, x + 23, y + height - 14);
    IecDiagram.node(g, x + 30, y + 10);
    IecDiagram.wire(g, x + 30, y + 10, x + 23, y + 14);
    IecDiagram.bubble(g, x + 23, y + 14);
    final var depth = 6;
    final var span = 8;
    IecDiagram.and(g, x + 20, aRail, 8, 10, Direction.NORTH, false);
    final var lastA = IecDiagram.leadEnd(x + 180, y + height - 23, depth, span, Direction.NORTH, false);
    IecDiagram.wire(g, x + 20, aRail, lastA[0], aRail);
    IecDiagram.and(g, x + 20, bRail, 8, 10, Direction.SOUTH, false);
    final var lastB = IecDiagram.leadEnd(x + 190, y + 23, depth, span, Direction.SOUTH, true);
    IecDiagram.wire(g, x + 20, bRail, lastB[0], bRail);
    for (var i = x + 30; i < x + 190; i += 20) {
      final var tipX = i + 10;
      final var tipY = y + height - 23;
      IecDiagram.controlledBuffer(g, tipX, tipY, depth, span, Direction.NORTH, false);
      final var base = IecDiagram.baseCenter(tipX, tipY, depth, Direction.NORTH);
      IecDiagram.wire(g, i, bottom, i, y + height - 10, base[0], y + height - 10, base[0], base[1]);
      final var lead = IecDiagram.leadEnd(tipX, tipY, depth, span, Direction.NORTH, false);
      if (i < x + 170) IecDiagram.node(g, lead[0], aRail);
      IecDiagram.wire(g, lead[0], aRail, lead[0], lead[1]);
      final var out = IecDiagram.outputContact(tipX, tipY, Direction.NORTH, false);
      IecDiagram.wire(g, out[0], out[1], out[0], y + 16, i + 20, y + 10, i + 20, top);
      IecDiagram.node(g, i + 20, y + 10);
    }
    for (var i = x + 50; i < x + 210; i += 20) {
      final var tipX = i;
      final var tipY = y + 23;
      IecDiagram.controlledBuffer(g, tipX, tipY, depth, span, Direction.SOUTH, true);
      final var base = IecDiagram.baseCenter(tipX, tipY, depth, Direction.SOUTH);
      IecDiagram.wire(g, i, top, i, base[1]);
      final var lead = IecDiagram.leadEnd(tipX, tipY, depth, span, Direction.SOUTH, true);
      if (i < x + 190) IecDiagram.node(g, lead[0], bRail);
      IecDiagram.wire(g, lead[0], bRail, lead[0], lead[1]);
      final var out = IecDiagram.outputContact(tipX, tipY, Direction.SOUTH, false);
      IecDiagram.wire(g, out[0], out[1], out[0], y + height - 16, i - 10, y + height - 10, i - 10, bottom);
      IecDiagram.node(g, i - 10, y + height - 10);
    }
  }
}
