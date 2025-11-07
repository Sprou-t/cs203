"use client";

import { useEffect, useState } from "react";
import {
	Controller,
	useFieldArray,
	useForm,
	type FieldError,
	type FieldErrorsImpl,
} from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { Globe, Loader2, Plane, Plus, Ship, Trash2, Truck } from "lucide-react";

import { CountrySelect } from "@/components/ui/country-select";
import type { ShippingInfoForm } from "@/features/tariff-calculator/schema/calculator-schema";
import {
	createScenarioId,
	type ScenarioFormValue,
	type ScenarioPlannerSubmission,
	type SharedShippingData,
} from "./scenario-types";

const DEFAULT_SHARED_VALUES: SharedShippingData = {
	volumeCubicMeters: "",
	weightKg: "",
	isHazardous: "no",
	isRefrigerated: "no",
	isFragile: "no",
};

const sharedSchema = z.object({
	volumeCubicMeters: z
		.string()
		.min(1, "Volume is required")
		.regex(
			/^\s*-?(\d{1,3}(,\d{3})*|\d+)(\.\d+)?\s*$/,
			"Enter a valid number (e.g., 10 or 1,000.25)",
		),
	weightKg: z
		.string()
		.min(1, "Weight is required")
		.regex(
			/^\s*-?(\d{1,3}(,\d{3})*|\d+)(\.\d+)?\s*$/,
			"Enter a valid number (e.g., 10 or 1,000.25)",
		),
	isHazardous: z.enum(["yes", "no"]),
	isRefrigerated: z.enum(["yes", "no"]),
	isFragile: z.enum(["yes", "no"]),
});

const scenarioSchema = z.object({
	scenarioId: z.string().min(1),
	name: z
		.string()
		.min(1, "Scenario name is required")
		.max(60, "Name is too long"),
	exportCountry: z
		.string()
		.min(1, "Select an export country")
		.max(3, "Use ISO3 country code")
		.transform((val) => val.toUpperCase()),
	shippingMethod: z.enum(["air", "sea", "land"]),
});

const formSchema = z.object({
	shared: sharedSchema,
	scenarios: z
		.array(scenarioSchema)
		.min(1, "Add at least one scenario to compare"),
});

type ScenarioPlannerFormValues = z.infer<typeof formSchema>;

interface ScenarioPlannerProps {
	isDark: boolean;
	defaultSharedData?: SharedShippingData | null;
	defaultScenarios: ScenarioFormValue[];
	defaultExportCountry?: string;
	submitting?: boolean;
	onSubmit: (submission: ScenarioPlannerSubmission) => void | Promise<void>;
	formId?: string;
	onDiscover?: (submission: ScenarioPlannerSubmission) => void | Promise<void>;
	discovering?: boolean;
}

const shippingMethods: Array<{
	value: ShippingInfoForm["shippingMethod"];
	label: string;
	description: string;
	icon: typeof Truck;
}> = [
	{
		value: "sea",
		label: "Sea Freight",
		description: "Economical for large shipments",
		icon: Ship,
	},
	{
		value: "air",
		label: "Air Freight",
		description: "Fast delivery option",
		icon: Plane,
	},
	{
		value: "land",
		label: "Land Transport",
		description: "Ideal for regional moves",
		icon: Truck,
	},
];

const buildLabelClasses = (isDark: boolean) =>
	`block text-sm font-medium mb-2 ${
		isDark ? "text-gray-200" : "text-gray-700"
	}`;

const buildErrorClasses = "text-red-500 text-xs mt-1";

const DISCOVERY_PROGRESS_MESSAGES = [
	"Reviewing cargo profile and special handling needs...",
	"Scanning carrier schedules for compatible departures...",
	"Comparing transit times with current port congestion data...",
	"Estimating duties, fees, and buffer costs across routes...",
	"Checking reliability scores before locking in a recommendation...",
];

const PROGRESS_INTERVAL_MS = 3200;

export function ScenarioPlanner({
	isDark,
	defaultSharedData,
	defaultScenarios,
	defaultExportCountry,
	submitting = false,
	onSubmit,
	formId,
	onDiscover,
	discovering = false,
}: ScenarioPlannerProps) {
	const {
		control,
		register,
		handleSubmit,
		formState: { errors },
		reset,
		getValues,
		watch,
	} = useForm<ScenarioPlannerFormValues>({
		resolver: zodResolver(formSchema),
		defaultValues: {
			shared: defaultSharedData ?? DEFAULT_SHARED_VALUES,
			scenarios:
				defaultScenarios.length > 0
					? defaultScenarios
					: [
							{
								scenarioId: createScenarioId(),
								name: "Scenario 1",
								exportCountry: defaultExportCountry ?? "",
								shippingMethod: "sea",
							},
						],
		},
	});

	const [progressIndex, setProgressIndex] = useState(0);

	useEffect(() => {
		if (!discovering) {
			setProgressIndex(0);
			return;
		}

		setProgressIndex(0);
		const intervalId = window.setInterval(() => {
			setProgressIndex((prev) =>
				(prev + 1) % DISCOVERY_PROGRESS_MESSAGES.length,
			);
		}, PROGRESS_INTERVAL_MS);

		return () => {
			window.clearInterval(intervalId);
		};
	}, [discovering]);

	const progressMessage = DISCOVERY_PROGRESS_MESSAGES[progressIndex];
	const progressBarWidth = Math.round(
		((progressIndex + 1) / DISCOVERY_PROGRESS_MESSAGES.length) * 100,
	);

	const watchedScenarios = watch("scenarios");

	const { fields, append, remove } = useFieldArray({
		control,
		name: "scenarios",
	});

	useEffect(() => {
		const nextShared = defaultSharedData ?? DEFAULT_SHARED_VALUES;
		const nextScenarios =
			defaultScenarios.length > 0
				? defaultScenarios
				: [
						{
							scenarioId: createScenarioId(),
							name: "Scenario 1",
							exportCountry: defaultExportCountry ?? "",
							shippingMethod: "sea",
						},
					];
		reset({
			shared: nextShared,
			scenarios: nextScenarios,
		});
	}, [defaultSharedData, defaultScenarios, defaultExportCountry, reset]);

	const selectClasses = `w-full px-3 py-3 pr-10 text-sm rounded-lg border transition-all duration-300 outline-none appearance-none focus:border-cyan-500 ${
		isDark
			? "bg-gray-800 border-gray-600 text-white"
			: "bg-white border-gray-300 text-gray-900"
	}`;

	const cardClasses = `rounded-xl border transition-all duration-200 ${
		isDark ? "bg-gray-800/70 border-gray-700" : "bg-white border-gray-200"
	}`;

	const handleAddScenario = () => {
		const current = getValues("scenarios");
		const fallbackCountry =
			current[current.length - 1]?.exportCountry || defaultExportCountry || "";
		const fallbackMethod = current[current.length - 1]?.shippingMethod || "sea";

		append({
			scenarioId: createScenarioId(),
			name: `Scenario ${current.length + 1}`,
			exportCountry: fallbackCountry,
			shippingMethod: fallbackMethod,
		});
	};

	const handleRemoveScenario = (index: number) => {
		if (fields.length <= 1) return;
		remove(index);
	};

	const buildSubmission = (values: ScenarioPlannerFormValues): ScenarioPlannerSubmission => ({
		shared: values.shared,
		scenarios: values.scenarios.map((scenario, index) => ({
			...scenario,
			name:
				scenario.name.trim().length > 0
					? scenario.name.trim()
					: `Scenario ${index + 1}`,
			exportCountry: scenario.exportCountry.trim().toUpperCase(),
		})),
	});

	const handleFormSubmit = (values: ScenarioPlannerFormValues) => {
		onSubmit(buildSubmission(values));
	};

	const handleDiscoverSubmit = () => {
		if (!onDiscover) return;
		const values = getValues();
		onDiscover(buildSubmission(values));
	};

	const sharedErrors = errors.shared as
		| FieldErrorsImpl<SharedShippingData>
		| undefined;

	return (
		<div
			className={`rounded-2xl border p-6 ${
				isDark ? "bg-gray-900/60 border-gray-700" : "bg-white border-gray-200"
			}`}
		>
			<div className="flex items-center justify-between gap-3 mb-6 flex-wrap">
				<div className="flex items-center gap-3">
					<div className="w-10 h-10 bg-cyan-500 rounded-lg flex items-center justify-center flex-shrink-0">
						<Globe className="w-5 h-5 text-white" />
					</div>
					<div>
						<h2
							className={`text-xl font-semibold m-0 ${
								isDark ? "text-white" : "text-gray-900"
							}`}
						>
							Logistics Scenarios
						</h2>
						<p
							className={`text-sm m-0 ${
								isDark ? "text-gray-400" : "text-gray-500"
							}`}
						>
							Keep shipment details fixed and explore route & method variations.
						</p>
					</div>
				</div>
				{onDiscover ? (
					<div className="flex w-full flex-col items-end gap-2 md:w-auto">
						<button
							type="button"
							onClick={handleDiscoverSubmit}
							disabled={discovering || submitting}
							className={`px-4 py-3 text-sm font-medium rounded-lg border transition-all duration-300 flex items-center gap-2 ${
								isDark
									? "bg-emerald-600 text-white border-emerald-500 hover:bg-emerald-500"
									: "bg-emerald-500 text-white border-emerald-400 hover:bg-emerald-600"
							} ${(discovering || submitting) ? "opacity-60 cursor-not-allowed" : ""}`}
						>
							{discovering ? (
								<>
									<Loader2 className="w-4 h-4 animate-spin" />
									Finding best route...
								</>
							) : (
								"Discover Cheapest Route"
							)}
						</button>
						{discovering ? (
							<div
								className={`w-full max-w-xs rounded-lg border p-3 text-left text-xs transition-opacity duration-300 ${
									isDark
										? "border-gray-700 bg-gray-800/80 text-gray-200"
										: "border-emerald-100 bg-emerald-50 text-gray-700"
								}`}
								aria-live="polite"
							>
								<p className="font-medium">{progressMessage}</p>
								<div
									className={`mt-2 h-1.5 w-full overflow-hidden rounded-full ${
										isDark ? "bg-gray-700" : "bg-emerald-100"
									}`}
								>
									<div
										className="h-full rounded-full bg-emerald-500 transition-all duration-700 ease-out"
										style={{ width: `${progressBarWidth}%` }}
									/>
								</div>
							</div>
						) : null}
					</div>
				) : null}
			</div>

			<form
				id={formId}
				onSubmit={handleSubmit(handleFormSubmit)}
				className="space-y-8"
			>
				<section>
					<h3
						className={`text-lg font-semibold mb-4 ${
							isDark ? "text-white" : "text-gray-900"
						}`}
					>
						Shared Shipment Details
					</h3>

					<div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-6">
						<div>
							<label className={buildLabelClasses(isDark)}>Weight (kg) *</label>
							<div className="relative">
								<input
									type="number"
									step="0.01"
									min="0"
									placeholder="Enter weight in kg"
									className={`${selectClasses} ${
										sharedErrors?.weightKg ? "border-red-500" : ""
									}`}
									{...register("shared.weightKg")}
								/>
								<div
									className={`absolute right-3 top-1/2 transform -translate-y-1/2 text-xs font-semibold px-2 py-1 rounded ${
										isDark
											? "text-gray-400 bg-gray-700"
											: "text-gray-500 bg-gray-100"
									}`}
								>
									kg
								</div>
							</div>
							{sharedErrors?.weightKg && (
								<p className={buildErrorClasses}>
									{sharedErrors?.weightKg?.message as string}
								</p>
							)}
						</div>

						<div>
							<label className={buildLabelClasses(isDark)}>Volume (m³) *</label>
							<div className="relative">
								<input
									type="number"
									step="0.01"
									min="0"
									placeholder="Enter volume in cubic meters"
									className={`${selectClasses} ${
										sharedErrors?.volumeCubicMeters ? "border-red-500" : ""
									}`}
									{...register("shared.volumeCubicMeters")}
								/>
								<div
									className={`absolute right-3 top-1/2 transform -translate-y-1/2 text-xs font-semibold px-2 py-1 rounded ${
										isDark
											? "text-gray-400 bg-gray-700"
											: "text-gray-500 bg-gray-100"
									}`}
								>
									m³
								</div>
							</div>
							{sharedErrors?.volumeCubicMeters && (
								<p className={buildErrorClasses}>
									{sharedErrors?.volumeCubicMeters?.message as string}
								</p>
							)}
						</div>
					</div>

					<div
						className={`p-5 rounded-lg ${
							isDark ? "bg-gray-800/70" : "bg-gray-50"
						}`}
					>
						<h4
							className={`text-base font-medium mb-3 ${
								isDark ? "text-white" : "text-gray-900"
							}`}
						>
							Special Handling Requirements
						</h4>

						<div className="grid grid-cols-1 md:grid-cols-3 gap-4">
							{(
								[
									{
										field: "isHazardous",
										label: "Is the shipment hazardous?",
									},
									{
										field: "isRefrigerated",
										label: "Requires refrigeration?",
									},
									{
										field: "isFragile",
										label: "Is the shipment fragile?",
									},
								] as const
							).map(({ field, label }) => (
								<div key={field}>
									<label
										className={`block text-sm mb-2 ${
											isDark ? "text-gray-300" : "text-gray-700"
										}`}
									>
										{label}
									</label>
									<div className="flex gap-4">
										<label
											className={`flex items-center gap-2 cursor-pointer ${
												isDark ? "text-gray-300" : "text-gray-700"
											}`}
										>
											<input
												type="radio"
												value="yes"
												className={`w-4 h-4 ${
													isDark ? "text-cyan-500" : "text-cyan-600"
												}`}
												{...register(`shared.${field}`)}
											/>
											<span>Yes</span>
										</label>
										<label
											className={`flex items-center gap-2 cursor-pointer ${
												isDark ? "text-gray-300" : "text-gray-700"
											}`}
										>
											<input
												type="radio"
												value="no"
												className={`w-4 h-4 ${
													isDark ? "text-cyan-500" : "text-cyan-600"
												}`}
												{...register(`shared.${field}`)}
											/>
											<span>No</span>
										</label>
									</div>
									{(sharedErrors?.[field] as FieldError | undefined)
										?.message && (
										<p className={buildErrorClasses}>
											{
												(sharedErrors?.[field] as FieldError | undefined)
													?.message
											}
										</p>
									)}
								</div>
							))}
						</div>
					</div>
				</section>

				<section>
					<div className="mb-4 flex flex-wrap items-center justify-between gap-3">
						<h3
							className={`text-lg font-semibold ${
								isDark ? "text-white" : "text-gray-900"
							}`}
						>
							{fields.length > 1 ? "Scenario Variations" : "Scenario Setup"}
						</h3>
		<button
			type="button"
			onClick={handleAddScenario}
			disabled={submitting || discovering}
			className={`px-4 py-3 text-sm font-medium rounded-lg border transition-all duration-300 flex items-center gap-2 ${
				isDark
					? "bg-gray-700 text-gray-100 border-gray-600 hover:bg-gray-600"
					: "bg-gray-100 text-gray-700 border-gray-300 hover:bg-gray-200"
			} ${(submitting || discovering) ? "opacity-60 cursor-not-allowed" : ""}`}
		>
			<Plus className="w-4 h-4" />
			Add Scenario
		</button>
					</div>

					<div className="space-y-4">
						{fields.map((field, index) => {
							const scenarioErrors = errors.scenarios?.[index];
							return (
								<div key={field.id} className={`${cardClasses} p-5`}>
									<div className="flex items-start justify-between gap-3 mb-4 flex-wrap">
										<div>
											<p
												className={`text-sm font-semibold m-0 ${
													isDark ? "text-white" : "text-gray-900"
												}`}
											>
												Scenario {index + 1}
											</p>
											<p
												className={`text-xs m-0 ${
													isDark ? "text-gray-400" : "text-gray-500"
												}`}
											>
												Define export country and shipping method override.
											</p>
										</div>

							{fields.length > 1 ? (
								<button
									type="button"
									onClick={() => handleRemoveScenario(index)}
									disabled={fields.length <= 1 || submitting || discovering}
									className={`flex items-center gap-2 text-xs font-medium px-3 py-2 rounded-lg border transition-all ${
										fields.length <= 1 || submitting || discovering
											? "opacity-50 cursor-not-allowed"
										: isDark
											? "border-gray-600 text-gray-300 hover:bg-gray-700"
											: "border-gray-300 text-gray-600 hover:bg-gray-100"
									}`}
								>
												<Trash2 className="w-3.5 h-3.5" />
												Remove
											</button>
										) : null}
									</div>

									<div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-4">
										<div>
											<label className={buildLabelClasses(isDark)}>
												Scenario name *
											</label>
											<input
												type="text"
												placeholder="e.g. China by sea"
												className={`${selectClasses} ${
													scenarioErrors?.name ? "border-red-500" : ""
												}`}
												{...register(`scenarios.${index}.name` as const)}
											/>
											{scenarioErrors?.name && (
												<p className={buildErrorClasses}>
													{scenarioErrors.name.message}
												</p>
											)}
										</div>

										<div>
											<Controller
												control={control}
												name={`scenarios.${index}.exportCountry`}
												render={({ field: controllerField }) => (
													<CountrySelect
														value={controllerField.value || ""}
														onChange={controllerField.onChange}
														label="Export country *"
														error={
															scenarioErrors?.exportCountry?.message as
																| string
																| undefined
														}
													/>
												)}
											/>
										</div>
									</div>

									<div>
										<label className={buildLabelClasses(isDark)}>
											Shipping method *
										</label>
										<div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
											{shippingMethods.map((method) => {
												const Icon = method.icon;
												const radioName =
													`scenarios.${index}.shippingMethod` as const;
												const selected =
													watchedScenarios?.[index]?.shippingMethod ===
													method.value;
												return (
													<label
														key={method.value}
														className={`flex items-start gap-3 p-4 rounded-lg border cursor-pointer transition-all ${
															selected
																? "border-cyan-500 bg-cyan-500/10"
																: isDark
																	? "border-gray-600 hover:bg-gray-700/60"
																	: "border-gray-200 hover:bg-gray-100"
														}`}
													>
														<input
															type="radio"
															value={method.value}
															className="hidden"
															{...register(radioName)}
														/>
														<div
															className={`w-8 h-8 rounded-lg flex items-center justify-center flex-shrink-0 ${
																selected
																	? "bg-cyan-500"
																	: isDark
																		? "bg-gray-700"
																		: "bg-gray-100"
															}`}
														>
															<Icon
																className={`w-4 h-4 ${
																	selected
																		? "text-white"
																		: isDark
																			? "text-gray-300"
																			: "text-gray-500"
																}`}
															/>
														</div>
														<div>
															<p
																className={`text-sm font-semibold mb-0.5 ${
																	isDark ? "text-white" : "text-gray-900"
																}`}
															>
																{method.label}
															</p>
															<p
																className={`text-xs m-0 ${
																	isDark ? "text-gray-400" : "text-gray-500"
																}`}
															>
																{method.description}
															</p>
														</div>
													</label>
												);
											})}
										</div>
										{scenarioErrors?.shippingMethod && (
											<p className={buildErrorClasses}>
												{scenarioErrors.shippingMethod.message}
											</p>
										)}
									</div>
								</div>
							);
						})}
					</div>
				</section>
			</form>
		</div>
	);
}
