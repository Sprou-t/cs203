package app.features.tariffs.dto;

import jakarta.validation.constraints.NotBlank;

public class HtsDetailsRequest {

    @NotBlank
    private String htsCode;

    @NotBlank
    private String importCountryCode;

    @NotBlank
    private String exportCountryCode;

    private Integer year;

    public String getHtsCode() {
        return htsCode;
    }

    public void setHtsCode(String htsCode) {
        this.htsCode = htsCode;
    }

    public String getImportCountryCode() {
        return importCountryCode;
    }

    public void setImportCountryCode(String importCountryCode) {
        this.importCountryCode = importCountryCode;
    }

    public String getExportCountryCode() {
        return exportCountryCode;
    }

    public void setExportCountryCode(String exportCountryCode) {
        this.exportCountryCode = exportCountryCode;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }
}