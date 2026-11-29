/*
 * Logisim-evolution - digital logic design tool and simulator
 * Copyright by the Logisim-evolution developers
 *
 * https://github.com/logisim-evolution/
 *
 * This is free software released under GNU GPLv3 license
 */

package com.cburch.logisim.std.ttl;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cburch.logisim.data.Direction;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/**
 * Renders every {@link IecDiagram} mark in the configurations a review needs: facing, negation,
 * input count, and the block sizes used inside a package. Pictures land under {@code build/reports}
 * because font metrics differ by host, so the test only checks that each picture has ink.
 */
class IecDiagramLibraryRenderTest {
  private static final int SCALE = 5;
  private static final int MARGIN = 24;
  private static final int GAP = 16;
  private static final int HEADER = 28;
  private static final int CAPTION = 22;
  private static final int READABLE_DEPTH = 28;
  private static final int READABLE_SPAN = 20;
  private static final int INPUT_DEPTH = 20;
  private static final Direction[] FACING = {
    Direction.EAST, Direction.NORTH, Direction.SOUTH, Direction.WEST
  };

  @Test
  void renderLibraryConfigurations() throws IOException {
    final var dir = Path.of("build/reports/ttl-iec-library");
    Files.createDirectories(dir);
    final var pages = pages();
    final var html = new StringBuilder();
    html.append("<!DOCTYPE html><html lang=\"ru\"><head><meta charset=\"utf-8\">");
    html.append("<title>IecDiagram</title><style>");
    html.append("body{margin:0;font:16px/1.45 sans-serif;background:#f4f4f4;color:#1a1a1a}");
    html.append("header,section{margin:24px 32px}section{background:#fff;padding:20px 24px}");
    html.append("img{max-width:100%;height:auto;border:1px solid #ddd}</style></head><body>");
    html.append("<header><h1>Компоненты IecDiagram</h1>");
    html.append("<p>Каждый кадр — один метод. Масштаб 5 к сетке корпуса. ");
    html.append("Подпись клетки — конфигурация.</p></header>");
    for (final var page : pages) {
      final var image = render(page);
      final var file = page.file();
      ImageIO.write(image, "png", dir.resolve(file).toFile());
      assertTrue(ink(image) > 100, file);
      html.append("<section><h2>").append(page.title()).append("</h2>");
      html.append("<p>").append(page.note()).append("</p>");
      html.append("<a href=\"").append(file).append("\"><img src=\"").append(file);
      html.append("\" alt=\"").append(page.title()).append("\"></a></section>");
    }
    html.append("</body></html>");
    Files.writeString(dir.resolve("index.html"), html.toString());
  }

  private static List<Page> pages() {
    return List.of(
        gatePage("and", "and", Kind.AND, true),
        gatePage("or", "or", Kind.OR, true),
        gatePage("xor", "xor", Kind.XOR, true),
        gatePage("buffer", "buffer", Kind.BUFFER, false),
        gatePage("inverter", "inverter", Kind.INVERTER, false),
        trianglePage(),
        controlledBufferPage(),
        openCollectorPage(),
        marksPage(),
        wirePage(),
        busPage(),
        blockPage(),
        muxPage(),
        dynamicInputPage(),
        pulsePage());
  }

  private static Page gatePage(String file, String title, Kind kind, boolean negatedOutput) {
    final var rows = new ArrayList<Row>();
    rows.add(facingRow(kind, false, READABLE_DEPTH, READABLE_SPAN, "28×20"));
    if (negatedOutput) {
      rows.add(facingRow(kind, true, READABLE_DEPTH, READABLE_SPAN, "28×20, negated"));
    }
    rows.add(packageRow(kind, negatedOutput));
    rows.add(
        new Row(
            "inputs, pitch 10",
            List.of(
                inputCell(kind, 2, 0, "2"),
                inputCell(kind, 3, 0, "3"),
                inputCell(kind, 4, 0, "4"),
                inputCell(kind, 2, 0b01, "upper negated"),
                inputCell(kind, 2, 0b11, "both negated"))));
    final var note =
        negatedOutput
            ? "Четыре направления, с пузырьком на выходе и без. Ниже — размер 10×16, как у вентиля в корпусе, и входы с шагом 10."
            : "Четыре направления. У этого метода нет инверсии выхода: её рисует inverter. Ниже — размер 10×16 и входы с шагом 10.";
    return new Page(file + ".png", title, note, rows);
  }

  private static Row facingRow(Kind kind, boolean negated, int depth, int span, String label) {
    final var cells = new ArrayList<Cell>();
    for (final var direction : FACING) {
      cells.add(
          new Cell(
              direction.toString(),
              100,
              100,
              (g, w, h) -> facing(g, w, h, direction, kind, negated, depth, span)));
    }
    return new Row(label, cells);
  }

  private static Row packageRow(Kind kind, boolean negatedOutput) {
    final var cells = new ArrayList<Cell>();
    cells.add(
        new Cell(
            "10×16",
            80,
            80,
            (g, w, h) ->
                facing(g, w, h, Direction.EAST, kind, false, Ttl7405.GATE_DEPTH, Ttl7405.GATE_SPAN)));
    if (negatedOutput) {
      cells.add(
          new Cell(
              "10×16, negated",
              80,
              80,
              (g, w, h) ->
                  facing(
                      g, w, h, Direction.EAST, kind, true, Ttl7405.GATE_DEPTH, Ttl7405.GATE_SPAN)));
    }
    return new Row("package size, east", cells);
  }

  private static Cell inputCell(Kind kind, int count, int negatedMask, String caption) {
    final var span = inputSpan(count);
    final var height = Math.max(100, span + 24);
    return new Cell(caption, 100, height, (g, w, h) -> inputs(g, w, h, kind, count, negatedMask));
  }

  private static Page trianglePage() {
    final var small = new ArrayList<Cell>();
    final var large = new ArrayList<Cell>();
    for (final var direction : FACING) {
      final var name = direction.toString();
      small.add(new Cell(name, 80, 80, (g, w, h) -> triangle(g, w, h, direction, 12, 5)));
      large.add(new Cell(name, 100, 100, (g, w, h) -> triangle(g, w, h, direction, 24, 10)));
    }
    return new Page(
        "triangle.png",
        "triangle",
        "Остриё — точка выхода. Верхний ряд — глубина 12 и полувысота 5, как у буферов 74365. Нижний ряд крупнее, чтобы были видны прямые стороны.",
        List.of(new Row("depth 12, half-height 5", small), new Row("depth 24, half-height 10", large)));
  }

  private static Page controlledBufferPage() {
    final var cells = new ArrayList<Cell>();
    for (final var direction : FACING) {
      cells.add(
          new Cell(
              direction.toString(),
              110,
              110,
              (g, w, h) -> controlled(g, w, h, direction)));
    }
    return new Page(
        "controlled-buffer.png",
        "controlledBuffer",
        "Треугольник: остриё — выход, основание — вход данных. Короткий отвод выходит из середины одной наклонной стороны и на ней заканчивается провод разрешения.",
        List.of(new Row("28×24", cells)));
  }

  private static Page openCollectorPage() {
    final var cells = new ArrayList<Cell>();
    for (final var direction : FACING) {
      cells.add(
          new Cell(
              direction.toString(),
              80,
              80,
              (g, w, h) -> collector(g, w, h, direction)));
    }
    return new Page(
        "open-collector.png",
        "openCollector",
        "Ромб с чертой. Остриё в центре клетки, знак уходит в сторону выхода. Провода на кадре нет.",
        List.of(new Row("diamond", cells)));
  }

  private static Page marksPage() {
    return new Page(
        "bubble-node.png",
        "bubble, node",
        "Оба знака диаметром 2. bubble — контур, node — заливка. Рядом та же точка на проводе, чтобы был виден размер на сетке.",
        List.of(
            new Row(
                "mark",
                List.of(
                    new Cell("bubble", 80, 80, (g, w, h) -> IecDiagram.bubble(g, w / 2, h / 2)),
                    new Cell("node", 80, 80, (g, w, h) -> IecDiagram.node(g, w / 2, h / 2)),
                    new Cell(
                        "bubble on wire",
                        80,
                        80,
                        (g, w, h) -> {
                          final var y = h / 2;
                          final var x = w / 2;
                          final var edge = IecDiagram.MARK / 2;
                          IecDiagram.wire(g, 8, y, x - edge, y);
                          IecDiagram.wire(g, x + edge, y, w - 8, y);
                          IecDiagram.bubble(g, x, y);
                        }),
                    new Cell(
                        "node on wire",
                        80,
                        80,
                        (g, w, h) -> {
                          IecDiagram.wire(g, 8, h / 2, w - 8, h / 2);
                          IecDiagram.wire(g, w / 2, 8, w / 2, h - 8);
                          IecDiagram.node(g, w / 2, h / 2);
                        })))));
  }

  private static Page wirePage() {
    return new Page(
        "wire.png",
        "wire",
        "Один вызов — одна ортогональная ломаная. Узел на углу рисуется отдельно.",
        List.of(
            new Row(
                "polyline",
                List.of(
                    new Cell(
                        "straight",
                        120,
                        60,
                        (g, w, h) -> IecDiagram.wire(g, 8, h / 2, w - 8, h / 2)),
                    new Cell(
                        "corner",
                        100,
                        100,
                        (g, w, h) -> {
                          IecDiagram.wire(g, 12, h - 12, 12, 16, w - 12, 16);
                          IecDiagram.node(g, 12, 16);
                        }),
                    new Cell(
                        "step",
                        120,
                        80,
                        (g, w, h) ->
                            IecDiagram.wire(g, 8, 16, w / 2, 16, w / 2, h - 16, w - 8, h - 16))))));
  }

  private static Page busPage() {
    return new Page(
        "bus.png",
        "bus",
        "Та же ломаная, что у wire, штрихом в 2 пикселя. Тонкий провод входит под 45° и заканчивается на внешнем конце диагонали. Крайний отвод наклоняется внутрь, поэтому шина не доходит до внешнего контакта. Угол между двумя участками шины срезается такой же диагональю.",
        List.of(
            new Row(
                "with taps",
                List.of(
                    new Cell(
                        "straight",
                        140,
                        80,
                        (g, w, h) -> {
                          final var y = h / 2;
                          final var left = 20;
                          final var right = w - 20;
                          final var rightTap = right - IecDiagram.BUS_TAP;
                          IecDiagram.bus(
                              g, left - IecDiagram.BUS_OVERHANG, y, rightTap + IecDiagram.BUS_OVERHANG, y);
                          final var down = IecDiagram.busTap(g, left, y, Direction.SOUTH, true);
                          IecDiagram.wire(g, down[0], down[1], down[0], h - 10);
                          final var up = IecDiagram.busTap(g, rightTap, y, Direction.NORTH, false);
                          IecDiagram.wire(g, up[0], up[1], right, 10);
                        }),
                    new Cell(
                        "corner",
                        120,
                        100,
                        (g, w, h) -> {
                          final var x = 24;
                          final var y = 20;
                          final var bend = IecDiagram.busBend(x, y, Direction.NORTH, Direction.EAST);
                          IecDiagram.bus(
                              g,
                              x,
                              h - 12,
                              bend[0],
                              bend[1],
                              bend[2],
                              bend[3],
                              w - 12 + IecDiagram.BUS_OVERHANG,
                              y);
                          final var tap = IecDiagram.busTap(g, x, h - 20, Direction.WEST);
                          IecDiagram.wire(g, tap[0], tap[1], 8, tap[1]);
                        })))));
  }

  private static Page blockPage() {
    return new Page(
        "block.png",
        "block",
        "Прямоугольник задаётся левым верхним углом. Пустая подпись рисует только рамку. "
            + "Надписи и размеры взяты из корпусов. "
            + "В нижнем ряду у блока подписаны контакты. "
            + "Контакт — точка на ребре, в которой провод входит в блок. "
            + "Библиотека рисует подпись внутри блока, в полосе вдоль ребра, и центрирует её на этой точке. "
            + "Полоса занимает половину размера блока поперёк ребра. "
            + "Если контакты есть и на смежном ребре, полоса занимает треть этой стороны, и подписи не наезжают друг на друга. "
            + "Все подписи контактов на одном блоке одного размера. Размер берётся по самому узкому контакту. "
            + "Если контакты не переданы, подписей на рёбрах нет, а центральная надпись остаётся на всём прямоугольнике.",
        List.of(
            new Row(
                "labels",
                List.of(
                    blockCell("empty 32×20", 32, 20, ""),
                    blockCell("D", 32, 20, "D"),
                    blockCell("JK", 44, 16, "JK"),
                    blockCell("&", 16, 10, "&"),
                    blockCell("COUNTER 70×14", 70, 14, "COUNTER"),
                    blockCell("÷2", 28, 16, "÷2"),
                    blockCell("Σ3", 24, 16, "Σ3"))),
            new Row(
                "narrow",
                List.of(blockCell("empty 10×30", 10, 30, ""), blockCell("BI 10×10", 10, 10, "BI"))),
            new Row("contacts", List.of(decoderContactsCell(), sideContactsCell()))));
  }

  private static Page muxPage() {
    final var facing = new ArrayList<Cell>();
    for (final var direction : FACING) {
      facing.add(
          new Cell(direction.toString(), 120, 110, (g, w, h) -> muxFacing(g, w, h, direction)));
    }
    return new Page(
        "mux.png",
        "mux",
        "Широкая сторона — входы данных, короткая сторона смотрит на выход. "
            + "Верхний ряд — четыре направления, тело 72×18. "
            + "Нижний ряд — три тела: два входа и одна управляющая линия (40×20), "
            + "74153 (4 входа, 2 линии, 80×18) и 74151 (8 входов, 3 линии, 90×15). "
            + "Скос равен 7/20 глубины тела при двух входах и одной управляющей линии и 10/20 в остальных случаях.",
        List.of(
            new Row("72×18, 4×2", facing),
            new Row(
                "inputs × selects",
                List.of(
                    muxCell("2×1", 40, 20, 2, 1),
                    muxCell("4×2, 80×18", 80, 18, 4, 2),
                    muxCell("8×3, 90×15", 90, 15, 8, 3)))));
  }

  private static Cell muxCell(String caption, int width, int height, int inputs, int selects) {
    final var logicalW = Math.max(110, width + 36);
    final var logicalH = Math.max(70, height + 36);
    return new Cell(
        caption,
        logicalW,
        logicalH,
        (g, w, h) ->
            IecDiagram.mux(
                g,
                (w - width) / 2,
                (h - height) / 2,
                width,
                height,
                inputs,
                selects,
                Direction.SOUTH));
  }

  private static void muxFacing(Graphics2D g, int w, int h, Direction output) {
    final var along = 72;
    final var depth = 18;
    final var vertical = output == Direction.NORTH || output == Direction.SOUTH;
    final var width = vertical ? along : depth;
    final var height = vertical ? depth : along;
    IecDiagram.mux(
        g, (w - width) / 2, (h - height) / 2, width, height, 4, 2, output);
  }

  /** 7442 block: weights on the top edge, output numbers on the bottom. */
  private static Cell decoderContactsCell() {
    final var width = 84;
    final var height = 18;
    return new Cell(
        "7442 84×18",
        width + 28,
        height + 36,
        (g, w, h) -> {
          final var left = (w - width) / 2;
          final var top = (h - height) / 2;
          final var contacts = new IecDiagram.Contact[14];
          for (var i = 0; i < 4; i++) {
            contacts[i] =
                new IecDiagram.Contact(left + 12 + i * 20, top, Integer.toString(1 << i));
          }
          for (var i = 0; i < 10; i++) {
            contacts[4 + i] =
                new IecDiagram.Contact(left + 6 + i * 8, top + height, Integer.toString(i));
          }
          IecDiagram.block(g, left, top, width, height, "", contacts);
          for (var i = 0; i < 4; i++) {
            final var x = left + 12 + i * 20;
            IecDiagram.wire(g, x, top - 8, x, top);
          }
          for (var i = 0; i < 10; i++) {
            final var x = left + 6 + i * 8;
            IecDiagram.wire(g, x, top + height, x, top + height + 8);
          }
        });
  }

  /** Labels on every edge. The top edge has two. */
  private static Cell sideContactsCell() {
    final var width = 48;
    final var height = 32;
    return new Cell(
        "four edges",
        width + 36,
        height + 36,
        (g, w, h) -> {
          final var left = (w - width) / 2;
          final var top = (h - height) / 2;
          final var right = left + width;
          final var bottom = top + height;
          IecDiagram.block(
              g,
              left,
              top,
              width,
              height,
              "",
              new IecDiagram.Contact(left + width / 3, top, "A"),
              new IecDiagram.Contact(left + 2 * width / 3, top, "B"),
              new IecDiagram.Contact(right, top + height / 2, "D"),
              new IecDiagram.Contact(left + width / 2, bottom, "Y"),
              new IecDiagram.Contact(left, top + height / 2, "C"));
          IecDiagram.wire(g, left + width / 3, top - 8, left + width / 3, top);
          IecDiagram.wire(g, left + 2 * width / 3, top - 8, left + 2 * width / 3, top);
          IecDiagram.wire(g, right, top + height / 2, right + 8, top + height / 2);
          IecDiagram.wire(g, left + width / 2, bottom, left + width / 2, bottom + 8);
          IecDiagram.wire(g, left - 8, top + height / 2, left, top + height / 2);
        });
  }

  private static Cell blockCell(String caption, int width, int height, String label) {
    final var logicalW = Math.max(90, width + 36);
    final var logicalH = Math.max(70, height + 36);
    return new Cell(
        caption,
        logicalW,
        logicalH,
        (g, w, h) ->
            IecDiagram.block(g, (w - width) / 2, (h - height) / 2, width, height, label));
  }

  private static Page dynamicInputPage() {
    final var cells = new ArrayList<Cell>();
    for (final var direction : FACING) {
      cells.add(
          new Cell(
              direction.toString(),
              100,
              90,
              (g, w, h) -> clocked(g, w, h, direction)));
    }
    return new Page(
        "dynamic-input.png",
        "dynamicInput",
        "Треугольник сидит на ребре блока. Направление — внутрь блока. Провод такта заканчивается в середине ребра.",
        List.of(new Row("into the block", cells)));
  }

  private static Page pulsePage() {
    return new Page(
        "pulse.png",
        "pulse",
        "Полка внутри прямоугольника одновибратора. Нижние полки на baseline, верхняя полка выше.",
        List.of(
            new Row(
                "shelf",
                List.of(
                    new Cell(
                        "pulse",
                        140,
                        80,
                        (g, w, h) -> {
                          final var left = 16;
                          final var top = 16;
                          final var width = w - 32;
                          final var height = h - 32;
                          IecDiagram.block(g, left, top, width, height, "");
                          final var inset = 18;
                          final var shelfLeft = left + inset;
                          final var shelfRight = left + width - inset;
                          IecDiagram.pulse(
                              g,
                              shelfLeft,
                              shelfLeft + 20,
                              shelfRight - 20,
                              shelfRight,
                              top + height - 16,
                              top + 16);
                        })))));
  }

  private static void facing(
      Graphics2D g,
      int w,
      int h,
      Direction output,
      Kind kind,
      boolean negated,
      int depth,
      int span) {
    final var margin = 8;
    final int x;
    final int y;
    if (output == Direction.WEST) {
      x = margin;
      y = h / 2;
    } else if (output == Direction.NORTH) {
      x = w / 2;
      y = margin;
    } else if (output == Direction.SOUTH) {
      x = w / 2;
      y = h - margin;
    } else {
      x = w - margin;
      y = h / 2;
    }
    drawGate(g, x, y, depth, span, output, negated, kind);
  }

  private static void inputs(Graphics2D g, int w, int h, Kind kind, int count, int negatedMask) {
    final var span = inputSpan(count);
    final var outX = w - 8;
    final var outY = h / 2;
    drawGate(g, outX, outY, INPUT_DEPTH, span, Direction.EAST, false, kind);
    final var side = outX - INPUT_DEPTH;
    for (var index = 0; index < count; index++) {
      final var y = outY + IecDiagram.inputOffset(index, count);
      if ((negatedMask & (1 << index)) != 0) {
        final var bubbleX = side - IecDiagram.MARK / 2;
        IecDiagram.bubble(g, bubbleX, y);
        IecDiagram.wire(g, 6, y, bubbleX - IecDiagram.MARK / 2, y);
      } else {
        IecDiagram.wire(g, 6, y, side, y);
      }
    }
  }

  private static void drawGate(
      Graphics2D g,
      int x,
      int y,
      int depth,
      int span,
      Direction output,
      boolean negated,
      Kind kind) {
    switch (kind) {
      case AND -> IecDiagram.and(g, x, y, depth, span, output, negated);
      case OR -> IecDiagram.or(g, x, y, depth, span, output, negated);
      case XOR -> IecDiagram.xor(g, x, y, depth, span, output, negated);
      case BUFFER -> IecDiagram.buffer(g, x, y, depth, span, output);
      case INVERTER -> IecDiagram.inverter(g, x, y, depth, span, output);
    }
  }

  private static void triangle(Graphics2D g, int w, int h, Direction output, int depth, int half) {
    final var margin = 10;
    final int x;
    final int y;
    if (output == Direction.WEST) {
      x = margin;
      y = h / 2;
    } else if (output == Direction.NORTH) {
      x = w / 2;
      y = margin;
    } else if (output == Direction.SOUTH) {
      x = w / 2;
      y = h - margin;
    } else {
      x = w - margin;
      y = h / 2;
    }
    IecDiagram.triangle(g, x, y, depth, half, output);
  }

  private static void controlled(Graphics2D g, int w, int h, Direction output) {
    final var depth = 28;
    final var span = 24;
    final var margin = 16;
    final int x;
    final int y;
    if (output == Direction.WEST) {
      x = margin;
      y = h / 2;
    } else if (output == Direction.NORTH) {
      x = w / 2;
      y = margin;
    } else if (output == Direction.SOUTH) {
      x = w / 2;
      y = h - margin;
    } else {
      x = w - margin;
      y = h / 2;
    }
    IecDiagram.controlledBuffer(g, x, y, depth, span, output, true);
    final var theta = -output.toRadians();
    final var cos = Math.cos(theta);
    final var sin = Math.sin(theta);
    final var sideX = (int) Math.round(x - depth * cos);
    final var sideY = (int) Math.round(y - depth * sin);
    IecDiagram.wire(g, sideX, sideY, (int) Math.round(sideX - 12 * cos), (int) Math.round(sideY - 12 * sin));
    final var enableX = (int) Math.round(x - depth / 2.0 * cos - span / 2.0 * sin);
    final var enableY = (int) Math.round(y - depth / 2.0 * sin + span / 2.0 * cos);
    IecDiagram.wire(
        g,
        enableX,
        enableY,
        (int) Math.round(enableX - 14 * sin),
        (int) Math.round(enableY + 14 * cos));
  }

  private static void collector(Graphics2D g, int w, int h, Direction output) {
    IecDiagram.openCollector(g, w / 2, h / 2, output);
  }

  private static void clocked(Graphics2D g, int w, int h, Direction into) {
    final var width = 40;
    final var height = 24;
    final var left = (w - width) / 2;
    final var top = (h - height) / 2;
    IecDiagram.block(g, left, top, width, height, "");
    final int x;
    final int y;
    final int fromX;
    final int fromY;
    if (into == Direction.EAST) {
      x = left;
      y = top + height / 2;
      fromX = 6;
      fromY = y;
    } else if (into == Direction.WEST) {
      x = left + width;
      y = top + height / 2;
      fromX = w - 6;
      fromY = y;
    } else if (into == Direction.NORTH) {
      x = left + width / 2;
      y = top + height;
      fromX = x;
      fromY = h - 6;
    } else {
      x = left + width / 2;
      y = top;
      fromX = x;
      fromY = 6;
    }
    IecDiagram.dynamicInput(g, x, y, into);
    IecDiagram.wire(g, fromX, fromY, x, y);
  }

  private static int inputSpan(int count) {
    final var rounded = (count % 2 == 0) ? count + 1 : count;
    return IecDiagram.INPUT_PITCH * rounded;
  }

  private static BufferedImage render(Page page) {
    var height = MARGIN + 8;
    var width = MARGIN * 2;
    for (final var row : page.rows()) {
      height += bandHeight(row);
      var rowWidth = MARGIN * 2;
      for (var i = 0; i < row.cells().size(); i++) {
        rowWidth += row.cells().get(i).logicalW() * SCALE;
        if (i > 0) rowWidth += GAP;
      }
      width = Math.max(width, rowWidth);
    }
    height += MARGIN;
    final var image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    final var g = image.createGraphics();
    g.setColor(Color.WHITE);
    g.fillRect(0, 0, width, height);
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    var top = MARGIN;
    for (final var row : page.rows()) {
      top = paintRow(g, top, row);
    }
    g.dispose();
    return image;
  }

  private static int paintRow(Graphics2D g, int top, Row row) {
    g.setColor(Color.BLACK);
    g.setFont(new Font(Font.DIALOG, Font.BOLD, 16));
    g.drawString(row.label(), MARGIN, top + 18);
    final var rowTop = top + HEADER;
    var x = MARGIN;
    var rowHeight = 0;
    for (final var cell : row.cells()) {
      final var pixelW = cell.logicalW() * SCALE;
      final var pixelH = cell.logicalH() * SCALE;
      rowHeight = Math.max(rowHeight, pixelH);
      final var clip = g.getClip();
      final var transform = g.getTransform();
      g.setColor(new Color(0xF4F4F4));
      g.fillRect(x, rowTop, pixelW, pixelH);
      g.setColor(new Color(0xCCCCCC));
      g.drawRect(x, rowTop, pixelW, pixelH);
      g.setClip(x, rowTop, pixelW, pixelH);
      g.translate(x, rowTop);
      g.scale(SCALE, SCALE);
      g.setColor(Color.BLACK);
      g.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
      cell.painter().paint(g, cell.logicalW(), cell.logicalH());
      g.setTransform(transform);
      g.setClip(clip);
      g.setColor(Color.BLACK);
      g.setFont(new Font(Font.DIALOG, Font.PLAIN, 13));
      final var metrics = g.getFontMetrics();
      final var captionX = x + (pixelW - metrics.stringWidth(cell.caption())) / 2;
      g.drawString(cell.caption(), Math.max(x, captionX), rowTop + pixelH + 16);
      x += pixelW + GAP;
    }
    return rowTop + rowHeight + CAPTION + 18;
  }

  private static int bandHeight(Row row) {
    var pixelH = 0;
    for (final var cell : row.cells()) {
      pixelH = Math.max(pixelH, cell.logicalH() * SCALE);
    }
    return HEADER + pixelH + CAPTION + 18;
  }

  private static int ink(BufferedImage image) {
    var count = 0;
    for (var y = 0; y < image.getHeight(); y += 3) {
      for (var x = 0; x < image.getWidth(); x += 3) {
        if ((image.getRGB(x, y) & 0xFFFFFF) != 0xFFFFFF) count++;
      }
    }
    return count;
  }

  private enum Kind {
    AND,
    OR,
    XOR,
    BUFFER,
    INVERTER
  }

  @FunctionalInterface
  private interface Painter {
    void paint(Graphics2D g, int width, int height);
  }

  private record Cell(String caption, int logicalW, int logicalH, Painter painter) {}

  private record Row(String label, List<Cell> cells) {}

  private record Page(String file, String title, String note, List<Row> rows) {}
}
