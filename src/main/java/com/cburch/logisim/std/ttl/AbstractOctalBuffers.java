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
import com.cburch.logisim.fpga.hdlgenerator.HdlGeneratorFactory;
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.instance.InstanceState;
import java.awt.Graphics;

/**
 * TTL 74x24x octal buffers and line drivers with three-state outputs
 * Model based on https://www.ti.com/product/SN74LS240 datasheet.
 */
public class AbstractOctalBuffers extends AbstractTtlGate {

  private boolean ch1OutputInverted, ch1EnableInverted, ch2OutputInverted, ch2EnableInverted;

  protected AbstractOctalBuffers(String name, byte pins, byte[] outputPorts, String[] ttlPortNames, HdlGeneratorFactory generator) {
    super(name, pins, outputPorts, ttlPortNames, generator);
  }

  public void setOutputInverted(boolean ch1Invert, boolean ch2Invert) {
    ch1OutputInverted = ch1Invert;
    ch2OutputInverted = ch2Invert;
  }

  public void setEnableInverted(boolean ch1Invert, boolean ch2Invert) {
    ch1EnableInverted = ch1Invert; // channel 1 enable always inverted in known chips
    ch2EnableInverted = ch2Invert;
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    final var g = painter.getGraphics();
    super.paintBase(painter, false, false);
    drawBuffers(g, x, y, height);
  }

  @Override
  public void propagateTtl(InstanceState state) {
    if (state.getPortValue(0) == (ch1EnableInverted ? Value.TRUE : Value.FALSE)) {
      // Channel 1 disabled
      state.setPort(16, Value.UNKNOWN, 1);
      state.setPort(14, Value.UNKNOWN, 1);
      state.setPort(12, Value.UNKNOWN, 1);
      state.setPort(10, Value.UNKNOWN, 1);
    } else if (ch1OutputInverted) {
      // Channel 1 enabled, inverted
      state.setPort(16, state.getPortValue(1).not(), 1);
      state.setPort(14, state.getPortValue(3).not(), 1);
      state.setPort(12, state.getPortValue(5).not(), 1);
      state.setPort(10, state.getPortValue(7).not(), 1);
    } else {
      // Channel 1 enabled, non-inverted
      state.setPort(16, state.getPortValue(1), 1);
      state.setPort(14, state.getPortValue(3), 1);
      state.setPort(12, state.getPortValue(5), 1);
      state.setPort(10, state.getPortValue(7), 1);
    }
    if (state.getPortValue(17) == (ch2EnableInverted ? Value.TRUE : Value.FALSE)) {
      // Channel 2 disabled
      state.setPort(8, Value.UNKNOWN, 1);
      state.setPort(6, Value.UNKNOWN, 1);
      state.setPort(4, Value.UNKNOWN, 1);
      state.setPort(2, Value.UNKNOWN, 1);
    } else if (ch2OutputInverted) {
      // Channel 2 enabled, inverted
      state.setPort(8, state.getPortValue(9).not(), 1);
      state.setPort(6, state.getPortValue(11).not(), 1);
      state.setPort(4, state.getPortValue(13).not(), 1);
      state.setPort(2, state.getPortValue(15).not(), 1);
    } else {
      // Channel 2 enabled, non-inverted
      state.setPort(8, state.getPortValue(9), 1);
      state.setPort(6, state.getPortValue(11), 1);
      state.setPort(4, state.getPortValue(13), 1);
      state.setPort(2, state.getPortValue(15), 1);
    }
  }

  /**
   * Each channel is a plain buffer on the enable pin, with a bubble when that enable is active
   * low. Its output is the shared rail. Each data buffer takes the rail on one slant.
   */
  private void drawBuffers(Graphics g, int x, int y, int height) {
    final var top = y + AbstractTtlGate.PIN_HEIGHT;
    final var bottom = y + height - AbstractTtlGate.PIN_HEIGHT;
    drawLowerChannel(g, x, y, height, top, bottom);
    drawUpperChannel(g, x, y, height, top, bottom);
  }

  /** Channel 1: inputs on the bottom, outputs on the top, enable from pin 1. */
  private void drawLowerChannel(Graphics g, int x, int y, int height, int top, int bottom) {
    final var depth = 6;
    final var span = 8;
    final var rail = y + height - 28;
    final var approach = y + height - 10;
    final var gateTipX = x + 20;
    final var gateTipY = y + height - 25;
    final var gateDepth = 8;
    IecDiagram.triangle(g, gateTipX, gateTipY, gateDepth, 5, Direction.NORTH);
    final var gateBase = IecDiagram.baseCenter(gateTipX, gateTipY, gateDepth, Direction.NORTH);
    if (ch1EnableInverted) {
      IecDiagram.bubble(g, gateBase[0], gateBase[1] + IecDiagram.MARK / 2);
      IecDiagram.wire(
          g, x + 10, bottom, x + 10, approach, gateBase[0], approach, gateBase[0], gateBase[1] + IecDiagram.MARK);
    } else {
      IecDiagram.wire(g, x + 10, bottom, x + 10, approach, gateBase[0], approach, gateBase[0], gateBase[1]);
    }
    final var lastLead = IecDiagram.leadEnd(x + 160, y + height - 22, depth, span, Direction.NORTH, false);
    IecDiagram.wire(g, gateTipX, gateTipY, gateTipX, rail, lastLead[0], rail);
    for (var i = x + 30; i < x + 190; i += 40) {
      final var tipX = i + 10;
      final var tipY = y + height - 22;
      drawDataBuffer(g, tipX, tipY, Direction.NORTH, false, ch1OutputInverted);
      final var base = IecDiagram.baseCenter(tipX, tipY, depth, Direction.NORTH);
      IecDiagram.wire(g, i, bottom, i, approach, base[0], approach, base[0], base[1]);
      final var lead = IecDiagram.leadEnd(tipX, tipY, depth, span, Direction.NORTH, false);
      if (i < x + 150) IecDiagram.node(g, lead[0], rail);
      IecDiagram.wire(g, lead[0], rail, lead[0], lead[1]);
      final var out = IecDiagram.outputContact(tipX, tipY, Direction.NORTH, ch1OutputInverted);
      IecDiagram.wire(g, out[0], out[1], out[0], y + 10, i + 20, y + 10, i + 20, top);
    }
  }

  /** Channel 2: inputs on the top, outputs on the bottom, enable from pin 19. */
  private void drawUpperChannel(Graphics g, int x, int y, int height, int top, int bottom) {
    final var depth = 6;
    final var span = 8;
    final var rail = y + 28;
    final var gateTipX = x + 30;
    final var gateTipY = y + 25;
    final var gateDepth = 8;
    IecDiagram.triangle(g, gateTipX, gateTipY, gateDepth, 5, Direction.SOUTH);
    final var gateBase = IecDiagram.baseCenter(gateTipX, gateTipY, gateDepth, Direction.SOUTH);
    if (ch2EnableInverted) {
      IecDiagram.bubble(g, gateBase[0], gateBase[1] - IecDiagram.MARK / 2);
      IecDiagram.wire(g, x + 30, top, x + 30, gateBase[1] - IecDiagram.MARK);
    } else {
      IecDiagram.wire(g, x + 30, top, x + 30, gateBase[1]);
    }
    final var lastLead = IecDiagram.leadEnd(x + 180, y + 22, depth, span, Direction.SOUTH, true);
    IecDiagram.wire(g, gateTipX, gateTipY, gateTipX, rail, lastLead[0], rail);
    for (var i = x + 70; i < x + 230; i += 40) {
      final var tipX = i - 10;
      final var tipY = y + 22;
      drawDataBuffer(g, tipX, tipY, Direction.SOUTH, true, ch2OutputInverted);
      final var base = IecDiagram.baseCenter(tipX, tipY, depth, Direction.SOUTH);
      IecDiagram.wire(g, i, top, i, y + 10, base[0], y + 10, base[0], base[1]);
      final var lead = IecDiagram.leadEnd(tipX, tipY, depth, span, Direction.SOUTH, true);
      if (i < x + 190) IecDiagram.node(g, lead[0], rail);
      IecDiagram.wire(g, lead[0], rail, lead[0], lead[1]);
      final var out = IecDiagram.outputContact(tipX, tipY, Direction.SOUTH, ch2OutputInverted);
      IecDiagram.wire(g, out[0], out[1], out[0], y + height - 10, i - 20, y + height - 10, i - 20, bottom);
    }
  }

  private static void drawDataBuffer(
      Graphics g,
      int tipX,
      int tipY,
      Direction facing,
      boolean controlPositive,
      boolean outputInverted) {
    final var depth = 6;
    final var span = 8;
    if (outputInverted) {
      IecDiagram.controlledInverter(g, tipX, tipY, depth, span, facing, controlPositive);
    } else {
      IecDiagram.controlledBuffer(g, tipX, tipY, depth, span, facing, controlPositive);
    }
  }

}
