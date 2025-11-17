package app.features.tariffs.models;

import java.util.Arrays;
import java.util.Optional;

/**
 * Enum representing tariff rate type codes.
 * Replaces string literals to eliminate primitive obsession code smell.
 */
public enum RateTypeCode {
    /**
     * Duty free - no duty applies
     */
    DUTY_FREE("0"),
    
    /**
     * Specific duty rate multiplied by quantity 1
     */
    SPECIFIC_Q1("1"),
    
    /**
     * Specific duty rate multiplied by quantity 2
     */
    SPECIFIC_Q2("2"),
    
    /**
     * (Specific * Q1) + (Other * Q2)
     */
    SPECIFIC_Q1_OTHER_Q2("3"),
    
    /**
     * (Specific * Q1) + (Ad Valorem * Value)
     */
    SPECIFIC_Q1_AD_VALOREM("4"),
    
    /**
     * (Specific * Q2) + (Ad Valorem * Value)
     */
    SPECIFIC_Q2_AD_VALOREM("5"),
    
    /**
     * (Specific * Q1) + (Other * Q2) + (Ad Valorem * Value)
     */
    SPECIFIC_Q1_OTHER_Q2_AD_VALOREM("6"),
    
    /**
     * Ad Valorem rate multiplied by customs value only
     */
    AD_VALOREM_ONLY("7");
    
    private final String code;
    
    RateTypeCode(String code) {
        this.code = code;
    }
    
    public String getCode() {
        return code;
    }
    
    /**
     * Parse a rate type code string to enum.
     * Returns DUTY_FREE if code is null or empty.
     * 
     * @param code The rate type code string (can be null or empty)
     * @return The corresponding RateTypeCode enum, or DUTY_FREE as default
     */
    public static RateTypeCode fromCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return DUTY_FREE;
        }
        
        String trimmed = code.trim();
        Optional<RateTypeCode> found = Arrays.stream(values())
                .filter(rtc -> rtc.code.equals(trimmed))
                .findFirst();
        
        return found.orElse(DUTY_FREE);
    }
    
    /**
     * Check if this rate type requires quantity 1
     */
    public boolean requiresQuantity1() {
        return this == SPECIFIC_Q1 
            || this == SPECIFIC_Q1_OTHER_Q2
            || this == SPECIFIC_Q1_AD_VALOREM
            || this == SPECIFIC_Q1_OTHER_Q2_AD_VALOREM;
    }
    
    /**
     * Check if this rate type requires quantity 2
     */
    public boolean requiresQuantity2() {
        return this == SPECIFIC_Q2
            || this == SPECIFIC_Q1_OTHER_Q2
            || this == SPECIFIC_Q2_AD_VALOREM
            || this == SPECIFIC_Q1_OTHER_Q2_AD_VALOREM;
    }
    
    /**
     * Check if this rate type requires customs value
     */
    public boolean requiresCustomsValue() {
        return this == AD_VALOREM_ONLY
            || this == SPECIFIC_Q1_AD_VALOREM
            || this == SPECIFIC_Q2_AD_VALOREM
            || this == SPECIFIC_Q1_OTHER_Q2_AD_VALOREM;
    }
}

