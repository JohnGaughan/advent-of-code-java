/* Advent of Code answers written by John Gaughan
 * Copyright (C) 2026  John Gaughan
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package us.coffeecode.advent_of_code.y2026;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import us.coffeecode.advent_of_code.annotation.AdventOfCodeSolution;
import us.coffeecode.advent_of_code.annotation.Solver;
import us.coffeecode.advent_of_code.component.InputLoader;
import us.coffeecode.advent_of_code.component.PuzzleContext;
import us.coffeecode.advent_of_code.util.Point2D;

@AdventOfCodeSolution(year = 2026, day = 6)
@Component
public class Year2026Day06 {

  @Autowired
  private InputLoader il;

  @Solver(part = 1)
  public long calculatePart1(final PuzzleContext pc) {
    final int[][] grid = getInput(pc);

    // Simply find the coordinates for the center and return its value.
    final int xy = (grid.length >> 1);
    return grid[xy][xy];
  }

  @Solver(part = 2)
  public String calculatePart2(final PuzzleContext pc) {
    final int[][] grid = getInput(pc);

    // Get the constraints which are the desired locations, as well as the actual locations.
    final List<Constraint> constraints = getConstraints(pc);
    final List<Point2D> locations = constraints.stream()
                                               .map(c -> find(grid, c.node))
                                               .toList();
    final Point2D targetNode = find(grid, pc.getInt("targetNode"));

    for (final Transformation t : getTransformations()) {

      // Apply this transformation to the actual coordinates.
      final List<Point2D> transformed = locations.stream()
                                                 .map(p -> t.apply(p, grid.length))
                                                 .toList();

      // Get the offsets between the desired and transformed locations.
      final List<Point2D> offsets = new ArrayList<>(constraints.size());
      for (int i = 0; i < constraints.size(); ++i) {
        offsets.add(constraints.get(i).coordinates.subtract(transformed.get(i)));
      }

      // Found the transformation that makes the correct pattern.
      if (offsets.stream()
                 .distinct()
                 .count() == 1) {

        // Find the target node and shift it by the offset.
        final Point2D targetNodeLocation = t.apply(targetNode, grid.length);
        final Point2D answer = offsets.getFirst()
                                      .add(targetNodeLocation);
        return answer.getX() + "," + answer.getY();
      }
    }
    return "no solution found";
  }

  /** Find the location of the given node in the grid. */
  private Point2D find(final int[][] grid, final int node) {
    for (int y = 0; y < grid.length; ++y) {
      for (int x = 0; x < grid[y].length; ++x) {
        if (node == grid[y][x]) {
          return new Point2D(x, y);
        }
      }
    }
    throw new IllegalStateException("Node " + node + " does not exist in the grid.");
  }

  /**
   * Load the input as an untangled graph in a 2D array. There are no guarantees about the orientation of the returned
   * grid.
   */
  private int[][] getInput(final PuzzleContext pc) {
    final Map<Integer, Set<Integer>> graph = getGraph(pc);
    final Set<Integer> added = new HashSet<>();

    final int length = (int) Math.sqrt(graph.size());
    if (length * length != graph.size()) {
      throw new IllegalStateException("Square length " + length + " is not correct for graph of size " + graph.size()
        + ". Possible bad floating point conversion.");
    }
    final Integer[][] grid = new Integer[length][length];

    // Get a corner node to start in the top left.
    grid[0][0] = graph.entrySet()
                      .stream()
                      .filter(e -> e.getValue()
                                    .size() == 2)
                      .findAny()
                      .get()
                      .getKey();
    added.add(grid[0][0]);

    // Add the top row. Look left and get one of its neighbors with fewer than four of its own neighbors.
    for (int x = 1; x < grid.length; ++x) {
      grid[0][x] = graph.get(grid[0][x - 1])
                        .stream()
                        .filter(e -> graph.get(e)
                                          .size() < 4)
                        .filter(e -> !added.contains(e))
                        .findAny()
                        .get();
      added.add(grid[0][x]);
    }

    // Iterate all of the other nodes from top to bottom and left to right. The node above will always have a
    // single neighbor that has not already been added, which is the next node to add.
    for (int y = 1; y < grid.length; ++y) {
      for (int x = 0; x < grid[y].length; ++x) {
        grid[y][x] = graph.get(grid[y - 1][x])
                          .stream()
                          .filter(e -> !added.contains(e))
                          .findAny()
                          .get();
        added.add(grid[y][x]);
      }
    }

    // Convert to primitive array.
    return Arrays.stream(grid)
                 .map(a -> Arrays.stream(a)
                                 .mapToInt(Integer::intValue)
                                 .toArray())
                 .toArray(l -> new int[l][l]);
  }

  /** Load the graph but as a fully connected digraph instead of how the input defines it. */
  private Map<Integer, Set<Integer>> getGraph(final PuzzleContext pc) {
    final Map<Integer, Set<Integer>> graph = new HashMap<>();
    for (final String line : il.lines(pc)) {
      final String[] halves = SPLIT1.split(line);
      final Integer node1 = Integer.valueOf(halves[0]);
      for (final String str : SPLIT2.split(halves[1])) {
        final Integer node2 = Integer.valueOf(str);
        graph.computeIfAbsent(node1, k -> new HashSet<>());
        graph.get(node1)
             .add(node2);
        graph.computeIfAbsent(node2, k -> new HashSet<>());
        graph.get(node2)
             .add(node1);
      }
    }
    return graph;
  }

  /** Get the constraints for where to place nodes in part two. */
  private List<Constraint> getConstraints(final PuzzleContext pc) {
    return IntStream.rangeClosed(1, 3)
                    .mapToObj(i -> new Constraint(i, Point2D.valueOf(pc.getString(Integer.toString(i)))))
                    .toList();
  }

  private record Constraint(int node, Point2D coordinates) {}

  private static final Pattern SPLIT1 = Pattern.compile("\\-");

  private static final Pattern SPLIT2 = Pattern.compile("\\,");

  /** Get all possible transformations. */
  public static Iterable<Transformation> getTransformations() {
    final Collection<Transformation> transformations = new ArrayList<>(12);
    for (final Rotation r : Rotation.values()) {
      for (final Flip f : Flip.values()) {
        transformations.add(new Transformation(r, f));
      }
    }
    return transformations;
  }

  /**
   * Represents one way of transforming coordinates for use on the grid which may consist of both flips and rotations.
   */
  private static final class Transformation {

    private final Rotation rotation;

    private final Flip flip;

    Transformation(final Rotation r, final Flip f) {
      rotation = r;
      flip = f;
    }

    public Point2D apply(final Point2D point, final int squareLength) {
      return rotation.apply(flip.apply(point, squareLength), squareLength);
    }
  }

  /** Enumeration of ways to rotate the grid. */
  private static enum Rotation {

    NONE {

      @Override
      public Point2D apply(final Point2D point, final int squareLength) {
        return point;
      }
    },

    R90 {

      @Override
      public Point2D apply(final Point2D point, final int squareLength) {
        return new Point2D(squareLength - point.getY() - 1, point.getX());
      }
    },

    R180 {

      @Override
      public Point2D apply(final Point2D point, final int squareLength) {
        return new Point2D(squareLength - point.getX() - 1, squareLength - point.getY() - 1);
      }

    },

    R270 {

      @Override
      public Point2D apply(final Point2D point, final int squareLength) {
        return new Point2D(point.getY(), squareLength - point.getX() - 1);
      }

    };

    /** Apply this rotation, returning a point's new location in a square. */
    public abstract Point2D apply(Point2D point, final int squareLength);
  }

  /** Enumeration of ways to flip the grid. */
  private static enum Flip {

    NONE {

      @Override
      public Point2D apply(final Point2D point, final int squareLength) {
        return point;
      }
    },
    X {

      @Override
      public Point2D apply(final Point2D point, final int squareLength) {
        return new Point2D(squareLength - point.getX() - 1, point.getY());
      }
    },
    Y {

      @Override
      public Point2D apply(final Point2D point, final int squareLength) {
        return new Point2D(point.getX(), point.getY());
      }
    };

    /** Apply this flip, returning a point's new location in a square. */
    public abstract Point2D apply(Point2D point, final int squareLength);
  }
}
