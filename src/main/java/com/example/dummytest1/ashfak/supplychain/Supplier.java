package com.example.dummytest1.ashfak.supplychain;

import java.io.Serializable;

/**
 * Supplier master record stored in suppliers.bin.
 */
public class Supplier implements Serializable {
    private static final long serialVersionUID = 1L;

    private String supplierId;
    private String name;
    private String contactPerson;
    private String phone;
    private String email;
    private String address;
    private String paymentTerms;
    private String categoriesSupplied;
    private String status;
    private int standardLeadTimeDays;

    public Supplier(String supplierId, String name, String contactPerson, String phone,
                    String email, String address, String paymentTerms,
                    String categoriesSupplied, String status, int standardLeadTimeDays) {
        this.supplierId = supplierId;
        this.name = name;
        this.contactPerson = contactPerson;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.paymentTerms = paymentTerms;
        this.categoriesSupplied = categoriesSupplied;
        this.status = status;
        this.standardLeadTimeDays = standardLeadTimeDays;
    }

    public boolean suppliesCategory(String category) {
        if (categoriesSupplied == null || category == null) {
            return false;
        }
        return categoriesSupplied.toLowerCase().contains(category.toLowerCase());
    }

    public String getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(String supplierId) {
        this.supplierId = supplierId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPaymentTerms() {
        return paymentTerms;
    }

    public void setPaymentTerms(String paymentTerms) {
        this.paymentTerms = paymentTerms;
    }

    public String getCategoriesSupplied() {
        return categoriesSupplied;
    }

    public void setCategoriesSupplied(String categoriesSupplied) {
        this.categoriesSupplied = categoriesSupplied;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getStandardLeadTimeDays() {
        return standardLeadTimeDays;
    }

    public void setStandardLeadTimeDays(int standardLeadTimeDays) {
        this.standardLeadTimeDays = standardLeadTimeDays;
    }

    @Override
    public String toString() {
        return supplierId + " - " + name;
    }
}
