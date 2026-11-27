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
import com.cburch.logisim.data.Value;
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.instance.InstanceState;
import java.awt.Graphics;

public class Ttl74283 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "74283";

  public Ttl74283() {
    super(
        _ID,
        (byte) 16,
        new byte[] {1, 4, 9, 10, 13},
        new String[] {
          "∑2", "B2", "A2", "∑1", "A1", "B1", "CIN", "C4", "∑4", "B4", "A4", "∑3", "A3", "B3"
        },
        new Ttl74283HdlGenerator());
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    final var g = painter.getGraphics();
    super.paintBase(painter, false, false);
    final var top = y + PIN_HEIGHT;
    final var bottom = y + height - PIN_HEIGHT;
    // Two inputs on the pin face. Sum and carry leave the opposite face on those same x.
    final var cellW = 16;
    final var cellH = 7;
    final var topRow = y + 17;
    final var botRow = y + 36;
    // Each adder sits on the center of its own pins: sum and the two operands.
    final var s2 = x + 22;
    final var s3 = x + 42;
    final var s1 = x + 82;
    final var s4 = x + 102;
    IecDiagram.block(g, s3, topRow, cellW, cellH, "Σ3");
    IecDiagram.block(g, s4, topRow, cellW, cellH, "Σ4");
    IecDiagram.block(g, s2, botRow, cellW, cellH, "Σ2");
    IecDiagram.block(g, s1, botRow, cellW, cellH, "Σ1");
    IecDiagram.block(g, x + 112, y + 28, cellW, 12, "CLA");

    final var busY = y + 30;
    final var s2InL = s2 + 4;
    final var s2InR = s2 + 12;
    final var s1InL = s1 + 4;
    final var s1InR = s1 + 12;
    final var s3InL = s3 + 4;
    final var s3InR = s3 + 12;
    final var s4InL = s4 + 4;
    final var s4InR = s4 + 12;
    IecDiagram.bus(g, s2InR - IecDiagram.BUS_OVERHANG, busY, x + 112, busY);
    IecDiagram.bus(g, s2InR, botRow, s2InR, busY);
    IecDiagram.bus(g, s3InL, topRow + cellH, s3InL, busY);
    IecDiagram.bus(g, s1InR, botRow, s1InR, busY);
    IecDiagram.bus(g, s4InL, topRow + cellH, s4InL, busY);

    // Same elbow on every input: pin, near or far lane, across, into the pin face.
    final var topNear = top + 4;
    final var topFar = top + 7;
    final var botNear = bottom - 4;
    final var botFar = bottom - 7;
    final var sumLane = y + 33;
    final var sumDrop = y + 26;
    wireInput(g, x + 30, bottom, botFar, s2InL, botRow + cellH);
    wireInput(g, x + 50, bottom, botNear, s2InR, botRow + cellH);
    IecDiagram.wire(g, s2InL, botRow, s2InL, sumLane, x + 10, sumLane, x + 10, bottom);
    wireInput(g, x + 90, bottom, botFar, s1InL, botRow + cellH);
    wireInput(g, x + 110, bottom, botNear, s1InR, botRow + cellH);
    IecDiagram.wire(g, s1InL, botRow, s1InL, sumLane, x + 70, sumLane, x + 70, bottom);

    wireInput(g, x + 50, top, topNear, s3InR, topRow);
    wireInput(g, x + 30, top, topFar, s3InL, topRow);
    IecDiagram.wire(g, s3InR, topRow + cellH, s3InR, sumDrop, x + 70, sumDrop, x + 70, top);
    wireInput(g, x + 90, top, topFar, s4InL, topRow);
    wireInput(g, x + 110, top, topNear, s4InR, topRow);
    IecDiagram.wire(g, s4InR, topRow + cellH, s4InR, sumDrop, x + 130, sumDrop, x + 130, top);

    IecDiagram.wire(g, x + 150, top, x + 150, y + 34, x + 128, y + 34);
    IecDiagram.wire(g, x + 130, bottom, x + 130, y + 44, x + 120, y + 44, x + 120, y + 40);
  }

  /** Pin to a lane, across to the input, then into the block face. */
  private static void wireInput(
      Graphics g, int pinX, int pinY, int laneY, int inputX, int faceY) {
    IecDiagram.wire(g, pinX, pinY, pinX, laneY, inputX, laneY, inputX, faceY);
  }

  @Override
  public void propagateTtl(InstanceState state) {
    final var A1 = state.getPortValue(4) == Value.TRUE ? (byte) 1 : 0;
    final var A2 = state.getPortValue(2) == Value.TRUE ? (byte) 2 : 0;
    final var A3 = state.getPortValue(12) == Value.TRUE ? (byte) 4 : 0;
    final var A4 = state.getPortValue(10) == Value.TRUE ? (byte) 8 : 0;
    final var B1 = state.getPortValue(5) == Value.TRUE ? (byte) 1 : 0;
    final var B2 = state.getPortValue(1) == Value.TRUE ? (byte) 2 : 0;
    final var B3 = state.getPortValue(13) == Value.TRUE ? (byte) 4 : 0;
    final var B4 = state.getPortValue(9) == Value.TRUE ? (byte) 8 : 0;
    final var CIN = state.getPortValue(6) == Value.TRUE ? (byte) 1 : 0;
    final var sum = (byte) (A1 + A2 + A3 + A4 + B1 + B2 + B3 + B4 + CIN);
    final var output = Value.createKnown(BitWidth.create(5), sum);
    state.setPort(3, output.get(0), 1);
    state.setPort(0, output.get(1), 1);
    state.setPort(11, output.get(2), 1);
    state.setPort(8, output.get(3), 1);
    state.setPort(7, output.get(4), 1);
  }
}
