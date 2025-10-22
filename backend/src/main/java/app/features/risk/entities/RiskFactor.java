package app.features.risk.entities;

import java.util.Objects;

import app.features.risk.config.RiskFactorCategory;

/**
 * Represents a specific risk factor that contributes to the overall risk
 * assessment.
 * Risk factors are individual elements that affect the risk score of a
 * shipment.
 */
public class RiskFactor {
    private String code;
    private String name;
    private String description;
    private double weight;
    private RiskFactorCategory category;

    /**
     * Constructor for RiskFactor.
     *
     * @param code        A unique code identifying this risk factor
     * @param name        The name of the risk factor
     * @param description A description of the risk factor
     * @param weight      The weight of this factor in risk calculations (0.0-1.0)
     * @param category    The category this risk factor belongs to
     */
    public RiskFactor(String code, String name, String description, double weight, RiskFactorCategory category) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.weight = weight;
        this.category = category;
    }

    // Getters and Setters
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public RiskFactorCategory getCategory() {
        return category;
    }

    public void setCategory(RiskFactorCategory category) {
        this.category = category;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        RiskFactor that = (RiskFactor) o;
        return Objects.equals(code, that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return "RiskFactor{" +
                "code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", weight=" + weight +
                ", category=" + category +
                '}';
    }
}