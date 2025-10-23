package app.features.insurance.services;

import org.springframework.stereotype.Service;

import app.features.insurance.dto.InsuranceCalculationRequest;
import app.features.insurance.dto.InsuranceCalculationResponse;
import app.features.risk.entities.RiskClass;
import app.features.insurance.configs.InsuranceConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Service for calculating insurance costs as part of landed cost calculations.
 */
@Service
public class InsuranceCalculationService {
    /**
     * Calculate insurance cost based on item value, HS code, and transport mode.
     * 
     * @param request The insurance calculation request
     * @return InsuranceCalculationResponse with details of the insurance
     *         calculation
     */
    public InsuranceCalculationResponse calculateInsurance(InsuranceCalculationRequest request) {
        // Validate request
        if (request.getCustomsValue() == null || request.getCustomsValue().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Customs value must be greater than zero");
        }

        if (request.getHtsCode() == null || request.getHtsCode().isEmpty()) {
            throw new IllegalArgumentException("HTS code must be provided");
        }

        if (request.getTransportMode() == null || request.getTransportMode().isEmpty()) {
            throw new IllegalArgumentException("Transport mode must be provided");
        }

        // Convert risk class from risk assessment to the standardized format
        String standardizedRiskClass = RiskClass.toRiskClassString(request.getRiskClass());

        // Calculate insurance cost using the risk class from risk assessment
        BigDecimal insuranceCost = InsuranceRateCalculator.calculateInsuranceCost(
                request.getCustomsValue(),
                request.getTransportMode(),
                standardizedRiskClass);

        // Get the rate used for calculation
        BigDecimal rate = InsuranceRateCalculator.calculateInsuranceRate(
                request.getTransportMode(),
                standardizedRiskClass);

        // Calculate buffer for insured value
        BigDecimal buffer = request.getCustomsValue().multiply(BigDecimal.valueOf(InsuranceConstants.BUFFER_RATE));

        // Create response
        InsuranceCalculationResponse response = new InsuranceCalculationResponse();
        response.setTransportMode(request.getTransportMode());
        response.setHtsCode(request.getHtsCode());
        response.setCustomsValue(request.getCustomsValue());
        response.setInsuranceRate(rate.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP)); 
        response.setInsuranceCost(insuranceCost);
        response.setInsuredValue(insuranceCost.add(buffer));
        response.setCurrency(request.getCurrency() == null ? "USD" : request.getCurrency()); // Use requested currency or default to USD

        return response;
    }
}