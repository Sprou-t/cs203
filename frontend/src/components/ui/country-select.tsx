"use client";

import { useEffect } from "react";
import { useTheme } from "next-themes";
import { useCountriesQuery } from "@/lib/api-hooks";

interface Country {
	value: string;
	label: string;
}

interface CountrySelectProps {
	value: string;
	onChange: (value: string) => void;
	placeholder?: string;
	disabled?: boolean;
	error?: string;
	label?: string;
	className?: string;
	showAllOption?: boolean;
	allOptionLabel?: string;
	countries?: "all" | "import-only" | "preseed"; // For future extensibility
	excludeValues?: string[];
}

const FALLBACK_COUNTRIES: Country[] = [
	{ value: "AFG", label: "AFG - Afghanistan" },
	{ value: "BRA", label: "BRA - Brazil" },
	{ value: "CAN", label: "CAN - Canada" },
	{ value: "CHN", label: "CHN - China" },
	{ value: "DEU", label: "DEU - Germany" },
	{ value: "USA", label: "USA - United States" },
];

const IMPORT_ONLY_COUNTRIES: Country[] = [
	{ value: "USA", label: "USA - United States of America (the)" },
	{ value: "CHN", label: "CHN - China" },
	{ value: "DEU", label: "DEU - Germany" },
	{ value: "FRA", label: "FRA - France" },
	{ value: "JPN", label: "JPN - Japan" },
	{ value: "SGP", label: "SGP - Singapore" },
	{ value: "BRA", label: "BRA - Brazil" },
	{ value: "CAN", label: "CAN - Canada" },
];

const PRESEED_COUNTRIES: Country[] = [
	{ value: "AFG", label: "AFG - Afghanistan" },
	{ value: "AUS", label: "AUS - Australia" },
	{ value: "BRA", label: "BRA - Brazil" },
	{ value: "CAN", label: "CAN - Canada" },
	{ value: "CHN", label: "CHN - China" },
	{ value: "DEU", label: "DEU - Germany" },
	{ value: "FRA", label: "FRA - France" },
	{ value: "GBR", label: "GBR - United Kingdom" },
	{ value: "IND", label: "IND - India" },
	{ value: "JPN", label: "JPN - Japan" },
	{ value: "KOR", label: "KOR - South Korea" },
	{ value: "MEX", label: "MEX - Mexico" },
	{ value: "SGP", label: "SGP - Singapore" },
	{ value: "USA", label: "USA - United States of America (the)" },
];

export function CountrySelect({
	value,
	onChange,
	placeholder = "Select country...",
	disabled = false,
	error,
	label,
	className = "",
	showAllOption = false,
	allOptionLabel = "All Countries",
	countries = "all",
	excludeValues,
}: CountrySelectProps) {
	const { resolvedTheme } = useTheme();
	const isDark = resolvedTheme === "dark";

	const countriesQuery = useCountriesQuery();

	useEffect(() => {
		if (excludeValues && excludeValues.includes(value)) {
			onChange("");
		}
	}, [excludeValues, value, onChange]);

	// Determine which countries to show
	const baseCountries =
		countries === "import-only"
			? IMPORT_ONLY_COUNTRIES
			: countries === "preseed"
				? PRESEED_COUNTRIES
				: (countriesQuery.data?.map((country) => ({
						value: country.iso3,
						label: `${country.iso3} - ${country.name}`,
					})) ?? FALLBACK_COUNTRIES);

	const availableCountries = excludeValues
		? baseCountries.filter((country) => !excludeValues.includes(country.value))
		: baseCountries;

	// If the current value is not present in the available list (for example
	// when editing an entity whose country is outside the current options set),
	// make sure the dropdown still shows that value by prepending it to the
	// list. Prefer the full country data from the query when available.
	const finalCountries = (() => {
		if (!value) return availableCountries;

		const exists = availableCountries.some((c) => c.value === value);
		if (exists) return availableCountries;

		// Try to find the country in the fetched list
		const fetched = countriesQuery.data?.find((c) => c.iso3 === value);
		if (fetched) {
			const option = { value: fetched.iso3, label: `${fetched.iso3} - ${fetched.name}` };
			return [option, ...availableCountries];
		}

		// Fallback: add a simple option using the ISO3 value so the select can
		// display the currently selected country even if full data isn't loaded.
		const fallback = { value, label: `${value} - ${value}` };
		return [fallback, ...availableCountries];
	})();

	const isLoadingCountries = countriesQuery.isLoading && countries === "all";

	useEffect(() => {
		if (countriesQuery.isError && countries === "all") {
			console.error("Failed to fetch countries:", countriesQuery.error);
		}
	}, [countriesQuery.isError, countriesQuery.error, countries]);

	const selectClasses = `w-full p-3 pr-10 rounded-lg border text-sm transition-all duration-300 outline-none box-border appearance-none focus:border-cyan-500 ${
		isDark
			? "bg-gray-800 border-gray-600 text-white"
			: "bg-white border-gray-300 text-gray-900"
	} ${error ? "border-red-500" : ""} ${
		disabled ? "opacity-50 cursor-not-allowed" : ""
	} ${className}`;

	const labelClasses = `block text-sm font-medium mb-2 ${
		isDark ? "text-gray-200" : "text-gray-700"
	}`;

	const errorClasses = "text-red-500 text-xs mt-1";

	return (
		<div>
			{label && (
				<label className={labelClasses}>
					{label}
					{disabled && (
						<span className="text-xs font-normal ml-2 text-amber-500">
							- Select other fields first
						</span>
					)}
				</label>
			)}

			<div className="relative">
				<select
					value={value}
					onChange={(e) => onChange(e.target.value)}
					disabled={disabled || isLoadingCountries}
					className={selectClasses}
				>
					<option value="">
						{isLoadingCountries ? "Loading countries..." : placeholder}
					</option>

					{showAllOption && <option value="">{allOptionLabel}</option>}

					{finalCountries.map((country) => (
						<option key={country.value} value={country.value}>
							{country.label}
						</option>
					))}
				</select>

				{/* Loading indicator */}
				{isLoadingCountries && (
					<div className="absolute right-10 top-1/2 transform -translate-y-1/2">
						<div className="w-4 h-4 border-2 border-current border-t-transparent rounded-full animate-spin opacity-50" />
					</div>
				)}

				{/* Custom dropdown arrow */}
				<div
					className={`absolute right-3 top-1/2 transform -translate-y-1/2 pointer-events-none ${
						isDark ? "text-gray-400" : "text-gray-500"
					}`}
				>
					<svg
						className="w-4 h-4"
						fill="none"
						stroke="currentColor"
						viewBox="0 0 24 24"
					>
						<path
							strokeLinecap="round"
							strokeLinejoin="round"
							strokeWidth={2}
							d="M19 9l-7 7-7-7"
						/>
					</svg>
				</div>
			</div>

			{error && <p className={errorClasses}>{error}</p>}
		</div>
	);
}
