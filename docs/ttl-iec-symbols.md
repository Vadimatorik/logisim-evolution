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

The canvas grid is 10 pixels. `(outX, outY)` is the output point, and `Direction` is the direction of that output. After the symbol is moved there and turned so the output points east, +X is the output direction, the body lies along −X, and Y = 0 is the output axis. `width` is the distance from the output point back to the input side. `height` is the length of the input side. `AbstractGate` uses this same origin: an east-facing gate occupies `(-width, -height / 2, width, height)`.

The rectangle sits behind the output. When the output is negated, the bubble is centered on the output point and the rectangle stops at the bubble, so the circle is outside the rectangle. A wire that ends at `(outX, outY)` meets the center of the bubble. The qualifier stays upright and is reduced until it fits. The painted outline of the glyphs is centered in the rectangle, horizontally and vertically. Font ascent is not used for that, because a digit leaves empty space above itself and would sit low. The catalog moves the label to the top edge once the rectangle is taller than 20; on this sheet the label stays in the center. The stroke and the color are left as the caller set them.

Inputs use `INPUT_PITCH`, 10 pixels, which is the narrow-gate pitch in `AbstractGate` (gate size below 40). `inputOffset(index, count)` is the Y of that input relative to the output axis. Two inputs are at −10 and +10. Three are at −10, 0, and +10. Four are at −20, −10, +10, and +20. An even count skips the center, so the axis stays between inputs. The body height on the input rows is 10 times the input count rounded up to an odd number, which is how `AbstractGate.getOffsetBounds` grows the rectangle.

`bubble` and `node` share one diameter, 4 pixels. `bubble` is the outline. `node` is filled. `wire` draws one orthogonal polyline through the coordinates it is given.

`openCollector` is the diamond with a bar. The point is where the wire meets the mark, and the diamond extends in the output direction. `Drawgates.paintOpenCollector` draws this mark facing east.

`block` is a rectangle with a label, placed by its top-left corner. The labels on the sheet, `D`, `JK`, `C1`, and `1D`, are the ones a flip-flop or counter cell uses. An empty label draws the rectangle only.

`dynamicInput` is the IEC edge-triggered input. The point is the middle of a block edge, and the direction points into the block. The triangle sits on that edge.

## What each row shows ##

**Internal size 6×12, output east.** `and`, `or`, `xor`, `buffer`, and `inverter` at the size of one gate inside a repeated TTL cell. 6 by 12 is `Ttl7405.GATE_DEPTH` and `Ttl7405.GATE_SPAN`. The input and output pins of that cell are 20 pixels apart, so the body stays this short and the input lead is horizontal.

**Larger 28×20, output east.** The same five methods at a size that is easier to read. The qualifier grows with the rectangle and stops once it fits.

**Negated output.** `and`, `or`, and `xor` with the negation flag. Those three calls are NAND, NOR, and XNOR. `inverter` is `buffer` with the same flag.

**Inverter facing.** `inverter` with the output to the north, east, south, and west. The qualifier stays upright in every direction.

**Marks.** `bubble`, `node`, and `openCollector` facing east, north, south, and west.

**Wire.** One polyline and a `node` on a corner.

**Block.** `block` with the labels `D`, `JK`, `C1`, and `1D`.

**Dynamic input.** An empty `block` with `dynamicInput` on the east, north, south, and west edge.

**2 inputs, 3 inputs, 4 inputs.** `and`, `or`, and `xor` on the 10px grid, depth 20, output east. The body is 30 pixels tall for two and three inputs and 50 pixels tall for four. Each input is a short wire into the left side at `inputOffset`.

**Negated inputs.** A 2-input `and` with a bubble on the upper input, and the same gate with a bubble on both inputs. The bubble is the shared 4px `bubble`, sitting outside the rectangle on that input's axis.

**7405 inverter cell.** The lower and upper gate drawn by `Ttl7405.paintInverterCell`, which is what `paintInternal` repeats across the six outputs. The input pin is at `x + 10` and the output pin is at `x + 30`. The input wire runs along the pin column, then horizontally into the left side of the rectangle. The output wire starts at the outside of the bubble and turns down or up at the output pin. The open-collector diamond is to the right of that pin, from `x + 40` to `x + 46`, joined by a horizontal stub. The vertical pin wire does not run through the diamond.

## Where this is used ##

`Ttl7405` is the component drawn with `IecDiagram`. The other TTL classes still call `Drawgates`. New internal diagrams should use `IecDiagram`; the steps are in [Implementing TTL components](implementing_ttl_components.md).
