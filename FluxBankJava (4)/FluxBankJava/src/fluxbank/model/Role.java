package fluxbank.model;

public enum Role {
    CUSTOMER("Customer"),
    MANAGER("Manager");

    private final String label;

    Role(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
