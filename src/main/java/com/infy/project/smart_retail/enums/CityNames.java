package com.infy.project.smart_retail.enums;

public enum CityNames {
        MUMBAI("Mumbai"),
        DELHI("Delhi"),
        BENGALURU("Bengaluru"),
        HYDERABAD("Hyderabad"),
        CHENNAI("Chennai"),
        KOLKATA("Kolkata"),
        PUNE("Pune"),
        AHMEDABAD("Ahmedabad"),
        JAIPUR("Jaipur"),
        SURAT("Surat");

        private final String displayName;

        CityNames(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public static CityNames fromString(String value) {
            for (CityNames cityname : CityNames.values()) {
                if (cityname.displayName.equalsIgnoreCase(value)) {
                    return cityname;
                }
            }
            throw new IllegalArgumentException("Invalid location: " + value);
        }
    }
