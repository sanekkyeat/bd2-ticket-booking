package ro.ugal.ticketbooking;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ApiLoadTest {

    public static void main(String[] args) throws InterruptedException {
        int totalRequests = 1000;
        int concurrentThreads = 20;
        String targetUrl = "http://localhost:8080/api/venues";

        HttpClient client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .build();

        ExecutorService executor = Executors.newFixedThreadPool(concurrentThreads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);
        List<Long> latencies = Collections.synchronizedList(new ArrayList<>());

        System.out.println("Pornire Load Test: " + totalRequests + " cereri cu " + concurrentThreads + " thread-uri concurente...");
        long startTestTime = System.currentTimeMillis();

        for (int i = 0; i < totalRequests; i++) {
            executor.submit(() -> {
                long reqStart = System.nanoTime();
                try {
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(targetUrl))
                            .GET()
                            .build();

                    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                    long durationMs = (System.nanoTime() - reqStart) / 1_000_000;
                    latencies.add(durationMs);

                    if (response.statusCode() == 200) {
                        successCount.incrementAndGet();
                    } else {
                        errorCount.incrementAndGet();
                    }
                } catch (Exception e) {
                    errorCount.incrementAndGet();
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(2, TimeUnit.MINUTES);

        long totalDurationMs = System.currentTimeMillis() - startTestTime;
        double rps = (totalRequests * 1000.0) / totalDurationMs;
        double avgLatency = latencies.stream().mapToLong(Long::longValue).average().orElse(0);
        long maxLatency = latencies.stream().mapToLong(Long::longValue).max().orElse(0);

        System.out.println("=========================================");
        System.out.println("REZULTATE LOAD TEST (ETAPA 4):");
        System.out.println("Total cereri trimise: " + totalRequests);
        System.out.println("Cereri reusite (200 OK): " + successCount.get());
        System.out.println("Erori: " + errorCount.get());
        System.out.println("Timp total executie: " + totalDurationMs + " ms");
        System.out.printf("Throughput (RPS): %.2f cereri/secunda%n", rps);
        System.out.printf("Latenta medie (Avg): %.2f ms%n", avgLatency);
        System.out.println("Latenta maxima (Max): " + maxLatency + " ms");
        System.out.println("=========================================");
    }
}