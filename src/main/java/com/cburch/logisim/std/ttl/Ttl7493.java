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

public class Ttl7493 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "7493";

  public static final int PORT_INDEX_CKB = 0;
  public static final int PORT_INDEX_R0_1 = 1;
  public static final int PORT_INDEX_R0_2 = 2;
  public static final int PORT_INDEX_QC = 3;
  public static final int PORT_INDEX_QB = 4;
  public static final int PORT_INDEX_QD = 5;
  public static final int PORT_INDEX_QA = 6;
  public static final int PORT_INDEX_CKA = 7;

  private static final byte[] OUTPUT_PORTS = {8, 9, 11, 12};
  private static final byte[] UNUSED_PINS = {4, 6, 7, 13};
  private static final String[] PORT_NAMES = {
    "CKB (Clock B)",
    "R0(1) (Reset, active HIGH)",
    "R0(2) (Reset, active HIGH)",
    "QC",
    "QB",
    "QD",
    "QA",
    "CKA (Clock A)"
  };
  private static final BitWidth WIDTH = BitWidth.create(4);

  public Ttl7493() {
    super(
        _ID,
        (byte) 14,
        OUTPUT_PORTS,
        UNUSED_PINS,
        PORT_NAMES,
        (byte) 5,
        (byte) 10,
        null);
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    final var g = painter.getGraphics();
    super.paintBase(painter, false, false);
    g.setColor(Color.BLACK);
    drawStructure(g, x, y, height);
  }

  /**
   * Datasheet logic: stage A is a divide-by-two clocked by the falling edge of CKA. Stages B, C
   * and D are a divide-by-eight; CKB clocks B, QB clocks C and QC clocks D. QA is not tied to CKB.
   * R0(1) and R0(2) meet in an AND gate whose high output clears every stage.
   */
  private static void drawStructure(Graphics g, int x, int y, int height) {
    final var pinTop = y + PIN_HEIGHT;
    final var pinBottom = y + height - PIN_HEIGHT;
    final var stageTop = y + 19;
    final var stageH = 14;
    final var stageW = 12;
    final var aLeft = x + 22;
    final var dLeft = x + 40;
    final var bLeft = x + 86;
    final var cLeft = x + 108;
    final var aRight = aLeft + stageW;
    final var dRight = dLeft + stageW;
    final var bRight = bLeft + stageW;
    final var cRight = cLeft + stageW;
    stage(g, aLeft, stageTop, stageW, stageH, "A");
    stage(g, dLeft, stageTop, stageW, stageH, "D");
    stage(g, bLeft, stageTop, stageW, stageH, "B");
    stage(g, cLeft, stageTop, stageW, stageH, "C");

    // Clock and reset share the left face. Q leaves the right face, so the top and bottom stay clear.
    final var clockY = stageTop + 4;
    final var resetY = stageTop + 11;
    final var qRail = y + 11;
    final var clockRail = y + 13;
    // Right-hand Q leads and the QC return stay below the GND label.
    final var qLow = y + 15;
    final var returnRail = y + 17;
    final var resetRail = stageTop + stageH + 4;
    clockBubble(g, aLeft, clockY);
    clockBubble(g, dLeft, clockY);
    clockBubble(g, bLeft, clockY);
    clockBubble(g, cLeft, clockY);

    IecDiagram.wire(g, x + 10, pinTop, x + 10, clockY, aLeft - IecDiagram.MARK, clockY);
    // CKB leaves the shared pin column before it climbs to the rail above the stages.
    IecDiagram.wire(g, x + 10, pinBottom, x + 10, y + 42, x + 14, y + 42, x + 14, clockRail);
    IecDiagram.wire(g, x + 14, clockRail, x + 80, clockRail, x + 80, clockY, bLeft - IecDiagram.MARK, clockY);

    // Each Q runs right, then up. QA and QD use the high rail; QB and QC stay under GND.
    final var aStub = aRight + 3;
    IecDiagram.wire(g, aRight, clockY, aStub, clockY, aStub, qRail, x + 50, qRail, x + 50, pinTop);
    final var dStub = dRight + 6;
    IecDiagram.wire(g, dRight, clockY, dStub, clockY, dStub, qRail, x + 70, qRail, x + 70, pinTop);
    final var bTap = bRight + 4;
    IecDiagram.wire(g, bRight, clockY, cLeft - IecDiagram.MARK, clockY);
    IecDiagram.node(g, bTap, clockY);
    IecDiagram.wire(g, bTap, clockY, bTap, qLow, x + 110, qLow, x + 110, pinTop);
    final var cStub = cRight + 4;
    IecDiagram.wire(g, cRight, clockY, cStub, clockY, cStub, qLow, x + 130, qLow, x + 130, pinTop);
    IecDiagram.node(g, cStub, returnRail);
    // QC returns along the top of the stages and drops onto D's clock bubble.
    IecDiagram.wire(
        g, cStub, returnRail, dLeft - IecDiagram.MARK, returnRail, dLeft - IecDiagram.MARK, clockY);

    final var andOutX = x + 72;
    final var andOutY = y + 45;
    final var andLeft = andOutX - 12;
    IecDiagram.and(g, andOutX, andOutY, 12, 10, Direction.EAST, false);
    IecDiagram.wire(g, x + 30, pinBottom, x + 30, andOutY - 2, andLeft, andOutY - 2);
    IecDiagram.wire(g, x + 50, pinBottom, x + 50, andOutY + 2, andLeft, andOutY + 2);
    // Reset rail under the stages. Each stage takes it on the left face, below the clock.
    final var resetJoin = andOutX + 4;
    IecDiagram.wire(g, andOutX, andOutY, resetJoin, andOutY, resetJoin, resetRail);
    IecDiagram.wire(g, x + 16, resetRail, x + 104, resetRail);
    IecDiagram.node(g, resetJoin, resetRail);
    IecDiagram.wire(g, x + 16, resetRail, x + 16, resetY, aLeft, resetY);
    IecDiagram.wire(g, x + 36, resetRail, x + 36, resetY, dLeft, resetY);
    IecDiagram.wire(g, x + 78, resetRail, x + 78, resetY, bLeft, resetY);
    IecDiagram.wire(g, x + 104, resetRail, x + 104, resetY, cLeft, resetY);
  }

  /** One toggle stage. Clock is on the left; the name is the block center. */
  private static void stage(Graphics g, int left, int top, int width, int stageH, String name) {
    IecDiagram.block(g, left, top, width, stageH, name);
    IecDiagram.dynamicInput(g, left, top + 4, Direction.EAST);
  }

  /** Falling-edge clock. The bubble center is outside the left edge; the wire stops on its far side. */
  private static void clockBubble(Graphics g, int left, int clockY) {
    IecDiagram.bubble(g, left - IecDiagram.MARK / 2, clockY);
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
    final var clockATriggered =
        data.updateClock(state.getPortValue(PORT_INDEX_CKA), 0, StdAttr.TRIG_FALLING);
    final var clockBTriggered =
        data.updateClock(state.getPortValue(PORT_INDEX_CKB), 1, StdAttr.TRIG_FALLING);
    final var values = data.getValue().getAll();

    if (state.getPortValue(PORT_INDEX_R0_1) == Value.TRUE
        && state.getPortValue(PORT_INDEX_R0_2) == Value.TRUE) {
      data.setValue(Value.createKnown(WIDTH, 0));
    } else {
      if (clockATriggered) values[0] = values[0].not();
      if (clockBTriggered) {
        var carry = Value.TRUE;
        for (var i = 1; i < values.length; i++) {
          final var oldValue = values[i];
          values[i] = oldValue.xor(carry);
          carry = oldValue.and(carry);
        }
      }
      data.setValue(Value.create(values));
    }

    state.setPort(PORT_INDEX_QA, data.getValue().get(0), 4);
    state.setPort(PORT_INDEX_QB, data.getValue().get(1), 4);
    state.setPort(PORT_INDEX_QC, data.getValue().get(2), 4);
    state.setPort(PORT_INDEX_QD, data.getValue().get(3), 4);
  }

  @Override
  public boolean checkForGatedClocks(netlistComponent comp) {
    return true;
  }

  @Override
  public int[] clockPinIndex(netlistComponent comp) {
    return new int[] {PORT_INDEX_CKB, PORT_INDEX_CKA};
  }
}
