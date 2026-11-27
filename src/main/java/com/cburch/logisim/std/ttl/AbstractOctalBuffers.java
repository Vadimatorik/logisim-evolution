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

  private void drawBuffers(Graphics g, int x, int y, int height) {
    final var top = y + AbstractTtlGate.PIN_HEIGHT;
    final var bottom = y + height - AbstractTtlGate.PIN_HEIGHT;
    final var rail1 = y + height - 28;
    if (ch1EnableInverted) {
      IecDiagram.bubble(g, x + 20, y + height - 15);
      IecDiagram.wire(g, x + 10, bottom, x + 10, y + height - 10, x + 18, y + height - 10);
      IecDiagram.wire(g, x + 22, y + height - 15, x + 20, rail1);
    } else {
      IecDiagram.wire(g, x + 10, bottom, x + 10, y + height - 10, x + 20, y + height - 10, x + 20, rail1);
    }
    IecDiagram.wire(g, x + 20, rail1, x + 155, rail1);
    for (var i = x + 30; i < x + 190; i += 40) {
      IecDiagram.triangle(g, i + 10, y + height - 22, 6, 4, Direction.NORTH);
      IecDiagram.wire(g, i, bottom, i, y + height - 10, i + 10, y + height - 10, i + 10, y + height - 28);
      if (i < x + 150) IecDiagram.node(g, i + 5, rail1);
      IecDiagram.wire(g, i + 5, rail1, i + 8, y + height - 20);
      if (ch1OutputInverted) {
        IecDiagram.bubble(g, i + 10, y + height - 24);
        IecDiagram.wire(g, i + 10, y + height - 25, i + 10, y + 10, i + 20, y + 10, i + 20, top);
      } else {
        IecDiagram.wire(g, i + 10, y + height - 22, i + 10, y + 10, i + 20, y + 10, i + 20, top);
      }
    }
    final var rail2 = y + 28;
    if (ch2EnableInverted) {
      IecDiagram.bubble(g, x + 30, y + 15);
      IecDiagram.wire(g, x + 30, top, x + 30, y + 13);
      IecDiagram.wire(g, x + 30, y + 17, x + 30, rail2);
    } else {
      IecDiagram.wire(g, x + 30, top, x + 30, rail2);
    }
    IecDiagram.wire(g, x + 30, rail2, x + 175, rail2);
    for (var i = x + 70; i < x + 230; i += 40) {
      IecDiagram.triangle(g, i - 10, y + 22, 6, 4, Direction.SOUTH);
      IecDiagram.wire(g, i, top, i, y + 10, i - 10, y + 10, i - 10, y + 16);
      if (i < x + 190) IecDiagram.node(g, i - 15, rail2);
      IecDiagram.wire(g, i - 15, rail2, i - 12, y + 20);
      if (ch2OutputInverted) {
        IecDiagram.bubble(g, i - 10, y + 24);
        IecDiagram.wire(g, i - 10, y + 25, i - 10, y + height - 10, i - 20, y + height - 10, i - 20, bottom);
      } else {
        IecDiagram.wire(g, i - 10, y + 22, i - 10, y + height - 10, i - 20, y + height - 10, i - 20, bottom);
      }
    }
  }

}
