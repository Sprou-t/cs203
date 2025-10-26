export interface CountryCoordinates {
  value: string;
  label: string;
  lat: number;
  lng: number;
}

export const COUNTRY_COORDINATES: CountryCoordinates[] = [
  { value: "USA", label: "USA - United States", lat: 37.0902, lng: -95.7129 },
  { value: "CHN", label: "CHN - China", lat: 35.8617, lng: 104.1954 },
  { value: "CAN", label: "CAN - Canada", lat: 56.1304, lng: -106.3468 },
  { value: "MEX", label: "MEX - Mexico", lat: 23.6345, lng: -102.5528 },
  { value: "BRA", label: "BRA - Brazil", lat: -14.235, lng: -51.9253 },
  { value: "DEU", label: "DEU - Germany", lat: 51.1657, lng: 10.4515 },
  { value: "GBR", label: "GBR - United Kingdom", lat: 55.3781, lng: -3.436 },
  { value: "FRA", label: "FRA - France", lat: 46.2276, lng: 2.2137 },
  { value: "JPN", label: "JPN - Japan", lat: 36.2048, lng: 138.2529 },
  { value: "KOR", label: "KOR - South Korea", lat: 35.9078, lng: 127.7669 },
  { value: "IND", label: "IND - India", lat: 20.5937, lng: 78.9629 },
  { value: "ITA", label: "ITA - Italy", lat: 41.8719, lng: 12.5674 },
  { value: "AUS", label: "AUS - Australia", lat: -25.2744, lng: 133.7751 },
  { value: "SGP", label: "SGP - Singapore", lat: 1.3521, lng: 103.8198 },
  { value: "AFG", label: "AFG - Afghanistan", lat: 33.9391, lng: 67.71 },
];
