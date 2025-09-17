"use client";

import { useState, useEffect, useRef } from "react";
import { useTheme } from "next-themes";
import { useDebounce } from "@uidotdev/usehooks";
import { Search, X } from "lucide-react";
import { api, type HtsSuggestion } from "@/lib/api-client";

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
    const [mounted, setMounted] = useState(false);
    const [isOpen, setIsOpen] = useState(false);
    const [suggestions, setSuggestions] = useState<HtsSuggestion[]>([]);
    const [loading, setLoading] = useState(false);
    const [searchTerm, setSearchTerm] = useState(value);

    const dropdownRef = useRef<HTMLDivElement>(null);
    const inputRef = useRef<HTMLInputElement>(null);

    // Debounce the product name to prevent excessive API calls
    const debouncedProductName = useDebounce(productName, 300);

    useEffect(() => {
        setMounted(true);
    }, []);

    useEffect(() => {
        setSearchTerm(value);
    }, [value]);

    const isDark = mounted ? resolvedTheme === "dark" : true;

    // Single useEffect to handle debounced API calls with cancellation
    useEffect(() => {
        const controller = new AbortController();

        const searchWithCancellation = async () => {
            if (
                !debouncedProductName ||
                !destinationCountry ||
                debouncedProductName.trim().length < 3
            ) {
                setSuggestions([]);
                return;
            }

            try {
                setLoading(true);
                const response = await api.suggestHtsCodes({
                    productName: debouncedProductName,
                    productDescription: productDescription || "",
                    destinationCountry,
                    limit: 8,
                });

                // Only update state if the request wasn't cancelled
                if (!controller.signal.aborted) {
                    setSuggestions(response.suggestions || []);
                    if ((response.suggestions?.length || 0) > 0) {
                        setIsOpen(true);
                    }
                }
            } catch (error) {
                if (!controller.signal.aborted) {
                    console.error("Failed to fetch HTS suggestions:", error);
                    setSuggestions([]);
                }
            } finally {
                if (!controller.signal.aborted) {
                    setLoading(false);
                }
            }
        };

        searchWithCancellation();

        // Cleanup function to cancel the request
        return () => {
            controller.abort();
        };
    }, [debouncedProductName, destinationCountry, productDescription]);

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
    const inputClasses = `w-full px-3 pr-20 py-3 text-sm rounded-lg border transition-all duration-300 outline-none focus:border-cyan-500 ${error
            ? "border-red-500"
            : isDark
                ? "bg-gray-800 border-gray-600 text-white"
                : "bg-white border-gray-300 text-gray-900"
        }`;

    const dropdownClasses = `absolute top-full left-0 right-0 z-50 max-h-80 overflow-y-auto rounded-lg border shadow-lg ${isDark ? "bg-gray-800 border-gray-600" : "bg-white border-gray-300"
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

                <div className="absolute flex items-center gap-1 transform -translate-y-1/2 right-3 top-1/2">
                    {loading && (
                        <div className="w-4 h-4 border-2 border-current rounded-full border-t-transparent animate-spin" />
                    )}

                    {searchTerm && (
                        <button
                            type="button"
                            onClick={clearInput}
                            className={`p-1 flex items-center justify-center cursor-pointer border-none bg-transparent ${isDark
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
                                debouncedProductName &&
                                destinationCountry &&
                                debouncedProductName.trim().length >= 3 &&
                                suggestions.length > 0
                            ) {
                                setIsOpen(true);
                            }
                        }}
                        disabled={
                            !debouncedProductName ||
                            !destinationCountry ||
                            loading ||
                            debouncedProductName.trim().length < 3
                        }
                        className={`p-1 flex items-center border-none bg-transparent transition-opacity ${!debouncedProductName ||
                                !destinationCountry ||
                                loading ||
                                debouncedProductName.trim().length < 3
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
                            className={`p-3 cursor-pointer transition-colors duration-200 border-b last:border-b-0 hover:bg-opacity-80 ${isDark
                                    ? "border-gray-600 hover:bg-gray-700"
                                    : "border-gray-200 hover:bg-gray-100"
                                }`}
                        >
                            <div className="flex items-start justify-between gap-2">
                                <div className="flex-1 min-w-0">
                                    <div
                                        className={`font-mono text-sm font-medium ${isDark ? "text-cyan-400" : "text-cyan-600"
                                            }`}
                                    >
                                        {suggestion.htsCode}
                                    </div>
                                    <div
                                        className={`text-sm mt-1 leading-relaxed ${isDark ? "text-gray-300" : "text-gray-700"
                                            }`}
                                    >
                                        {suggestion.description}
                                    </div>
                                </div>
                                <div
                                    className={`text-xs px-2 py-1 rounded-full flex-shrink-0 ${isDark
                                            ? "bg-gray-700 text-gray-300"
                                            : "bg-gray-100 text-gray-600"
                                        }`}
                                >
                                    {suggestion.matchScore}pts
                                </div>
                            </div>
                        </div>
                    ))}

                    {/* Show suggestion to manually enter HTS if results are available */}
                    <div
                        className={`p-3 text-center border-t ${isDark
                                ? "border-gray-600 bg-gray-750"
                                : "border-gray-200 bg-gray-50"
                            }`}
                    >
                        <div
                            className={`text-xs ${isDark ? "text-gray-400" : "text-gray-500"
                                }`}
                        >
                            💡 Don't see your product? Type the HTS code directly or refine
                            your product description
                        </div>
                    </div>
                </div>
            )}

            {isOpen && suggestions.length === 0 && !loading && productName && (
                <div className={dropdownClasses}>
                    <div
                        className={`p-4 text-center ${isDark ? "text-gray-400" : "text-gray-500"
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
