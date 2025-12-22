package org.itmo;

import org.junit.jupiter.api.Test;

import java.io.*;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ParallelBFSPerformanceTest {

    @Test
    public void measureParallelBFSPerformanceByThread() throws IOException {
        System.out.println("Available processors: " + Runtime.getRuntime().availableProcessors());
        int[] threadCounts = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 12, 16, 20, 24, 28, 32};
        int iterationsPerThreadCount = 10;
        int graphSize = 250_000;
        int numEdges = 1_000_000;
        
        try (FileWriter fw = new FileWriter("tmp/parallel_bfs_performance_by_thread.csv")) {
            // Write CSV header
            fw.append("threads,time_ms\n");
            
            // Test each thread count
            for (int threadCount : threadCounts) {
                System.out.println("Testing with " + threadCount + " threads...");
                
                long totalTime = 0;
                
                for (int i = 0; i < iterationsPerThreadCount; i++) {
                    Random r = new Random();
                    Graph graph = new RandomGraphGenerator().generateGraph(r, graphSize, numEdges);

                    long startTime = System.nanoTime();
                    graph.parallelBFS(0, threadCount);
                    long endTime = System.nanoTime();
                    
                    long elapsedMs = (endTime - startTime) / 1_000_000;
                    totalTime += elapsedMs;
                    
                    System.out.println("  Iteration " + (i + 1) + "/" + iterationsPerThreadCount + ": " + elapsedMs + " ms");
                }
                
                double averageTime = (double) totalTime / iterationsPerThreadCount;
                System.out.println("Average time for " + threadCount + " threads: " + averageTime + " ms\n");
                
                fw.append(String.valueOf(threadCount))
                  .append(",")
                  .append(String.format("%.2f", averageTime))
                  .append("\n");
            }
            
            fw.flush();
            System.out.println("Results written to tmp/parallel_bfs_performance_by_thread.csv");
        }
    }

    @Test
    public void convertResultsToCSV() throws IOException {
        Pattern headerPattern = Pattern.compile("Times for (\\d+) vertices and (\\d+) connections:");
        Pattern serialPattern = Pattern.compile("Serial: (\\d+)");
        Pattern parallelPattern = Pattern.compile("Parallel: (\\d+)");

        try (BufferedReader reader = new BufferedReader(new FileReader("tmp/results.txt"));
             FileWriter writer = new FileWriter("tmp/bfs_perfomance_by_data.csv")) {
            
            // Write CSV header
            writer.append("vertices,connections,serial_time_ms,parallel_time_ms\n");
            
            String line;
            int vertices = 0;
            int connections = 0;
            int serialTime = 0;
            int parallelTime = 0;
            
            while ((line = reader.readLine()) != null) {
                Matcher headerMatcher = headerPattern.matcher(line);
                if (headerMatcher.find()) {
                    vertices = Integer.parseInt(headerMatcher.group(1));
                    connections = Integer.parseInt(headerMatcher.group(2));
                    continue;
                }
                
                Matcher serialMatcher = serialPattern.matcher(line);
                if (serialMatcher.find()) {
                    serialTime = Integer.parseInt(serialMatcher.group(1));
                    continue;
                }
                
                Matcher parallelMatcher = parallelPattern.matcher(line);
                if (parallelMatcher.find()) {
                    parallelTime = Integer.parseInt(parallelMatcher.group(1));
                    // Write the complete row when we have all data
                    writer.append(String.valueOf(vertices))
                          .append(",")
                          .append(String.valueOf(connections))
                          .append(",")
                          .append(String.valueOf(serialTime))
                          .append(",")
                          .append(String.valueOf(parallelTime))
                          .append("\n");
                    continue;
                }
            }
            
            writer.flush();
            System.out.println("Results converted to tmp/bfs_perfomance_by_data.csv");
        }
    }
}

