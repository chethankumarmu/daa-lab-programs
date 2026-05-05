package com.daa.routing.algorithms;

import com.daa.routing.model.Edge;
import com.daa.routing.model.Graph;
import com.daa.routing.model.Node;
import com.daa.routing.model.PathResult;

import java.util.*;

public class BidirectionalAStar {
    private final Graph graph;

    public BidirectionalAStar(Graph graph) {
        this.graph = graph;
    }

    public PathResult findPath(int startId, int goalId) {
        long startTime = System.currentTimeMillis();
        long startMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

        Node startNode = graph.getNode(startId);
        Node goalNode = graph.getNode(goalId);

        Map<Integer, Double> gScoreF = new HashMap<>();
        Map<Integer, Integer> cameFromF = new HashMap<>();
        Set<Integer> visitedF = new HashSet<>();

        Map<Integer, Double> gScoreB = new HashMap<>();
        Map<Integer, Integer> cameFromB = new HashMap<>();
        Set<Integer> visitedB = new HashSet<>();

        List<Integer> visitedNodesInOrder = new ArrayList<>();

        PriorityQueue<NodeFScore> openSetF = new PriorityQueue<>(Comparator.comparingDouble(n -> n.fScore));
        PriorityQueue<NodeFScore> openSetB = new PriorityQueue<>(Comparator.comparingDouble(n -> n.fScore));

        gScoreF.put(startId, 0.0);
        openSetF.add(new NodeFScore(startId, HeuristicFunction.haversine(startNode, goalNode)));

        gScoreB.put(goalId, 0.0);
        openSetB.add(new NodeFScore(goalId, HeuristicFunction.haversine(goalNode, startNode)));

        int meetingNode = -1;
        double bestPathDist = Double.MAX_VALUE;

        while (!openSetF.isEmpty() && !openSetB.isEmpty()) {
            // --- Forward Search Step ---
            NodeFScore currentF = openSetF.poll();
            int currentIdF = currentF.nodeId;

            if (!visitedF.contains(currentIdF)) {
                visitedF.add(currentIdF);
                visitedNodesInOrder.add(currentIdF);

                // Pruning: if this node's best-case cost exceeds current best, stop forward search
                if (gScoreF.getOrDefault(currentIdF, Double.MAX_VALUE) < bestPathDist) {
                    for (Edge edge : graph.getNeighbors(currentIdF)) {
                        int neighborId = edge.getTargetNode();
                        if (visitedF.contains(neighborId)) continue;

                        double tentativeG = gScoreF.getOrDefault(currentIdF, Double.MAX_VALUE) + edge.getWeight();
                        if (tentativeG < gScoreF.getOrDefault(neighborId, Double.MAX_VALUE)) {
                            cameFromF.put(neighborId, currentIdF);
                            gScoreF.put(neighborId, tentativeG);
                            double h = HeuristicFunction.haversine(graph.getNode(neighborId), goalNode);
                            openSetF.add(new NodeFScore(neighborId, tentativeG + h));

                            if (visitedB.contains(neighborId)) {
                                double total = tentativeG + gScoreB.getOrDefault(neighborId, Double.MAX_VALUE);
                                if (total < bestPathDist) {
                                    bestPathDist = total;
                                    meetingNode = neighborId;
                                }
                            }
                        }
                    }
                }
            }

            // --- Backward Search Step ---
            NodeFScore currentB = openSetB.poll();
            int currentIdB = currentB.nodeId;

            if (!visitedB.contains(currentIdB)) {
                visitedB.add(currentIdB);
                visitedNodesInOrder.add(currentIdB);

                if (gScoreB.getOrDefault(currentIdB, Double.MAX_VALUE) < bestPathDist) {
                    for (Edge edge : graph.getNeighbors(currentIdB)) {
                        int neighborId = edge.getTargetNode();
                        if (visitedB.contains(neighborId)) continue;

                        double tentativeG = gScoreB.getOrDefault(currentIdB, Double.MAX_VALUE) + edge.getWeight();
                        if (tentativeG < gScoreB.getOrDefault(neighborId, Double.MAX_VALUE)) {
                            cameFromB.put(neighborId, currentIdB);
                            gScoreB.put(neighborId, tentativeG);
                            double h = HeuristicFunction.haversine(graph.getNode(neighborId), startNode);
                            openSetB.add(new NodeFScore(neighborId, tentativeG + h));

                            if (visitedF.contains(neighborId)) {
                                double total = tentativeG + gScoreF.getOrDefault(neighborId, Double.MAX_VALUE);
                                if (total < bestPathDist) {
                                    bestPathDist = total;
                                    meetingNode = neighborId;
                                }
                            }
                        }
                    }
                }
            }

            // Safe termination check (null-safe peek)
            if (meetingNode != -1) {
                NodeFScore peekF = openSetF.peek();
                NodeFScore peekB = openSetB.peek();
                if (peekF != null && peekB != null && (peekF.fScore + peekB.fScore >= bestPathDist)) {
                    break;
                }
            }
        }

        return buildResult("BIDIRECTIONAL", cameFromF, cameFromB, startId, goalId, meetingNode, bestPathDist, startTime, startMemory, visitedNodesInOrder);
    }

    private PathResult buildResult(String algo, Map<Integer, Integer> cameFromF, Map<Integer, Integer> cameFromB,
                                   int startId, int goalId, int meetingNode, double totalDist,
                                   long startTime, long startMemory, List<Integer> visitedNodes) {
        long executionTime = System.currentTimeMillis() - startTime;
        long endMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

        List<Integer> path = new ArrayList<>();
        if (meetingNode != -1) {
            // Reconstruct forward path: start -> meetingNode
            LinkedList<Integer> fwdPath = new LinkedList<>();
            int cur = meetingNode;
            while (cameFromF.containsKey(cur)) {
                fwdPath.addFirst(cur);
                cur = cameFromF.get(cur);
            }
            fwdPath.addFirst(startId);

            // Reconstruct backward path: meetingNode -> goal
            List<Integer> bwdPath = new ArrayList<>();
            cur = meetingNode;
            while (cameFromB.containsKey(cur)) {
                cur = cameFromB.get(cur);
                bwdPath.add(cur);
            }

            path.addAll(fwdPath);
            path.addAll(bwdPath);
        }

        return PathResult.builder()
                .algorithm(algo)
                .path(path.isEmpty() ? null : path)
                .totalDistance(totalDist == Double.MAX_VALUE ? 0.0 : totalDist)
                .executionTimeMs(executionTime)
                .nodesExplored(visitedNodes.size())
                .memoryUsedBytes(Math.max(0, endMemory - startMemory))
                .visitedNodesInOrder(visitedNodes)
                .build();
    }

    private static class NodeFScore {
        int nodeId;
        double fScore;
        NodeFScore(int nodeId, double fScore) { this.nodeId = nodeId; this.fScore = fScore; }
    }
}
