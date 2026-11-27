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
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.instance.InstanceState;

/** TTL 74x10: triple 3-input NAND gate */
public class Ttl7410 extends AbstractTtlGate {
  /**
   * Unique identifier of the tool, used as reference in project files. Do NOT change as it will
   * prevent project files from loading.
   *
   * <p>Identifier value must MUST be unique string among all tools.
   */
  public static final String _ID = "7410";

  private boolean inverted = true;
  private boolean isAND = true;

  private static final byte pinCount = 14;
  private static final byte[] outPorts = {6, 8, 12};

  public Ttl7410() {
    super(_ID, pinCount, outPorts, new Ttl7410HdlGenerator(true, true));
  }

  public Ttl7410(String val, boolean inverted) {
    super(val, pinCount, outPorts, new Ttl7410HdlGenerator(inverted, true));
    this.inverted = inverted;
  }

  public Ttl7410(String val, boolean inverted, boolean isOR) {
    super(val, pinCount, outPorts, new Ttl7410HdlGenerator(inverted, !isOR));
    this.inverted = inverted;
    isAND = !isOR;
  }

  @Override
  public void paintInternal(InstancePainter painter, int x, int y, int height, boolean up) {
    super.paintBase(painter, false, false);
    final var g = painter.getGraphics();
    final var top = y + AbstractTtlGate.PIN_HEIGHT;
    final var bottom = y + height - AbstractTtlGate.PIN_HEIGHT;
    paintTriple(g, x + 45, y + 20);
    paintTriple(g, x + 125, y + 20);
    paintTriple(g, x + 105, y + 40);
    final var leave = inverted ? IecDiagram.MARK / 2 : 0;
    IecDiagram.wire(g, x + 45 + leave, y + 20, x + 50, y + 20, x + 50, top);
    IecDiagram.wire(g, x + 125 + leave, y + 20, x + 130, y + 20, x + 130, top);
    IecDiagram.wire(g, x + 105 + leave, y + 40, x + 110, y + 40, x + 110, bottom);
    IecDiagram.wire(g, x + 30, top, x + 30, y + 17, x + 35, y + 17);
    IecDiagram.wire(g, x + 10, bottom, x + 10, y + 20, x + 35, y + 20);
    IecDiagram.wire(g, x + 30, bottom, x + 30, y + 23, x + 35, y + 23);
    for (var i = 0; i < 3; i++) {
      IecDiagram.wire(g, x + 70 + i * 20, top, x + 70 + i * 20, y + 23 - i * 3, x + 115, y + 23 - i * 3);
      IecDiagram.wire(
          g, x + 50 + i * 20, bottom, x + 50 + i * 20, y + 37 + i * 3, x + 95, y + 37 + i * 3);
    }
  }

  private void paintTriple(java.awt.Graphics g, int outX, int outY) {
    if (isAND) IecDiagram.and(g, outX, outY, 10, 12, Direction.EAST, inverted);
    else IecDiagram.or(g, outX, outY, 10, 12, Direction.EAST, inverted);
  }

  @Override
  public void propagateTtl(InstanceState state) {
    var val =
        (isAND)
            ? state.getPortValue(2).and(state.getPortValue(3).and(state.getPortValue(4)))
            : state.getPortValue(2).or(state.getPortValue(3).or(state.getPortValue(4)));
    state.setPort(5, inverted ? val.not() : val, 2);
    val =
        (isAND)
            ? state.getPortValue(0).and(state.getPortValue(1).and(state.getPortValue(11)))
            : state.getPortValue(0).or(state.getPortValue(1).or(state.getPortValue(11)));
    state.setPort(10, inverted ? val.not() : val, 2);
    val =
        (isAND)
            ? state.getPortValue(7).and(state.getPortValue(8).and(state.getPortValue(9)))
            : state.getPortValue(7).or(state.getPortValue(8).or(state.getPortValue(9)));
    state.setPort(6, inverted ? val.not() : val, 2);
  }
}
