package app.features.customs.dto;

import java.math.BigDecimal;

public class CustomsCalculationResponse {
    private BigDecimal mpfPortion;
    private BigDecimal hmfPortion;

    private BigDecimal total;

    public CustomsCalculationResponse(BigDecimal mpfPortion, BigDecimal hmfPortion) {
        this.mpfPortion = mpfPortion;
        this.hmfPortion = hmfPortion;
        this.total = mpfPortion.add(hmfPortion);
    }

    public BigDecimal getTotal() {
        return total;
    }

    public BigDecimal getMpfPortion() {
        return mpfPortion;
    }

    public BigDecimal getHmfPortion() {
        return hmfPortion;
    }

    public void setMpfPortion(BigDecimal mpfPortion) {
        this.mpfPortion = mpfPortion;
    }

    public void setHmfPortion(BigDecimal hmfPortion) {
        this.hmfPortion = hmfPortion;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }   
}