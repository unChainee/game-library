package afraszczak.model;

public class Developer {

    private String name;
    private String country;

    public Developer(String name, String country) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Developer name cannot be empty.");
        }
        this.name = name;
        this.country = country;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }
}
