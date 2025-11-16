package s21.domain.entity;

import s21.domain.utill.CellTypes;
import s21.domain.utill.Utillity;

import java.util.*;

public class PathFinder {

    private static class Node {
        Position pos;
        int g;         // расстояние от старта (теперь всегда +1)
        int f;         // g + h
        Node parent;

        Node(Position pos, int g, int f, Node parent) {
            this.pos = pos;
            this.g = g;
            this.f = f;
            this.parent = parent;
        }
    }

    public static List<Position> findPath(CellTypes[][] grid, Position start, boolean allowDiagonal) {
        Position goal = findPlayer(grid);
        List<Position> empty = Collections.emptyList();
        if (!Utillity.inRange(start)) return empty;
        if (start.equals(goal)) return Collections.singletonList(start);

        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt(n -> n.f));
        Map<Position, Integer> gScore = new HashMap<>();
        Set<Position> closed = new HashSet<>();

        int h0 = heuristic(start, goal, allowDiagonal);
        Node startNode = new Node(start, 0, h0, null);
        open.add(startNode);
        gScore.put(start, 0);

        while (!open.isEmpty()) {
            Node current = open.poll();
            if (current == null) break;

            Position curPos = current.pos;

            if (curPos.equals(goal)) {
                return reconstructPath(current);
            }

            closed.add(curPos);

            for (Position neighbor : Utillity.neighborsCell(curPos, allowDiagonal)) {
                if (!Utillity.inRange(neighbor)) continue;

                CellTypes type = grid[neighbor.y()][neighbor.x()];
                if (type == CellTypes.WALL) continue;

                if (allowDiagonal && isDiagonalMove(curPos, neighbor)) {
                    int dx = neighbor.x() - curPos.x();
                    int dy = neighbor.y() - curPos.y();
                    Position orth1 = new Position(curPos.x() + dx, curPos.y());
                    Position orth2 = new Position(curPos.x(), curPos.y() + dy);

                    if (!Utillity.inRange(orth1) || !Utillity.inRange(orth2)) continue;

                    if (grid[orth1.y()][orth1.x()] == CellTypes.WALL ||
                            grid[orth2.y()][orth2.x()] == CellTypes.WALL)
                        continue;
                }

                if (closed.contains(neighbor)) continue;

                int tentativeG = current.g + 1; // теперь любой шаг = 1
                Integer knownG = gScore.get(neighbor);

                if (knownG == null || tentativeG < knownG) {
                    gScore.put(neighbor, tentativeG);
                    int f = tentativeG + heuristic(neighbor, goal, allowDiagonal);
                    Node neighborNode = new Node(neighbor, tentativeG, f, current);
                    open.add(neighborNode);
                }
            }
        }

        return empty;
    }

    private static List<Position> reconstructPath(Node node) {
        LinkedList<Position> path = new LinkedList<>();
        Node cur = node;
        while (cur != null) {
            path.addFirst(cur.pos);
            cur = cur.parent;
        }
        return path;
    }

    private static Position findPlayer(CellTypes[][] grid) {
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                if (grid[y][x] == CellTypes.PERSON) {
                    return new Position(x, y); // x = колонка, y = строка
                }
            }
        }
        return null; // игрок не найден
    }


    private static int heuristic(Position a, Position b, boolean allowDiagonal) {
        int dx = Math.abs(a.x() - b.x());
        int dy = Math.abs(a.y() - b.y());

        if (allowDiagonal) {
            // Chebyshev distance (диагональная эвристика)
            return Math.max(dx, dy);
        } else {
            // Manhattan
            return dx + dy;
        }
    }

    private static boolean isDiagonalMove(Position a, Position b) {
        return a.x() != b.x() && a.y() != b.y();
    }
}
