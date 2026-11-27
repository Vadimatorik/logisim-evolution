/*
 * Logisim-evolution - digital logic design tool and simulator
 * Copyright by the Logisim-evolution developers
 *
 * https://github.com/logisim-evolution/
 *
 * This is free software released under GNU GPLv3 license
 */

package com.cburch.logisim.std.ttl;

import com.cburch.logisim.data.BitWidth;
import com.cburch.logisim.data.Direction;
import com.cburch.logisim.data.Value;
import com.cburch.logisim.fpga.designrulecheck.netlistComponent;
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.instance.InstanceState;
import com.cburch.logisim.instance.StdAttr;
import java.awt.Color;
import java.awt.Graphics;

/**
 * TTL 74x4017: Johnson decade counter with 10 decoded outputs.
 *
 * <p>Simulation follows the
 * <a href="https://assets.nexperia.com/documents/data-sheet/74HC_HCT4017.pdf">Nexperia 74HC4017</a>
 * and <a href="https://www.ti.com/lit/ds/symlink/cd74hc4017.pdf">TI CD74HC4017</a> function tables.
 * The counter advances on the low-to-high transition of {@code CP0} while {@code CP1} is low, or on
 * the high-to-low transition of {@code CP1} while {@code CP0} is high. A high {@code MR}
 * asynchronously selects decoded output 0 ({@code Q0} and {@code Q5-9} high, {@code Q1} to
 * {@code Q9} low). {@code Q5-9} is high for counts 0 to 4 and low for counts 5 to 9. Nexperia calls
 * that pin {@code Q5-9}; TI calls the same pin terminal count. Nanosecond delays are not modeled.
 * Illegal Johnson codes cannot be entered from the pins, so the internal correction circuit is not
 * simulated.
 */
public class Ttl744017 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "744017";

  public static final int PORT_INDEX_Q5 = 0;
  public static final int PORT_INDEX_Q1 = 1;
  public static final int PORT_INDEX_Q0 = 2;
  public static final int PORT_INDEX_Q2 = 3;
  public static final int PORT_INDEX_Q6 = 4;
  public static final int PORT_INDEX_Q7 = 5;
  public static final int PORT_INDEX_Q3 = 6;
  public static final int PORT_INDEX_Q8 = 7;
  public static final int PORT_INDEX_Q4 = 8;
  public static final int PORT_INDEX_Q9 = 9;
  public static final int PORT_INDEX_Q5_9 = 10;
  public static final int PORT_INDEX_CP1 = 11;
  public static final int PORT_INDEX_CP0 = 12;
  public static final int PORT_INDEX_MR = 13;

  private static final int DELAY = 4;
  private static final int DECADE = 10;
  private static final BitWidth WIDTH = BitWidth.create(4);
  private static final byte[] OUTPUT_PORTS = {1, 2, 3, 4, 5, 6, 7, 9, 10, 11, 12};
  private static final String[] PORT_NAMES = {
    "Q5",
    "Q1",
    "Q0",
    "Q2",
    "Q6",
    "Q7",
    "Q3",
    "Q8",
    "Q4",
    "Q9",
    "Q5-9 (carry, active low)",
    "CP1 (clock, high-to-low)",
    "CP0 (clock, low-to-high)",
    "MR (master reset, active high)"
  };
  /** Decoded outputs Q0 to Q9, in count order. */
  private static final int[] DECODED_PORTS = {
    PORT_INDEX_Q0,
    PORT_INDEX_Q1,
    PORT_INDEX_Q2,
    PORT_INDEX_Q3,
    PORT_INDEX_Q4,
    PORT_INDEX_Q5,
    PORT_INDEX_Q6,
    PORT_INDEX_Q7,
    PORT_INDEX_Q8,
    PORT_INDEX_Q9
  };

  /** Creates a 744017 Johnson decade counter. */
  public Ttl744017() {
    super(_ID, (byte) 16, OUTPUT_PORTS, PORT_NAMES, null);
  }

  /**
   * Wide AND under CP0 and CP1, output downward. One counter block replaces the separate counter
   * and decoder: clock and MR enter its left face, and the output bus leaves the vertical center
   * of the right face into the half-ring.
   */
  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    final var g = painter.getGraphics();
    super.paintBase(painter, false, false);
    g.setColor(Color.BLACK);
    final var cntLeft = x + 86;
    final var cntTop = y + 31;
    final var cntW = 36;
    final var cntH = 12;
    final var cntRight = cntLeft + cntW;
    final var cntMid = cntTop + cntH / 2;
    final var clockY = cntTop + 3;
    final var resetY = cntTop + 9;
    IecDiagram.and(g, x + 60, y + 29, 16, 32, Direction.SOUTH, false);
    IecDiagram.block(g, cntLeft, cntTop, cntW, cntH, "CNT");
    IecDiagram.dynamicInput(g, cntLeft, clockY, Direction.EAST);
    IecDiagram.bubble(g, x + 70, y + 12);

    IecDiagram.wire(g, x + 50, y + 7, x + 50, y + 13);
    IecDiagram.wire(g, x + 70, y + 7, x + 70, y + 11);
    // Only the AND output, the clock, meets the wedge. MR enters the left face on its own.
    IecDiagram.wire(g, x + 60, y + 29, x + 60, clockY, cntLeft, clockY);
    IecDiagram.wire(g, x + 30, y + 7, x + 30, resetY, cntLeft, resetY);

    final var spine = x + 128;
    final var low = y + 48;
    final var high = y + 14;
    IecDiagram.bus(g, cntRight, cntMid, spine, cntMid, spine, low);
    // Pin 7 is right of the spine. The low run covers that tap instead of ending in the air.
    IecDiagram.bus(
        g,
        x + 10 - IecDiagram.BUS_OVERHANG,
        low,
        x + 130 + IecDiagram.BUS_OVERHANG,
        low);
    IecDiagram.bus(
        g,
        x + 90 - IecDiagram.BUS_OVERHANG,
        high,
        x + 150 + IecDiagram.BUS_OVERHANG,
        high);
    IecDiagram.bus(g, spine, cntMid, spine, high);

    IecDiagram.wire(g, x + 10, low, x + 10, y + 53);
    IecDiagram.wire(g, x + 30, low, x + 30, y + 53);
    IecDiagram.wire(g, x + 50, low, x + 50, y + 53);
    IecDiagram.wire(g, x + 70, low, x + 70, y + 53);
    IecDiagram.wire(g, x + 90, low, x + 90, y + 53);
    IecDiagram.wire(g, x + 110, low, x + 110, y + 53);
    IecDiagram.wire(g, x + 130, low, x + 130, y + 53);
    IecDiagram.wire(g, x + 90, y + 7, x + 90, high);
    IecDiagram.wire(g, x + 110, y + 7, x + 110, high);
    IecDiagram.wire(g, x + 130, y + 7, x + 130, high);
    IecDiagram.wire(g, x + 150, y + 7, x + 150, high);
  }

  private static Color stateColor(Value value) {
    if (containsBit(value, Value.ERROR)) return Value.ERROR.getColor();
    if (!value.isFullyDefined()) return Value.UNKNOWN.getColor();
    return Value.TRUE.getColor();
  }

  private static TtlRegisterData getStateData(InstanceState state) {
    var data = (TtlRegisterData) state.getData();
    if (data == null) {
      data = new TtlRegisterData(WIDTH);
      state.setData(data);
    }
    return data;
  }

  @Override
  public void propagateTtl(InstanceState state) {
    final var data = getStateData(state);
    final var cp0 = state.getPortValue(PORT_INDEX_CP0);
    final var cp1 = state.getPortValue(PORT_INDEX_CP1);
    final var cp0Rising = data.updateClock(cp0, 0, StdAttr.TRIG_RISING);
    final var cp1Falling = data.updateClock(cp1, 1, StdAttr.TRIG_FALLING);
    if (state.getPortValue(PORT_INDEX_MR) == Value.TRUE) {
      data.setValue(Value.createKnown(WIDTH, 0));
    } else if (cp0Rising && cp1 == Value.FALSE) {
      data.setValue(nextCount(data.getValue()));
    } else if (cp1Falling && cp0 == Value.TRUE) {
      data.setValue(nextCount(data.getValue()));
    }
    publish(state, data.getValue());
  }

  /**
   * Advances one decade count. An error anywhere makes the next count entirely error. A count that
   * is only unknown, or a defined value outside 0 to 9, stays unknown. A legal count increments
   * modulo 10.
   */
  private static Value nextCount(Value current) {
    if (containsBit(current, Value.ERROR)) return Value.createError(WIDTH);
    if (!current.isFullyDefined()) return Value.createUnknown(WIDTH);
    final var count = current.toLongValue();
    if (count > 9) return Value.createUnknown(WIDTH);
    return Value.createKnown(WIDTH, (count + 1) % DECADE);
  }

  private void publish(InstanceState state, Value count) {
    if (containsBit(count, Value.ERROR) || !count.isFullyDefined() || count.toLongValue() > 9) {
      final var bit = containsBit(count, Value.ERROR) ? Value.ERROR : Value.UNKNOWN;
      for (final var port : DECODED_PORTS) {
        state.setPort(port, bit, DELAY);
      }
      state.setPort(PORT_INDEX_Q5_9, bit, DELAY);
      return;
    }
    final var step = (int) count.toLongValue();
    for (var output = 0; output < DECODED_PORTS.length; output++) {
      state.setPort(DECODED_PORTS[output], output == step ? Value.TRUE : Value.FALSE, DELAY);
    }
    state.setPort(PORT_INDEX_Q5_9, step < 5 ? Value.TRUE : Value.FALSE, DELAY);
  }

  private static boolean containsBit(Value word, Value bit) {
    for (var i = 0; i < word.getWidth(); i++) {
      if (word.get(i) == bit) return true;
    }
    return false;
  }

  @Override
  public boolean checkForGatedClocks(netlistComponent comp) {
    return true;
  }

  @Override
  public int[] clockPinIndex(netlistComponent comp) {
    return new int[] {PORT_INDEX_CP0, PORT_INDEX_CP1};
  }

}
