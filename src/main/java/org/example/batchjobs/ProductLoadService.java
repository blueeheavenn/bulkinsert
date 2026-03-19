package org.example.batchjobs;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductLoadService {
    private final ProductRepository productRepository;
    private static  int count =0;

    public ProductLoadService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Inserts a batch of products within a transaction.
     * This method is public so that @Transactional works with proxy mode.
     */
    @Transactional
    public void insertBatch(List<Product> batch) {

        productRepository.batchInsert(batch);
        System.out.println("Called insert this many times"+count++ +"current Thread-name: "+Thread.currentThread().getName());

    }
}