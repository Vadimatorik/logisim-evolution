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
import com.cburch.logisim.util.GraphicsUtil;
import java.awt.Color;
import java.awt.Font;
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
    final var stageTop = y + 22;
    final var clockY = stageTop + 4;
    final var qY = stageTop + 8;
    final var resetY = stageTop + 12;
    // Right edges sit left of the output pins, so each Q runs right before it rises.
    final var aLeft = x + 36;
    final var dLeft = x + 56;
    final var bLeft = x + 96;
    final var cLeft = x + 116;
    final var aRight = aLeft + 8;
    final var dRight = dLeft + 10;
    final var bRight = bLeft + 8;
    final var cRight = cLeft + 8;
    stage(g, aLeft, stageTop, 8, "A");
    stage(g, dLeft, stageTop, 10, "D");
    stage(g, bLeft, stageTop, 8, "B");
    stage(g, cLeft, stageTop, 8, "C");
    final var andOut = x + 88;
    IecDiagram.and(g, andOut, resetY, 8, 8, Direction.EAST, false);

    // CKA drops on its pin, then enters A's clock. The wire stops beyond the bubble.
    IecDiagram.wire(g, x + 10, pinTop, x + 10, clockY, aLeft - IecDiagram.MARK, clockY);
    // CKB leaves the pin on a short stub and steps in off the left wall before the top rail.
    IecDiagram.wire(
        g, x + 10, pinBottom, x + 10, pinBottom - 6, x + 22, pinBottom - 6, x + 22, y + 15);
    IecDiagram.wire(
        g, x + 22, y + 15, x + 78, y + 15, x + 78, clockY, bLeft - IecDiagram.MARK, clockY);

    IecDiagram.wire(g, aRight, qY, x + 50, qY, x + 50, pinTop);
    IecDiagram.wire(g, dRight, qY, x + 70, qY, x + 70, pinTop);
    IecDiagram.wire(g, bRight, qY, x + 110, qY, x + 110, pinTop);
    IecDiagram.wire(g, x + 110, clockY, cLeft - IecDiagram.MARK, clockY);
    IecDiagram.node(g, x + 110, clockY);
    IecDiagram.wire(g, cRight, qY, x + 130, qY, x + 130, pinTop);
    // QC returns above the stages and drops onto D's clock bubble.
    final var dClock = dLeft - IecDiagram.MARK;
    IecDiagram.wire(g, dClock, y + 19, x + 130, y + 19);
    IecDiagram.wire(g, dClock, y + 19, dClock, clockY);
    IecDiagram.node(g, x + 130, y + 19);

    // Rises sit in the gap between D and the AND, off D's output column.
    IecDiagram.wire(
        g, x + 30, pinBottom, x + 30, y + 45, x + 74, y + 45, x + 74, y + 32, x + 80, y + 32);
    IecDiagram.wire(
        g, x + 50, pinBottom, x + 50, y + 49, x + 78, y + 49, x + 78, y + 36, x + 80, y + 36);
    // The AND output runs into B. The bus tap sits on that line.
    final var resetBus = y + 41;
    IecDiagram.wire(g, andOut, resetY, bLeft, resetY);
    IecDiagram.wire(g, x + 92, resetY, x + 92, resetBus);
    IecDiagram.wire(g, x + 32, resetBus, x + 108, resetBus);
    // A's reset rises beside the block instead of running out to the left wall.
    IecDiagram.wire(g, aLeft, resetY, x + 32, resetY, x + 32, resetBus);
    IecDiagram.wire(g, dLeft, resetY, x + 48, resetY, x + 48, resetBus);
    IecDiagram.wire(g, cLeft, resetY, x + 108, resetY, x + 108, resetBus);
    IecDiagram.node(g, x + 48, resetBus);
    IecDiagram.node(g, x + 92, resetY);
    IecDiagram.node(g, x + 92, resetBus);
  }

  /**
   * One toggle stage. Clock and reset are on the left; Q leaves the right at mid-height. Dialog 5
   * keeps the name clear of the clock wedge, which an auto-sized label in this box would cover.
   */
  private static void stage(Graphics g, int left, int top, int width, String name) {
    IecDiagram.block(g, left, top, width, 16, "");
    IecDiagram.dynamicInput(g, left, top + 4, Direction.EAST);
    IecDiagram.bubble(g, left - IecDiagram.MARK / 2, top + 4);
    final var previousFont = g.getFont();
    g.setFont(new Font(Font.DIALOG, Font.PLAIN, 5));
    GraphicsUtil.drawText(
        g,
        name,
        left + width / 2,
        top + 8,
        GraphicsUtil.H_CENTER,
        GraphicsUtil.V_CENTER_OVERALL);
    g.setFont(previousFont);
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
