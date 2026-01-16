package model;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

public class Product {

    public enum Size {
        S, M, L
    }

    private String product_id;
    private String name;
    private String image;       
//    private String image_url;   
    private String category;
    private String description;

    // Giá theo size (S/M/L)
    private final Map<Size, BigDecimal> priceBySize = new EnumMap<>(Size.class);

    public Product() {
    }

    public Product(String product_id, String name, String image,
            String category, String description) {
        this.product_id = product_id;
        this.name = name;
        this.image = image;

        this.category = category;
        this.description = description;
    }

    // --- getters/setters ---
    public String getProduct_id() {
        return product_id;
    }

    public void setProduct_id(String product_id) {
        this.product_id = product_id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

//    public String getImage_url() {
//        return image_url;
//    }
//
//    public void setImage_url(String image_url) {
//        this.image_url = image_url;
//    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // --- price map ---
    public void putPrice(Size size, BigDecimal price) {
        if (size != null && price != null) {
            priceBySize.put(size, price);
        }
    }

    public BigDecimal getPrice(Size size) {
        return priceBySize.getOrDefault(size, BigDecimal.ZERO);
    }

    public Map<Size, BigDecimal> getPriceBySize() {
        return priceBySize;
    }
}
