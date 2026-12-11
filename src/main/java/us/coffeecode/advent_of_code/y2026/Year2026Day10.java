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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import us.coffeecode.advent_of_code.annotation.AdventOfCodeSolution;
import us.coffeecode.advent_of_code.annotation.Solver;
import us.coffeecode.advent_of_code.component.InputLoader;
import us.coffeecode.advent_of_code.component.PuzzleContext;
import us.coffeecode.advent_of_code.util.Point2D;

@AdventOfCodeSolution(year = 2026, day = 10)
@Component
public class Year2026Day10 {

  @Autowired
  private InputLoader il;

  @Solver(part = 1)
  public long calculatePart1(final PuzzleContext pc) {
    return getInput(pc).stream()
                       .mapToLong(mazes -> mazes.stream()
                                                .mapToLong(m -> m.locationsWeights.get(m.start)
                                                                                  .longValue())
                                                .sum())
                       .reduce(1, (a, b) -> a * b);
  }

  @Solver(part = 2)
  public long calculatePart2(final PuzzleContext pc) {
    return getInput(pc).stream()
                       .mapToLong(this::solveMazeGroup)
                       .reduce(1, (a, b) -> a * b);
  }

  /** Solve the group of mazes for part two. */
  private long solveMazeGroup(final List<Maze> mazes) {
    final Queue<State> states = new PriorityQueue<>();
    final Map<SeenKey, Long> seen = new HashMap<>();
    {
      final State state = new State(mazes.stream()
                                         .map(m -> m.start)
                                         .toList(),
        mazes.stream()
             .map(m -> (Point2D) null)
             .toList(),
        0, 0);
      states.add(state);
      seen.put(new SeenKey(state.currentLocations), Long.valueOf(0));
    }
    while (!states.isEmpty()) {
      final State state = states.remove();

      if (state.currentLocations.equals(mazes.stream()
                                             .map(Maze::end)
                                             .toList())) {
        return state.steps;
      }

      final long nextSteps = state.steps + 1;
      for (final Direction d : Direction.values()) {
        final List<Point2D> currentLocations = state.currentLocations;
        final List<Point2D> nextLocations = new ArrayList<>(state.currentLocations.size());
        long weight = 0;
        for (int i = 0; i < mazes.size(); ++i) {
          final Maze maze = mazes.get(i);
          Point2D nextLocation = d.apply(currentLocations.get(i));
          nextLocation = maze.locationsWeights.containsKey(nextLocation) ? nextLocation : state.currentLocations.get(i);
          nextLocations.add(nextLocation);
          weight = Math.max(weight, maze.locationsWeights.get(nextLocation)
                                                         .longValue());
        }
        final SeenKey key = new SeenKey(nextLocations);
        if (!currentLocations.equals(nextLocations) && (nextSteps < seen.getOrDefault(key, Long.valueOf(Long.MAX_VALUE))
                                                                        .longValue())) {
          seen.putIfAbsent(key, Long.valueOf(nextSteps));

          states.add(new State(nextLocations, currentLocations, nextSteps, weight));
        }
      }
    }
    return 0;
  }

  private static class SeenKey {

    final int[] coordinates;

    final int hashCode;

    public SeenKey(final List<Point2D> points) {
      coordinates = new int[points.size() << 1];
      int hash = 0;
      for (int i = 0; i < coordinates.length; i += 2) {
        final Point2D point = points.get(i >> 1);
        coordinates[i] = point.getX();
        coordinates[i + 1] = point.getY();
        hash ^= point.hashCode();
      }
      hashCode = hash;
    }

    @Override
    public boolean equals(final Object obj) {
      if (this == obj) {
        return true;
      }
      else if (obj instanceof SeenKey) {
        return Arrays.equals(coordinates, ((SeenKey) obj).coordinates);
      }
      return false;
    }

    @Override
    public int hashCode() {
      return hashCode;
    }
  }

  private record State(List<Point2D> currentLocations, List<Point2D> previousLocations, long steps, long distanceToGoal)
  implements Comparable<State> {

    @Override
    public int compareTo(final State o) {
      return Long.compare(steps + distanceToGoal, o.steps + o.distanceToGoal);
    }

  }

  /** Get the puzzle input a several groups of mazes. */
  private List<List<Maze>> getInput(final PuzzleContext pc) {
    return il.groupsAsObjects(pc, this::parseMazeGroup);
  }

  private static final int START = '@';

  private static final int END = 'S';

  private static final int PATH = '.';

  /** Given one group of lines from the input file, parse it into a group of mazes. */
  private List<Maze> parseMazeGroup(final List<String> lines) {
    final String startLine = lines.get(1);
    final String endLine = lines.reversed()
                                .get(1);
    final int[] starts = IntStream.iterate(startLine.indexOf(START), i -> i >= 0, i -> startLine.indexOf(START, i + 1))
                                  .toArray();
    final int[] ends = IntStream.iterate(endLine.indexOf(END), i -> i >= 0, i -> endLine.indexOf(END, i + 1))
                                .toArray();
    final List<Maze> mazes = new ArrayList<>(starts.length);
    for (int m = 0; m < starts.length; ++m) {
      final Set<Point2D> locations = new HashSet<>();
      Point2D start = null;
      Point2D end = null;
      for (int y = 0; y < lines.size(); ++y) {
        final String line = lines.get(y);
        for (int x = starts[m]; x <= ends[m]; ++x) {
          final Point2D p = new Point2D(x, y);
          final int ch = line.codePointAt(x);
          if (ch == START) {
            start = p;
            locations.add(p);
          }
          else if (ch == END) {
            end = p;
            locations.add(p);
          }
          else if (ch == PATH) {
            locations.add(p);
          }
        }
      }
      mazes.add(new Maze(getLocationWeights(locations, end), start, end));
    }
    return mazes;
  }

  /** Weight the locations in the maze where lower weights are fewer steps away from the goal. */
  private Map<Point2D, Long> getLocationWeights(final Set<Point2D> locations, final Point2D goal) {
    final Map<Point2D, Long> locationWeights = new HashMap<>();
    locationWeights.put(goal, Long.valueOf(0));
    weightRecurse(locationWeights, locations, goal, 1);
    return locationWeights;
  }

  /** Recursive step for weight calculation. */
  private void weightRecurse(final Map<Point2D, Long> locationWeights, final Set<Point2D> locations, final Point2D location, final int weight) {
    for (final Point2D neighbor : location.getCardinalNeighbors()) {
      if (locations.contains(neighbor) && !locationWeights.containsKey(neighbor)) {
        locationWeights.put(neighbor, Long.valueOf(weight));
        weightRecurse(locationWeights, locations, neighbor, weight + 1);
      }
    }
  }

  private record Maze(Map<Point2D, Long> locationsWeights, Point2D start, Point2D end) {}

  private static enum Direction {

    E(1, 0),
    N(0, -1),
    S(0, 1),
    W(-1, 0);

    private final int dx;

    private final int dy;

    private Direction(final int _dx, final int _dy) {
      dx = _dx;
      dy = _dy;
    }

    public Point2D apply(final Point2D p) {
      return p.add(dx, dy);
    }
  }
}
