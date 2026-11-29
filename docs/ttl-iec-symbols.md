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

`bubble` and `node` share one diameter, 2 pixels. `bubble` is the outline. `node` is filled. `wire` draws one orthogonal polyline through the coordinates it is given. `bus` draws that same polyline two pixels wide. One call is one bus, so the corner stays joined. The run continues one pixel past an outermost tap. A thin wire does not meet the axis at a right angle: `busTap` draws a 45° entry, and the thin wire stops at the outer end of that entry.

`openCollector` is the diamond with a bar. The point is where the wire meets the mark, and the diamond extends in the output direction. `Drawgates.paintOpenCollector` draws this mark facing east.

`block` is a rectangle with a label, placed by its top-left corner. The labels on the sheet, `D`, `JK`, `C1`, and `1D`, are the ones a flip-flop or counter cell uses. An empty label draws the rectangle only.

Contacts are optional. A contact is the point where a wire meets an edge, and its text is drawn inside the rectangle, centered on that point. The text sits in a band along the edge. The band is half the side that runs away from the edge. When an adjacent edge has contacts too, each band is a third of that side, so the labels stay apart. Labels on one block share the size of the narrowest contact. The center label keeps the rectangle those bands leave. Passing no contacts leaves every edge blank, and the center label fills the whole rectangle. The six-argument call does that. 7442, 7443 and 7444 pass the weights `1`, `2`, `4` and `8` along the top and the output numbers `0` through `9` along the bottom.

`mux` is the multiplexer trapezoid. `(left, top)` is the top-left of the bounding box, the same anchor as `block`. The wide side is the data inputs. The short side faces `output`.

`inputs` is the data-input count and `selects` is the control-line count. The short side is inset by the fraction the narrow placeable multiplexer uses on its 20px body: `7/20` of the depth for two data inputs and one control line, and `10/20` otherwise. The depth is `height` when the output points north or south, and `width` when it points east or west. The inset is at least 1 pixel and stops before the short side disappears.

74151 calls `mux` with 8 inputs and 3 control lines in a 90×15 slot. Each half of 74153 calls it with 4 inputs and 2 control lines in an 80×18 slot. The chip draws the input numbers and the `S` and `E` marks. `mux` draws no label.

`dynamicInput` is the IEC edge-triggered input. The point is the middle of a block edge, and the direction points into the block. The triangle is 3 by 4 pixels and sits on that edge. Only the clock wire ends there.

`controlledBuffer` is a triangle. The tip is the output and the base is the data input. The control lead leaves the middle of one slant and ends at local `(-depth/2, ±span/2)`, where the enable wire stops. That slant is the third side: not the base and not the tip.

`triangle` is the shaped buffer. The tip is the output point, the base is `depth` back toward the inputs, and `halfHeight` is half the base. The sides are straight. 74365 draws its six buffers with this mark.

`pulse` is the shelf drawn inside a monostable.

## What each row shows ##

**Internal size, output east.** `and`, `or`, `xor`, `buffer`, and `inverter` at `Ttl7405.GATE_DEPTH` by `Ttl7405.GATE_SPAN`. Those two numbers are fixed for the 7405 cell. They do not change with the package height or the label. The qualifier font starts two points larger than the box proportion and shrinks only when the glyphs would leave the rectangle.

**Larger 28×20, output east.** The same five methods at a size that is easier to read. The qualifier grows with the rectangle and stops once it fits.

**Negated output.** `and`, `or`, and `xor` with the negation flag. Those three calls are NAND, NOR, and XNOR. `inverter` is `buffer` with the same flag.

**Inverter facing.** `inverter` with the output to the north, east, south, and west. The qualifier stays upright in every direction.

**Marks.** `bubble`, `node`, and `openCollector` facing east, north, south, and west.

**Wire.** One polyline and a `node` on a corner. The `bus` cell is the same path at the wider stroke, extended past its end taps, with each tap entering at 45°.

**Block.** `block` with the labels `D`, `JK`, `C1`, and `1D`. The contact row labels the wires that meet the edges. One cell is the 7442 block: `1`, `2`, `4` and `8` on the top, `0` through `9` on the bottom. The other cell puts labels on all four edges.

**Mux.** `mux` facing north, east, south, and west, with the long side on the inputs. The last two cells are the same box with two inputs and one control line, then four inputs and two control lines, so only the inset changes.

**Dynamic input.** An empty `block` with `dynamicInput` on the east, north, south, and west edge.

**Triangle.** `triangle` facing east, north, south, and west. This is the shaped buffer used by 74365, depth 12 and half-height 5.

**Controlled buffer.** `controlledBuffer` facing east. The data wire meets the middle of the base, and the enable wire meets the end of the lead on the lower slant.

**Pulse.** One `pulse` shelf.

**2 inputs, 3 inputs, 4 inputs.** `and`, `or`, and `xor` on the 10px grid, depth 20, output east. The body is 30 pixels tall for two and three inputs and 50 pixels tall for four. Each input is a short wire into the left side at `inputOffset`.

**Negated inputs.** A 2-input `and` with a bubble on the upper input, and the same gate with a bubble on both inputs. The bubble is the shared 2px `bubble`, sitting outside the rectangle on that input's axis.

**7405 inverter cell.** The lower and upper gate drawn by `Ttl7405.paintInverterCell`, which is what `paintInternal` repeats across the six outputs. The input pin is at `x + 10` and the output pin is at `x + 30`. The input wire runs along the pin column, then horizontally into the left side of the rectangle. The wire leaves the bubble, runs right, and turns down at the output pin `x + 30`. It stops at that corner. The open-collector diamond stays to the right of the bend, at `x + 32`, and no wire is drawn out to it.

## Where this is used ##

`IecDiagram` draws the internal diagrams of 7400, 7402, 7404, 7405, 7408, 7410, 7411, 7413, 7414, 7418, 7419, 7420, 7421, 7424, 7427, 7430, 7432, 7434, 7436, 7438, 7442, 7443, 7444, 7447, 7451, 7454, 7458, 7464, 7474, 7476, 7485, 7486, 7487, 7493, 74123, 74125, 74132, 74138, 74151, 74153, 74161, 74175, 74190, 74194, 74240, 74241, 74244, 74245, 74266, 74273, 74283, 74365, 74377, 74390, 74393, 744017, 74541, 74594, 74595, 74640, 74688 and 747266. The steps for a new diagram are in [Implementing TTL components](implementing_ttl_components.md).
