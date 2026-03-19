package org.example.batchjobs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@SpringBootApplication
public class ProductLoaderApplication implements CommandLineRunner {

    private final ProductLoadService productLoadService;
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int EXPECTED_FIELDS = 12;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public ProductLoaderApplication(ProductLoadService productLoadService) {
        this.productLoadService = productLoadService;
    }

    public static void main(String[] args) {
        SpringApplication.run(ProductLoaderApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // Truncate table for a clean start
        jdbcTemplate.execute("TRUNCATE TABLE product");

        Path filePath = Paths.get("C:\\Batch job\\testdata.csv");
        System.out.println("Loading file: " + filePath.toAbsolutePath());

        // Read all lines
        List<String> allLines = Files.readAllLines(filePath);
        if (allLines.isEmpty()) {
            System.out.println("File is empty.");
            return;
        }

        // Skip header (first line)
        List<String> dataLines = allLines.subList(1, allLines.size());
        int totalLines = dataLines.size();
        System.out.println("Total data lines: " + totalLines);

        int batchSize = 25_000; // lines per chunk (and per database batch)
        int numThreads = Runtime.getRuntime().availableProcessors();
        System.out.println("number of threads: " + numThreads);
        //ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        ExecutorService executor = Executors.newFixedThreadPool(9);

        List<Callable<Void>> tasks = new ArrayList<>();
        LocalDateTime startTime = LocalDateTime.now();

        for (int i = 0; i < totalLines; i += batchSize) {
            int end = Math.min(i + batchSize, totalLines);
            List<String> chunk = dataLines.subList(i, end);
            final int start = i;

            tasks.add(() -> {
                List<Product> products = new ArrayList<>(chunk.size());
                long lineOffset = start + 1; // line numbers in original file (after header)
                for (int j = 0; j < chunk.size(); j++) {
                    String line = chunk.get(j);
                    try {
                        Product product = parseProduct(line, lineOffset + j);
                        products.add(product);
                    } catch (IllegalArgumentException e) {
                        System.err.println(e.getMessage());
                        // skip this line, continue with next
                    }
                }
                if (!products.isEmpty()) {
                    productLoadService.insertBatch(products);
                    System.out.println("SIZE "+products.size());

                }
                return null;
            });
        }

        // Submit all tasks and wait for completion
        List<Future<Void>> futures = executor.invokeAll(tasks);
        int failedTasks = 0;
        for (Future<Void> future : futures) {
            try {
                future.get(); // re-throw any task exception
            } catch (Exception e) {
                System.err.println("A task failed: " + e.getCause());
                failedTasks++;
            }
        }
        LocalDateTime endTime = LocalDateTime.now();
        System.out.println("Time it took to insert   "+totalLines+ " is "+ Duration.between(startTime, endTime) );
                executor.shutdown();

        System.out.println("Processing completed. Failed tasks: " + failedTasks);


    }

    private Product parseProduct(String line, long lineNumber) {
        // ... (unchanged, your world‑class implementation)
        // (I'll keep it as you wrote, it's perfect)
        String[] fields = line.split("\\|", -1);
        if (fields.length != EXPECTED_FIELDS) {
            throw new IllegalArgumentException(
                    String.format("Line %d: Expected %d fields, got %d", lineNumber, EXPECTED_FIELDS, fields.length));
        }

        Product product = new Product();

        try {
            String val0 = fields[0].trim();
            if (val0.isEmpty()) {
                throw new IllegalArgumentException("Line " + lineNumber + ": product_id is empty");
            }
            product.setProductId(Long.parseLong(val0));

            String val1 = fields[1].trim();
            if (val1.isEmpty()) {
                throw new IllegalArgumentException("Line " + lineNumber + ": name is empty");
            }
            product.setName(val1);

            String val2 = fields[2].trim();
            if (val2.isEmpty()) {
                throw new IllegalArgumentException("Line " + lineNumber + ": cost is empty");
            }
            product.setCost(new BigDecimal(val2));

            String val3 = fields[3].trim();
            if (val3.isEmpty()) {
                throw new IllegalArgumentException("Line " + lineNumber + ": sell_price is empty");
            }
            product.setSellPrice(new BigDecimal(val3));

            String val4 = fields[4].trim();
            if (val4.isEmpty()) {
                throw new IllegalArgumentException("Line " + lineNumber + ": category is empty");
            }
            product.setCategory(val4);

            String val5 = fields[5].trim();
            if (!val5.matches("[01]")) {
                throw new IllegalArgumentException("Line " + lineNumber + ": in_stock must be 0 or 1, got '" + val5 + "'");
            }
            product.setInStock("1".equals(val5));

            String val6 = fields[6].trim();
            if (val6.isEmpty()) {
                throw new IllegalArgumentException("Line " + lineNumber + ": created_at is empty");
            }
            product.setCreatedAt(LocalDateTime.parse(val6, DATE_FORMATTER));

            String val7 = fields[7].trim();
            if (val7.isEmpty()) {
                throw new IllegalArgumentException("Line " + lineNumber + ": updated_at is empty");
            }
            product.setUpdatedAt(LocalDateTime.parse(val7, DATE_FORMATTER));

            String val8 = fields[8].trim();
            if (val8.isEmpty()) {
                throw new IllegalArgumentException("Line " + lineNumber + ": invoice_id is empty");
            }
            product.setInvoiceId(Long.parseLong(val8));

            String val9 = fields[9].trim();
            if (val9.isEmpty()) {
                throw new IllegalArgumentException("Line " + lineNumber + ": invoice_paid_date is empty");
            }
            product.setInvoicePaidDate(LocalDateTime.parse(val9, DATE_FORMATTER));

            String val10 = fields[10].trim();
            if (val10.isEmpty()) {
                throw new IllegalArgumentException("Line " + lineNumber + ": ship_date is empty");
            }
            product.setShipDate(LocalDateTime.parse(val10, DATE_FORMATTER));

            String val11 = fields[11].trim();
            if (val11.isEmpty()) {
                throw new IllegalArgumentException("Line " + lineNumber + ": ship_mode is empty");
            }
            product.setShipMode(val11);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Line " + lineNumber + ": Invalid number format – " + e.getMessage(), e);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Line " + lineNumber + ": Invalid date format – expected yyyy-MM-dd HH:mm:ss, got " + e.getParsedString(), e);
        }

        return product;
    }
}