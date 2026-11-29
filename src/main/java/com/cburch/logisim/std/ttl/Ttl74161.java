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
import com.cburch.logisim.instance.InstancePoker;
import com.cburch.logisim.instance.InstanceState;
import com.cburch.logisim.instance.StdAttr;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseEvent;

public class Ttl74161 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "74161";

  public static final int PORT_INDEX_nCLR = 0;
  public static final int PORT_INDEX_CLK = 1;
  public static final int PORT_INDEX_A = 2;
  public static final int PORT_INDEX_B = 3;
  public static final int PORT_INDEX_C = 4;
  public static final int PORT_INDEX_D = 5;
  public static final int PORT_INDEX_EnP = 6;
  public static final int PORT_INDEX_nLOAD = 7;
  public static final int PORT_INDEX_EnT = 8;
  public static final int PORT_INDEX_QD = 9;
  public static final int PORT_INDEX_QC = 10;
  public static final int PORT_INDEX_QB = 11;
  public static final int PORT_INDEX_QA = 12;
  public static final int PORT_INDEX_RC0 = 13;
  private static final String[] PORT_NAMES = {
    "MR/CLR (Reset, active LOW)",
    "CP/CLK (Clock)",
    "D0/A",
    "D1/B",
    "D2/C",
    "D3/D",
    "CE/ENP (Count Enable)",
    "PE/LOAD (Parallel Enable, active LOW)",
    "CET/ENT (Count Enable Carry)",
    "Q3/QD",
    "Q2/QC",
    "A1/QB",
    "A0/QA",
    "TC/RC0 (Terminal Count)"
  };
  private static final byte[] OUTPUT_PORTS = {11, 12, 13, 14, 15};

  /** Counter block. A click on a vertical slice toggles Q0..Q3 from left to right. */
  private static final int COUNTER_LEFT = 13;

  private static final int COUNTER_TOP = 28;
  private static final int COUNTER_RIGHT = 137;
  private static final int COUNTER_BOTTOM = 38;
  private static final int[] BIT_SPLIT = {13, 44, 75, 106, 137};

  public Ttl74161() {
    super(_ID, (byte) 16, OUTPUT_PORTS, PORT_NAMES, null);
    super.setInstancePoker(Poker.class);
  }

  public Ttl74161(String name) {
    super(name, (byte) 16, OUTPUT_PORTS, PORT_NAMES, null);
    super.setInstancePoker(Poker.class);
  }

  public static class Poker extends InstancePoker {
    boolean isPressed = true;

    private boolean isInside(InstanceState state, MouseEvent e) {
      final var p = getTranslatedTtlXY(state, e);
      return bitAt(p.x, p.y) >= 0;
    }

    private int getIndex(InstanceState state, MouseEvent e) {
      final var p = getTranslatedTtlXY(state, e);
      final var bit = bitAt(p.x, p.y);
      return bit < 0 ? 0 : bit;
    }

    /** Four vertical slices of the counter, one per Q, so a click still toggles that bit. */
    private static int bitAt(int px, int py) {
      if (py < COUNTER_TOP || py > COUNTER_BOTTOM) return -1;
      if (px < COUNTER_LEFT || px > COUNTER_RIGHT) return -1;
      for (var bit = 0; bit < BIT_SPLIT.length - 1; bit++) {
        final var right = bit == BIT_SPLIT.length - 2 ? COUNTER_RIGHT : BIT_SPLIT[bit + 1] - 1;
        if (px <= right) return bit;
      }
      return -1;
    }

    @Override
    public void mousePressed(InstanceState state, MouseEvent e) {
      isPressed = isInside(state, e);
    }

    @Override
    public void mouseReleased(InstanceState state, MouseEvent e) {
      if (!state.getAttributeValue(TtlLibrary.DRAW_INTERNAL_STRUCTURE)) return;
      if (isPressed && isInside(state, e)) {
        var index = getIndex(state, e);
        final var data = (TtlRegisterData) state.getData();
        if (data == null) return;
        var current = data.getValue().toLongValue();
        final var bitValue = 1L << index;
        current ^= bitValue;
        updateState(state, current);
      }
      isPressed = false;
    }
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    final var g = painter.getGraphics();
    super.paintBase(painter, false, false);
    g.setColor(Color.BLACK);
    drawCounter(g, x, y, height);
  }

  /**
   * One counter. Inputs sit on the bottom, outputs on the top. D and Q are buses. CEP and CET meet
   * in the enable gate; the carry output and CET meet in the terminal-count gate.
   */
  private static void drawCounter(Graphics g, int x, int y, int height) {
    final var pinTop = y + AbstractTtlGate.PIN_HEIGHT;
    final var pinBottom = y + height - AbstractTtlGate.PIN_HEIGHT;
    final var counterLeft = x + COUNTER_LEFT;
    final var counterTop = y + COUNTER_TOP;
    final var counterBottom = y + COUNTER_BOTTOM;

    final var counterWidth = COUNTER_RIGHT - COUNTER_LEFT;
    final var counterHeight = COUNTER_BOTTOM - COUNTER_TOP;
    IecDiagram.block(g, counterLeft, counterTop, counterWidth, counterHeight, "COUNTER");
    IecDiagram.dynamicInput(g, x + 30, counterBottom, Direction.NORTH);
    IecDiagram.and(g, x + 30, y + 11, 9, 10, Direction.NORTH, false);
    // Under the counter and right of the D bus, so the top stays off the block.
    final var enableOutX = x + 118;
    final var enableOutY = y + 44;
    final var enableRight = enableOutX + 8;
    IecDiagram.and(g, enableOutX, enableOutY, 8, 8, Direction.WEST, false);

    IecDiagram.wire(g, x + 30, y + 11, x + 30, pinTop);
    IecDiagram.wire(g, x + 28, y + 20, x + 28, counterTop);
    IecDiagram.wire(g, x + 32, y + 24, x + 32, y + 20);
    // ENT drops past the counter and enters the right face. The vertical crosses the load wire.
    final var entBend = x + 141;
    IecDiagram.wire(g, x + 32, y + 24, entBend, y + 24);
    IecDiagram.wire(g, x + 130, pinTop, x + 130, y + 24);
    IecDiagram.node(g, x + 130, y + 24);
    IecDiagram.wire(g, entBend, y + 24, entBend, enableOutY, enableRight, enableOutY);

    // Q0 slants inward, so the rail starts inside that pin. The drop meets the rail on a 45°
    // bend and still crosses ENT; that wire does not join the bus.
    final var qBusY = y + 16;
    final var qStem = x + 120;
    final var firstQ = x + 50;
    final var lastQ = x + 110;
    final var qLeft = firstQ + IecDiagram.BUS_TAP - IecDiagram.BUS_OVERHANG;
    final var qBend = IecDiagram.busBend(qStem, qBusY, Direction.EAST, Direction.SOUTH);
    IecDiagram.bus(g, qLeft, qBusY, qBend[0], qBend[1], qBend[2], qBend[3], qStem, counterTop);
    for (var px = firstQ; px <= lastQ; px += 20) {
      final var closing = px == firstQ;
      final var joint = px + (closing ? IecDiagram.BUS_TAP : -IecDiagram.BUS_TAP);
      final var end = IecDiagram.busTap(g, joint, qBusY, Direction.NORTH, !closing);
      IecDiagram.wire(g, end[0], end[1], px, pinTop);
    }

    // Same clearance as the Q rail. Each pin rises clear of the package, then a tap slants into
    // the rail. D3 slants inward, so the rail stops short of that pin.
    final var dBusY = pinBottom - (qBusY - pinTop);
    final var dStem = x + 44;
    final var firstD = x + 50;
    final var lastD = x + 110;
    final var dRight = lastD - IecDiagram.BUS_TAP + IecDiagram.BUS_OVERHANG;
    final var dBend = IecDiagram.busBend(dStem, dBusY, Direction.SOUTH, Direction.EAST);
    IecDiagram.bus(g, dStem, counterBottom, dBend[0], dBend[1], dBend[2], dBend[3], dRight, dBusY);
    for (var px = firstD; px <= lastD; px += 20) {
      final var closing = px == lastD;
      final var joint = px + (closing ? -IecDiagram.BUS_TAP : IecDiagram.BUS_TAP);
      final var end = IecDiagram.busTap(g, joint, dBusY, Direction.SOUTH, !closing);
      IecDiagram.wire(g, end[0], end[1], px, pinBottom);
    }

    final var bubbleY = counterBottom + IecDiagram.MARK / 2;
    final var bubbleFar = counterBottom + IecDiagram.MARK;
    IecDiagram.bubble(g, x + 17, bubbleY);
    IecDiagram.wire(g, x + 10, pinBottom, x + 10, y + 48, x + 17, y + 48, x + 17, bubbleFar);
    IecDiagram.wire(g, x + 30, pinBottom, x + 30, counterBottom);

    IecDiagram.bubble(g, x + 132, bubbleY);
    // Pin 9 stays on its column. The wire stops on the far side of the bubble, above ENT.
    final var loadLane = y + 42;
    IecDiagram.wire(g, x + 150, pinTop, x + 150, loadLane, x + 132, loadLane, x + 132, bubbleFar);

    // Beside the gate: a short step left, then straight up into the counter.
    final var enableRise = enableOutX - 4;
    IecDiagram.wire(g, enableOutX, enableOutY, enableRise, enableOutY, enableRise, counterBottom);
    IecDiagram.wire(g, x + 130, pinBottom, x + 130, y + 46, enableRight, y + 46);
  }

  public static void updateState(InstanceState state, Long value) {
    var data = getStateData(state);

    data.setValue(Value.createKnown(BitWidth.create(4), value));
    final var vA = data.getValue().get(0);
    final var vB = data.getValue().get(1);
    final var vC = data.getValue().get(2);
    final var vD = data.getValue().get(3);

    state.setPort(PORT_INDEX_QA, vA, 1);
    state.setPort(PORT_INDEX_QB, vB, 1);
    state.setPort(PORT_INDEX_QC, vC, 1);
    state.setPort(PORT_INDEX_QD, vD, 1);

    // RC0 = QA AND QB AND QC AND QD AND ENT
    state.setPort(
        PORT_INDEX_RC0, state.getPortValue(PORT_INDEX_EnT).and(vA).and(vB).and(vC).and(vD), 1);
  }

  public static TtlRegisterData getStateData(InstanceState state) {
    var data = (TtlRegisterData) state.getData();
    if (data == null) {
      data = new TtlRegisterData(BitWidth.create(4));
      state.setData(data);
    }
    return data;
  }

  @Override
  public void propagateTtl(InstanceState state) {
    var data = getStateData(state);
    final var triggered = data.updateClock(state.getPortValue(PORT_INDEX_CLK), StdAttr.TRIG_RISING);
    final var nClear = state.getPortValue(PORT_INDEX_nCLR).toLongValue();
    var counter = data.getValue().toLongValue();

    if (nClear == 0) {
      counter = 0;
    } else if (triggered) {
      final var nLoad = state.getPortValue(PORT_INDEX_nLOAD);
      if (nLoad.toLongValue() == 0) {
        counter = state.getPortValue(PORT_INDEX_A).toLongValue();
        counter += state.getPortValue(PORT_INDEX_B).toLongValue() << 1;
        counter += state.getPortValue(PORT_INDEX_C).toLongValue() << 2;
        counter += state.getPortValue(PORT_INDEX_D).toLongValue() << 3;
      } else {
        final var enpAndEnt =
            state
                .getPortValue(PORT_INDEX_EnP)
                .and(state.getPortValue(PORT_INDEX_EnT))
                .toLongValue();
        if (enpAndEnt == 1) {
          counter++;
          if (counter > 15) {
            counter = 0;
          }
        }
      }
    }
    updateState(state, counter);
  }

  @Override
  public boolean checkForGatedClocks(netlistComponent comp) {
    return true;
  }

  @Override
  public int[] clockPinIndex(netlistComponent comp) {
    return new int[] {1};
  }
}
