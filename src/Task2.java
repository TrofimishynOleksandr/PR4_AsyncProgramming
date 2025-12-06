import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class Task2 {

    private final Executor executor;
    private final Random random = new Random();

    public Task2(Executor executor) {
        this.executor = executor;
    }

    public void run() {
        System.out.println("\n=== Завдання 2 (CompletableFuture + ООП) ===");

        long globalStart = System.nanoTime();

        CompletableFuture<int[]> seqFuture = generateSequence();

        CompletableFuture<Void> printSeq = seqFuture.thenAcceptAsync(
                arr -> System.out.println("[2] Початкова послідовність: " + Arrays.toString(arr)),
                executor
        );

        CompletableFuture<int[]> pairSumsFuture = seqFuture.thenApplyAsync(arr -> {
            int[] sums = new int[arr.length - 1];
            for (int i = 0; i < sums.length; i++) {
                sums[i] = arr[i] + arr[i + 1];
            }
            return sums;
        }, executor);

        CompletableFuture<Void> printPairSums = pairSumsFuture.thenAcceptAsync(
                arr -> System.out.println("[2] Пари (ai + ai+1): " + Arrays.toString(arr)),
                executor
        );

        CompletableFuture<Integer> minFuture = pairSumsFuture.thenApplyAsync(
                arr -> Arrays.stream(arr).min().orElseThrow(), executor
        );

        CompletableFuture<Void> printMin = minFuture.thenAcceptAsync(
                min -> System.out.println("[2] Мінімум сум = " + min),
                executor
        );

        CompletableFuture<Void> finish = minFuture.thenRunAsync(() -> {
            long ms = (System.nanoTime() - globalStart) / 1_000_000;
            System.out.println("[2] Усі операції завершені. Час = " + ms + " мс");
        }, executor);

        CompletableFuture.allOf(printSeq, printPairSums, printMin, finish).join();
    }

    private CompletableFuture<int[]> generateSequence() {
        return CompletableFuture.supplyAsync(() -> {
            int[] arr = new int[20];
            for (int i = 0; i < arr.length; i++) {
                arr[i] = random.nextInt(50) + 1;
            }
            FactorialUtils.sleep(200);
            return arr;
        }, executor);
    }
}