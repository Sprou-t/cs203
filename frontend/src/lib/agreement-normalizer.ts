export function normalizeAgreementName({
    agreement,
    importCountry,
}: {
    agreement: string | null | undefined;
    importCountry: string | null | undefined;
}): string | null {
    if (!agreement) return null;

    const upperAgreement = agreement.toUpperCase();
    const upperImport = importCountry?.toUpperCase();

    const US_AGREEMENTS = [
        "USMCA",
        "CAFTA",
        "AUSFTA",
        "KORUS",
        "US-CHILE",
        "US-SINGAPORE",
        "US-BAHRAIN",
        "US-OMAN",
        "US-PERU",
        "US-COLOMBIA",
        "US-PANAMA",
        "US-JORDAN",
        "US-MOROCCO",
        "US-ISRAEL",
    ];

    const isUsAgreement =
        upperAgreement.includes("US") ||
        upperAgreement.includes("UNITED STATES") ||
        upperAgreement.includes("AMERICA") ||
        US_AGREEMENTS.some((usAg) => upperAgreement.includes(usAg));

    if (isUsAgreement && upperImport && upperImport !== "USA" && upperImport !== "US") {
        return "MFN";
    }

    return agreement;
}
