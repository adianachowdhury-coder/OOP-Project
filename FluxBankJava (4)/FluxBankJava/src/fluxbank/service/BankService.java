package fluxbank.service;

import fluxbank.data.FileStore;
import fluxbank.model.*;
import fluxbank.model.Currency;
import fluxbank.model.Date;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** All business rules. Invalid input is reported with IllegalArgumentException. */
public class BankService {
    private final FileStore<User> userStore;
    private final FileStore<Currency> currencyStore;
    private final FileStore<Conversion> conversionStore;
    private final Path auditFile;

    private final List<User> users;
    private final List<Currency> currencies;
    private final List<Conversion> conversions;

    public BankService(Path folder) {
        userStore = new FileStore<>(folder.resolve("users.dat"));
        currencyStore = new FileStore<>(folder.resolve("currencies.dat"));
        conversionStore = new FileStore<>(folder.resolve("conversions.dat"));
        auditFile = folder.resolve("audit.log");

        boolean firstRun = !userStore.exists();
        users = userStore.load();
        currencies = currencyStore.load();
        conversions = conversionStore.load();
        if (firstRun) seed();
    }

    public List<User> getUsers() { return Collections.unmodifiableList(users); }
    public List<Currency> getCurrencies() { return Collections.unmodifiableList(currencies); }
    public List<Conversion> getConversions() { return Collections.unmodifiableList(conversions); }

    public User findUser(int id) {
        for (User u : users) if (u.getUserId() == id) return u;
        return null;
    }

    public Currency findCurrency(String code) {
        for (Currency c : currencies) if (c.getCode().equals(code)) return c;
        return null;
    }

    public User login(String email, String password, Role role) {
        for (User u : users) {
            if (u.getRole() == role && u.getEmail().equalsIgnoreCase(email.trim())
                    && Passwords.matches(password, u.getPasswordHash())) {
                return u;
            }
        }
        throw new IllegalArgumentException("Invalid email, password or role.");
    }

    // ---------------------------------------------------------------- users

    public User addUser(User manager, String fullName, String email, String password, String nationalId,
                        Role role, Date joinDate, Branch branch, String currencyCode, String balanceText) {
        require(password.length() >= 8, "Password must be at least 8 characters.");
        checkPerson(0, fullName, email, nationalId, joinDate);

        int id = users.stream().mapToInt(User::getUserId).max().orElse(0) + 1;
        User user = new User(id, role);
        if (role == Role.CUSTOMER) {
            require(findCurrency(currencyCode) != null, "Select a base currency.");
            require(branch != null, "Select a branch.");
            user.setBalance(money(balanceText));
            user.setBaseCurrency(currencyCode);
            user.setBranch(branch);
            user.setAccountNumber(newAccountNumber());
        }
        fill(user, fullName, email, nationalId, joinDate);
        user.setPasswordHash(Passwords.hash(password));
        users.add(user);
        userStore.save(users);
        audit(manager, "CREATE_USER", "Created " + role + " " + user.getFullName());
        return user;
    }

    /** A blank password keeps the old one. */
    public void updateUser(User manager, User user, String fullName, String email, String password,
                           String nationalId, Date joinDate, Branch branch, String currencyCode,
                           String balanceText) {
        require(password.isEmpty() || password.length() >= 8, "Password must be at least 8 characters.");
        checkPerson(user.getUserId(), fullName, email, nationalId, joinDate);
        if (user.isCustomer()) {
            require(findCurrency(currencyCode) != null, "Select a base currency.");
            require(branch != null, "Select a branch.");
            BigDecimal balance = money(balanceText); // validate before changing anything
            user.setBalance(balance);
            user.setBaseCurrency(currencyCode);
            user.setBranch(branch);
        }
        fill(user, fullName, email, nationalId, joinDate);
        if (!password.isEmpty()) user.setPasswordHash(Passwords.hash(password));
        userStore.save(users);
        audit(manager, "UPDATE_USER", "Updated " + user.getFullName());
    }

    /** Deletes the user together with his or her conversion history. */
    public void deleteUser(User manager, User user) {
        require(user.getUserId() != manager.getUserId(), "You cannot delete your own account.");
        conversions.removeIf(c -> c.getUserId() == user.getUserId());
        users.remove(user);
        conversionStore.save(conversions);
        userStore.save(users);
        audit(manager, "DELETE_USER", "Deleted " + user.getFullName() + " (id " + user.getUserId() + ")");
    }

    private void checkPerson(int ownId, String fullName, String email, String nationalId, Date joinDate) {
        require(!fullName.trim().isEmpty(), "Full name is required.");
        require(email.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"), "Enter a valid email address.");
        require(!nationalId.trim().isEmpty(), "National ID is required.");
        require(joinDate != null, "Choose a join date.");
        require(joinDate.compareTo(Date.today()) <= 0, "Join date cannot be in the future.");
        for (User u : users) {
            if (u.getUserId() == ownId) continue;
            require(!u.getEmail().equalsIgnoreCase(email.trim()), "That email is already registered.");
            require(!u.getNationalId().equalsIgnoreCase(nationalId.trim()), "That National ID is already registered.");
        }
    }

    private void fill(User u, String fullName, String email, String nationalId, Date joinDate) {
        u.setFullName(fullName.trim());
        u.setEmail(email.trim().toLowerCase());
        u.setNationalId(nationalId.trim());
        u.setJoinDate(joinDate);
    }

    private String newAccountNumber() {
        SecureRandom random = new SecureRandom();
        while (true) {
            String number = String.format("ACC-%04d-%04d", random.nextInt(10000), random.nextInt(10000));
            if (users.stream().noneMatch(u -> number.equals(u.getAccountNumber()))) return number;
        }
    }

    // ---------------------------------------------------------------- currencies

    public void addCurrency(User manager, String code, String name, String rateText, Date date) {
        String key = code.trim().toUpperCase();
        require(key.matches("[A-Z]{3}"), "Currency code must be exactly 3 letters.");
        require(findCurrency(key) == null, "That currency code already exists.");
        require(!name.trim().isEmpty(), "Currency name is required.");
        require(date != null, "Choose a rate date.");
        currencies.add(new Currency(key, name.trim(), rate(rateText), date));
        currencies.sort(Comparator.comparing(Currency::getCode));
        currencyStore.save(currencies);
        audit(manager, "CREATE_CURRENCY", "Added " + key);
    }

    public void updateCurrency(User manager, Currency currency, String name, String rateText, Date date) {
        require(!name.trim().isEmpty(), "Currency name is required.");
        require(date != null, "Choose a rate date.");
        BigDecimal rate = rate(rateText);
        require(!currency.getCode().equals("USD") || rate.compareTo(BigDecimal.ONE) == 0,
                "USD is the reference currency, so its rate must stay 1.");
        currency.setName(name.trim());
        currency.setUnitsPerUsd(rate);
        currency.setRateDate(date);
        currencyStore.save(currencies);
        audit(manager, "UPDATE_RATE", "Set " + currency.getCode() + " rate to " + rate.toPlainString());
    }

    public void deleteCurrency(User manager, Currency currency) {
        String code = currency.getCode();
        require(!code.equals("USD"), "USD is the reference currency and cannot be deleted.");
        boolean used = users.stream().anyMatch(u -> code.equals(u.getBaseCurrency()))
                || conversions.stream().anyMatch(c -> code.equals(c.getSourceCode()) || code.equals(c.getTargetCode()));
        require(!used, code + " is used by an account or a conversion, so it cannot be deleted.");
        currencies.remove(currency);
        currencyStore.save(currencies);
        audit(manager, "DELETE_CURRENCY", "Deleted " + code);
    }

    public void setCountry(User user, String countryCode) {
        user.setCountryCode(countryCode);
        userStore.save(users);
    }

    /** Adds every currency in the downloaded list and refreshes the rates of existing ones. */
    public int importRates(User manager, Map<String, BigDecimal> rates) {
        require(rates.containsKey("USD"), "The downloaded list is incomplete.");
        int added = 0;
        for (Map.Entry<String, BigDecimal> entry : rates.entrySet()) {
            Currency existing = findCurrency(entry.getKey());
            if (existing == null) {
                currencies.add(new Currency(entry.getKey(), currencyName(entry.getKey()),
                        entry.getValue(), Date.today()));
                added++;
            } else {
                existing.setUnitsPerUsd(entry.getValue());
                existing.setRateDate(Date.today());
            }
        }
        currencies.sort(Comparator.comparing(Currency::getCode));
        currencyStore.save(currencies);
        audit(manager, "IMPORT_RATES", "Updated " + rates.size() + " currencies, " + added + " new");
        return added;
    }

    private static String currencyName(String code) {
        try {
            return java.util.Currency.getInstance(code).getDisplayName(Locale.ENGLISH);
        } catch (IllegalArgumentException e) {
            return code; // a code Java does not know yet
        }
    }

    // ---------------------------------------------------------------- conversions

    /** Converts from the customer's base currency and deducts the amount from the balance. */
    public Conversion convert(User customer, String targetCode, String amountText, Date date) {
        require(customer != null && customer.isCustomer(), "Select a customer account.");
        Currency source = findCurrency(customer.getBaseCurrency());
        Currency target = findCurrency(targetCode);
        require(source != null && target != null, "Selected currency is not available.");
        require(!source.getCode().equals(target.getCode()), "Choose a different target currency.");
        require(date != null, "Choose a date.");
        require(date.compareTo(Date.today()) <= 0, "Conversion date cannot be in the future.");
        BigDecimal amount = money(amountText);
        require(amount.signum() > 0, "Enter a positive amount.");
        require(amount.compareTo(customer.getBalance()) <= 0, "Insufficient balance for this conversion.");

        // convert through USD: amount / source rate * target rate
        BigDecimal converted = amount.multiply(target.getUnitsPerUsd())
                .divide(source.getUnitsPerUsd(), 2, RoundingMode.HALF_UP);
        BigDecimal rateUsed = target.getUnitsPerUsd()
                .divide(source.getUnitsPerUsd(), 10, RoundingMode.HALF_UP)
                .stripTrailingZeros();

        int id = conversions.stream().mapToInt(Conversion::getConversionId).max().orElse(0) + 1;
        Conversion conversion = new Conversion(id, customer.getUserId(), source.getCode(), target.getCode(),
                amount, converted, rateUsed, date);
        customer.setBalance(customer.getBalance().subtract(amount));
        conversions.add(conversion);
        userStore.save(users);
        conversionStore.save(conversions);
        return conversion;
    }

    // ---------------------------------------------------------------- audit log

    private void audit(User manager, String action, String details) {
        if (manager == null) return;
        String line = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"))
                + "\t" + manager.getFullName() + "\t" + action + "\t" + details.replaceAll("[\\t\\r\\n]", " ");
        try {
            Files.write(auditFile, Collections.singletonList(line), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new IllegalStateException("Could not write the audit log: " + e.getMessage(), e);
        }
    }

    /** Newest entries first: time, manager, action, details. */
    public List<String[]> auditEntries() {
        List<String[]> rows = new ArrayList<>();
        if (!Files.exists(auditFile)) return rows;
        try {
            for (String line : Files.readAllLines(auditFile, StandardCharsets.UTF_8)) {
                rows.add(line.split("\t", 4));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read the audit log: " + e.getMessage(), e);
        }
        Collections.reverse(rows);
        return rows;
    }

    // ---------------------------------------------------------------- helpers

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }

    private static BigDecimal number(String text) {
        String t = text.trim();
        require(t.matches("\\d{1,13}(\\.\\d{1,6})?"), "Enter a valid number, for example 250.50");
        return new BigDecimal(t);
    }

    private static BigDecimal money(String text) {
        BigDecimal value = number(text);
        require(value.stripTrailingZeros().scale() <= 2, "Money can have at most 2 decimal places.");
        return value.setScale(2);
    }

    private static BigDecimal rate(String text) {
        BigDecimal value = number(text);
        require(value.signum() > 0, "Exchange rate must be greater than zero.");
        return value.setScale(6);
    }

    private void seed() {
        Date today = Date.today();
        String[][] list = {
            {"AED", "UAE Dirham", "3.6725"}, {"AUD", "Australian Dollar", "1.52"},
            {"CAD", "Canadian Dollar", "1.36"}, {"CHF", "Swiss Franc", "0.88"},
            {"CNY", "Chinese Yuan", "7.24"}, {"EUR", "Euro", "0.92"},
            {"GBP", "British Pound", "0.79"}, {"INR", "Indian Rupee", "83.4"},
            {"JPY", "Japanese Yen", "149.5"}, {"USD", "US Dollar", "1"}};
        currencies.clear();
        conversions.clear();
        for (String[] c : list) currencies.add(new Currency(c[0], c[1], rate(c[2]), today));
        currencyStore.save(currencies);
        conversionStore.save(conversions);

        String pw = "Password123!";
        addUser(null, "Alex Rivera", "manager@bank.com", pw, "MGR-0001", Role.MANAGER, today, null, null, "0");
        User jordan = addUser(null, "Jordan Lee", "jordan.lee@email.com", pw, "CUST-1001",
                Role.CUSTOMER, today, Branch.DOWNTOWN, "USD", "13200");
        User sam = addUser(null, "Sam Patel", "sam.patel@email.com", pw, "CUST-1002",
                Role.CUSTOMER, today, Branch.DOWNTOWN, "USD", "8850.50");
        convert(jordan, "EUR", "500", today);
        convert(jordan, "GBP", "200", today);
        convert(sam, "INR", "100", today);
    }
}
