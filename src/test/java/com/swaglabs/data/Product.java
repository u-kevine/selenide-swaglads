package com.swaglabs.data;
import java.math.BigDecimal;
public record Product(String name, BigDecimal price) {
    public String displayPrice() { return "$" + price.toPlainString(); }   
}
