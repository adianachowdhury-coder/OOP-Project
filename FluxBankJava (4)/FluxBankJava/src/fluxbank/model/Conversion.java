package fluxbank.model;

import java.math.BigDecimal;

/** Link entity: connects a User with the Currencies he or she converts between. */
public class Conversion implements Entity {
    private static final long serialVersionUID = 1L;

    private final int conversionId;
    private final int userId;
    private final String sourceCode;
    private final String targetCode;
    private final BigDecimal sourceAmount;
    private final BigDecimal convertedAmount;
    private final BigDecimal rateUsed;
    private final Date date;

    public Conversion(int conversionId, int userId, String sourceCode, String targetCode,
                      BigDecimal sourceAmount, BigDecimal convertedAmount,
                      BigDecimal rateUsed, Date date) {
        this.conversionId = conversionId;
        this.userId = userId;
        this.sourceCode = sourceCode;
        this.targetCode = targetCode;
        this.sourceAmount = sourceAmount;
        this.convertedAmount = convertedAmount;
        this.rateUsed = rateUsed;
        this.date = date;
    }

    @Override
    public String getKey() { return String.valueOf(conversionId); }

    public int getConversionId() { return conversionId; }
    public int getUserId() { return userId; }
    public String getSourceCode() { return sourceCode; }
    public String getTargetCode() { return targetCode; }
    public BigDecimal getSourceAmount() { return sourceAmount; }
    public BigDecimal getConvertedAmount() { return convertedAmount; }
    public BigDecimal getRateUsed() { return rateUsed; }
    public Date getDate() { return date; }
}
