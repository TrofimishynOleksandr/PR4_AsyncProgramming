import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {

    public static void main(String[] args) {

        ExecutorService executor = Executors.newFixedThreadPool(4);

        try {
            Task1 task1 = new Task1(executor);
            Task2 task2 = new Task2(executor);

            task1.run();
            task2.run();

        } finally {
            executor.shutdown();
        }
    }
}
