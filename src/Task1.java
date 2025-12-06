import java.math.BigInteger;
import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class Task1 {

    private final Executor executor;
    private final Random random = new Random();

    public Task1(Executor executor) {
        this.executor = executor;
    }

    public void run() {
        System.out.println("=== Завдання 1 (CompletableFuture + ООП) ===");

        long globalStart = System.nanoTime();

        CompletableFuture<Void> start = CompletableFuture.runAsync(
                () -> System.out.println("[1] Старт асинхронних обчислень..."),
                executor
        );

        long genStart = System.nanoTime();
        CompletableFuture<int[]> originalArrayFuture = generateArray()
                .whenComplete((arr, ex) -> printTime("Генерація масиву", genStart));

        CompletableFuture<Void> printOriginal = originalArrayFuture.thenAcceptAsync(
                arr -> System.out.println("[1] Початковий масив: " + Arrays.toString(arr)),
                executor
        );

        long incStart = System.nanoTime();
        CompletableFuture<int[]> incrementedFuture = incrementArray(originalArrayFuture)
                .whenComplete((arr, ex) -> printTime("Збільшення елементів", incStart));

        CompletableFuture<Void> printIncremented = incrementedFuture.thenAcceptAsync(
                arr -> System.out.println("[1] Модифікований масив (+5): " + Arrays.toString(arr)),
                executor
        );

        CompletableFuture<BigInteger> factorialFuture = calculateFactorial(originalArrayFuture, incrementedFuture);

        CompletableFuture<Void> printFactorial = factorialFuture.thenAcceptAsync(
                f -> System.out.println("[1] Факторіал результату: " + f),
                executor
        );

        CompletableFuture<Void> finish = factorialFuture.thenRunAsync(() -> {
            long total = (System.nanoTime() - globalStart) / 1_000_000;
            System.out.println("[1] Усі асинхронні операції завершені. Загальний час: " + total + " мс");
        }, executor);

        CompletableFuture.allOf(start, printOriginal, printIncremented, printFactorial, finish).join();
    }

    private CompletableFuture<int[]> generateArray() {
        return CompletableFuture.supplyAsync(() -> {
            int[] arr = new int[10];
            for (int i = 0; i < arr.length; i++) {
                arr[i] = random.nextInt(20) + 1;
            }
            FactorialUtils.sleep(200);
            return arr;
        }, executor);
    }

    private CompletableFuture<int[]> incrementArray(CompletableFuture<int[]> originalFuture) {
        return originalFuture.thenApplyAsync(arr ->
                Arrays.stream(arr).map(x -> x + 5).toArray(), executor
        );
    }

    private CompletableFuture<BigInteger> calculateFactorial(
            CompletableFuture<int[]> original,
            CompletableFuture<int[]> incremented
    ) {
        return original.thenCombineAsync(incremented, (arr1, arr2) -> {

            long sum1 = Arrays.stream(arr1).sum();
            long sum2 = Arrays.stream(arr2).sum();
            long total = sum1 + sum2;

            System.out.println("[1] Сума початкового масиву = " + sum1);
            System.out.println("[1] Сума зміненого масиву = " + sum2);
            System.out.println("[1] Загальна сума = " + total);

            return FactorialUtils.factorial(total);
        }, executor);
    }

    private void printTime(String label, long start) {
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("[1] " + label + " виконано за " + ms + " мс");
    }
}

