"use client";

import { ReactNode } from "react";

import {
	Accordion,
	AccordionContent,
	AccordionItem,
	AccordionTrigger,
} from "@/components/ui/accordion";
import { cn } from "@/lib/utils";

export interface CostBreakdownItem {
	id: string;
	title: string;
	amountLabel: string;
	icon?: ReactNode;
	subtitle?: string;
	formula: ReactNode;
	rateSource: ReactNode;
	reference?: ReactNode;
	dataPoints?: Array<{ label: string; value: ReactNode }>;
	footnote?: ReactNode;
}

interface CostBreakdownProps {
	items: CostBreakdownItem[];
	openValues: string[];
	onOpenChange: (value: string[]) => void;
}

export function CostBreakdown({
	items,
	openValues,
	onOpenChange,
}: CostBreakdownProps) {
	if (!items || items.length === 0) {
		return null;
	}

	return (
		<div className="rounded-2xl border border-border bg-background/95 shadow-sm backdrop-blur">
			<div className="border-b border-border/60 px-6 py-4">
				<h4 className="text-lg font-semibold">Cost Breakdown</h4>
				<p className="text-sm text-muted-foreground">
					Expand a component to review the calculation formula, data inputs, and
					source references.
				</p>
			</div>
			<Accordion
				type="multiple"
				value={openValues}
				onValueChange={(value) => onOpenChange(value as string[])}
				className="divide-y divide-border/60"
			>
				{items.map((item) => (
					<AccordionItem
						key={item.id}
						value={item.id}
						className="border-b-0 px-4"
					>
						<AccordionTrigger className="py-4">
							<div className="flex w-full items-center justify-between gap-4">
								<div className="flex items-center gap-3">
									{item.icon ? (
										<span
											className={cn(
												"flex size-10 items-center justify-center rounded-full bg-primary/10 text-primary",
												openValues.includes(item.id)
													? "bg-primary/20 text-primary"
													: undefined,
											)}
										>
											{item.icon}
										</span>
									) : null}
									<div className="text-left">
										<div className="text-sm font-semibold text-foreground">
											{item.title}
										</div>
										{item.subtitle ? (
											<div className="text-xs text-muted-foreground">
												{item.subtitle}
											</div>
										) : null}
									</div>
								</div>
								<div className="text-sm font-semibold text-foreground sm:text-base">
									{item.amountLabel}
								</div>
							</div>
						</AccordionTrigger>
						<AccordionContent>
							<div className="space-y-4 px-2 pb-4 text-sm leading-6 text-muted-foreground">
								<section>
									<div className="text-xs font-semibold uppercase tracking-wide text-muted-foreground/80">
										Formula
									</div>
									<div className="mt-1 text-foreground">{item.formula}</div>
								</section>
								<section>
									<div className="text-xs font-semibold uppercase tracking-wide text-muted-foreground/80">
										Rate Source
									</div>
									<div className="mt-1 text-foreground">{item.rateSource}</div>
								</section>
								{item.reference ? (
									<section>
										<div className="text-xs font-semibold uppercase tracking-wide text-muted-foreground/80">
											Reference
										</div>
										<div className="mt-1 text-foreground">{item.reference}</div>
									</section>
								) : null}
								{item.dataPoints && item.dataPoints.length > 0 ? (
									<section>
										<div className="text-xs font-semibold uppercase tracking-wide text-muted-foreground/80">
											Inputs
										</div>
										<dl className="mt-2 grid gap-2 sm:grid-cols-2">
											{item.dataPoints.map((point) => (
												<div
													key={point.label}
													className="rounded-md border border-border/60 bg-muted/30 px-3 py-2"
												>
													<dt className="text-xs font-medium uppercase tracking-wide text-muted-foreground">
														{point.label}
													</dt>
													<dd className="text-sm font-medium text-foreground">
														{point.value}
													</dd>
												</div>
											))}
										</dl>
									</section>
								) : null}
								{item.footnote ? (
									<p className="text-xs italic text-muted-foreground/80">
										{item.footnote}
									</p>
								) : null}
							</div>
						</AccordionContent>
					</AccordionItem>
				))}
			</Accordion>
		</div>
	);
}
