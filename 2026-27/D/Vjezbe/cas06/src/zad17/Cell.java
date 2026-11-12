package zad17;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class Cell implements Runnable {
    private AtomicInteger[][] matrix;
    private final int i, j;
    private final CyclicBarrier decisionBarrier, writeBarrier;
    public volatile static boolean stop = false;

    public Cell(AtomicInteger[][] matrix, int i, int j, CyclicBarrier decisionBarrier, CyclicBarrier writeBarrier) {
        this.i = i;
        this.j = j;
        this.decisionBarrier = decisionBarrier;
        this.writeBarrier = writeBarrier;
        this.matrix = matrix;
    }

    @Override
    public void run() {
        while(!stop) {
            int aliveNeighbours = 0;
            if(i > 0 && matrix[i - 1][j].get() == 1) aliveNeighbours++;
            if(i < matrix.length - 1 && matrix[i + 1][j].get() == 1) aliveNeighbours++;
            if(j < matrix[0].length - 1 && matrix[i][j + 1].get() == 1) aliveNeighbours++;
            if(j > 0 && matrix[i][j - 1].get() == 1) aliveNeighbours++;

            if(i > 0 && j > 0 && matrix[i - 1][j - 1].get() == 1) aliveNeighbours++;
            if(i > 0 && j < matrix[0].length - 1 && matrix[i - 1][j + 1].get() == 1) aliveNeighbours++;
            if(i < matrix.length - 1 && j > 0 && matrix[i + 1][j - 1].get() == 1) aliveNeighbours++;
            if(i < matrix.length - 1 && j < matrix[0].length - 1 && matrix[i + 1][j + 1].get() == 1) aliveNeighbours++;

            int nextState;

            if(matrix[i][j].get() == 0) { // Mrtav
                if(aliveNeighbours == 3) nextState = 1;
                else nextState = 0;
            } else { // Ziv
                if(aliveNeighbours >= 2 && aliveNeighbours <= 3) nextState = 1;
                else nextState = 0;
            }

//            System.out.println("Cell " + i + " " + j + " decided");

            try {
//                System.out.println("Cell " + i + " " + j + " waits for decisionBarrier.await() " + decisionBarrier.getNumberWaiting());
                decisionBarrier.await();
            } catch(InterruptedException | BrokenBarrierException e) {
                throw new RuntimeException(e);
            }

            matrix[i][j].set(nextState);
//            System.out.println("Cell " + i + " " + j + " wrote");

            try {
//                System.out.println("Cell " + i + " " + j + " waits for writeBarrier.await() " + writeBarrier.getNumberWaiting());
                writeBarrier.await();
            } catch(InterruptedException | BrokenBarrierException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
