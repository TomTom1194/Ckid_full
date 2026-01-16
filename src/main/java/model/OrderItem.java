package model;

import java.math.BigDecimal;

public class OrderItem {

    private int order_id;
    private String product_id;
    private String name_product;
    private String size;
    private int quantity;
    private BigDecimal unit_price;

    public OrderItem(int order_id, String product_id, String name_product,
                     String size, int quantity, BigDecimal unit_price) {
        this.order_id = order_id;
        this.product_id = product_id;
        this.name_product = name_product;
        this.size = size;
        this.quantity = quantity;
        this.unit_price = unit_price;
    }

    public int getOrder_id() { return order_id; }
    public String getProduct_id() { return product_id; }
    public String getName_product() { return name_product; }
    public String getSize() { return size; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnit_price() { return unit_price; }

    /** tiện nếu muốn thêm cột line_total */
    public BigDecimal getLine_total() {
        if (unit_price == null) return BigDecimal.ZERO;
        return unit_price.multiply(BigDecimal.valueOf(quantity));
    }
}
