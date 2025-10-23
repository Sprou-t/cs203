# Dynamic Tariff Calculator Form

## Overview

The Dynamic Tariff Calculator Form implements **Progressive Disclosure** with **Auto-Set Units** to create an intuitive, adaptive user experience for tariff calculations. The form intelligently shows/hides fields based on product classification and automatically determines quantity units from HTS code metadata.

## Key Features

### 🎯 Progressive Disclosure

- **Core fields first**: Always shows essential trade route and value information
- **Smart revelation**: Quantity section appears only after HTS code selection
- **Smooth animations**: Clean transitions when fields appear/disappear
- **Reduced cognitive load**: Users see only relevant fields at each step

### ⚙️ Auto-Set Units

- **Metadata-driven**: Quantity units automatically populated from HTS code data
- **No guesswork**: Eliminates manual unit selection errors
- **Multi-quantity support**: Handles products requiring 1-2 quantity measurements
- **Visual clarity**: Units displayed as badges within input fields

### 🔄 Smart Validation

- **Context-aware**: Validation rules adapt based on product requirements
- **Real-time feedback**: Instant validation as users type
- **Clear error messaging**: Helpful error text for each field
- **Submit prevention**: Button disabled until valid HTS selected

## Form Flow

```
1. User fills basic info (countries, product name)
   ↓
2. User selects/searches HTS code
   ↓
3. System fetches HTS metadata
   ↓
4. Quantity section appears (if needed)
   ↓
5. Units auto-populate from HTS data
   ↓
6. User can submit for calculation
```

## Component Structure

### DynamicTariffForm

**Main form component with progressive disclosure logic**

**Props:**

- `onSubmit: (data: DynamicTariffForm) => void` - Form submission handler
- `initialData?: Partial<DynamicTariffForm>` - Pre-populate form data

**State Management:**

- `selectedHts` - Currently selected HTS code details
- `quantityReqs` - Dynamic quantity requirements based on HTS
- `isLoadingHts` - Loading state for HTS metadata fetching

### Form Schema

```typescript
const dynamicTariffSchema = z.object({
  // Always required
  importCountry: z.string().min(1, "Import country is required"),
  exportCountry: z.string().min(1, "Export country is required"),
  htsCode: z.string().min(1, "HTS code is required"),
  customsValue: z.string().min(1, "Customs value is required"),

  // Conditionally required based on HTS
  quantity: z.string().optional(),
  quantity2: z.string().optional(),

  // Enhancement fields
  productName: z.string().optional(),
  productDescription: z.string().optional(),
});
```

## Usage

### Basic Implementation

```tsx
import { DynamicTariffForm } from "@/features/tariff-calculator/components/dynamic-tariff-form";

function TariffPage() {
  const handleSubmit = (data: DynamicTariffForm) => {
    // Process tariff calculation
    console.log("Calculating tariff for:", data);
  };

  return (
    <DynamicTariffForm
      onSubmit={handleSubmit}
      initialData={{
        importCountry: "USA",
        exportCountry: "CHN",
      }}
    />
  );
}
```

### Demo Page

Access the interactive demo at `/demo/dynamic-tariff` to see:

- Progressive disclosure in action
- Auto-set units from HTS metadata
- Smooth animations and transitions
- Test data functionality

## Technical Implementation

### Progressive Disclosure Logic

```typescript
// Quantity section only appears when HTS is selected
{
  selectedHts && (
    <div style={{ animation: "slideDown 0.3s ease-out" }}>
      {/* Quantity fields with auto-set units */}
    </div>
  );
}
```

### Auto-Unit Detection

```typescript
const determineQuantityRequirements = (
  hts: HtsCodeDetails
): QuantityRequirement => {
  return {
    needsQuantity1: !!hts.quantity1Code,
    needsQuantity2: !!hts.quantity2Code,
    quantity1Unit: hts.quantity1Code || "units",
    quantity2Unit: hts.quantity2Code || "units",
    // ... additional metadata
  };
};
```

### Smooth Animations

```css
@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
```

## Backend Integration

### HTS Metadata API

The form expects an API endpoint that returns:

```typescript
interface HtsCodeDetails {
  htsCode: string;
  description: string;
  quantity1Code?: string; // e.g., "KG", "PCS"
  quantity2Code?: string; // e.g., "L", "M"
  countryCode: string;
}
```

### Tariff Measures Integration

The system uses `quantity1Code` and `quantity2Code` from your tariff measures table to determine:

- Which quantity fields to show
- What units to display
- How to calculate duties (ad valorem vs. specific)

## Design Benefits

### User Experience

- **Less overwhelming**: Progressive disclosure reduces initial form complexity
- **Fewer errors**: Auto-set units eliminate manual selection mistakes
- **Better guidance**: Contextual information explains requirements
- **Faster completion**: Smart defaults and progressive flow

### Developer Experience

- **Maintainable**: Clear separation between form logic and validation
- **Extensible**: Easy to add new quantity types or requirements
- **Type-safe**: Full TypeScript coverage with Zod validation
- **Testable**: Modular components with clear props/state

## Browser Support

- **Modern browsers**: Chrome 80+, Firefox 75+, Safari 13+, Edge 80+
- **CSS Features**: CSS Grid, Flexbox, CSS animations
- **JavaScript**: ES2020+ features (optional chaining, nullish coalescing)

## Performance

- **Debounced API calls**: HTS autocomplete uses 300ms debouncing
- **Conditional rendering**: Quantity section only renders when needed
- **Optimized animations**: CSS transforms for smooth 60fps animations
- **Form validation**: Client-side validation prevents unnecessary API calls

## Future Enhancements

### Planned Features

1. **Multi-step wizard**: Break into discrete steps for complex products
2. **Save draft**: Allow users to save and resume calculations
3. **Bulk import**: Support CSV upload for multiple products
4. **Advanced suggestions**: ML-powered HTS code recommendations

### Technical Improvements

1. **Server-side validation**: Duplicate validation on backend
2. **Offline support**: Cache HTS codes for offline use
3. **Accessibility**: Enhanced ARIA labels and keyboard navigation
4. **Internationalization**: Multi-language support

## Related Components

- `HtsAutocomplete` - Smart HTS code search and selection
- `TariffCalculatorService` - Backend service for duty calculations
- `calculator-schema.ts` - Form validation schemas
- `api-client.ts` - API integration layer
