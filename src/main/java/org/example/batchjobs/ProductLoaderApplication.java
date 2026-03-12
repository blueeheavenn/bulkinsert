package org.example.batchjobs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.BufferedReader;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@SpringBootApplication
public class ProductLoaderApplication implements CommandLineRunner {

    private final ProductLoadService productLoadService;
    public static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ProductLoaderApplication(ProductLoadService productLoadService) {
        this.productLoadService = productLoadService;
    }
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public static void main(String[] args) {
        SpringApplication.run(ProductLoaderApplication.class, args);

    }


    @Override
    public void run(String... args) throws Exception {
        jdbcTemplate.execute("TRUNCATE TABLE product");
        Path filePath = Paths.get("C:\\Batch job\\testdata.csv");
        int batchSize = 10000;               // configurable batch size
        List<Product> batch = new ArrayList<>(batchSize);


        // Define date formatter that matches your CSV (e.g., "yyyy-MM-dd HH:mm:ss")
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        long lineNumber = 0;
        long totalRecords = 0;

        System.out.println("Starting to load file: " + filePath.toAbsolutePath());

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;

            // Read header (skip it)
            if ((line = reader.readLine()) != null) {
                lineNumber++;
                System.out.println("Skipped header: " + line);
            }

            // Process each data line
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    Product product = parseProduct(line, lineNumber);
                    batch.add(product);

                    // When batch is full, insert and clear
                    if (batch.size() == batchSize) {
                        productLoadService.insertBatch(batch);
                        totalRecords += batch.size();
                        System.out.println("Inserted batch of " + batch.size() + " records. Total so far: " + totalRecords);
                        batch.clear();
                    }
                } catch (Exception e) {
                    System.err.println("Error parsing line " + lineNumber + ": " + line);
                    e.printStackTrace();
                    // Decide whether to continue or stop. Here we continue.
                }
            }

            // Insert any remaining records
            if (!batch.isEmpty()) {
                productLoadService.insertBatch(batch);
                totalRecords += batch.size();
                System.out.println("Inserted final batch of " + batch.size() + " records. Total: " + totalRecords);
            }

        } catch (Exception e) {
            System.err.println("Fatal error during file processing");
            e.printStackTrace();
        }

        System.out.println("Loading completed. Total records inserted: " + totalRecords);
    }

    /**
     * Parses a pipe‑delimited line into a Product object.
     * Expected columns (in order):
     * product_id|name|cost|sell_price|category|in-stock|created_at|updated_at|
     * invoice_id|invoice_paid_date|ship_date|ship_mode
     */
    private Product parseProduct(String line, long lineNumber) throws Exception {
        String[] fields = line.split("\\|", -1); // -1 to keep empty fields
        if (fields.length != 12) {
            throw new IllegalArgumentException("Expected 12 fields but got " + fields.length);
        }

        Product product = new Product();

        // product_id (Long)
        product.setProductId(Long.parseLong(fields[0].trim()));

        // name (String)
        product.setName(fields[1].trim());

        // cost (BigDecimal)
        product.setCost(new BigDecimal(fields[2].trim()));

        // sell_price (BigDecimal)
        product.setSellPrice(new BigDecimal(fields[3].trim()));

        // category (String)
        product.setCategory(fields[4].trim());

        // in-stock (boolean: "1" = true, "0" = false)
        product.setInStock("1".equals(fields[5].trim()));

        // created_at (LocalDateTime)
        product.setCreatedAt(LocalDateTime.parse(fields[6].trim(), DATE_FORMATTER ));

        // updated_at (LocalDateTime)
        product.setUpdatedAt(LocalDateTime.parse(fields[7].trim(), DATE_FORMATTER ));

        // invoice_id (Long)
        product.setInvoiceId(Long.parseLong(fields[8].trim()));

        // invoice_paid_date (LocalDateTime)
        product.setInvoicePaidDate(LocalDateTime.parse(fields[9].trim(), DATE_FORMATTER ));

        // ship_date (LocalDateTime)
        product.setShipDate(LocalDateTime.parse(fields[10].trim(), DATE_FORMATTER ));

        // ship_mode (String)
        product.setShipMode(fields[11].trim());

        return product;
    }
}