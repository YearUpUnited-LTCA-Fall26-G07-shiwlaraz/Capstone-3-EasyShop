package org.yearup.models;


import jakarta.persistence.*;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;

@Entity
@Table(name = "order_line_items")
public class OrderLineItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_line_item_id")
    private int order_line_item_id;

    @Column(name = "order_id", nullable = false)
    private int order_id;

    @Column(name = "product_id", nullable = false)
    private int product_id;

    @Column(name = "sales_price" ,nullable = false,precision = 10,scale = 2)
    private BigDecimal salesPrice ;

    @Column(name = "quantity" , nullable = false)
    private int quantity;

    @Column(name = "discount", nullable = false, precision = 10, scale = 2)
    private BigDecimal discount = BigDecimal.ZERO;

    public int getOrder_line_item_id() {
        return order_line_item_id;
    }

    public void setOrder_line_item_id(int order_line_item_id) {
        this.order_line_item_id = order_line_item_id;
    }

    public int getOrder_id() {
        return order_id;
    }

    public void setOrder_id(int order_id) {
        this.order_id = order_id;
    }

    public int getProduct_id() {
        return product_id;
    }

    public void setProduct_id(int product_id) {
        this.product_id = product_id;
    }

    public BigDecimal getSalesPrice() {
        return salesPrice;
    }

    public void setSalesPrice(BigDecimal salesPrice) {
        this.salesPrice = salesPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }
}
