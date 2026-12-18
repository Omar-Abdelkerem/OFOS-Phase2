package model;

public class Address {
    private int id;
    private String label;
    private String street;
    private String area;
    private String city;
    private String instructions;
    private boolean isDefault;

    public Address(int id, String label, String street, String area, String city, String instructions, boolean isDefault) {
        this.id = id;
        this.label = label;
        this.street = street;
        this.area = area;
        this.city = city;
        this.instructions = instructions;
        this.isDefault = isDefault;
    }

    public int getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }

    public String toString() {
        String text = label + " - " + street + ", " + area + ", " + city;
        if (isDefault) {
            text = text + " (Default)";
        }
        return text;
    }
}
