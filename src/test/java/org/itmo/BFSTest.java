package org.itmo;

import org.junit.jupiter.api.Test;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.Buffer;
import java.util.HashSet;
import java.util.Random;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.BiFunction;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BFSTest {

    @Test
    public void bfsTest() throws IOException {
        int[] sizes = new int[]{10, 100, 1000, 10_000, 10_000, 50_000, 100_000, 1_000_000, 2_000_000};
        int[] connections = new int[]{50, 500, 5000, 50_000, 100_000, 1_000_000, 1_000_000, 10_000_000, 10_000_000};
        Random r = new Random(42);
        try (FileWriter fw = new FileWriter("tmp/results.txt")) {
            for (int i = 0; i < sizes.length; i++) {
                System.out.println("--------------------------");
                System.out.println("Generating graph of size " + sizes[i] + " ...wait");
                Graph g = new RandomGraphGenerator().generateGraph(r, sizes[i], connections[i]);
                System.out.println("Generation completed!\nStarting serial bfs");
                long serialTime = executeSerialBfsAndGetTime(g);
                System.out.println("Serial bfs completed!\nStarting parallel bfs");
                long parallelTime = executeParallelBfsAndGetTime(g);
                System.out.println("Parallel bfs completed!\nWriting results to file");
                fw.append("Times for " + sizes[i] + " vertices and " + connections[i] + " connections: ");
                fw.append("\nSerial: " + serialTime);
                fw.append("\nParallel: " + parallelTime);
                fw.append("\n--------\n");
            }
            fw.flush();
        }
    }


    private long executeSerialBfsAndGetTime(Graph g) {
        long startTime = System.currentTimeMillis();
        g.bfs(0);
        long endTime = System.currentTimeMillis();
        return endTime - startTime;
    }

    private long executeParallelBfsAndGetTime(Graph g) {
        long startTime = System.currentTimeMillis();
        g.parallelBFS(0);
        long endTime = System.currentTimeMillis();
        return endTime - startTime;
    }

    @Test
    public void correctStressTest() {
        int numIterations = 1000;
        Random random = new Random(42);

        for (int i = 0; i < numIterations; i++) {
            if (i % 100 == 0) {
                System.out.println("Iteration " + i);
            }
            int numNodes = random.nextInt(100) + 100;
            int numEdges = random.nextInt(numNodes * 2) + numNodes - 1;
            Graph graph = new RandomGraphGenerator().generateGraph(random, numNodes, numEdges);


            int serialVisitedNumber = graph.bfs(0);
            int parallelVisitedNumber = graph.parallelBFS(0);

            assertEquals(parallelVisitedNumber, serialVisitedNumber);
        }
    }

    @Test
    public void incorrectStressTest() {
        int numIterations = 1000;
        Random random = new Random(42);

        for (int i = 0; i < numIterations; i++) {
            if (i % 100 == 0) {
                System.out.println("Iteration " + i);
            }
            int numNodes = random.nextInt(100) + 100;
            int numEdges = random.nextInt(numNodes * 2) + numNodes - 1;
            Graph graph = new RandomGraphGenerator().generateGraph(random, numNodes, numEdges);


            int serialVisitedNumber = graph.bfs(0);
            int parallelVisitedNumber = graph.invalidParallelBFS(0);

            assertEquals(parallelVisitedNumber, serialVisitedNumber);
        }
    }

}
