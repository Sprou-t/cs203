"use client";

import { useEffect, useRef, useState } from "react";
import { useTheme } from "next-themes";
import Globe from "react-globe.gl";

interface CountryData {
  value: string;
  label: string;
  lat: number;
  lng: number;
}

interface InteractiveGlobeProps {
  onCountrySelect: (countryCode: string) => void;
  selectedCountry?: string;
  availableCountries: CountryData[];
  mode?: "import" | "export";
}

export function InteractiveGlobe({
  onCountrySelect,
  selectedCountry,
  availableCountries,
  mode = "import",
}: InteractiveGlobeProps) {
  const { resolvedTheme } = useTheme();
  const [mounted, setMounted] = useState(false);
  const globeEl = useRef<any>();
  const [countries, setCountries] = useState<any>({ features: [] });
  const [hoverD, setHoverD] = useState<any>(null);

  useEffect(() => {
    setMounted(true);
  }, []);

  const isDark = mounted ? resolvedTheme === "dark" : true;

  useEffect(() => {
    fetch("https://raw.githubusercontent.com/vasturiano/react-globe.gl/master/example/datasets/ne_110m_admin_0_countries.geojson")
      .then((res) => res.json())
      .then((data) => {
        setCountries(data);
      });
  }, []);

  useEffect(() => {
    if (globeEl.current) {
      globeEl.current.pointOfView({ lat: 20, lng: 10, altitude: 2.3 }, 0);
      globeEl.current.controls().autoRotate = false;
      globeEl.current.controls().enableZoom = true;
      globeEl.current.controls().enablePan = false;
      globeEl.current.controls().minDistance = 180;
      globeEl.current.controls().maxDistance = 600;
    }
  }, [mounted]);

  useEffect(() => {
    if (selectedCountry && globeEl.current) {
      const country = availableCountries.find((c) => c.value === selectedCountry);
      if (country) {
        globeEl.current.pointOfView({ lat: country.lat, lng: country.lng, altitude: 1.9 }, 1500);
      }
    }
  }, [selectedCountry, availableCountries]);

  const filteredCountries = {
    ...countries,
    features: countries.features.filter((d: any) => {
      const countryCode = getCountryCode(d.properties);
      return availableCountries.some((c) => c.value === countryCode);
    }),
  };

  function getCountryCode(properties: any): string {
    const mapping: { [key: string]: string } = {
      "United States of America": "USA",
      China: "CHN",
      Canada: "CAN",
      Mexico: "MEX",
      Brazil: "BRA",
      Germany: "DEU",
      "United Kingdom": "GBR",
      France: "FRA",
      Japan: "JPN",
      "South Korea": "KOR",
      India: "IND",
      Italy: "ITA",
      Australia: "AUS",
      Singapore: "SGP",
      Afghanistan: "AFG",
    };
    return mapping[properties.ADMIN] || properties.ISO_A3;
  }

  const handlePolygonClick = (polygon: any) => {
    if (!polygon) return;
    const countryCode = getCountryCode(polygon.properties);
    const isAvailable = availableCountries.some((c) => c.value === countryCode);
    if (isAvailable) {
      onCountrySelect(countryCode);
    }
  };

  if (!mounted) {
    return (
      <div className="w-full h-[420px] flex items-center justify-center">
        <div className="flex flex-col items-center gap-3">
          <div className="animate-spin rounded-full h-10 w-10 border-4 border-transparent border-t-cyan-500"></div>
          <p className={`text-sm ${isDark ? "text-gray-400" : "text-gray-600"}`}>Loading globe...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="w-full">
      <div className="flex flex-col lg:flex-row items-center gap-4">
        
        {/* Left - Larger Landscape Globe */}
        <div className="flex-1">
          <Globe
            ref={globeEl}
            width={650}
            height={420}
            globeImageUrl={
              isDark
                ? "//unpkg.com/three-globe/example/img/earth-night.jpg"
                : "//unpkg.com/three-globe/example/img/earth-blue-marble.jpg"
            }
            backgroundImageUrl={null}
            backgroundColor="rgba(0,0,0,0)"
            polygonsData={filteredCountries.features}
            polygonAltitude={(d: any) =>
              getCountryCode(d.properties) === selectedCountry ? 0.04 : 0.012
            }
            polygonCapColor={(d: any) => {
              const countryCode = getCountryCode(d.properties);
              if (countryCode === selectedCountry) {
                return isDark ? "rgba(6, 182, 212, 1)" : "rgba(14, 165, 233, 1)";
              }
              if (d === hoverD) {
                return isDark ? "rgba(34, 211, 238, 0.8)" : "rgba(56, 189, 248, 0.8)";
              }
              return isDark ? "rgba(59, 130, 246, 0.6)" : "rgba(96, 165, 250, 0.5)";
            }}
            polygonSideColor={() => isDark ? "rgba(59, 130, 246, 0.4)" : "rgba(96, 165, 250, 0.3)"}
            polygonStrokeColor={() => (isDark ? "#22d3ee" : "#38bdf8")}
            polygonLabel={({ properties }: any) => {
              const countryCode = getCountryCode(properties);
              const country = availableCountries.find((c) => c.value === countryCode);
              return country
                ? `
                <div style="
                  padding: 8px 12px;
                  border-radius: 8px;
                  backdrop-filter: blur(10px);
                  background: ${isDark ? 'rgba(17, 24, 39, 0.95)' : 'rgba(255, 255, 255, 0.95)'};
                  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.3);
                  border: 2px solid ${isDark ? '#06b6d4' : '#0ea5e9'};
                ">
                  <div style="
                    font-weight: 700;
                    font-size: 13px;
                    color: ${isDark ? '#22d3ee' : '#0284c7'};
                  ">
                    ${country.label}
                  </div>
                </div>
              `
                : "";
            }}
            onPolygonHover={setHoverD}
            onPolygonClick={handlePolygonClick}
            polygonsTransitionDuration={300}
            atmosphereColor={isDark ? "#06b6d4" : "#0ea5e9"}
            atmosphereAltitude={0.25}
            enablePointerInteraction={true}
            rendererConfig={{ alpha: true }}
          />
        </div>

        {/* Right - Compact Aligned Labels */}
        <div className="flex flex-col gap-2.5 w-full lg:w-56">
          
          {/* Selected Country */}
          {selectedCountry ? (
            <div className={`p-3 rounded-lg border ${
              isDark 
                ? "bg-cyan-950/40 border-cyan-500/60" 
                : "bg-sky-50 border-sky-500/60"
            }`}>
              <div className={`text-[10px] font-semibold uppercase tracking-wider mb-1 ${
                isDark ? "text-cyan-400" : "text-sky-600"
              }`}>
                Selected
              </div>
              <div className={`text-base font-bold ${isDark ? "text-cyan-300" : "text-sky-700"}`}>
                {availableCountries.find((c) => c.value === selectedCountry)?.label || selectedCountry}
              </div>
            </div>
          ) : (
            <div className={`p-3 rounded-lg border border-dashed ${
              isDark 
                ? "bg-gray-800/30 border-gray-700" 
                : "bg-gray-50 border-gray-300"
            }`}>
              <div className={`text-xs ${isDark ? "text-gray-400" : "text-gray-600"}`}>
                Click a country
              </div>
            </div>
          )}

          {/* Legend */}
          <div className={`p-2.5 rounded-lg border ${
            isDark 
              ? "bg-gray-800/50 border-gray-700" 
              : "bg-white border-gray-200"
          }`}>
            <div className="space-y-1.5">
              <div className="flex items-center gap-2">
                <div className={`w-2.5 h-2.5 rounded-full ${isDark ? "bg-cyan-500" : "bg-sky-500"}`}></div>
                <span className={`text-[11px] ${isDark ? "text-gray-300" : "text-gray-700"}`}>
                  Selected
                </span>
              </div>
              <div className="flex items-center gap-2">
                <div className={`w-2.5 h-2.5 rounded-full ${isDark ? "bg-blue-500" : "bg-blue-400"}`}></div>
                <span className={`text-[11px] ${isDark ? "text-gray-300" : "text-gray-700"}`}>
                  Available
                </span>
              </div>
            </div>
          </div>

        </div>
      </div>
    </div>
  );
}
