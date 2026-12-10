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
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import us.coffeecode.advent_of_code.annotation.AdventOfCodeSolution;
import us.coffeecode.advent_of_code.annotation.Solver;
import us.coffeecode.advent_of_code.component.InputLoader;
import us.coffeecode.advent_of_code.component.PuzzleContext;
import us.coffeecode.advent_of_code.util.Point2D;

@AdventOfCodeSolution(year = 2026, day = 9)
@Component
public class Year2026Day09 {

  @Autowired
  private InputLoader il;

  @Solver(part = 1)
  public long calculatePart1(final PuzzleContext pc) {
    final Location[][] grid = getInput(pc);
    solveByContext(grid);
    return getScore(grid);
  }

  @Solver(part = 2)
  public long calculatePart2(final PuzzleContext pc) {
    final Location[][] grid = getInput(pc);
    solveByColoring(grid);
    return getScore(grid);
  }

  /** Solve by context only: look at adjacent locations. */
  private void solveByContext(final Location[][] grid) {
    boolean changed = true;
    while (changed) {
      changed = false;
      for (int y = 0; y < grid.length; ++y) {
        for (int x = 0; x < grid[y].length; ++x) {
          // There are multiple directions but it is not solved.
          if (grid[y][x].isUnsolved()) {
            final Collection<Direction> connected = new ArrayList<>(4);
            final Collection<Direction> solved = new ArrayList<>(4);
            // Turn off travel in directions where the other location cannot connect.
            if (grid[y][x].isOn(Direction.N)) {
              if (grid[y - 1][x].isOff(Direction.S)) {
                grid[y][x].setOff(Direction.N);
                changed = true;
              }
              else {
                connected.add(Direction.N);
                if (grid[y - 1][x].isSolved()) {
                  solved.add(Direction.N);
                }
              }
            }
            if (grid[y][x].isOn(Direction.W)) {
              if (grid[y][x - 1].isOff(Direction.E)) {
                grid[y][x].setOff(Direction.W);
                changed = true;
              }
              else {
                connected.add(Direction.W);
                if (grid[y][x - 1].isSolved()) {
                  solved.add(Direction.W);
                }
              }
            }
            if (grid[y][x].isOn(Direction.S)) {
              if (grid[y + 1][x].isOff(Direction.N)) {
                grid[y][x].setOff(Direction.S);
                changed = true;
              }
              else {
                connected.add(Direction.S);
                if (grid[y + 1][x].isSolved()) {
                  solved.add(Direction.S);
                }
              }
            }
            if (grid[y][x].isOn(Direction.E)) {
              if (grid[y][x + 1].isOff(Direction.W)) {
                grid[y][x].setOff(Direction.E);
                changed = true;
              }
              else {
                connected.add(Direction.E);
                if (grid[y][x + 1].isSolved()) {
                  solved.add(Direction.E);
                }
              }
            }
            // If this location has more than two connections but two neighbors are solved, this is also solved.
            if ((connected.size() > 2) && (solved.size() == 2)) {
              for (final Direction d : connected) {
                if (!solved.contains(d)) {
                  grid[y][x].setOff(d);
                  d.apply(new Point2D(x, y))
                   .get(grid)
                   .setOff(d.inverse());
                }
              }
              changed = true;
            }
          }
        }
      }
    }
  }

  /**
   * Solve by considering location coloring. This examines cases where a location's connections may be ambiguous but
   * adding segment colors to the mix allows turning off potential connections that would otherwise create loops other
   * than the one big loop in the final solution.
   */
  private void solveByColoring(final Location[][] grid) {
    boolean changed = true;
    while (changed) {
      solveByContext(grid);
      doColoring(grid);
      changed = false;
      // Examine pairs of horizontally adjacent colors.
      for (int y = 0; y < grid.length; ++y) {
        for (int x = 0; x < grid[y].length; ++x) {
          final Point2D p1 = new Point2D(x, y);
          if (p1.get(grid)
                .isUnsolved()) {
            // Check this point and the one to the right.
            final Point2D p2 = new Point2D(x + 1, y);
            final Point2D p3 = new Point2D(x, y + 1);
            if (p2.isIn(grid) && p2.get(grid)
                                   .isUnsolved()
              && p1.get(grid)
                   .isOn(Direction.E)
              && p2.get(grid)
                   .isOn(Direction.W)) {
              final int[] p1Colors = Arrays.stream(Direction.values())
                                           .filter(d -> d != Direction.E)
                                           .filter(p1.get(grid)::isOn)
                                           .map(d -> d.apply(p1)
                                                      .get(grid))
                                           .filter(l -> l.isSolved())
                                           .mapToInt(l -> l.color)
                                           .sorted()
                                           .toArray();
              final int[] p2Colors = Arrays.stream(Direction.values())
                                           .filter(d -> d != Direction.W)
                                           .filter(p2.get(grid)::isOn)
                                           .map(d -> d.apply(p2)
                                                      .get(grid))
                                           .filter(l -> l.isSolved())
                                           .mapToInt(l -> l.color)
                                           .sorted()
                                           .toArray();
              for (final int color : p1Colors) {
                if (Arrays.binarySearch(p2Colors, color) >= 0) {
                  // This would form a loop: break the link.
                  p1.get(grid)
                    .setOff(Direction.E);
                  p2.get(grid)
                    .setOff(Direction.W);
                  changed = true;
                }
              }
            }
            // Check this point and the one below.
            if (p3.isIn(grid) && p3.get(grid)
                                   .isUnsolved()
              && p1.get(grid)
                   .isOn(Direction.S)
              && p3.get(grid)
                   .isOn(Direction.N)) {
              final int[] p1Colors = Arrays.stream(Direction.values())
                                           .filter(d -> d != Direction.S)
                                           .filter(p1.get(grid)::isOn)
                                           .map(d -> d.apply(p1)
                                                      .get(grid))
                                           .filter(l -> l.isSolved())
                                           .mapToInt(l -> l.color)
                                           .sorted()
                                           .toArray();
              final int[] p3Colors = Arrays.stream(Direction.values())
                                           .filter(d -> d != Direction.N)
                                           .filter(p3.get(grid)::isOn)
                                           .map(d -> d.apply(p3)
                                                      .get(grid))
                                           .filter(l -> l.isSolved())
                                           .mapToInt(l -> l.color)
                                           .sorted()
                                           .toArray();
              for (final int color : p1Colors) {
                if (Arrays.binarySearch(p3Colors, color) >= 0) {
                  // This would form a loop: break the link.
                  p1.get(grid)
                    .setOff(Direction.S);
                  p3.get(grid)
                    .setOff(Direction.N);
                  changed = true;
                }
              }
            }
          }
        }
      }
    }
  }

  /** Add coloring to the grid. This groups locations into loop segments. It overwrites any existing coloring. */
  private void doColoring(final Location[][] grid) {
    int color = 0;
    for (final Location[] row : grid) {
      for (final Location e : row) {
        e.clearColor();
      }
    }
    for (int y = 0; y < grid.length; ++y) {
      for (int x = 0; x < grid[y].length; ++x) {
        // Found a solved location that is not already part of a segment.
        if (grid[y][x].isSolved() && grid[y][x].hasNoColor()) {
          grid[y][x].color = ++color;
          spreadColor(grid, new Point2D(x, y));
        }
      }
    }
  }

  /** Spread color from one location to all others that connect to it that are not colored the same. */
  private void spreadColor(final Location[][] grid, final Point2D p_start) {
    final Location start = p_start.get(grid);
    final Set<Point2D> visited = new HashSet<>();
    visited.add(p_start);
    final List<Point2D> check = new LinkedList<>();
    Arrays.stream(Direction.values())
          .filter(start::isOn)
          .map(d -> d.apply(p_start))
          .forEach(check::add);
    while (!check.isEmpty()) {
      final Point2D p_next = check.removeFirst();
      final Location next = p_next.get(grid);
      if (next.isSolved() && (next.color != start.color)) {
        next.color = start.color;
        visited.add(p_next);
        Arrays.stream(Direction.values())
              .filter(next::isOn)
              .map(d -> d.apply(p_next))
              .filter(p -> !visited.contains(p))
              .forEach(check::add);
      }
    }
  }

  /** Get the initial board state with directions and colors initialized. */
  private Location[][] getInput(final PuzzleContext pc) {
    final int[][] input = il.linesAsCodePoints(pc);
    final Location[][] grid = new Location[input.length][input[0].length];
    for (int y = 0; y < input.length; ++y) {
      for (int x = 0; x < input[y].length; ++x) {
        grid[y][x] = new Location();
        // Don't bother with obstructions at all: default state is fine.
        if (input[y][x] == '.') {
          grid[y][x].setAllOn();
          if (y == 0) {
            grid[y][x].setOff(Direction.N);
          }
          else if (y == grid.length - 1) {
            grid[y][x].setOff(Direction.S);
          }
          if (x == 0) {
            grid[y][x].setOff(Direction.W);
          }
          else if (x == grid[y].length - 1) {
            grid[y][x].setOff(Direction.E);
          }
        }
        else if (input[y][x] == '|') {
          grid[y][x].setOn(Direction.N);
          grid[y][x].setOn(Direction.S);
        }
        else if (input[y][x] == '-') {
          grid[y][x].setOn(Direction.E);
          grid[y][x].setOn(Direction.W);
        }
        else if (input[y][x] == 'F') {
          grid[y][x].setOn(Direction.S);
          grid[y][x].setOn(Direction.E);
        }
        else if (input[y][x] == '7') {
          grid[y][x].setOn(Direction.W);
          grid[y][x].setOn(Direction.S);
        }
        else if (input[y][x] == 'L') {
          grid[y][x].setOn(Direction.N);
          grid[y][x].setOn(Direction.E);
        }
        else if (input[y][x] == 'J') {
          grid[y][x].setOn(Direction.W);
          grid[y][x].setOn(Direction.N);
        }
      }
    }
    return grid;
  }

  /** Get the score for the grid. */
  public long getScore(final Location[][] grid) {
    long score = 0;
    for (int y = 0; y < grid.length; ++y) {
      for (int x = 0; x < grid[y].length; ++x) {
        score += scores[grid[y][x].directions] * (y + 1 + 1_000 * x);
      }
    }
    return score;
  }

  private static final int[] scores = new int[(1 << Direction.values().length)];
  static {
    scores[Direction.N.mask | Direction.S.mask] = 2;
    scores[Direction.E.mask | Direction.W.mask] = 3;
    scores[Direction.S.mask | Direction.E.mask] = 5;
    scores[Direction.S.mask | Direction.W.mask] = 7;
    scores[Direction.N.mask | Direction.E.mask] = 11;
    scores[Direction.N.mask | Direction.W.mask] = 13;
  }

  /** Represents a single location in the grid with directions to its neighbors and a color that links them. */
  private static final class Location {

    public int directions = 0;

    public int color = -1;

    public void clearColor() {
      color = -1;
    }

    public boolean hasNoColor() {
      return color == -1;
    }

    public boolean isSolved() {
      return Integer.bitCount(directions) == 2;
    }

    public boolean isUnsolved() {
      return Integer.bitCount(directions) > 2;
    }

    public boolean isOn(final Direction d) {
      return (directions & d.mask) > 0;
    }

    public void setOn(final Direction d) {
      directions |= d.mask;
    }

    public void setAllOn() {
      directions = (Direction.E.mask | Direction.N.mask | Direction.S.mask | Direction.W.mask);
    }

    public boolean isOff(final Direction d) {
      return (directions & d.mask) == 0;
    }

    public void setOff(final Direction d) {
      directions &= ~d.mask;
    }
  }

  private static enum Direction {

    E(0x01, 1, 0),
    N(0x02, 0, -1),
    S(0x04, 0, 1),
    W(0x08, -1, 0);

    public final int mask;

    private final int dx;

    private final int dy;

    private Direction(final int _mask, final int _dx, final int _dy) {
      mask = _mask;
      dx = _dx;
      dy = _dy;
    }

    public Direction inverse() {
      for (final Direction d : values()) {
        if ((d.dx == -dx) && (d.dy == -dy)) {
          return d;
        }
      }
      throw new IllegalStateException();
    }

    public Point2D apply(final Point2D p) {
      return p.add(dx, dy);
    }
  }
}
