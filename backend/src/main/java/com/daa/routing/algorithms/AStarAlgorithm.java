package com.daa.routing.algorithms;

import com.daa.routing.model.Edge;
import com.daa.routing.model.Graph;
import com.daa.routing.model.Node;
import com.daa.routing.model.PathResult;

import java.util.*;

public class AStarAlgorithm {
    private final Graph graph;

    public AStarAlgorithm(Graph graph) {
        this.graph = graph;
    }

    public PathResult findPath(int startId, int goalId) {
        long startTime = System.currentTimeMillis();
        long startMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

        Node goalNode = graph.getNode(goalId);

        Map<Integer, Double> gScore = new HashMap<>();
        Map<Integer, Double> fScore = new HashMap<>();
        Map<Integer, Integer> cameFrom = new HashMap<>();
        Set<Integer> visited = new HashSet<>();
        List<Integer> visitedNodesInOrder = new ArrayList<>();

        PriorityQueue<NodeFScore> openSet = new PriorityQueue<>(Comparator.comparingDouble(n -> n.fScore));

        gScore.put(startId, 0.0);
        double initialH = HeuristicFunction.haversine(graph.getNode(startId), goalNode);
        fScore.put(startId, initialH);
        openSet.add(new NodeFScore(startId, initialH));

        while (!openSet.isEmpty()) {
            NodeFScore current = openSet.poll();
            int currentId = current.nodeId;

            if (visited.contains(currentId)) {
                continue;
            }

            visited.add(currentId);
            visitedNodesInOrder.add(currentId);

            if (currentId == goalId) {
                return buildResult("ASTAR", cameFrom, goalId, gScore.get(goalId), 
                                   startTime, startMemory, visitedNodesInOrder);
            }

            for (Edge edge : graph.getNeighbors(currentId)) {
                int neighborId = edge.getTargetNode();
                if (visited.contains(neighborId)) continue;

                double tentativeGScore = gScore.getOrDefault(currentId, Double.MAX_VALUE) + edge.getWeight();

                if (tentativeGScore < gScore.getOrDefault(neighborId, Double.MAX_VALUE)) {
                    cameFrom.put(neighborId, currentId);
                    gScore.put(neighborId, tentativeGScore);
                    
                    double h = HeuristicFunction.haversine(graph.getNode(neighborId), goalNode);
                    double f = tentativeGScore + h;
                    fScore.put(neighborId, f);
                    
                    openSet.add(new NodeFScore(neighborId, f));
                }
            }
        }

        return buildResult("ASTAR", null, goalId, 0.0, startTime, startMemory, visitedNodesInOrder);
    }

    private PathResult buildResult(String algo, Map<Integer, Integer> cameFrom, int goalId, 
                                   double totalDist, long startTime, long startMemory, 
                                   List<Integer> visitedNodes) {
        long executionTime = System.currentTimeMillis() - startTime;
        long endMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        
        List<Integer> path = new ArrayList<>();
        if (cameFrom != null) {
            int current = goalId;
            while (cameFrom.containsKey(current)) {
                path.add(0, current);
                current = cameFrom.get(current);
            }
            path.add(0, current); // add start node
        }

        return PathResult.builder()
                .algorithm(algo)
                .path(path.isEmpty() ? null : path)
                .totalDistance(totalDist)
                .executionTimeMs(executionTime)
                .nodesExplored(visitedNodes.size())
                .memoryUsedBytes(Math.max(0, endMemory - startMemory))
                .visitedNodesInOrder(visitedNodes)
                .build();
    }

    private static class NodeFScore {
        int nodeId;
        double fScore;

        NodeFScore(int nodeId, double fScore) {
            this.nodeId = nodeId;
            this.fScore = fScore;
        }
    }
}
