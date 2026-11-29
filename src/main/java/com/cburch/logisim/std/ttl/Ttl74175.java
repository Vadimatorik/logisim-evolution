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
import java.awt.Graphics;

public class Ttl74175 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "74175";

  public Ttl74175() {
    super(
        _ID,
        (byte) 16,
        new byte[] {2, 3, 6, 7, 10, 11, 14, 15},
        new String[] {
          "nCLR", "Q1", "nQ1", "D1", "D2", "nQ2", "Q2", "CLK", "Q3", "nQ3", "D3", "D4", "nQ4", "Q4"
        },
        new Ttl74175HdlGenerator());
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    final var g = painter.getGraphics();
    super.paintBase(painter, false, false);
    drawFlops(g, x, y, height);
  }

  @Override
  public void propagateTtl(InstanceState state) {
    var data = (TtlRegisterData) state.getData();
    if (data == null) {
      // changed = true;
      data = new TtlRegisterData(BitWidth.create(4));
      state.setData(data);
    }
    var triggered = data.updateClock(state.getPortValue(7));
    if (state.getPortValue(0) == Value.FALSE) {
      data.setValue(Value.createKnown(data.getWidth(), 0));
    } else if (triggered) {
      Value[] vals = data.getValue().getAll();
      vals[0] = state.getPortValue(3);
      vals[1] = state.getPortValue(4);
      vals[2] = state.getPortValue(10);
      vals[3] = state.getPortValue(11);
      data.setValue(Value.create(vals));
    }
    state.setPort(1, data.getValue().get(0), 8);
    state.setPort(2, data.getValue().get(0).not(), 8);
    state.setPort(6, data.getValue().get(1), 8);
    state.setPort(5, data.getValue().get(1).not(), 8);
    state.setPort(8, data.getValue().get(2), 8);
    state.setPort(9, data.getValue().get(2).not(), 8);
    state.setPort(13, data.getValue().get(3), 8);
    state.setPort(12, data.getValue().get(3).not(), 8);
  }

  /**
   * Four D flip-flops. Pin 1 (nCLR) is the shared active-low clear, pin 9 is the shared clock.
   * Q and nQ face their own pins, so the right-hand pair is mirrored.
   */
  private void drawFlops(Graphics g, int x, int y, int height) {
    final int pinTop = y + AbstractTtlGate.PIN_HEIGHT;
    final int pinBot = y + height - AbstractTtlGate.PIN_HEIGHT;
    final int bw = 14;
    final int bh = 12;
    final int upper = y + 12;
    final int lower = y + 38;
    final int left = x + 54;
    final int right = x + 92;
    // The clear rails sit two pixels past the bubbles, so the circle stays clear of the block.
    final int clearUpper = upper + bh + 4;
    final int clearLower = lower - 4;
    final int clearDrop = x + 120;
    final int clockX = x + 80;
    final int clockLane = y + 31;
    final int upperClock = upper + 8;
    final int lowerClock = lower + 5;

    drawFlipFlop(g, left, upper, bw, bh, true, false);
    drawFlipFlop(g, right, upper, bw, bh, false, false);
    drawFlipFlop(g, left, lower, bw, bh, true, true);
    drawFlipFlop(g, right, lower, bw, bh, false, true);

    // nCLR steps off pin 1 before the Vcc label, then runs under the upper pair.
    IecDiagram.wire(g, x + 10, pinTop, x + 24, pinTop, x + 24, clearUpper, clearDrop, clearUpper);
    IecDiagram.wire(g, clearDrop, clearUpper, clearDrop, clearLower, left + bw / 2, clearLower);
    IecDiagram.wire(g, left + bw / 2, upper + bh + IecDiagram.MARK, left + bw / 2, clearUpper);
    IecDiagram.wire(g, right + bw / 2, upper + bh + IecDiagram.MARK, right + bw / 2, clearUpper);
    IecDiagram.wire(g, left + bw / 2, lower - IecDiagram.MARK, left + bw / 2, clearLower);
    IecDiagram.wire(g, right + bw / 2, lower - IecDiagram.MARK, right + bw / 2, clearLower);
    IecDiagram.node(g, left + bw / 2, clearUpper);
    IecDiagram.node(g, right + bw / 2, clearUpper);
    IecDiagram.node(g, left + bw / 2, clearLower);
    IecDiagram.node(g, right + bw / 2, clearLower);

    // CLK rises on pin 9 and crosses to the bus in the gap between the rows.
    IecDiagram.wire(g, x + 10, pinBot, x + 10, clockLane, clockX, clockLane);
    IecDiagram.wire(g, clockX, upperClock, clockX, lowerClock);
    IecDiagram.wire(g, left + bw, upperClock, clockX, upperClock, right, upperClock);
    IecDiagram.wire(g, left + bw, lowerClock, clockX, lowerClock, right, lowerClock);
    IecDiagram.node(g, clockX, clockLane);
    IecDiagram.node(g, clockX, upperClock);
    IecDiagram.node(g, clockX, lowerClock);

    wirePin(g, x + 30, pinTop, left, upper + 9);
    wirePin(g, x + 50, pinTop, left - IecDiagram.MARK, upper + 3);
    wirePin(g, x + 70, pinTop, left + bw, upper + 3);
    wirePin(g, x + 90, pinTop, right, upper + 3);
    wirePin(g, x + 110, pinTop, right + bw + IecDiagram.MARK, upper + 3);
    wirePin(g, x + 130, pinTop, right + bw, upper + 9);
    wirePin(g, x + 30, pinBot, left, lower + 3);
    wirePin(g, x + 50, pinBot, left - IecDiagram.MARK, lower + 9);
    wirePin(g, x + 70, pinBot, left + bw, lower + 3);
    wirePin(g, x + 90, pinBot, right, lower + 3);
    wirePin(g, x + 110, pinBot, right + bw + IecDiagram.MARK, lower + 9);
    wirePin(g, x + 130, pinBot, right + bw, lower + 3);
  }

  /** One flip-flop. {@code outputsLeft} puts Q and nQ on the left edge and D on the right. */
  private static void drawFlipFlop(
      Graphics g,
      int left,
      int top,
      int width,
      int height,
      boolean outputsLeft,
      boolean pinsBelow) {
    final int right = left + width;
    final int near = pinsBelow ? top + 9 : top + 3;
    final int far = pinsBelow ? top + 3 : top + 9;
    final int clockY = pinsBelow ? top + 5 : top + 8;
    final int qX = outputsLeft ? left : right;
    final int dX = outputsLeft ? right : left;
    final int nqX = outputsLeft ? left - IecDiagram.MARK / 2 : right + IecDiagram.MARK / 2;
    IecDiagram.block(
        g,
        left,
        top,
        width,
        height,
        "",
        new IecDiagram.Contact(qX, far, "Q"),
        new IecDiagram.Contact(dX, near, "D"));
    IecDiagram.bubble(g, nqX, near);
    final int clearY = pinsBelow ? top - IecDiagram.MARK / 2 : top + height + IecDiagram.MARK / 2;
    IecDiagram.bubble(g, left + width / 2, clearY);
    IecDiagram.dynamicInput(
        g, outputsLeft ? right : left, clockY, outputsLeft ? Direction.WEST : Direction.EAST);
  }

  /** Orthogonal stub from a block edge to the pin column. */
  private static void wirePin(Graphics g, int pinX, int pinY, int edgeX, int edgeY) {
    if (pinX == edgeX) {
      IecDiagram.wire(g, pinX, pinY, edgeX, edgeY);
      return;
    }
    IecDiagram.wire(g, edgeX, edgeY, pinX, edgeY, pinX, pinY);
  }

  @Override
  public boolean checkForGatedClocks(netlistComponent comp) {
    return true;
  }

  @Override
  public int[] clockPinIndex(netlistComponent comp) {
    return new int[] {7};
  }
}
