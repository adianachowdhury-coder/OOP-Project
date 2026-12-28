package fluxbank.model;

import java.math.BigDecimal;

/** A customer or a manager. Account details are used by customers only. */
public class User implements Entity {
    private static final long serialVersionUID = 1L;

    private final int userId;
    private String fullName;
    private String email;
    private String passwordHash;
    private String nationalId;
    private final Role role;
    private Date joinDate;
    private String accountNumber;
    private Branch branch;
    private String baseCurrency;
    private BigDecimal balance;
    private String countryCode;

    public User(int userId, Role role) {
        this.userId = userId;
        this.role = role;
    }

    @Override
    public String getKey() { return String.valueOf(userId); }

    public int getUserId() { return userId; }
    public Role getRole() { return role; }
    public boolean isCustomer() { return role == Role.CUSTOMER; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getNationalId() { return nationalId; }
    public void setNationalId(String nationalId) { this.nationalId = nationalId; }
    public Date getJoinDate() { return joinDate; }
    public void setJoinDate(Date joinDate) { this.joinDate = joinDate; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }
    public String getBaseCurrency() { return baseCurrency; }
    public void setBaseCurrency(String baseCurrency) { this.baseCurrency = baseCurrency; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getCountryCode() { return countryCode; }
    public void setCountryCode(String countryCode) { this.countryCode = countryCode; }

    @Override
    public String toString() { return fullName + " (" + accountNumber + ")"; }
}
