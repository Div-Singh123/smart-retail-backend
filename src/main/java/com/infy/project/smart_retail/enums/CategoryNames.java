package com.infy.project.smart_retail.enums;

public enum CategoryNames {

    FRUITS_AND_VEGETABLES("Fruits & Vegetables"),
    DAIRY_AND_EGGS("Dairy & Eggs"),
    BAKERY("Bakery"),
    MEAT_AND_SEAFOOD("Meat & Seafood"),
    BEVERAGES("Beverages"),
    SNACKS_AND_CONFECTIONERY("Snacks & Confectionery"),
    PERSONAL_CARE("Personal Care"),
    HOUSEHOLD_CLEANING("Household Cleaning"),
    FROZEN_FOODS("Frozen Foods"),
    STAPLES_AND_GRAINS("Staples & Grains");

    private final String displayName;

    CategoryNames(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static CategoryNames fromString(String value) {
        for (CategoryNames categoryName : CategoryNames.values()) {
            if (categoryName.displayName.equalsIgnoreCase(value) ||
                    categoryName.name().equalsIgnoreCase(value)) {
                return categoryName;
            }
        }
        throw new IllegalArgumentException("Invalid category: " + value);
    }
}
