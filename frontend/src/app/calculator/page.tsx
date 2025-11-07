'use client'

import IntegratedCalculatorPage from './integrated-page'

export default function CalculatorPage() {
    const currentYear = new Date().getFullYear().toString()
    return <IntegratedCalculatorPage defaultTariffYear={currentYear} />
}
