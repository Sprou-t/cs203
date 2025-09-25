package app.features.coordinate;

import lombok.Data;

@Data
public class CoordinateDTO {
    private double latitude;
    private double longitude;

    public static CoordinateDTO fromEntity(Coordinate coordinate) {
        CoordinateDTO dto = new CoordinateDTO();
        dto.setLatitude(coordinate.getLatitude());
        dto.setLongitude(coordinate.getLongitude());
        return dto;
    }

    public static CoordinateDTO fromValues(double latitude, double longitude) {
        CoordinateDTO dto = new CoordinateDTO();
        dto.setLatitude(latitude);
        dto.setLongitude(longitude);
        return dto;
    }
}
