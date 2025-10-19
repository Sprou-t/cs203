import { ArrowRight, CheckCircle } from "lucide-react";
import type { LucideIcon } from "lucide-react";

export type ProgressStep = {
	number: number;
	title: string;
	description: string;
	completed: boolean;
	icon: LucideIcon;
};

type ProgressStepsProps = {
	isDark: boolean;
	currentStep: number;
	steps: ProgressStep[];
};

export function ProgressSteps({ isDark, currentStep, steps }: ProgressStepsProps) {
	return (
		<div className="mb-8">
			<div className="flex items-center justify-center gap-4 flex-wrap">
				{steps.map((step, index) => (
					<div key={step.number} className="flex items-center gap-4">
						<div className="flex items-center gap-3">
							<div
								className={`w-12 h-12 rounded-full flex items-center justify-center text-sm font-semibold transition-all duration-300 ${
									step.completed
										? "bg-emerald-500 text-white"
										: currentStep === step.number
											? "bg-cyan-500 text-white"
											: isDark
												? "bg-gray-600 text-gray-400"
												: "bg-gray-200 text-gray-500"
								}`}
							>
								{step.completed ? (
									<CheckCircle className="w-6 h-6" />
								) : (
									<step.icon className="w-6 h-6" />
								)}
							</div>
							<div className="text-left">
								<div
									className={`text-sm font-semibold ${
										step.completed || currentStep === step.number
											? "text-cyan-500"
											: isDark
												? "text-gray-400"
												: "text-gray-500"
									}`}
								>
									{step.title}
								</div>
								<div className={`text-xs mt-0.5 ${isDark ? "text-gray-500" : "text-gray-400"}`}>
									{step.description}
								</div>
							</div>
						</div>
						{index < steps.length - 1 && (
							<ArrowRight
								className={`w-5 h-5 flex-shrink-0 ${isDark ? "text-gray-600" : "text-gray-300"}`}
							/>
						)}
					</div>
				))}
			</div>
		</div>
	);
}
