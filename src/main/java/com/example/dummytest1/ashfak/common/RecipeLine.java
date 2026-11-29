package com.example.dummytest1.ashfak.common;

import java.io.Serializable;

/**
 * Defines one raw-material ingredient requirement per unit of a product.
 */
public class RecipeLine implements Serializable {
    private static final long serialVersionUID = 1L;

    private String productId;
    private String materialId;
    private String materialName;
    private double quantityPerUnit;
    private double wastageAllowance;

    public RecipeLine(String productId, String materialId, String materialName,
                      double quantityPerUnit, double wastageAllowance) {
        this.productId = productId;
        this.materialId = materialId;
        this.materialName = materialName;
        this.quantityPerUnit = quantityPerUnit;
        this.wastageAllowance = wastageAllowance;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getMaterialId() {
        return materialId;
    }

    public void setMaterialId(String materialId) {
        this.materialId = materialId;
    }

    public String getMaterialName() {
        return materialName;
    }

    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }

    public double getQuantityPerUnit() {
        return quantityPerUnit;
    }

    public void setQuantityPerUnit(double quantityPerUnit) {
        this.quantityPerUnit = quantityPerUnit;
    }

    public double getWastageAllowance() {
        return wastageAllowance;
    }

    public void setWastageAllowance(double wastageAllowance) {
        this.wastageAllowance = wastageAllowance;
    }
}
