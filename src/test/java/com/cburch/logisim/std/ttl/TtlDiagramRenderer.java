/*
 * Logisim-evolution - digital logic design tool and simulator
 * Copyright by the Logisim-evolution developers
 *
 * https://github.com/logisim-evolution/
 *
 * This is free software released under GNU GPLv3 license
 */

package com.cburch.logisim.std.ttl;

import com.cburch.logisim.circuit.CircuitState;
import com.cburch.logisim.comp.ComponentDrawContext;
import com.cburch.logisim.data.Location;
import com.cburch.logisim.file.Loader;
import com.cburch.logisim.file.LogisimFile;
import com.cburch.logisim.instance.InstanceFactory;
import com.cburch.logisim.proj.Project;
import java.awt.Color;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Paints TTL internal diagrams at the scale used by {@code docs/ttl-iec-symbols/compare-30x}. A
 * logical pixel of the package becomes {@code scale} image pixels. Eight logical pixels of margin
 * keep a 14-pin chip at 4680×2280 and a 16-pin chip at 5280×2280 when the scale is 30.
 */
public final class TtlDiagramRenderer {
  /** Empty border around the package, in logical pixels. */
  static final int MARGIN = 8;

  private static final int DEFAULT_SCALE = 30;
  private static final Path DEFAULT_DIR =
      Path.of("docs/ttl-iec-symbols/compare-30x/after");

  private TtlDiagramRenderer() {}

  /**
   * Writes one PNG per diagram. Arguments are an optional output directory and an optional scale.
   */
  public static void main(String[] args) {
    try {
      final var dir = args.length > 0 ? Path.of(args[0]) : DEFAULT_DIR;
      final var scale = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_SCALE;
      if (scale < 1) {
        throw new IllegalArgumentException("scale must be positive");
      }
      render(dir, scale, gates());
    } catch (RuntimeException | IOException ex) {
      ex.printStackTrace(System.err);
      System.exit(1);
    }
    // A painted chip can leave a simulator thread running, so the process would not end.
    System.exit(0);
  }

  /** Paints {@code gates} into {@code dir} and prints each file. */
  static void render(Path dir, int scale, List<InstanceFactory> gates) throws IOException {
    Files.createDirectories(dir);
    final var failed = new ArrayList<String>();
    for (final var gate : gates) {
      try {
        final var image = paint(gate, scale, false);
        write(dir, gate, image);
      } catch (RuntimeException ignored) {
        // Some diagrams read instance data. Retry with a circuit; print view keeps pins black.
        try {
          final var image = paint(gate, scale, true);
          write(dir, gate, image);
        } catch (RuntimeException ex) {
          failed.add(gate.getName());
          ex.printStackTrace(System.err);
        }
      }
    }
    if (!failed.isEmpty()) {
      throw new IOException("Could not paint " + String.join(", ", failed));
    }
  }

  static BufferedImage paint(InstanceFactory gate, int scale) {
    return paint(gate, scale, false);
  }

  private static void write(Path dir, InstanceFactory gate, BufferedImage image) throws IOException {
    final var file = dir.resolve(gate.getName() + ".png");
    ImageIO.write(image, "png", file.toFile());
    System.out.println(file + " " + image.getWidth() + "x" + image.getHeight());
  }

  private static BufferedImage paint(InstanceFactory gate, int scale, boolean withState) {
    final var attrs = gate.createAttributeSet();
    attrs.setValue(TtlLibrary.VCC_GND, Boolean.FALSE);
    attrs.setValue(TtlLibrary.DRAW_INTERNAL_STRUCTURE, Boolean.TRUE);
    final var component = gate.createComponent(Location.create(0, 0, false), attrs);
    final var bounds = component.getBounds();
    final var width = (bounds.getWidth() + MARGIN * 2) * scale;
    final var height = (bounds.getHeight() + MARGIN * 2) * scale;
    final var image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    final var g = image.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    g.setRenderingHint(
        RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    g.setColor(Color.WHITE);
    g.fillRect(0, 0, width, height);
    g.translate(
        (MARGIN - bounds.getX()) * (double) scale, (MARGIN - bounds.getY()) * (double) scale);
    g.scale(scale, scale);
    g.setColor(Color.BLACK);
    final var project = withState ? openProject() : null;
    try {
      final CircuitState state;
      if (project == null) {
        state = null;
      } else {
        final var circuit = project.getLogisimFile().getMainCircuit();
        state = CircuitState.createRootState(project, circuit, Thread.currentThread());
      }
      component.draw(new ComponentDrawContext(null, null, state, g, g, true));
    } finally {
      g.dispose();
      if (project != null) project.getSimulator().shutDown();
    }
    return image;
  }

  private static Project openProject() {
    return new Project(LogisimFile.createNew(new Loader(null), null));
  }

  /** Chips shown on the compare page, in that page's order. */
  static List<InstanceFactory> gates() {
    return List.of(
        new Ttl7400(),
        new Ttl7402(),
        new Ttl7404(),
        new Ttl7405(),
        new Ttl7408(),
        new Ttl7410(),
        new Ttl7411(),
        new Ttl7413(),
        new Ttl7414(),
        new Ttl7418(),
        new Ttl7419(),
        new Ttl7420(),
        new Ttl7421(),
        new Ttl7424(),
        new Ttl7427(),
        new Ttl7430(),
        new Ttl7432(),
        new Ttl7434(),
        new Ttl7436(),
        new Ttl7438(),
        new Ttl7442(),
        new Ttl7443(),
        new Ttl7444(),
        new Ttl7447(),
        new Ttl7451(),
        new Ttl7454(),
        new Ttl7458(),
        new Ttl7464(),
        new Ttl7474(),
        new Ttl7476(),
        new Ttl7485(),
        new Ttl7486(),
        new Ttl7487(),
        new Ttl7493(),
        new Ttl74107(),
        new Ttl74123(),
        new Ttl74125(),
        new Ttl74132(),
        new Ttl74138(),
        new Ttl74151(),
        new Ttl74153(),
        new Ttl74161(),
        new Ttl74175(),
        new Ttl74190(),
        new Ttl74194(),
        new Ttl74240(),
        new Ttl74241(),
        new Ttl74244(),
        new Ttl74245(),
        new Ttl74266(),
        new Ttl74273(),
        new Ttl74283(),
        new Ttl74365(),
        new Ttl74377(),
        new Ttl74390(),
        new Ttl74393(),
        new Ttl744017(),
        new Ttl74541(),
        new Ttl74594(),
        new Ttl74595(),
        new Ttl74640(),
        new Ttl74688(),
        new Ttl747266());
  }
}
