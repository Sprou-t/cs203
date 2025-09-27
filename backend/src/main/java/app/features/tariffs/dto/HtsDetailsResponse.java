package app.features.tariffs.dto;

import java.util.List;

public class HtsDetailsResponse {

    private String htsCode;
    private String briefDescription;
    private String quantity1Code;
    private String quantity2Code;
    private List<RateTypeInfo> availableRateTypes;

    public HtsDetailsResponse(String htsCode, String briefDescription, String quantity1Code, 
                             String quantity2Code, List<RateTypeInfo> availableRateTypes) {
        this.htsCode = htsCode;
        this.briefDescription = briefDescription;
        this.quantity1Code = quantity1Code;
        this.quantity2Code = quantity2Code;
        this.availableRateTypes = availableRateTypes;
    }

    public String getHtsCode() {
        return htsCode;
    }

    public String getBriefDescription() {
        return briefDescription;
    }

    public String getQuantity1Code() {
        return quantity1Code;
    }

    public String getQuantity2Code() {
        return quantity2Code;
    }

    public List<RateTypeInfo> getAvailableRateTypes() {
        return availableRateTypes;
    }

    public static class RateTypeInfo {
        private Long tariffMeasureId;
        private String rateTypeCode;
        private String agreementName;
        private boolean needsQuantity1;
        private boolean needsQuantity2;
        private boolean needsCustomsValue;
        private Double adValRate;
        private Double specificRate;
        private Double otherRate;
        private String createdAt;
        private String createdBy;

        public RateTypeInfo(Long tariffMeasureId, String rateTypeCode, String agreementName,
                           boolean needsQuantity1, boolean needsQuantity2, boolean needsCustomsValue,
                           Double adValRate, Double specificRate, Double otherRate,
                           String createdAt, String createdBy) {
            this.tariffMeasureId = tariffMeasureId;
            this.rateTypeCode = rateTypeCode;
            this.agreementName = agreementName;
            this.needsQuantity1 = needsQuantity1;
            this.needsQuantity2 = needsQuantity2;
            this.needsCustomsValue = needsCustomsValue;
            this.adValRate = adValRate;
            this.specificRate = specificRate;
            this.otherRate = otherRate;
            this.createdAt = createdAt;
            this.createdBy = createdBy;
        }

        public String getRateTypeCode() {
            return rateTypeCode;
        }

        public String getAgreementName() {
            return agreementName;
        }

        public boolean isNeedsQuantity1() {
            return needsQuantity1;
        }

        public boolean isNeedsQuantity2() {
            return needsQuantity2;
        }

        public boolean isNeedsCustomsValue() {
            return needsCustomsValue;
        }

        public Long getTariffMeasureId() {
            return tariffMeasureId;
        }

        public Double getAdValRate() {
            return adValRate;
        }

        public Double getSpecificRate() {
            return specificRate;
        }

        public Double getOtherRate() {
            return otherRate;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public String getCreatedBy() {
            return createdBy;
        }
    }
}