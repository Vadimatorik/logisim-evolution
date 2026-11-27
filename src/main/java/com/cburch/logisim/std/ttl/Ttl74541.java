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

import java.awt.Graphics2D;

/**
 * TTL 74x541: Octal buffer with 3-state outputs
 * Model based on <a href="https://www.ti.com/lit/ds/symlink/sn74f541.pdf">74F541 datasheet</a>.
 */
public class Ttl74541 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files.
   * Do NOT change as it will prevent project files from loading.
   * Identifier value MUST be unique string among all tools.
   */
  public static final String _ID = "74541";

  public static final int DELAY = 1;

  // IC pin indices as specified in the datasheet

  // Inputs
  public static final byte OE1 = 1;
  public static final byte OE2 = 19;

  public static final byte A1 = 2;
  public static final byte A2 = 3;
  public static final byte A3 = 4;
  public static final byte A4 = 5;
  public static final byte A5 = 6;
  public static final byte A6 = 7;
  public static final byte A7 = 8;
  public static final byte A8 = 9;

  // Outputs
  public static final byte Y1 = 18;
  public static final byte Y2 = 17;
  public static final byte Y3 = 16;
  public static final byte Y4 = 15;
  public static final byte Y5 = 14;
  public static final byte Y6 = 13;
  public static final byte Y7 = 12;
  public static final byte Y8 = 11;

  // Power supply
  public static final byte GND = 10;
  public static final byte VCC = 20;

  private static final byte[] INPUTS = new byte[] { A1, A2, A3, A4, A5, A6, A7, A8 };
  private static final byte[] OUTPUTS = new byte[] { Y1, Y2, Y3, Y4, Y5, Y6, Y7, Y8 };

  public Ttl74541() {
    super(
            _ID,
            (byte) 20,
            OUTPUTS,
            new String[] {
              "nOE1", "A1", "A2", "A3", "A4", "A5", "A6", "A7", "A8",
              "Y8", "Y7", "Y6", "Y5", "Y4", "Y3", "Y2", "Y1", "nOE2"
            },
            null);
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    super.paintBase(painter, false, false);
    final var g = painter.getGraphics();
    final var top = y + AbstractTtlGate.PIN_HEIGHT;
    final var bottom = y + height - AbstractTtlGate.PIN_HEIGHT;
    final var rail = y + 40;
    IecDiagram.and(g, x + 28, rail, 12, 12, Direction.EAST, false);
    IecDiagram.bubble(g, x + 16, rail + 3);
    IecDiagram.bubble(g, x + 16, rail - 3);
    IecDiagram.wire(g, x + 10, bottom, x + 10, rail + 3, x + 16 - IecDiagram.MARK, rail + 3);
    IecDiagram.wire(g, x + 30, top, x + 30, y + 20, x + 10, y + 20, x + 10, rail - 3, x + 16 - IecDiagram.MARK, rail - 3);
    IecDiagram.wire(g, x + 28, rail, x + 180, rail);
    for (var i = 0; i < 8; i++) {
      final var col = x + 50 + i * 20;
      IecDiagram.triangle(g, col, y + 22, 10, 5, Direction.NORTH);
      IecDiagram.wire(g, col, bottom, col, y + 32);
      IecDiagram.wire(g, col, y + 22, col, top);
      IecDiagram.node(g, col, rail);
      IecDiagram.wire(g, col, rail, col, y + 27);
    }
  }

  private record LogicScope(InstanceState state) {
    /**
     * IC pin indices are datasheet based (1-indexed), but ports are 0-indexed
     *
     * @param dsPinNr datasheet pin number
     * @return port number
     */
    private byte pinNrToPortNr(byte dsPinNr) {
      return (byte) ((dsPinNr <= GND) ? dsPinNr - 1 : dsPinNr - 2);
    }

    /**
     * Gets the current state of the specified pin
     *
     * @param dsPinNr datasheet pin number
     * @return the current state of the specified pin
     */
    private Value getPort(byte dsPinNr) {
      return state.getPortValue(pinNrToPortNr(dsPinNr));
    }

    /**
     * Sets the specified pin to the specified value
     *
     * @param dsPinNr datasheet pin number
     * @param v       the value for the pin
     */
    private void setPort(byte dsPinNr, Value v) {
      state.setPort(pinNrToPortNr(dsPinNr), v, DELAY);
    }

    public void propagate() {
      var active = (getPort(OE1) == Value.FALSE) && (getPort(OE2) == Value.FALSE);

      for (var i = 0; i < 8; i++) {
        setPort(OUTPUTS[i], active ? getPort(INPUTS[i]) : Value.UNKNOWN);
      }
    }
  }

  @Override
  public void propagateTtl(InstanceState state) {
    new LogicScope(state).propagate();
  }
}
