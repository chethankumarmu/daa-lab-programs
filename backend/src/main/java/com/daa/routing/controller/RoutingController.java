package com.daa.routing.controller;

import com.daa.routing.algorithms.AStarAlgorithm;
import com.daa.routing.algorithms.DijkstraAlgorithm;
import com.daa.routing.algorithms.ContractionHierarchies;
import com.daa.routing.algorithms.BidirectionalAStar;
import com.daa.routing.dto.RouteRequest;
import com.daa.routing.dto.PathDetailsResponse;
import com.daa.routing.model.Graph;
import com.daa.routing.model.Node;
import com.daa.routing.model.PathResult;
import com.daa.routing.util.GraphBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/route")
@CrossOrigin(origins = "*")
public class RoutingController {

    // Build one graph per bounding-box key so repeated identical requests are cached
    private final Map<String, Graph> graphCache = new HashMap<>();

    private Graph getGraph(RouteRequest request) {
        double margin = 0.05;
        double minLat = Math.min(request.getStartLat(), request.getEndLat()) - margin;
        double maxLat = Math.max(request.getStartLat(), request.getEndLat()) + margin;
        double minLng = Math.min(request.getStartLng(), request.getEndLng()) - margin;
        double maxLng = Math.max(request.getStartLng(), request.getEndLng()) + margin;

        // Round to 2 dp for cache key
        String key = String.format("%.2f_%.2f_%.2f_%.2f", minLat, maxLat, minLng, maxLng);
        return graphCache.computeIfAbsent(key, k ->
                GraphBuilder.buildGridGraph(15, 15, minLat, minLng, maxLat, maxLng));
    }

    @PostMapping("/find")
    public ResponseEntity<PathDetailsResponse> findRoute(@RequestBody RouteRequest request) {
        Graph graph = getGraph(request);

        int startNode = GraphBuilder.findNearestNode(graph, request.getStartLat(), request.getStartLng());
        int endNode   = GraphBuilder.findNearestNode(graph, request.getEndLat(),   request.getEndLng());

        PathResult result = runAlgorithm(request.getAlgorithm(), graph, startNode, endNode);
        return ResponseEntity.ok(mapToResponse(result, graph));
    }

    @PostMapping("/compare")
    public ResponseEntity<List<PathDetailsResponse>> compareRoutes(@RequestBody RouteRequest request) {
        Graph graph = getGraph(request);
        int startNode = GraphBuilder.findNearestNode(graph, request.getStartLat(), request.getStartLng());
        int endNode   = GraphBuilder.findNearestNode(graph, request.getEndLat(),   request.getEndLng());

        List<PathDetailsResponse> results = new ArrayList<>();
        for (String algo : new String[]{"DIJKSTRA", "ASTAR", "BIDIRECTIONAL"}) {
            try {
                PathResult r = runAlgorithm(algo, graph, startNode, endNode);
                results.add(mapToResponse(r, graph));
            } catch (Exception e) {
                // Skip failing algo, don't crash the whole compare
                PathDetailsResponse err = new PathDetailsResponse();
                err.setAlgorithm(algo);
                err.setTotalDistance(0.0);
                err.setExecutionTimeMs(0L);
                err.setNodesExplored(0);
                results.add(err);
            }
        }
        return ResponseEntity.ok(results);
    }

    private PathResult runAlgorithm(String algo, Graph graph, int startNode, int endNode) {
        if ("ASTAR".equalsIgnoreCase(algo)) {
            return new AStarAlgorithm(graph).findPath(startNode, endNode);
        } else if ("CH".equalsIgnoreCase(algo)) {
            return new ContractionHierarchies(graph).findPath(startNode, endNode);
        } else if ("BIDIRECTIONAL".equalsIgnoreCase(algo)) {
            return new BidirectionalAStar(graph).findPath(startNode, endNode);
        } else {
            return new DijkstraAlgorithm(graph).findPath(startNode, endNode);
        }
    }

    private PathDetailsResponse mapToResponse(PathResult result, Graph graph) {
        PathDetailsResponse response = new PathDetailsResponse();
        response.setAlgorithm(result.getAlgorithm());
        response.setTotalDistance(result.getTotalDistance() != null ? result.getTotalDistance() : 0.0);
        response.setExecutionTimeMs(result.getExecutionTimeMs() != null ? result.getExecutionTimeMs() : 0L);
        response.setNodesExplored(result.getNodesExplored() != null ? result.getNodesExplored() : 0);
        response.setMemoryUsedBytes(result.getMemoryUsedBytes() != null ? result.getMemoryUsedBytes() : 0L);

        List<PathDetailsResponse.NodeDto> details = new ArrayList<>();
        if (result.getPath() != null) {
            for (Integer nodeId : result.getPath()) {
                Node n = graph.getNode(nodeId);
                if (n != null) {
                    details.add(new PathDetailsResponse.NodeDto(n.getLatitude(), n.getLongitude()));
                }
            }
        }
        response.setPathDetails(details);

        List<PathDetailsResponse.NodeDto> visitedDetails = new ArrayList<>();
        if (result.getVisitedNodesInOrder() != null) {
            for (Integer nodeId : result.getVisitedNodesInOrder()) {
                Node n = graph.getNode(nodeId);
                if (n != null) {
                    visitedDetails.add(new PathDetailsResponse.NodeDto(n.getLatitude(), n.getLongitude()));
                }
            }
        }
        response.setVisitedNodesDetails(visitedDetails);

        return response;
    }
}
