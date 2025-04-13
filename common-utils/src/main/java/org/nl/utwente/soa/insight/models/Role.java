package org.nl.utwente.soa.insight.models;

public enum Role {
    STUDENT("STUDENT"),

    INSTRUCTOR("INSTRUCTOR"),

    ADMIN("ADMIN");

    private String value;

    Role(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
