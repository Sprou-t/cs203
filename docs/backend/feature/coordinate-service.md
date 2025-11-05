# Coordinate Service Feature

This feature provides a service for managing and retrieving geographical coordinates for countries. It is a critical dependency for distance-based calculations, particularly used by the Freight Calculation feature.

## Overview

The Coordinate service consists of two main components:

1. **CoordinateService**: Manages database operations for country coordinates
2. **GeocodingService**: Handles retrieving coordinates from external sources and caching

The service ensures that geographic coordinates are available for all countries in the system, either from the database, external geocoding APIs, or default fallback values.

## Storage Model

Coordinates are stored in the database with the following structure:

### Database Table: `coordinates`
- **id**: Primary key
- **country_id**: Foreign key to countries table (one-to-one relationship)
- **latitude**: Decimal coordinate (e.g., 39.9042)
- **longitude**: Decimal coordinate (e.g., 116.4074)
- **created_at**: Timestamp of record creation
- **updated_at**: Timestamp of last update

### Entity Relationship
```
Country (1) ←→ (1) Coordinate
```

Each country can have exactly one coordinate record representing its geographic center or capital city location.

## Key Functions

### CoordinateService API

#### Coordinate Retrieval
```java
// Get coordinates by country ISO3 code
Optional<CoordinateDTO> getCoordinateByCountryIso3(String iso3)

// Get coordinates by country database ID
Optional<CoordinateDTO> getCoordinateByCountryId(Long countryId)

// Count total coordinates in system
long countCoordinates()
```

#### Coordinate Management
```java
// Save new coordinates for a country
CoordinateDTO saveCoordinate(CoordinateDTO coordinateDTO)

// Update existing coordinates
CoordinateDTO updateCoordinate(Long id, CoordinateDTO coordinateDTO)

// Delete coordinates for a country
void deleteCoordinate(Long id)
```

### GeocodingService API

```java
// Get coordinates with automatic fallback and caching
Optional<CoordinateDTO> getOrFetchCoordinate(String countryIso3)

// Fetch from external geocoding API
Optional<CoordinateDTO> fetchFromGeocodingAPI(String countryIso3)

// Get default fallback coordinates
Optional<CoordinateDTO> getDefaultCoordinate(String countryIso3)
```

## Geocoding Process

The service uses a multi-layered approach to ensure coordinates are always available:

### Retrieval Flow
```
1. Check database for existing coordinates
   ↓ (if not found)
2. Attempt to geocode using Google Maps API (if configured)
   ↓ (if successful)
3. Store new coordinates in database
   ↓ (if API unavailable or fails)
4. Use default coordinates from fallback list
   ↓ (if successful)
5. Store default coordinates in database
   ↓ (if all fail)
6. Return empty Optional and log error
```

### Caching Strategy
- **Primary Cache**: Database stores all discovered coordinates
- **Reduces API Calls**: Each country is geocoded once, then cached
- **Persistent**: Coordinates persist across application restarts
- **Updateable**: Coordinates can be manually updated if needed

## Configuration

### Application Properties

```yaml
# Google Maps API Configuration
google:
  maps:
    api-key: ${GOOGLE_MAPS_API_KEY}

# Coordinate Seeding Configuration
seed:
  coordinates:
    enabled: true  # Auto-seed default coordinates at startup
```

### Environment Variables
- `GOOGLE_MAPS_API_KEY`: API key for Google Maps Geocoding service
  - **Required for**: Automatic geocoding of countries not in default list
  - **Optional**: System works with default coordinates if not provided

## Default Coordinates

The service includes built-in default coordinates for major countries:

### Sample Default Coordinates
| Country | ISO3 | Latitude | Longitude | Location |
|---------|------|----------|-----------|----------|
| United States | USA | 39.8283 | -98.5795 | Geographic center |
| China | CHN | 35.8617 | 104.1954 | Geographic center |
| United Kingdom | GBR | 55.3781 | -3.4360 | Geographic center |
| Germany | DEU | 51.1657 | 10.4515 | Geographic center |
| Japan | JPN | 36.2048 | 138.2529 | Geographic center |
| Singapore | SGP | 1.3521 | 103.8198 | Capital city |

**Note**: Default coordinates represent approximate country centers or capital cities, suitable for distance estimation.

## Usage

The Coordinate service is primarily used internally by other features:

### Freight Calculation
- **Primary Use**: Distance calculation between origin and destination
- **Critical Path**: Required for freight cost estimation
- **Fallback**: Uses default coordinates if specific ones unavailable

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
