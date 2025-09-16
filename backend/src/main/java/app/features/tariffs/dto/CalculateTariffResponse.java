package app.features.tariffs.dto;

import java.math.BigDecimal;

public class CalculateTariffResponse {

    private String htsCode;
    private String agreement;
    private String rateTypeCode;

    private BigDecimal customsValue;
    private BigDecimal quantity;

    private BigDecimal adValPortion;
    private BigDecimal specificPortion;
    private BigDecimal otherPortion;
    private BigDecimal mpfPortion; // Merchandise Processing Fee
    private BigDecimal totalDuty;

    public CalculateTariffResponse(String htsCode, String agreement, String rateTypeCode,
            BigDecimal customsValue, BigDecimal quantity,
            BigDecimal adValPortion, BigDecimal specificPortion, BigDecimal otherPortion, 
            BigDecimal mpfPortion, BigDecimal totalDuty) {
        this.htsCode = htsCode;
        this.agreement = agreement;
        this.rateTypeCode = rateTypeCode;
        this.customsValue = customsValue;
        this.quantity = quantity;
        this.adValPortion = adValPortion;
        this.specificPortion = specificPortion;
        this.otherPortion = otherPortion;
        this.mpfPortion = mpfPortion;
        this.totalDuty = totalDuty;
    }

    public String getHtsCode() {
        return htsCode;
    }

    public String getAgreement() {
        return agreement;
    }

    public String getRateTypeCode() {
        return rateTypeCode;
    }

    public BigDecimal getCustomsValue() {
        return customsValue;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getAdValPortion() {
        return adValPortion;
    }

    public BigDecimal getSpecificPortion() {
        return specificPortion;
    }

    public BigDecimal getOtherPortion() {
        return otherPortion;
    }

    public BigDecimal getMpfPortion() {
        return mpfPortion;
    }

    public BigDecimal getTotalDuty() {
        return totalDuty;
    }
}
