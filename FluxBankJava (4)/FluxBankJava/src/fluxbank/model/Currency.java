package fluxbank.model;

import java.math.BigDecimal;

public class Currency implements Entity {
    private static final long serialVersionUID = 1L;

    private final String code;
    private String name;
    private BigDecimal unitsPerUsd;
    private Date rateDate;

    public Currency(String code, String name, BigDecimal unitsPerUsd, Date rateDate) {
        this.code = code;
        this.name = name;
        this.unitsPerUsd = unitsPerUsd;
        this.rateDate = rateDate;
    }

    @Override
    public String getKey() { return code; }

    public String getCode() { return code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getUnitsPerUsd() { return unitsPerUsd; }
    public void setUnitsPerUsd(BigDecimal unitsPerUsd) { this.unitsPerUsd = unitsPerUsd; }
    public Date getRateDate() { return rateDate; }
    public void setRateDate(Date rateDate) { this.rateDate = rateDate; }

    @Override
    public String toString() { return code + " - " + name; }
}
