package app.features.intelligence.services.models;

import app.features.tariffs.entities.TariffMeasure;
import app.features.tariffs.services.TariffRateCalculationService;
import app.features.tariffs.services.strategies.RateCalculationStrategy;

import java.math.BigDecimal;

/**
 * Represents an export country candidate with duty estimation.
 * Extracted from CheapestRouteDiscoveryService.
 */
public class ExportCandidate {
    private final String exportIso3;
    private BigDecimal dutyEstimate = BigDecimal.valueOf(Double.MAX_VALUE);
    private TariffMeasure representativeMeasure;

    public ExportCandidate(String exportIso3) {
        this.exportIso3 = exportIso3;
    }

    public void considerMeasure(TariffMeasure measure, DiscoveryContext context, TariffRateCalculationService rateCalculationService) {
        BigDecimal estimate = estimateDuty(measure, context, rateCalculationService);
        if (estimate.compareTo(dutyEstimate) < 0) {
            this.dutyEstimate = estimate;
            this.representativeMeasure = measure;
        }
    }

    public void setDutyFree() {
        // No tariff measures exist = 0% duty (free trade)
        this.dutyEstimate = BigDecimal.ZERO;
        this.representativeMeasure = null; // No measure to reference
    }

    public String getExportIso3() {
        return exportIso3;
    }

    public BigDecimal getDutyEstimate() {
        return dutyEstimate;
    }

    public TariffMeasure getRepresentativeMeasure() {
        return representativeMeasure;
    }

    private BigDecimal estimateDuty(TariffMeasure measure, DiscoveryContext context, TariffRateCalculationService rateCalculationService) {
        String rateTypeCode = measure.getRateTypeCode() != null ? measure.getRateTypeCode().trim() : "";
        
        RateCalculationStrategy.DutyCalculationResult result = rateCalculationService.calculateDuty(
                rateTypeCode,
                measure.getAdValRate(),
                measure.getSpecificRate(),
                measure.getOtherRate(),
                context.getCustomsValue(),
                context.getQuantity(),
                context.getQuantity2()
        );
        
        return result.getTotal();
    }
}

