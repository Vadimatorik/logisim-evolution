[![Logisim-evolution](img/logisim-evolution-logo.png)](https://github.com/logisim-evolution/logisim-evolution)

---

# IEC symbols for TTL internal diagrams #

* [« Go back](developers.md)

---

`IecDiagram` draws the symbols inside a TTL package when **Show the internal structure** is on. The symbols are IEC rectangles. The class ignores the gate-shape preference, so the diagram does not change when the Gates catalog is switched between rectangular and shaped symbols.

![IEC symbol sheet](ttl-iec-symbols/sheet.png)

The sheet is the same drawing code at three times the size used in the package. The caption under a cell is the method name.

## Gates catalog ##

The Gates catalog (Элементы) already draws these rectangles. `AbstractGate.paintRectangular` draws the rectangle, centers the qualifier, and adds `drawDongle` when the output is negated. The qualifiers are AND/NAND `&`, OR/NOR `≥1`, XOR/XNOR `=1`, and `1` for the buffer and the inverter.

`IecDiagram` uses those qualifiers and that arrangement. It does not call `paintRectangular` or `paintIconIEC`. Those methods are package-private in `com.cburch.logisim.std.gates`, they require the gate's own `InstancePainter`, and they take their size from the gate bounds (30, 50, or 70 pixels) or from the toolbar icon. An internal diagram is painted on the chip's `Graphics` at a width and height that fit the package.

The catalog has no open-collector mark, no labeled block, and no dynamic input. Those three marks live only in `IecDiagram`.

## Anchor ##

`(outX, outY)` is the output point, and `Direction` is the direction of that output. `width` is the distance from the output point back to the input side. `height` is the length of the input side.

The rectangle sits behind the output. When the output is negated, the bubble is centered on the output point and the rectangle stops at the bubble, so the circle is outside the rectangle. A wire that ends at `(outX, outY)` meets the center of the bubble. The qualifier is drawn upright, in the center of the rectangle, and is reduced until it fits. The stroke and the color are left as the caller set them.

`bubble` and `node` share one diameter, 4 pixels. `bubble` is the outline. `node` is filled. `wire` draws one orthogonal polyline through the coordinates it is given.

`openCollector` is the diamond with a bar. The point is where the wire meets the mark, and the diamond extends in the output direction. `Drawgates.paintOpenCollector` draws this mark facing east.

`block` is a rectangle with a label, placed by its top-left corner. The labels on the sheet, `D`, `JK`, `C1`, and `1D`, are the ones a flip-flop or counter cell uses. An empty label draws the rectangle only.

`dynamicInput` is the IEC edge-triggered input. The point is the middle of a block edge, and the direction points into the block. The triangle sits on that edge.

## What each row shows ##

**Internal size 10×12, output east.** `and`, `or`, `xor`, `buffer`, and `inverter` at the size of one gate inside a repeated TTL cell. 10 by 12 is `Ttl7405.GATE_DEPTH` and `Ttl7405.GATE_SPAN`. The body is 10 pixels deep so the open-collector diamond fits on the wire between the bubble and the output pin.

**Larger 28×20, output east.** The same five methods at a size that is easier to read. The qualifier grows with the rectangle and stops once it fits.

**Negated output.** `and`, `or`, and `xor` with the negation flag. Those three calls are NAND, NOR, and XNOR. `inverter` is `buffer` with the same flag.

**Inverter facing.** `inverter` with the output to the north, east, south, and west. The qualifier stays upright in every direction.

**Marks.** `bubble`, `node`, and `openCollector` facing east, north, south, and west.

**Wire.** One polyline and a `node` on a corner.

**Block.** `block` with the labels `D`, `JK`, `C1`, and `1D`.

**Dynamic input.** An empty `block` with `dynamicInput` on the east, north, south, and west edge.

**7405 inverter cell.** The lower and upper gate drawn by `Ttl7405.paintInverterCell`, which is what `paintInternal` repeats across the six outputs. The input pin is at `x + 10` and the output pin is at `x + 30`. The inverter faces east, and its input side is on the input-pin column. `openCollector` sits on the horizontal wire between the bubble and the output pin.

## Where this is used ##

`Ttl7405` is the component drawn with `IecDiagram`. The other TTL classes still call `Drawgates`. New internal diagrams should use `IecDiagram`; the steps are in [Implementing TTL components](implementing_ttl_components.md).
