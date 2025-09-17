package app.features.tariffs.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

public class HtsSuggestionRequest {

    @NotBlank(message = "Product name is required")
    @Size(max = 50, message = "Product name must not exceed 50 characters")
    private String productName;

    // Optional - frontend may not provide this
    @Size(max = 200, message = "Product description must not exceed 200 characters")
    private String productDescription;

    @NotBlank(message = "Destination country is required")
    @Size(min = 3, max = 3, message = "Country code must be exactly 3 characters")
    private String destinationCountry;

    private String originCountry;

    @Min(value = 1, message = "Limit must be at least 1")
    @Max(value = 10, message = "Limit must be at most 10")
    private Integer limit = 5;

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public String getDestinationCountry() {
        return destinationCountry;
    }

    public void setDestinationCountry(String destinationCountry) {
        this.destinationCountry = destinationCountry;
    }

    public String getOriginCountry() {
        return originCountry;
    }

    public void setOriginCountry(String originCountry) {
        this.originCountry = originCountry;
    }

    public Integer getLimit() {
        return limit;
    }

    public void setLimit(Integer limit) {
        this.limit = limit;
    }
}