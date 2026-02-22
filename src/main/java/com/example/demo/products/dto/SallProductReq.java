package com.example.demo.products.dto;

import java.math.BigDecimal;

public class SallProductReq {

    private Long prductId;

    private String name;

    private BigDecimal MyMonry;

    private Long NumberOfProduct;



    public Long getPrductId() {
        return prductId;
    }

    public void setPrductId(Long prductId) {
        this.prductId = prductId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getMyMonry() {
        return MyMonry;
    }

    public void setMyMonry(BigDecimal myMonry) {
        MyMonry = myMonry;
    }

    public Long getNumberOfProduct() {
        return NumberOfProduct;
    }

    public void setNumberOfProduct(Long numberOfProduct) {
        NumberOfProduct = numberOfProduct;
    }
}
