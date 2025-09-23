package app.features.insurance.services;

import org.springframework.stereotype.Service;

import app.features.insurance.dto.InsuranceCalculationRequest;
import app.features.insurance.dto.InsuranceCalculationResponse;
import app.features.tariffs.entities.HtsCode;
import app.features.tariffs.repositories.HtsCodeRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * Service for calculating insurance costs as part of landed cost calculations.
 */
@Service
public class InsuranceCalculationService {

    private final HtsCodeRepository htsCodeRepository;

    public InsuranceCalculationService(HtsCodeRepository htsCodeRepository) {
        this.htsCodeRepository = htsCodeRepository;
    }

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

        // Lookup HTS code information (prefer import country's version)
        Optional<HtsCode> htsCode = htsCodeRepository.findByHtsCodeAndCountryCode(
                request.getHtsCode(), request.getImportIso3());

        // If not found for import country, use any available version
        if (htsCode.isEmpty()) {
            htsCode = htsCodeRepository.findByHtsCode(request.getHtsCode()).stream().findFirst();
        }

        // Determine risk level based on HS code or handling requirements
        String riskLevel;
        if (htsCode.isPresent()) {
            riskLevel = ProductRiskClassifier.classifyProductRisk(htsCode.get());
        } else {
            // If HTS code not found in database, classify based on handling requirements
            riskLevel = ProductRiskClassifier.classifyProductRisk(
                    request.getHtsCode(),
                    request.getIsHazardous(),
                    request.getIsFragile(),
                    request.getIsRefrigerated());
        }

        // Calculate insurance cost
        BigDecimal insuranceCost = InsuranceRateCalculator.calculateInsuranceCost(
                request.getCustomsValue(),
                request.getTransportMode(),
                riskLevel);

        // Get the rate used for calculation
        BigDecimal rate = InsuranceRateCalculator.calculateInsuranceRate(
                request.getTransportMode(),
                riskLevel);

        // Create response
        InsuranceCalculationResponse response = new InsuranceCalculationResponse();
        response.setTransportMode(request.getTransportMode());
        response.setHtsCode(request.getHtsCode());
        response.setCustomsValue(request.getCustomsValue());
        response.setRiskLevel(riskLevel);
        response.setInsuranceRate(rate.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP)); // Convert
                                                                                                             // to
                                                                                                             // percentage
        response.setInsuranceCost(insuranceCost);
        response.setCurrency(request.getCurrency() == null ? "USD" : request.getCurrency()); // Use requested currency or default to USD

        return response;
    }
}