"use client";

import { useEffect, useRef, useState } from "react";
import { useTheme } from "next-themes";
import Globe from "react-globe.gl";
import { MousePointer2, ZoomIn, RotateCw, ArrowRight } from "lucide-react";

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
  exportCountry?: string;
  onExportCountrySelect?: (countryCode: string) => void;
}

export function InteractiveGlobe({
  onCountrySelect,
  selectedCountry,
  availableCountries,
  mode = "import",
  exportCountry,
  onExportCountrySelect,
}: InteractiveGlobeProps) {
  const { resolvedTheme } = useTheme();
  const [mounted, setMounted] = useState(false);
  const globeEl = useRef<any>();
  const [countries, setCountries] = useState<any>({ features: [] });
  const [hoverD, setHoverD] = useState<any>(null);
  const [selectionMode, setSelectionMode] = useState<"import" | "export">("import");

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
    if (!isAvailable) return;

    if (!selectedCountry) {
      onCountrySelect(countryCode);
      setSelectionMode("export");
    } else if (!exportCountry && onExportCountrySelect) {
      if (countryCode !== selectedCountry) {
        onExportCountrySelect(countryCode);
        setSelectionMode("import");
      }
    } else {
      if (selectionMode === "import") {
        if (countryCode !== exportCountry) {
          onCountrySelect(countryCode);
          setSelectionMode("export");
        }
      } else {
        if (countryCode !== selectedCountry && onExportCountrySelect) {
          onExportCountrySelect(countryCode);
          setSelectionMode("import");
        }
      }
    }
  };

  const arcsData = selectedCountry && exportCountry
    ? [{
        startLat: availableCountries.find((c) => c.value === exportCountry)?.lat || 0,
        startLng: availableCountries.find((c) => c.value === exportCountry)?.lng || 0,
        endLat: availableCountries.find((c) => c.value === selectedCountry)?.lat || 0,
        endLng: availableCountries.find((c) => c.value === selectedCountry)?.lng || 0,
      }]
    : [];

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
        
        <div className="flex-1">
          <div className="flex flex-col items-start space-y-2 text-left mb-4">
            <div className="flex flex-wrap justify-start gap-3 text-sm text-gray-600 dark:text-gray-400">
              <div className="flex items-center gap-1.5">
                <MousePointer2 className="w-4 h-4 text-cyan-500" />
                <span>Click to select</span>
              </div>
              <div className="flex items-center gap-1.5">
                <RotateCw className="w-4 h-4 text-cyan-500" />
                <span>Drag to rotate</span>
              </div>
              <div className="flex items-center gap-1.5">
                <ZoomIn className="w-4 h-4 text-cyan-500" />
                <span>Scroll to zoom</span>
              </div>
            </div>
          </div>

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
            polygonAltitude={(d: any) => {
              const countryCode = getCountryCode(d.properties);
              if (countryCode === selectedCountry || countryCode === exportCountry) {
                return 0.04;
              }
              return 0.012;
            }}
            polygonCapColor={(d: any) => {
              const countryCode = getCountryCode(d.properties);
              if (countryCode === selectedCountry) {
                return isDark ? "rgba(6, 182, 212, 1)" : "rgba(14, 165, 233, 1)";
              }
              if (countryCode === exportCountry) {
                return isDark ? "rgba(16, 185, 129, 1)" : "rgba(34, 197, 94, 1)";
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
              if (!country) return "";
              
              const isImport = countryCode === selectedCountry;
              const isExport = countryCode === exportCountry;
              const role = isImport ? "Import (To)" : isExport ? "Export (From)" : "";
              
              return `
                <div style="
                  padding: 8px 12px;
                  border-radius: 8px;
                  backdrop-filter: blur(10px);
                  background: ${isDark ? 'rgba(17, 24, 39, 0.95)' : 'rgba(255, 255, 255, 0.95)'};
                  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.3);
                  border: 2px solid ${isImport ? (isDark ? '#06b6d4' : '#0ea5e9') : isExport ? (isDark ? '#10b981' : '#22c55e') : (isDark ? '#06b6d4' : '#0ea5e9')};
                ">
                  <div style="
                    font-weight: 700;
                    font-size: 13px;
                    color: ${isImport ? (isDark ? '#22d3ee' : '#0284c7') : isExport ? (isDark ? '#34d399' : '#16a34a') : (isDark ? '#22d3ee' : '#0284c7')};
                  ">
                    ${country.label}
                  </div>
                  ${role ? `<div style="font-size: 11px; color: ${isDark ? '#9ca3af' : '#6b7280'}; margin-top: 4px;">${role}</div>` : ''}
                </div>
              `;
            }}
            onPolygonHover={setHoverD}
            onPolygonClick={handlePolygonClick}
            polygonsTransitionDuration={300}
            atmosphereColor={isDark ? "#06b6d4" : "#0ea5e9"}
            atmosphereAltitude={0.25}
            enablePointerInteraction={true}
            rendererConfig={{ alpha: true }}
            
            arcsData={arcsData}
            arcLabel={() => ''}
            arcColor={() => 'rgba(255, 255, 255, 0.8)'}
            arcStroke={1}
            arcDashLength={0.05}
            arcDashGap={0.05}
            arcDashAnimateTime={3000}
            arcCircularResolution={64}
            arcAltitude={0.35}
            arcAltitudeAutoScale={0.5}
            
            ringsData={selectedCountry && exportCountry ? [
              {
                lat: availableCountries.find((c) => c.value === exportCountry)?.lat || 0,
                lng: availableCountries.find((c) => c.value === exportCountry)?.lng || 0,
                maxR: 4,
                propagationSpeed: 3,
                repeatPeriod: 800,
              },
              {
                lat: availableCountries.find((c) => c.value === selectedCountry)?.lat || 0,
                lng: availableCountries.find((c) => c.value === selectedCountry)?.lng || 0,
                maxR: 4,
                propagationSpeed: 3,
                repeatPeriod: 800,
              },
            ] : []}
            ringColor={() => (t: number) => `rgba(6, 182, 212, ${1 - t})`}
            ringMaxRadius={4}
            ringPropagationSpeed={3}
            ringRepeatPeriod={800}
          />
        </div>

        <div className="flex flex-col gap-2.5 w-full lg:w-56">
          
          {selectedCountry ? (
            <div className={`p-3 rounded-lg border ${
              isDark 
                ? "bg-cyan-950/40 border-cyan-500/60" 
                : "bg-sky-50 border-sky-500/60"
            }`}>
              <div className={`text-[10px] font-semibold uppercase tracking-wider mb-1 ${
                isDark ? "text-cyan-400" : "text-sky-600"
              }`}>
                Import (To)
              </div>
              <div className={`text-base font-bold ${isDark ? "text-cyan-300" : "text-sky-700"}`}>
                {availableCountries.find((c) => c.value === selectedCountry)?.label || selectedCountry}
              </div>
            </div>
          ) : (
            <div className={`p-3 rounded-lg border border-dashed ${
              isDark 
                ? "bg-gray-800/30 border-cyan-700" 
                : "bg-gray-50 border-cyan-300"
            }`}>
              <div className={`text-xs ${isDark ? "text-cyan-400" : "text-cyan-600"}`}>
                1️⃣ Click import country
              </div>
            </div>
          )}

          {exportCountry ? (
            <div className={`p-3 rounded-lg border ${
              isDark 
                ? "bg-emerald-950/40 border-emerald-500/60" 
                : "bg-emerald-50 border-emerald-500/60"
            }`}>
              <div className={`text-[10px] font-semibold uppercase tracking-wider mb-1 ${
                isDark ? "text-emerald-400" : "text-emerald-600"
              }`}>
                Export (From)
              </div>
              <div className={`text-base font-bold ${isDark ? "text-emerald-300" : "text-emerald-700"}`}>
                {availableCountries.find((c) => c.value === exportCountry)?.label || exportCountry}
              </div>
            </div>
          ) : selectedCountry ? (
            <div className={`p-3 rounded-lg border border-dashed ${
              isDark 
                ? "bg-gray-800/30 border-emerald-700" 
                : "bg-gray-50 border-emerald-300"
            }`}>
              <div className={`text-xs ${isDark ? "text-emerald-400" : "text-emerald-600"}`}>
                2️⃣ Click export country
              </div>
            </div>
          ) : (
            <div className={`p-3 rounded-lg border border-dashed ${
              isDark 
                ? "bg-gray-800/30 border-gray-700" 
                : "bg-gray-50 border-gray-300"
            }`}>
              <div className={`text-xs ${isDark ? "text-gray-500" : "text-gray-400"}`}>
                Export country
              </div>
            </div>
          )}


          <div className={`p-2.5 rounded-lg border ${
            isDark 
              ? "bg-gray-800/50 border-gray-700" 
              : "bg-white border-gray-200"
          }`}>
            <div className="space-y-1.5">
              <div className="flex items-center gap-2">
                <div className={`w-2.5 h-2.5 rounded-full ${isDark ? "bg-cyan-500" : "bg-sky-500"}`}></div>
                <span className={`text-[11px] ${isDark ? "text-gray-300" : "text-gray-700"}`}>
                  Import (To)
                </span>
              </div>
              <div className="flex items-center gap-2">
                <div className={`w-2.5 h-2.5 rounded-full ${isDark ? "bg-emerald-500" : "bg-emerald-500"}`}></div>
                <span className={`text-[11px] ${isDark ? "text-gray-300" : "text-gray-700"}`}>
                  Export (From)
                </span>
              </div>
            </div>
          </div>

        </div>
      </div>
    </div>
  );
}
