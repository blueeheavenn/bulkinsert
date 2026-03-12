package org.example.batchjobs;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 *
 */
public class Product {
    private Long productId;
    private String name;
    private BigDecimal cost;
    private BigDecimal sellPrice;
    private String category;
    private boolean inStock;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long invoiceId;
    private LocalDateTime invoicePaidDate;
    private LocalDateTime shipDate;
    private String shipMode;

    // Default constructor
    public Product() {
    }

    // Parameterized constructor (all fields)
    public Product(Long productId, String name, BigDecimal cost, BigDecimal sellPrice,
                   String category, boolean inStock, LocalDateTime createdAt,
                   LocalDateTime updatedAt, Long invoiceId, LocalDateTime invoicePaidDate,
                   LocalDateTime shipDate, String shipMode) {
        this.productId = productId;
        this.name = name;
        this.cost = cost;
        this.sellPrice = sellPrice;
        this.category = category;
        this.inStock = inStock;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.invoiceId = invoiceId;
        this.invoicePaidDate = invoicePaidDate;
        this.shipDate = shipDate;
        this.shipMode = shipMode;
    }

    // Getters and Setters
    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public BigDecimal getSellPrice() {
        return sellPrice;
    }

    public void setSellPrice(BigDecimal sellPrice) {
        this.sellPrice = sellPrice;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isInStock() {
        return inStock;
    }

    public void setInStock(boolean inStock) {
        this.inStock = inStock;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(Long invoiceId) {
        this.invoiceId = invoiceId;
    }

    public LocalDateTime getInvoicePaidDate() {
        return invoicePaidDate;
    }

    public void setInvoicePaidDate(LocalDateTime invoicePaidDate) {
        this.invoicePaidDate = invoicePaidDate;
    }

    public LocalDateTime getShipDate() {
        return shipDate;
    }

    public void setShipDate(LocalDateTime shipDate) {
        this.shipDate = shipDate;
    }

    public String getShipMode() {
        return shipMode;
    }

    public void setShipMode(String shipMode) {
        this.shipMode = shipMode;
    }

    // toString method
    @Override
    public String toString() {
        return "Product{" +
                "productId=" + productId +
                ", name='" + name + '\'' +
                ", cost=" + cost +
                ", sellPrice=" + sellPrice +
                ", category='" + category + '\'' +
                ", inStock=" + inStock +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", invoiceId=" + invoiceId +
                ", invoicePaidDate=" + invoicePaidDate +
                ", shipDate=" + shipDate +
                ", shipMode='" + shipMode + '\'' +
                '}';
    }

    // equals and hashCode (based on all fields)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return inStock == product.inStock &&
                Objects.equals(productId, product.productId) &&
                Objects.equals(name, product.name) &&
                Objects.equals(cost, product.cost) &&
                Objects.equals(sellPrice, product.sellPrice) &&
                Objects.equals(category, product.category) &&
                Objects.equals(createdAt, product.createdAt) &&
                Objects.equals(updatedAt, product.updatedAt) &&
                Objects.equals(invoiceId, product.invoiceId) &&
                Objects.equals(invoicePaidDate, product.invoicePaidDate) &&
                Objects.equals(shipDate, product.shipDate) &&
                Objects.equals(shipMode, product.shipMode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, name, cost, sellPrice, category, inStock,
                createdAt, updatedAt, invoiceId, invoicePaidDate, shipDate, shipMode);
    }
}