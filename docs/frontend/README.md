# Frontend Documentation - Next.js Application

Complete documentation for the CS203 Next.js frontend - a modern tariff calculator with real-time API integration, user authentication, and comprehensive cost breakdown.

## In This Guide


- [Quick Start for Frontend Developers](#-quick-start-for-frontend-developers)
- [Frontend Development](#-frontend-development)
- [Frontend Architecture](#-frontend-architecture)
- [Development Workflow](#-development-workflow)
- [UI/UX Guide](#-uiux-guide)
- [Getting Help](#-getting-help)

---

## 🏃‍♂️ **Quick Start for Frontend Developers**

1. **Setup Guide** ⭐ - Get Next.js running locally
2. **Environment Configuration** ⭐ - Connect to backend APIs and authentication
3. **Component Development** ⭐ - Build features with TypeScript and Tailwind

## 📖 **Frontend Development**

### 🚀 **Getting Started**

**Prerequisites**
- Node.js 18.17 or later
- npm or yarn package manager
- Backend API server running on port 8080

**Installation Steps**
1. Clone and navigate to frontend
    ```bash
    git clone <repository-url>
    cd frontend
    ```

2. Install dependencies
    ```bash
    npm install
    ```

3. Set up environment variables
    ```bash
    cp .env.example .env.local
    ```

4. Start development server
    ```bash
    npm run dev
    ```


### 🔨 **Development Guides**

- **Component Development** - TypeScript components with proper typing
- **Project Structure** - Understanding the Next.js App Router architecture
- **Form Management** - Multi-step forms with validation and state management
- **API Integration** - Custom hooks for backend communication
- **Authentication** - Clerk integration for secure user management
- **Styling Guide** - Tailwind CSS and component styling patterns
- **Testing Strategy** - Component and integration testing approaches

### 📚 **Feature Reference**

- **Tariff Calculator** - Multi-step form with dynamic validation
- **Results Display** - Animated breakdowns with NumberTicker
- **Admin Dashboard** - CRUD operations with role-based access
- **Calculation History** - Save and manage previous calculations
- **Responsive Design** - Mobile-first approach with theme support

## 🏗️ **Frontend Architecture**

```
Next.js Application (Port 3000)
├── Authentication Layer
│ ├── Clerk Integration
│ ├── Protected Routes
│ └── User Session Management
├── UI Layer
│ ├── Multi-step Calculator (/calculator)
│ ├── Admin Dashboard (/dashboard)
│ ├── Calculation History (/calculator/history)
│ └── Demo Pages (/demo)
├── Component Layer
│ ├── Feature Components (tariff-calculator/)
│ ├── Shared Components (ui/, combined/)
│ ├── Admin Components (admin/)
│ └── Custom Components (custom/)
├── Business Logic Layer
│ ├── API Client (lib/api-client.ts)
│ ├── Custom Hooks (lib/api-hooks.ts)
│ ├── Form Schemas (features//schema/)
│ └── Utility Functions (features//utils/)
└── State Management
├── React State (useState, useEffect)
├── Form State (React Hook Form)
├── API State (Custom hooks)
└── Theme State (next-themes)
```

## 🔌 **External Integrations**

### **Authentication**
- **Clerk** - User authentication and session management
- **JWT Tokens** - Secure API communication
- **Role-based Access** - Admin vs regular user permissions

### **Backend APIs**
- **Tariff API** - Import duty calculations
- **Customs API** - MPF and HMF fee calculations
- **Shipping API** - Freight cost estimates
- **Insurance API** - Cargo insurance calculations

### **UI Libraries**
- **shadcn/ui** - Base component library
- **Magic UI** - Animated components (NumberTicker)
- **Lucide React** - Icon system
- **Tailwind CSS** - Utility-first styling

## 🎯 **Page Overview**

| Page Category | Route | Purpose | Authentication |
|---------------|-------|---------|----------------|
| **Calculator** | `/calculator` | Multi-step tariff calculator | Required |
| **History** | `/calculator/history` | Saved calculations management | Required |
| **Admin** | `/dashboard` | Admin CRUD operations | Required (Admin) |
| **Demo** | `/demo/*` | Feature demonstrations | Public |
| **Auth** | `/sign-in`, `/sign-up` | User authentication | Public |

### **Key Features**

- **Multi-step Forms** with validation and state persistence
- **Real-time API Integration** with comprehensive error handling
- **Animated Results** using NumberTicker for engaging displays
- **Responsive Design** optimized for mobile and desktop
- **Dark/Light Themes** with system preference detection

## 🔄 **Development Workflow**

### **1. Setup Phase**
1. **Environment Setup** - Node.js, package manager, VS Code extensions
2. **Backend Connection** - Ensure backend APIs are running
3. **Authentication Setup** - Configure Clerk credentials
4. **Application Startup** - Verify connection and test features

### **2. Component Development**
1. **Choose a feature** from the project backlog
2. **Follow TypeScript patterns** for type safety
3. **Use custom hooks** for API integration
4. **Test with real data** from backend APIs
5. **Verify responsive design** across devices
6. **Follow git workflow** from main project documentation

### **3. Testing & Deployment**
1. **Component Testing** - Test individual components in isolation
2. **Integration Testing** - Test API connections and data flow
3. **User Flow Testing** - Test complete user journeys
4. **Responsive Testing** - Verify mobile and desktop layouts

## 📊 **Component Structure**

### **Core Components**

#### **DynamicTariffForm**
```
// Multi-step form with dynamic validation
<DynamicTariffForm onSubmit={handleSubmit} initialData={formData} />
```

#### **ShippingInfoForm**
```
// Shipping details with validation
<ShippingInfoFormComponent onSubmit={handleShippingSubmit} onBack={handleBack} initialData={shippingData} />
```

#### **ResultsDisplay**
```
// Animated results with breakdown
<NumberTicker
value={totalCost}
className="text-6xl"
style={{ color: isDark ? "#ffffff" : "#111827" }}
/>
```


### **Key Patterns**

- **Custom Hooks**: Reusable API logic with error handling
- **Form Validation**: Zod schemas with React Hook Form
- **State Management**: Lifting state up for multi-step forms
- **Error Boundaries**: Graceful error handling throughout the app

## 🧪 **Testing Your Frontend**

### **1. Development Server**
```bash
npm run dev
```

Access at http://localhost:3000


### **2. User Registration Flow**
1. Navigate to `/sign-up`
2. Create new account with Clerk
3. Verify email and login
4. Access protected calculator routes

### **3. Calculator Testing**
1. **Step 1**: Fill product classification form
2. **Step 2**: Complete shipping information
3. **Step 3**: Verify comprehensive results display
4. **Save**: Test calculation saving to localStorage

### **4. Admin Features (Admin Role Required)**
Access admin dashboard
http://localhost:3000/dashboard


### **5. API Integration Testing**
Test API connectivity
curl http://localhost:8080/api/health

Ensure backend is running for full functionality


## 🆘 **Getting Help**

### **Common Issues**

1. **Application won't start** → Check Node.js version and dependencies
2. **API connection fails** → Verify backend server is running on port 8080
3. **Authentication errors** → Check Clerk environment variables
4. **Styling issues** → Verify Tailwind CSS configuration

### **Development Support**

1. **Review TypeScript errors** with `npm run type-check`
2. **Check browser console** for runtime errors
3. **Use React DevTools** for component debugging
4. **Test API endpoints** directly with browser network tab

### **Environment Variables**
```bash
NEXT_PUBLIC_CLERK_PUBLISHABLE_KEY=your_publishable_key
CLERK_SECRET_KEY=your_secret_key

NEXT_PUBLIC_CLERK_SIGN_IN_URL=/sign-in
NEXT_PUBLIC_CLERK_SIGN_UP_URL=/sign-up
NEXT_PUBLIC_CLERK_AFTER_SIGN_IN_URL=/calculator
NEXT_PUBLIC_CLERK_AFTER_SIGN_UP_URL=/calculator
NEXT_PUBLIC_APP_URL=http://localhost:3000
```

### **Build Commands**
```
npm run dev # Start development server
npm run build # Build for production
npm run start # Start production server
npm run lint # Run ESLint
npm run type-check # TypeScript validation
npm run test # Run tests (when configured)
```
---

**Frontend Version:** 1.0 | **Next.js:** 14.x | **TypeScript:** 5.x | **Node.js:** 18+

**Ready to build modern, responsive tariff calculation interfaces! 🚀✨**