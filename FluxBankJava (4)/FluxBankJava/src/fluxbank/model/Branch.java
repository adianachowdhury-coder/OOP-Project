package fluxbank.model;

public enum Branch {
    DOWNTOWN("Downtown Main", "BKUSUS33", "United States"),
    LONDON("London Financial", "BKGBGB2L", "United Kingdom"),
    DUBAI("Dubai Marina", "BKAEDXA", "United Arab Emirates"),
    TOKYO("Tokyo Central", "BKJPJPJT", "Japan"),
    MUMBAI("Mumbai Corporate", "BKININBB", "India");

    private final String branchName;
    private final String swiftCode;
    private final String country;

    Branch(String branchName, String swiftCode, String country) {
        this.branchName = branchName;
        this.swiftCode = swiftCode;
        this.country = country;
    }

    public String getBranchName() { return branchName; }
    public String getSwiftCode() { return swiftCode; }
    public String getCountry() { return country; }

    @Override
    public String toString() { return branchName; }
}
