/*
 * Logisim-evolution - digital logic design tool and simulator
 * Copyright by the Logisim-evolution developers
 *
 * https://github.com/logisim-evolution/
 *
 * This is free software released under GNU GPLv3 license
 */

package com.cburch.logisim.std.ttl;

import com.cburch.logisim.data.Value;
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.instance.InstanceState;
import java.awt.Graphics;

public class Ttl7442 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "7442";

  private boolean isExec3 = false;
  private boolean isGray = false;

  private static final byte pinCount = 16;
  private static final byte[] outPins = {1, 2, 3, 4, 5, 6, 7, 9, 10, 11};
  private static final String[] pinNames = {
    "O0", "O1", "O2", "O3", "O4", "O5", "O6", "O7", "O8", "O9", "D", "C", "B", "A"
  };

  public Ttl7442() {
    super(_ID, pinCount, outPins, pinNames, new Ttl7442HdlGenerator(false, false));
  }

  public Ttl7442(String name, int encoding) {
    super(name, pinCount, outPins, pinNames, new Ttl7442HdlGenerator(encoding == 1, encoding == 2));
    isExec3 = encoding == 1;
    isGray = encoding == 2;
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    super.paintBase(painter, false, false);
    drawDecoder(painter.getGraphics(), x, y, height);
  }

  /**
   * One decoder block, shared by the 7442, 7443 and 7444. Address inputs A, B, C and D enter the
   * top edge and are labeled 1, 2, 4 and 8. Each output is active low: the bubble sits under the
   * block and the wire stops on its far side. The numbers 0 through 9 sit inside the bottom edge.
   * O0..O6 run down to the lower pins. O7, O8 and O9 turn right and rise to the upper pins. Each
   * output keeps its own horizontal, and the runs form a ladder.
   */
  private static void drawDecoder(Graphics g, int x, int y, int height) {
    final var pinTop = y + AbstractTtlGate.PIN_HEIGHT;
    final var pinBottom = y + height - AbstractTtlGate.PIN_HEIGHT;
    final var blockTop = y + 10;
    final var blockBottom = blockTop + 18;
    final var contacts = new IecDiagram.Contact[14];
    for (var i = 0; i < 4; i++) {
      contacts[i] = new IecDiagram.Contact(x + 30 + i * 20, blockTop, Integer.toString(1 << i));
    }
    for (var i = 0; i < 10; i++) {
      contacts[4 + i] =
          new IecDiagram.Contact(x + 24 + i * 8, blockBottom, Integer.toString(i));
    }
    IecDiagram.block(g, x + 18, blockTop, 84, 18, "", contacts);
    for (var i = 0; i < 4; i++) {
      final var column = x + 30 + i * 20;
      IecDiagram.wire(g, column, pinTop, column, blockTop);
    }
    for (var i = 0; i < 10; i++) {
      final var from = x + 24 + i * 8;
      final var bus = pinBottom - (i + 1) * 2;
      final var below = blockBottom + IecDiagram.MARK;
      IecDiagram.bubble(g, from, blockBottom + IecDiagram.MARK / 2);
      if (i < 7) {
        final var pin = x + 10 + i * 20;
        IecDiagram.wire(g, from, below, from, bus, pin, bus, pin, pinBottom);
      } else {
        // O7, O8 and O9 meet upper pins 9, 10 and 11.
        final var pin = x + 150 - (i - 7) * 20;
        IecDiagram.wire(g, from, below, from, bus, pin, bus, pin, pinTop);
      }
    }
  }

  @Override
  public void propagateTtl(InstanceState state) {
    int decode = -1;
    if (!(state.getPortValue(13).isErrorValue() | state.getPortValue(13).isUnknown())) {
      decode = state.getPortValue(13) == Value.TRUE ? 1 : 0;
      if (!(state.getPortValue(12).isErrorValue() | state.getPortValue(12).isUnknown())) {
        decode |= state.getPortValue(12) == Value.TRUE ? 2 : 0;
        if (!(state.getPortValue(11).isErrorValue() | state.getPortValue(11).isUnknown())) {
          decode |= state.getPortValue(11) == Value.TRUE ? 4 : 0;
          if (!(state.getPortValue(10).isErrorValue() | state.getPortValue(10).isUnknown())) {
            decode |= state.getPortValue(10) == Value.TRUE ? 8 : 0;
          } else decode = -1;
        } else decode = -1;
      } else decode = -1;
    }
    if (decode < 0) {
      state.setPort(0, Value.UNKNOWN, 1);
      state.setPort(1, Value.UNKNOWN, 1);
      state.setPort(2, Value.UNKNOWN, 1);
      state.setPort(3, Value.UNKNOWN, 1);
      state.setPort(4, Value.UNKNOWN, 1);
      state.setPort(5, Value.UNKNOWN, 1);
      state.setPort(6, Value.UNKNOWN, 1);
      state.setPort(7, Value.UNKNOWN, 1);
      state.setPort(8, Value.UNKNOWN, 1);
      state.setPort(9, Value.UNKNOWN, 1);
    } else if (isGray) {
      state.setPort(0, decode == 2 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(1, decode == 6 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(2, decode == 7 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(3, decode == 5 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(4, decode == 4 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(5, decode == 12 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(6, decode == 13 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(7, decode == 15 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(8, decode == 14 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(9, decode == 10 ? Value.FALSE : Value.TRUE, 1);
    } else {
      if (isExec3) decode -= 3;
      state.setPort(0, decode == 0 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(1, decode == 1 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(2, decode == 2 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(3, decode == 3 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(4, decode == 4 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(5, decode == 5 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(6, decode == 6 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(7, decode == 7 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(8, decode == 8 ? Value.FALSE : Value.TRUE, 1);
      state.setPort(9, decode == 9 ? Value.FALSE : Value.TRUE, 1);
    }
  }
}
