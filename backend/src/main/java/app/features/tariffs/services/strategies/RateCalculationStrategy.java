package app.features.tariffs.services.strategies;

import java.math.BigDecimal;

/**
 * Strategy interface for calculating tariff duty based on rate type.
 * Follows Strategy pattern to adhere to Open/Closed Principle.
 */
public interface RateCalculationStrategy {

    /**
     * Check if this strategy applies to the given rate type code.
     * 
     * @param rateTypeCode The rate type code enum
     * @return true if this strategy handles the given rate type
     */
    boolean appliesTo(app.features.tariffs.models.RateTypeCode rateTypeCode);

    /**
     * Calculate duty portions based on the rate type.
     * 
     * @param adValRate    Ad valorem rate (can be null)
     * @param specificRate Specific rate (can be null)
     * @param otherRate    Other rate (can be null)
     * @param customsValue Customs value for ad valorem calculations
     * @param quantity1    First quantity (Q1)
     * @param quantity2    Second quantity (Q2, can be null)
     * @return DutyCalculationResult containing the calculated portions
     */
    DutyCalculationResult calculate(
            BigDecimal adValRate,
            BigDecimal specificRate,
            BigDecimal otherRate,
            BigDecimal customsValue,
            BigDecimal quantity1,
            BigDecimal quantity2);

    /**
     * Result object containing calculated duty portions.
     */
    class DutyCalculationResult {
        private final BigDecimal adValoremPortion;
        private final BigDecimal specificPortion;
        private final BigDecimal otherPortion;

        public DutyCalculationResult(BigDecimal adValoremPortion, BigDecimal specificPortion, BigDecimal otherPortion) {
            this.adValoremPortion = adValoremPortion != null ? adValoremPortion : BigDecimal.ZERO;
            this.specificPortion = specificPortion != null ? specificPortion : BigDecimal.ZERO;
            this.otherPortion = otherPortion != null ? otherPortion : BigDecimal.ZERO;
        }

        public BigDecimal getAdValoremPortion() {
            return adValoremPortion;
        }

        public BigDecimal getSpecificPortion() {
            return specificPortion;
        }

        public BigDecimal getOtherPortion() {
            return otherPortion;
        }

        public BigDecimal getTotal() {
            return adValoremPortion.add(specificPortion).add(otherPortion);
        }
    }
}
