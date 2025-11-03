"use client";

import { useState, useEffect, useRef } from "react";
import { useTheme } from "next-themes";
import { useDebounce } from "@uidotdev/usehooks";
import { Search, X } from "lucide-react";
import { type HtsSuggestion } from "@/lib/api-client";
import { useHtsSuggestionsQuery } from "@/lib/api-hooks";

interface HtsAutocompleteProps {
	value: string;
	onChange: (value: string) => void;
	productName: string;
	productDescription?: string;
	destinationCountry: string;
	placeholder?: string;
	disabled?: boolean;
	error?: string;
}

export function HtsAutocomplete({
	value,
	onChange,
	productName,
	productDescription,
	destinationCountry,
	placeholder = "Enter HTS code or search...",
	disabled = false,
	error,
}: HtsAutocompleteProps) {
	const { resolvedTheme } = useTheme();
	const [isClient, setIsClient] = useState(false);
	const [isOpen, setIsOpen] = useState(false);
	const [searchTerm, setSearchTerm] = useState(value);

	const dropdownRef = useRef<HTMLDivElement>(null);
	const inputRef = useRef<HTMLInputElement>(null);

	// Debounce form context to prevent excessive API calls
	const debouncedProductName = useDebounce(productName, 300);
	const debouncedProductDescription = useDebounce(productDescription ?? "", 300);
	const combinedDescription = [
		debouncedProductName?.trim(),
		debouncedProductDescription?.trim(),
	]
		.filter(Boolean)
		.join(" ");
	const suggestionsEnabled = Boolean(
		combinedDescription &&
		destinationCountry &&
		combinedDescription.length >= 3
	);
	const suggestionsQuery = useHtsSuggestionsQuery(
		{
			productName: debouncedProductName?.trim() ?? "",
			productDescription: debouncedProductDescription?.trim() ?? "",
			destinationCountry,
			limit: 8,
		},
		{
			enabled: suggestionsEnabled,
			retry: 1,
		}
	);
	const suggestions = suggestionsQuery.data?.suggestions ?? [];
	const loading = suggestionsQuery.isFetching;

	useEffect(() => {
		setIsClient(true);
	}, []);

	useEffect(() => {
		setSearchTerm(value);
	}, [value]);

	const isDark = isClient ? resolvedTheme === "dark" : true;

	useEffect(() => {
		if (!suggestionsEnabled) {
			setIsOpen(false);
			return;
		}

		if (suggestions.length > 0) {
			setIsOpen(true);
		} else if (!loading) {
			setIsOpen(false);
		}
	}, [suggestionsEnabled, suggestions, loading]);

	useEffect(() => {
		if (suggestionsQuery.isError) {
			console.error("Failed to fetch HTS suggestions:", suggestionsQuery.error);
		}
	}, [suggestionsQuery.isError, suggestionsQuery.error]);

	// Close dropdown on outside click
	useEffect(() => {
		function handleClickOutside(event: MouseEvent) {
			if (
				dropdownRef.current &&
				!dropdownRef.current.contains(event.target as Node)
			) {
				setIsOpen(false);
			}
		}

		document.addEventListener("mousedown", handleClickOutside);
		return () => document.removeEventListener("mousedown", handleClickOutside);
	}, []);

	const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
		const newValue = e.target.value;
		setSearchTerm(newValue);
		onChange(newValue);

		if (newValue) {
			setIsOpen(true);
		}
	};

	const handleSuggestionSelect = (suggestion: HtsSuggestion) => {
		setSearchTerm(suggestion.htsCode);
		onChange(suggestion.htsCode);
		setIsOpen(false);
		inputRef.current?.blur();
	};

	const clearInput = () => {
		setSearchTerm("");
		onChange("");
		setIsOpen(false);
		inputRef.current?.focus();
	};

	// Tailwind classes
	const inputClasses = `w-full px-3 pr-20 py-3 text-sm rounded-lg border transition-all duration-300 outline-none focus:border-cyan-500 ${
		error
			? "border-red-500"
			: isDark
				? "bg-gray-800 border-gray-600 text-white"
				: "bg-white border-gray-300 text-gray-900"
	}`;

	const dropdownClasses = `absolute top-full left-0 right-0 z-50 max-h-80 overflow-y-auto rounded-lg border shadow-lg ${
		isDark ? "bg-gray-800 border-gray-600" : "bg-white border-gray-300"
	}`;

	return (
		<div ref={dropdownRef} className="relative w-full">
			<div className="relative">
				<input
					ref={inputRef}
					type="text"
					value={searchTerm}
					onChange={handleInputChange}
					onFocus={() => suggestions.length > 0 && setIsOpen(true)}
					placeholder={placeholder}
					disabled={disabled}
					className={inputClasses}
				/>

				<div className="absolute right-3 top-1/2 transform -translate-y-1/2 flex items-center gap-1">
					{loading && (
						<div className="w-4 h-4 border-2 border-current border-t-transparent rounded-full animate-spin" />
					)}

					{searchTerm && (
						<button
							type="button"
							onClick={clearInput}
							className={`p-1 flex items-center justify-center cursor-pointer border-none bg-transparent ${
								isDark
									? "text-gray-400 hover:text-gray-300"
									: "text-gray-500 hover:text-gray-700"
							}`}
						>
							<X className="w-3.5 h-3.5" />
						</button>
					)}

				<button
					type="button"
					onClick={() => {
						if (
							combinedDescription &&
							destinationCountry &&
							combinedDescription.length >= 3 &&
							suggestions.length > 0
						) {
							setIsOpen(true);
						}
					}}
					disabled={
						!combinedDescription ||
						!destinationCountry ||
						loading ||
						combinedDescription.length < 3
					}
					className={`p-1 flex items-center border-none bg-transparent transition-opacity ${
						!combinedDescription ||
						!destinationCountry ||
						loading ||
						combinedDescription.length < 3
							? "cursor-not-allowed opacity-50"
							: "cursor-pointer"
					} ${isDark ? "text-gray-400 hover:text-gray-300" : "text-gray-500 hover:text-gray-700"}`}
				>
					<Search className="w-3.5 h-3.5" />
				</button>
				</div>
			</div>

			{isOpen && suggestions.length > 0 && (
				<div className={dropdownClasses}>
			{suggestions.map((suggestion, index) => (
				<div
					key={`${suggestion.htsCode}-${index}`}
					onClick={() => handleSuggestionSelect(suggestion)}
					className={`p-3 cursor-pointer transition-colors duration-200 border-b last:border-b-0 hover:bg-opacity-80 ${
						isDark
							? "border-gray-600 hover:bg-gray-700"
							: "border-gray-200 hover:bg-gray-100"
					}`}
				>
					<div className="flex justify-between items-start gap-2">
						<div className="flex-1 min-w-0">
							<div
								className={`font-mono text-sm font-medium ${
									isDark ? "text-cyan-400" : "text-cyan-600"
								}`}
							>
								{suggestion.htsCode}
							</div>
							<div
								className={`text-sm mt-1 leading-relaxed ${
									isDark ? "text-gray-300" : "text-gray-700"
								}`}
							>
								{suggestion.description}
							</div>
						</div>
						<div
							className={`text-xs px-2 py-1 rounded-full flex-shrink-0 ${
								isDark
									? "bg-gray-700 text-gray-300"
									: "bg-gray-100 text-gray-600"
							}`}
						>
							{suggestion.confidenceLevel ?? "UNKNOWN"}
							{typeof suggestion.matchScore === "number" &&
								suggestion.matchScore > 0 && ` · ${suggestion.matchScore}%`}
						</div>
					</div>
					{suggestion.matchReason && (
						<div
							className={`text-xs mt-2 ${
								isDark ? "text-gray-400" : "text-gray-500"
							}`}
						>
							{suggestion.matchReason}
						</div>
					)}
				</div>
			))}

					{/* Show suggestion to manually enter HTS if results are available */}
					<div
						className={`p-3 text-center border-t ${
							isDark
								? "border-gray-600 bg-gray-750"
								: "border-gray-200 bg-gray-50"
						}`}
					>
						<div
							className={`text-xs ${
								isDark ? "text-gray-400" : "text-gray-500"
							}`}
						>
							💡 Don't see your product? Type the HTS code directly or refine
							your product description
						</div>
					</div>
				</div>
			)}

		{isOpen && suggestions.length === 0 && !loading && combinedDescription && (
				<div className={dropdownClasses}>
					<div
						className={`p-4 text-center ${
							isDark ? "text-gray-400" : "text-gray-500"
						}`}
					>
						<div className="text-sm">
							No HTS suggestions found. Try a more specific product description
							or enter the HTS code manually.
						</div>
					</div>
				</div>
			)}
		</div>
	);
}
