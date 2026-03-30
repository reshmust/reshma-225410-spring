import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class ConcurrencyHandle {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        CompletableFuture<Integer> future1 = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(1000);

               // if (true) throw new RuntimeException("Exception in future1");
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            return 10;  // First result is 10
        });

        // Simulating the second asynchronous task
        CompletableFuture<Integer> future2 = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(500); // Simulating a faster task
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
           // throw new RuntimeException("Exception in future2");
            return 20;  // Second result is 20
        });

        // Chaining future1 inside another future using thenCompose
        CompletableFuture<Integer> future3 = future1.thenCompose(result1 -> {
            // Use result1 (which is 10) to start another async task
            return CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(500);  // Simulate another task
                    return result1 * 2;  // Multiply the result by 2 (10 * 2 = 20)
                } catch (InterruptedException e) {
                    e.printStackTrace();
                    return 0;
                }
            });
        });

        // Combine the results of future2 and future3, with exception handling
        CompletableFuture<Integer> combinedFuture = future2.thenCombine(future3, (result2, result3) -> result2 + result3)
                .exceptionally(ex -> {
                    System.out.println("Exception occurred during combining: " + ex.getMessage());
                    return -1;  // Return a default value in case of error
                });

        // Handle the combined result and print it
        combinedFuture.handle((result, ex) -> {
            if (ex != null) {
                System.out.println("Handled exception: " + ex.getMessage());
                return -1;
            } else {
                System.out.println("Combined result: " + result);
                return result;
            }
        });

        combinedFuture.get();
    }
}