package app.features.customs.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import app.features.customs.dto.CustomsCalculationRequest;
import app.features.customs.dto.CustomsCalculationResponse;
import app.features.customs.models.CustomsValue;
import app.features.customs.models.TransportMode;
import app.features.customs.models.FeeAmount;
import app.features.customs.services.strategies.FeeCalculationStrategy;

/**
 * Service for calculating customs duties and taxes.
 */
@Service
public class CustomsCalculationService {
    
    private final List<FeeCalculationStrategy> feeStrategies;

    /**
     * Constructor injection - Spring auto-discovers all @Component implementations
     * of FeeCalculationStrategy and injects them here.
     */
    public CustomsCalculationService(List<FeeCalculationStrategy> feeStrategies) {
        this.feeStrategies = feeStrategies;
    }

    /**
     * Calculate customs duties and taxes based on the provided request.
     * 
     * @param request The customs calculation request
     * @return CustomsCalculationResponse with breakdown of all cost components
     */
    public CustomsCalculationResponse calculateCustoms(CustomsCalculationRequest request) {
        // Convert DTO to domain model
        CustomsValue customsValue = CustomsValue.of(request.getCustomsValue(), "USD");
        
        // Handle null transport mode (default to LAND for backward compatibility)
        String transportModeStr = request.getTransportMode();
        if (transportModeStr == null || transportModeStr.trim().isEmpty()) {
            transportModeStr = "LAND";
        }
        TransportMode transportMode = TransportMode.fromString(transportModeStr);
        
        // Apply all applicable fee strategies
        BigDecimal mpfTotal = BigDecimal.ZERO;
        BigDecimal hmfTotal = BigDecimal.ZERO;

        if (!"USA".equals(request.getImportIso3())) {
            CustomsCalculationResponse response = new CustomsCalculationResponse(mpfTotal, hmfTotal);
            response.setTotal(BigDecimal.ZERO);
            return response;
        }
        
        for (FeeCalculationStrategy strategy : feeStrategies) {
            if (strategy.appliesTo(transportMode)) {
                FeeAmount fee = strategy.calculate(customsValue);
                
                // Accumulate fees by type
                if ("MPF".equals(fee.getFeeType())) {
                    mpfTotal = mpfTotal.add(fee.getAmount());
                } else if ("HMF".equals(fee.getFeeType())) {
                    hmfTotal = hmfTotal.add(fee.getAmount());
                }
            }
        }
        
        // Create and return response
        CustomsCalculationResponse response = new CustomsCalculationResponse(mpfTotal, hmfTotal);
        response.setTotal(mpfTotal.add(hmfTotal));
        
        return response;
    }
}
