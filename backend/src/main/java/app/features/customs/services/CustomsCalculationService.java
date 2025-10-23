package app.features.customs.services;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;

import app.features.customs.configs.CustomsConfig;
import app.features.customs.dto.CustomsCalculationRequest;
import app.features.customs.dto.CustomsCalculationResponse;

@Service
public class CustomsCalculationService {
    /**
     * Calculate customs duties and taxes based on the provided request.
     * 
     * @param request The customs calculation request
     * @return CustomsCalculationResponse with breakdown of all cost components
     */
    public CustomsCalculationResponse calculateCustoms(CustomsCalculationRequest request) {
        BigDecimal mpfPortion = calculateMPF(request.getCustomsValue());
        BigDecimal hmfPortion = calculateHMF(request);

        // Create and return the response
        CustomsCalculationResponse response = new CustomsCalculationResponse(mpfPortion, hmfPortion);
        response.setTotal(mpfPortion.add(hmfPortion));
        return response;
    }

    /**
     * Calculate Merchandise Processing Fee (MPF) based on customs value.
     * MPF is 0.3464% of customs value, with minimum of $32.71 and maximum of
     * $634.62.
     * 
     * Note: Manual surcharge ($3.93) for manual processing and special handling for
     * informal entries to be implemented later.
     */
    protected BigDecimal calculateMPF(BigDecimal customsValue) {
        BigDecimal mpf = customsValue.multiply(CustomsConfig.MPF_RATE).setScale(2, RoundingMode.HALF_UP);

        if (mpf.compareTo(CustomsConfig.MPF_MINIMUM) < 0) {
            return CustomsConfig.MPF_MINIMUM;
        } else if (mpf.compareTo(CustomsConfig.MPF_MAXIMUM) > 0) {
            return CustomsConfig.MPF_MAXIMUM;
        }

        return mpf;
    }

    protected BigDecimal calculateHMF(CustomsCalculationRequest request) {
        // HMF is 0.125% of customs value
        if (request.getTransportMode() == null || !request.getTransportMode().equalsIgnoreCase("sea")) {
            return BigDecimal.ZERO;
        }
        return request.getCustomsValue().multiply(CustomsConfig.HMF_RATE).setScale(2, RoundingMode.HALF_UP);
    }
}
