"use client";

import { AlertTriangle, CheckCircle, Info, Shield } from "lucide-react";
import { RiskAssessResponse } from "@/lib/api-client";
import { cn } from "@/lib/utils";

interface RiskAssessmentPanelProps {
  isDark: boolean;
  riskAssessment: RiskAssessResponse | undefined;
  showRecommendationsOnly?: boolean;
}

const getRiskClassColor = (riskClass: string) => {
  switch (riskClass?.toUpperCase()) {
    case "VERY_LOW":
      return {
        bg: "bg-emerald-500",
        text: "text-emerald-600",
        bgLight: "bg-emerald-100",
        bgDark: "bg-emerald-900/80",
      };
    case "LOW":
      return {
        bg: "bg-green-500",
        text: "text-green-600",
        bgLight: "bg-green-100",
        bgDark: "bg-green-900/80",
      };
    case "MEDIUM":
      return {
        bg: "bg-yellow-500",
        text: "text-yellow-600",
        bgLight: "bg-yellow-100",
        bgDark: "bg-yellow-900/80",
      };
    case "HIGH":
      return {
        bg: "bg-orange-500",
        text: "text-orange-600",
        bgLight: "bg-orange-100",
        bgDark: "bg-orange-900/80",
      };
    case "VERY_HIGH":
      return {
        bg: "bg-red-500",
        text: "text-red-600",
        bgLight: "bg-red-100",
        bgDark: "bg-red-900/80",
      };
    default:
      return {
        bg: "bg-gray-500",
        text: "text-gray-600",
        bgLight: "bg-gray-100",
        bgDark: "bg-gray-900/80",
      };
  }
};

const getRiskIcon = (riskClass: string) => {
  switch (riskClass?.toUpperCase()) {
    case "VERY_LOW":
    case "LOW":
      return <CheckCircle className="h-5 w-5" />;
    case "MEDIUM":
      return <Info className="h-5 w-5" />;
    case "HIGH":
    case "VERY_HIGH":
      return <AlertTriangle className="h-5 w-5" />;
    default:
      return <Shield className="h-5 w-5" />;
  }
};

export function RiskAssessmentPanel({
  isDark,
  riskAssessment,
  showRecommendationsOnly = false,
}: RiskAssessmentPanelProps) {
  if (!riskAssessment) return null;

  const riskColors = getRiskClassColor(riskAssessment.riskClass);
  const riskIcon = getRiskIcon(riskAssessment.riskClass);
  const riskClassDisplay = riskAssessment.riskClass?.replace(/_/g, " ");

  return (
    <div
      className={cn(
        "rounded-2xl",
        !showRecommendationsOnly && "border shadow-sm backdrop-blur",
        isDark
          ? !showRecommendationsOnly && "border-border bg-background/95"
          : !showRecommendationsOnly && "border-border bg-background/95"
      )}
    >
      {!showRecommendationsOnly && (
        <div className="border-b border-border/60 px-6 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <span className="flex size-10 items-center justify-center rounded-full bg-primary/10 text-primary">
                <Shield className="h-5 w-5" />
              </span>
              <h4 className="text-lg font-semibold">Risk Assessment</h4>
            </div>
            <span
              className={cn(
                "inline-flex items-center gap-1.5 rounded-full px-3 py-1 text-xs font-medium",
                isDark ? riskColors.bgDark : riskColors.bgLight,
                isDark ? "text-white" : riskColors.text
              )}
            >
              {riskIcon}
              {riskClassDisplay}
            </span>
          </div>
          <p className="text-sm text-muted-foreground mt-1">
            Review risk factors and recommendations based on your shipment
            details.
          </p>
        </div>
      )}

      <div
        className={cn("space-y-4", showRecommendationsOnly ? "" : "px-6 py-4")}
      >
        <section>
          {!showRecommendationsOnly && (
            <div className="text-xs font-semibold uppercase tracking-wide text-muted-foreground/80 mb-2">
              Recommendation
            </div>
          )}
          <div
            className={cn(
              "rounded-lg border p-4",
              isDark
                ? "border-blue-900/30 bg-blue-950/30"
                : "border-blue-100 bg-blue-50"
            )}
          >
            <div className="flex items-start gap-3">
              <Info
                className={cn(
                  "h-5 w-5 mt-0.5",
                  isDark ? "text-blue-300" : "text-blue-600"
                )}
              />
              <div>
                {!showRecommendationsOnly ? (
                  <div
                    className={cn(
                      "text-foreground",
                      isDark ? "text-blue-100" : "text-blue-700"
                    )}
                  >
                    {riskAssessment.recommendation}
                  </div>
                ) : (
                  <>
                    <h4
                      className={cn(
                        "font-semibold mb-1",
                        isDark ? "text-blue-100" : "text-blue-700"
                      )}
                    >
                      Recommendation
                    </h4>
                    <p
                      className={cn(
                        "text-sm",
                        isDark ? "text-blue-200" : "text-blue-700"
                      )}
                    >
                      {riskAssessment.recommendation}
                    </p>
                  </>
                )}
              </div>
            </div>
          </div>
        </section>

        {!showRecommendationsOnly &&
          riskAssessment.riskFactors &&
          riskAssessment.riskFactors.length > 0 && (
            <section>
              <div className="text-xs font-semibold uppercase tracking-wide text-muted-foreground/80 mb-2">
                Risk Factors
              </div>
              <dl className="mt-2 grid gap-2 sm:grid-cols-1">
                {riskAssessment.riskFactors.map((factorCode, index) => {
                  const factor = riskAssessment.riskFactorDetails?.[
                    factorCode
                  ] || {
                    name: factorCode.replace(/_/g, " "),
                    description: "",
                    category: "",
                  };

                  return (
                    <div
                      key={index}
                      className="rounded-md border border-border/60 bg-muted/30 px-3 py-2"
                    >
                      <dt className="text-xs font-medium uppercase tracking-wide text-muted-foreground">
                        {factor.category}
                      </dt>
                      <dd className="text-sm font-medium text-foreground">
                        {factor.name}
                      </dd>
                      {factor.description && (
                        <dd className="mt-1 text-xs text-muted-foreground">
                          {factor.description}
                        </dd>
                      )}
                    </div>
                  );
                })}
              </dl>
            </section>
          )}
      </div>
    </div>
  );
}
