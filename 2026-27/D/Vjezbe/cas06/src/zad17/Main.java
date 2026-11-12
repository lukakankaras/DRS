package zad17;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) {
        int[][] mat = {
                {0, 0, 0, 0, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 1, 0, 0, 0, 0},
                {0, 0, 0, 1, 0, 1, 0, 0, 0},
                {0, 0, 1, 0, 0, 0, 1, 0, 0},
                {0, 0, 0, 1, 0, 1, 0, 0, 0},
                {0, 0, 0, 0, 1, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0, 0},
        };

        AtomicInteger[][] matrix = new AtomicInteger[mat.length][mat[0].length];

        for(int i = 0; i < matrix.length; i++) {
            for(int j = 0; j < matrix[0].length; j++) {
                matrix[i][j] = new AtomicInteger(mat[i][j]);
            }
        }

        CyclicBarrier decisionBarrier = new CyclicBarrier(mat.length * mat[0].length);
        Cell[][] cells = new Cell[mat.length][mat[0].length];

        AtomicInteger stopTurns = new AtomicInteger(10);

        CyclicBarrier writeBarrier = new CyclicBarrier(mat.length * mat[0].length, () -> {
            for(int i = 0; i < matrix.length; i++) {
                for(int j = 0; j < matrix[0].length; j++) {
                    System.out.print(matrix[i][j].get() + " ");
                }
                System.out.println();
            }
            System.out.println("--------------------------");

            stopTurns.addAndGet(-1);
            if(stopTurns.get() == 0) {
                Cell.stop = true;
            }
        });


        for(int i = 0; i < cells.length; i++) {
            for(int j = 0; j < cells[0].length; j++) {
                cells[i][j] = new Cell(matrix, i, j, decisionBarrier, writeBarrier);
            }
        }

        try(ExecutorService pool = Executors.newFixedThreadPool(cells.length * cells[0].length)) {
            for(int i = 0; i < cells.length; i++) {
                for(int j = 0; j < cells[0].length; j++) {
                    pool.execute(cells[i][j]);
                }
            }
        }
    }
}
