# Coordinate Service Feature

This feature provides a service for managing and retrieving geographical coordinates for countries, which is used for distance calculations in the freight feature.

## Overview

The Coordinate service consists of two main components:

1. **CoordinateService**: Manages database operations for country coordinates
2. **GeocodingService**: Handles retrieving coordinates from external sources and caching

## Storage Model

Coordinates are stored in the database with the following information:

- Association with a country (one-to-one relationship)
- Latitude and longitude values

## Key Functions

### Coordinate Retrieval

- Get coordinates for a country using its ISO3 code
- Get coordinates for a country using its database ID
- Count total coordinates in the system

### Coordinate Management

- Save new coordinates for a country
- Update coordinates for an existing country
- Delete coordinates for a country

## Geocoding Process

The service uses a multi-layered approach to obtain coordinates:

1. First check the database for existing coordinates
2. If not found, attempt to geocode using Google Maps API (if configured)
3. If Google Maps API is unavailable or fails, fall back to default coordinates
4. Store new coordinates in the database to avoid future API calls

## Configuration

The service can be configured with the following settings:

- `GOOGLE_MAPS_API_KEY`: API key for Google Maps Geocoding service
- `seed.coordinates.enabled`: Boolean to enable/disable automatic seeding of default coordinates at startup

## Default Coordinates

The service includes default coordinates for common countries to ensure the system works even without an external geocoding API.

## Usage

The Coordinate service is primarily used internally by other features, particularly:

- Freight calculation (for distance calculations)
- Visualization features (for mapping)

## Example Internal API Usage

```java
// Autowire the service
@Autowired
private CoordinateService coordinateService;

// Get coordinates by country ISO3 code
Optional<CoordinateDTO> coordinates = coordinateService.getCoordinateByCountryIso3("USA");

if (coordinates.isPresent()) {
    CoordinateDTO coord = coordinates.get();
    double lat = coord.getLatitude();
    double lng = coord.getLongitude();
    // Use the coordinates...
}
```

## Notes

- The service automatically seeds default coordinates for major countries at startup
- Coordinates are cached in the database to minimize external API calls
- Error handling ensures system continues functioning even if geocoding fails
