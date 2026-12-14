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

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import us.coffeecode.advent_of_code.annotation.AdventOfCodeSolution;
import us.coffeecode.advent_of_code.annotation.Solver;
import us.coffeecode.advent_of_code.component.InputLoader;
import us.coffeecode.advent_of_code.component.PuzzleContext;
import us.coffeecode.advent_of_code.util.Point2D;

@AdventOfCodeSolution(year = 2026, day = 12)
@Component
public class Year2026Day12 {

  @Autowired
  private InputLoader il;

  @Solver(part = 1)
  public long calculate(final PuzzleContext pc) {
    final Map<Integer, Room> rooms = getInput(pc);
    // Off by one here because each pair of iterations effectively sandwiches one expansion.
    final Map<RoomConnection, Long> topLevel = getConnections(Integer.valueOf('T'), rooms, 9);
    // This returns the total number of spaces in the path: subtract one because we start one step inside the maze.
    return topLevel.get(new RoomConnection(Direction.W, Direction.E))
                   .longValue()
      - 1;
  }

  /** Get the connections between sides for the given room ID and number of recursive steps. */
  private Map<RoomConnection, Long> getConnections(final Integer room, final Map<Integer, Room> rooms, final int recursions) {
    final Map<RecursiveRoom, Map<RoomConnection, Long>> cache = new HashMap<>();
    getConnections(room, rooms, recursions, cache);
    return cache.get(new RecursiveRoom(room, recursions));
  }

  /** Get the connections between sides for the given room ID and number of recursive steps. */
  private Map<RoomConnection, Long> getConnections(final Integer room, final Map<Integer, Room> rooms, final int recursions, final Map<RecursiveRoom, Map<RoomConnection, Long>> cache) {
    final RecursiveRoom key = new RecursiveRoom(room, recursions);
    // Have not seen this combination of room and recursion level before so calculate it.
    if (!cache.containsKey(key)) {
      // This is a mundane room so run that algorithm.
      if (recursions == 0) {
        cache.put(key, getMundaneConnections(rooms.get(room)));
      }
      // This is a recursive room so we need to do extra steps.
      else {
        final int nextLowerRecursion = recursions - 1;
        // Pre-load all of the rooms at the next lower step level so they are available.
        final Map<Integer, Map<RoomConnection, Long>> connections = new HashMap<>();
        for (final Integer r : rooms.keySet()) {
          final RecursiveRoom childKey = new RecursiveRoom(r, nextLowerRecursion);
          if (!cache.containsKey(childKey)) {
            getConnections(r, rooms, nextLowerRecursion, cache);
          }
          connections.put(r, cache.get(childKey));
        }
        // Now load the requested room.
        cache.put(key, getRecursiveConnections(rooms.get(room), connections));
      }
    }
    return cache.get(key);
  }

  private Map<RoomConnection, Long> getRecursiveConnections(final Room room, final Map<Integer, Map<RoomConnection, Long>> connections) {
    final Map<RoomConnection, Long> result = new HashMap<>();
    for (final Direction entry : Direction.values()) {
      result.putAll(getRecursiveConnections(room, connections, entry));
    }
    return result;
  }

  private Map<RoomConnection, Long> getRecursiveConnections(final Room room, final Map<Integer, Map<RoomConnection, Long>> connections, final Direction entry) {
    final Map<RoomConnection, Long> result = new HashMap<>();
    final Queue<BfsState> queue = new PriorityQueue<>();
    queue.add(new BfsState(room.entries.get(entry), null, entry, 0));
    outer: while (!queue.isEmpty()) {
      final BfsState state = queue.remove();
      if (!state.location.isIn(room.recursive)) {
        for (final Direction d : Direction.values()) {
          if (room.entries.get(d)
                          .equals(state.previousLocation)) {
            result.put(new RoomConnection(entry, d), Long.valueOf(state.steps));
            continue outer;
          }
        }
      }
      for (final var mapEntry : connections.get(Integer.valueOf(state.location.get(room.recursive)))
                                           .entrySet()) {
        final RoomConnection locationConnection = mapEntry.getKey();
        if (locationConnection.contains(state.entry)) {
          final Direction move = locationConnection.other(state.entry);
          final long cost = mapEntry.getValue()
                                    .longValue();
          queue.add(new BfsState(move.apply(state.location), state.location, move.opposite(), state.steps + cost));
        }
      }
    }
    return result;
  }

  /** Get all connections between sides of a room mapped to their costs. */
  private Map<RoomConnection, Long> getMundaneConnections(final Room room) {
    final Map<RoomConnection, Long> result = new HashMap<>();
    for (final Direction entry : Direction.values()) {
      result.putAll(getMundaneConnections(room, entry));
    }
    return result;
  }

  /** Get all connections between one side of a room to the others mapped to their costs. */
  private Map<RoomConnection, Long> getMundaneConnections(final Room room, final Direction entry) {
    final Map<RoomConnection, Long> result = new HashMap<>();
    final Queue<BfsState> queue = new PriorityQueue<>();
    {
      // Start one step in from the start to avoid edge cases during the loop.
      final Point2D previous = room.entries.get(entry);
      final Point2D current = entry.applyReverse(previous);
      if (current.get(room.mundane) == OPEN) {
        queue.add(new BfsState(current, previous, entry, 2));
      }
    }
    outer: while (!queue.isEmpty()) {
      final BfsState state = queue.remove();
      for (final Direction d : Direction.values()) {
        if (room.entries.get(d)
                        .equals(state.location)) {
          result.put(new RoomConnection(state.entry, d), Long.valueOf(state.steps));
          continue outer;
        }
      }
      final long nextSteps = state.steps + 1;
      for (final Point2D nextLocation : state.location.getCardinalNeighbors()) {
        if (!nextLocation.equals(state.previousLocation) && (nextLocation.get(room.mundane) == OPEN)) {
          queue.add(new BfsState(nextLocation, state.location, state.entry, nextSteps));
        }
      }
    }
    return result;
  }

  private static record BfsState(Point2D location, Point2D previousLocation, Direction entry, long steps)
  implements Comparable<BfsState> {

    @Override
    public int compareTo(final BfsState o) {
      return Long.compare(steps, o.steps);
    }

    @Override
    public String toString() {
      return location + ", " + previousLocation + ", " + entry.name() + ", " + steps;
    }
  }

  /** Get the program input as a mapping of a room's ID to the room definition. */
  private Map<Integer, Room> getInput(final PuzzleContext pc) {
    Map<Integer, Room> rooms = new HashMap<>();
    final List<List<String>> groups = il.groups(pc);
    for (int i = 0; i < groups.size(); i += 3) {
      final String roomId = groups.get(i)
                                  .getFirst();
      final Integer key = Integer.valueOf(roomId.codePointAt(roomId.length() - 3));
      rooms.put(key, make(groups.get(i + 1), groups.get(i + 2)));
    }

    return rooms;
  }

  /** Make a room from recursive and mundane definitions. */
  private Room make(final List<String> recursive, final List<String> mundane) {
    final int s2 = recursive.size() - 1;
    final int s1 = s2 >> 1;
    final Map<Direction, Point2D> entries = Map.of(Direction.E, new Point2D(s2, s1), Direction.N, new Point2D(s1, 0), Direction.S,
      new Point2D(s1, s2), Direction.W, new Point2D(0, s1));
    return new Room(entries, recursive.stream()
                                      .map(s -> s.codePoints()
                                                 .toArray())
                                      .toArray(int[][]::new),
      mundane.stream()
             .map(s -> s.codePoints()
                        .toArray())
             .toArray(int[][]::new));
  }

  /** Represents one room definition in the input. */
  private static record Room(Map<Direction, Point2D> entries, int[][] recursive, int[][] mundane) {

    @Override
    public String toString() {
      return entries + "::" + Arrays.stream(recursive)
                                    .map(a -> new String(a, 0, a.length))
                                    .collect(Collectors.joining(", "))
        + "::" + Arrays.stream(mundane)
                       .map(a -> new String(a, 0, a.length))
                       .collect(Collectors.joining(", "));
    }
  }

  /** Represents one room at a specified recursion level. */
  private static record RecursiveRoom(Integer room, int level) {}

  /** Represents a connection between two directions of a room. */
  private static final class RoomConnection {

    private final Direction[] d;

    public RoomConnection(final Direction d1, final Direction d2) {
      if (d1 == d2) {
        throw new IllegalArgumentException(d1.name());
      }
      d = Arrays.stream(new Direction[] { d1, d2 })
                .sorted()
                .toArray(Direction[]::new);
    }

    boolean contains(final Direction dir) {
      return (d[0] == dir) || (d[1] == dir);
    }

    Direction other(final Direction dir) {
      return (d[0] == dir) ? d[1] : d[0];
    }

    @Override
    public boolean equals(final Object obj) {
      if (this == obj) {
        return true;
      }
      else if (obj instanceof RoomConnection) {
        final RoomConnection o = (RoomConnection) obj;
        return (d[0] == o.d[0]) && (d[1] == o.d[1]);
      }
      return false;
    }

    @Override
    public int hashCode() {
      return (1 << d[0].ordinal()) | (1 << d[1].ordinal());
    }

    @Override
    public String toString() {
      return d[0].toString() + d[1].toString();
    }
  }

  /** Represents one cardinal direction. */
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

    public Direction opposite() {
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

    public Point2D applyReverse(final Point2D p) {
      return p.add(-dx, -dy);
    }
  }

  private static final int OPEN = '.';
}
