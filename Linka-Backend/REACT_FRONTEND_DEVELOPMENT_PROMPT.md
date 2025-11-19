# React Frontend Development Prompt for Linka Marketplace

## Project Overview

Develop a comprehensive React.js frontend for **Linka**, a Uganda-focused marketplace platform that connects buyers and sellers across multiple categories including Homes & Land, Vehicles, Boda Bodas, and General Goods. The platform supports both individual and business users with built-in verification systems, real-time messaging, and safety features.

## Backend API Analysis

### Authentication System
- **JWT-based authentication** with access and refresh tokens
- **Dual user registration**: Individual users (NIN verification) and Business users (License verification)
- **User verification workflow**: PENDING → UNDER_REVIEW → VERIFIED/REJECTED
- **Phone verification**: Mandatory +256XXXXXXXXX format
- **Security features**: Account locking after failed attempts, password complexity requirements

### Core Entities & Relationships
1. **Users**: Individual/Business accounts with verification status
2. **Listings**: Multi-category marketplace items with category-specific fields
3. **Conversations**: Real-time chat between buyers and sellers
4. **Messages**: Support for text, images, location, quick replies
5. **UserBlocks**: Safety feature for blocking unwanted users
6. **UserFavorites**: Watchlist with price alerts
7. **VerificationWorkflows**: KYC compliance tracking

### API Endpoints Available
```
POST /api/auth/register     - User registration
POST /api/auth/login        - User authentication
POST /api/auth/refresh      - Token refresh
GET  /api/auth/check-email  - Email availability check
GET  /api/auth/check-phone  - Phone availability check
GET  /api/auth/profile      - Current user profile
POST /api/auth/logout       - User logout
GET  /api/health            - Health check
```

## Frontend Requirements

### 1. Technology Stack
- **React 18+** with TypeScript for type safety
- **React Router v6** for navigation
- **Zustand** or **Redux Toolkit** for state management
- **React Query** for API state management and caching
- **React Hook Form** for form handling with validation
- **Material-UI v5** or **Chakra UI** for component library
- **Socket.io-client** for real-time messaging
- **React Testing Library** for testing

### 2. Multiplatform Compliance

#### Web Application
- **Responsive design** with mobile-first approach
- **Progressive Web App (PWA)** capabilities
- **Accessibility (WCAG 2.1 AA)** compliance
- **SEO optimization** with React Helmet

#### Mobile App
- **React Native** shared codebase using React Native Web
- **Platform-specific optimizations** (iOS/Android)
- **Push notifications** for messaging and alerts
- **Camera integration** for photo capture and verification

#### Desktop Application
- **Electron** wrapper for desktop installation
- **Keyboard shortcuts** for power users
- **Multi-window support** for advanced workflows

### 3. Core Application Features

#### Authentication Flow
```typescript
// Registration for Individual Users
interface IndividualRegistration {
  email: string;
  password: string;
  phoneNumber: "+256XXXXXXXXX";
  userType: "INDIVIDUAL";
  firstName: string;
  lastName: string;
}

// Registration for Business Users
interface BusinessRegistration {
  email: string;
  password: string;
  phoneNumber: "+256XXXXXXXXX";
  userType: "BUSINESS";
  firstName: string;
  lastName: string;
  businessName: string;
  businessRegistrationNumber: string;
  businessLocation: string;
  contactPersonName: string;
}
```

#### Main Application Structure
```
src/
├── components/
│   ├── auth/           # Login, Register, Verify components
│   ├── marketplace/    # Listing cards, filters, search
│   ├── chat/           # Messaging interface
│   ├── profile/        # User profile management
│   ├── verification/   # KYC verification workflow
│   ├── common/         # Shared UI components
│   └── layout/         # Header, navigation, footer
├── pages/
│   ├── Home/           # Landing page
│   ├── Listings/       # Browse/search listings
│   ├── CreateListing/  # Post new listing
│   ├── Chat/           # Messaging interface
│   ├── Profile/        # User profile
│   ├── Verification/   # KYC process
│   └── Dashboard/      # User dashboard
├── services/
│   ├── api/            # HTTP client and API calls
│   ├── auth/           # Authentication service
│   ├── socket/         # WebSocket service
│   └── storage/        # Local storage utilities
├── hooks/              # Custom React hooks
├── store/              # State management
├── utils/              # Helper functions
├── types/              # TypeScript definitions
└── constants/          # App constants
```

### 4. UI/UX Design System

#### Design Principles
- **Uganda-first design**: Colors, imagery, and cultural context
- **Low-bandwidth optimization**: Image compression, lazy loading
- **Offline-first capabilities**: Service workers, local caching
- **Accessibility-first**: Screen reader support, keyboard navigation

#### Color Palette
```css
:root {
  --linka-primary: #2E8B57;      /* Sea Green - growth, nature */
  --linka-secondary: #FF6B35;    /* Orange - energy, Uganda flag */
  --linka-accent: #FFD23F;       /* Yellow - prosperity */
  --linka-neutral-100: #F8F9FA;  /* Light backgrounds */
  --linka-neutral-900: #212529;  /* Text primary */
  --linka-success: #28A745;      /* Success states */
  --linka-warning: #FFC107;      /* Warning states */
  --linka-error: #DC3545;        /* Error states */
}
```

#### Typography
```css
.font-family-primary: 'Inter', 'Segoe UI', sans-serif;
.font-family-secondary: 'Nokora', sans-serif; /* Local language support */

/* Scale */
.text-xs: 0.75rem;    /* 12px */
.text-sm: 0.875rem;   /* 14px */
.text-base: 1rem;     /* 16px */
.text-lg: 1.125rem;   /* 18px */
.text-xl: 1.25rem;    /* 20px */
.text-2xl: 1.5rem;    /* 24px */
.text-3xl: 1.875rem;  /* 30px */
.text-4xl: 2.25rem;   /* 36px */
```

### 5. Key User Flows

#### Registration Flow
1. **Account Type Selection**: Individual vs Business
2. **Basic Information**: Email, phone, password
3. **Profile Setup**: Name, business details
4. **Phone Verification**: SMS OTP
5. **Email Verification**: Link-based
6. **KYC Verification**: Document upload and verification

#### Marketplace Flow
1. **Browse Listings**: Category-based browsing
2. **Search & Filter**: Location, price, condition
3. **Listing Details**: Full item information
4. **Contact Seller**: Chat initiation
5. **Save Favorite**: Add to watchlist
6. **Create Listing**: Multi-step listing creation

#### Messaging Flow
1. **Conversation List**: All chats with unread counts
2. **Chat Interface**: Real-time messaging
3. **Message Types**: Text, images, location, quick replies
4. **Safety Features**: Block/report functionality

### 6. State Management Architecture

#### Authentication State
```typescript
interface AuthState {
  user: User | null;
  accessToken: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;
  verificationStatus: VerificationStatus;
  isLoading: boolean;
}
```

#### Marketplace State
```typescript
interface MarketplaceState {
  listings: Listing[];
  categories: ListingCategory[];
  filters: FilterState;
  searchQuery: string;
  selectedListing: Listing | null;
  favorites: UserFavorite[];
  loading: boolean;
}
```

#### Chat State
```typescript
interface ChatState {
  conversations: Conversation[];
  activeConversation: Conversation | null;
  messages: Record<string, Message[]>;
  onlineUsers: Set<string>;
  unreadCounts: Record<string, number>;
  isConnected: boolean;
}
```

### 7. Performance Optimizations

#### Code Splitting
```typescript
// Lazy loading for route-based splitting
const Home = lazy(() => import('./pages/Home'));
const Listings = lazy(() => import('./pages/Listings'));
const Chat = lazy(() => import('./pages/Chat'));
const Profile = lazy(() => import('./pages/Profile'));
```

#### Image Optimization
```typescript
// Image component with lazy loading and WebP support
const OptimizedImage: React.FC<{
  src: string;
  alt: string;
  className?: string;
}> = ({ src, alt, className }) => {
  return (
    <picture>
      <source srcSet={`${src}.webp`} type="image/webp" />
      <img
        src={src}
        alt={alt}
        className={className}
        loading="lazy"
        onError={(e) => {
          // Fallback handling
        }}
      />
    </picture>
  );
};
```

#### Caching Strategy
```typescript
// React Query configuration
const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 5 * 60 * 1000, // 5 minutes
      cacheTime: 10 * 60 * 1000, // 10 minutes
      retry: 3,
      retryDelay: (attemptIndex) => Math.min(1000 * 2 ** attemptIndex, 30000),
    },
  },
});
```

### 8. Security Implementation

#### Input Validation
```typescript
// Validation schemas using Zod
const registrationSchema = z.object({
  email: z.string().email().refine(isEmailAvailable),
  password: z.string().regex(/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d@$!%*?&]{8,}$/),
  phoneNumber: z.string().regex(/^\+256[0-9]{9}$/),
  userType: z.enum(['INDIVIDUAL', 'BUSINESS']),
  // ... other fields
});
```

#### XSS Prevention
```typescript
// Sanitize user input
import DOMPurify from 'dompurify';

const SanitizedText: React.FC<{ text: string }> = ({ text }) => {
  const sanitizedText = DOMPurify.sanitize(text);
  return <span dangerouslySetInnerHTML={{ __html: sanitizedText }} />;
};
```

#### CSRF Protection
```typescript
// Include CSRF token in all requests
const apiClient = axios.create({
  baseURL: process.env.REACT_APP_API_URL,
  headers: {
    'X-CSRF-Token': getCsrfToken(),
  },
});
```

### 9. Testing Strategy

#### Unit Tests
```typescript
// Component testing
import { render, screen, fireEvent } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { ListingCard } from './ListingCard';

describe('ListingCard', () => {
  it('renders listing information correctly', () => {
    const listing = {
      id: 1,
      title: 'iPhone 14 Pro',
      priceUGX: 2500000,
      location: 'Kampala',
      primaryImageUrl: 'iphone.jpg',
    };
    
    render(<ListingCard listing={listing} />);
    
    expect(screen.getByText('iPhone 14 Pro')).toBeInTheDocument();
    expect(screen.getByText('2,500,000 UGX')).toBeInTheDocument();
  });
});
```

#### Integration Tests
```typescript
// Authentication flow testing
describe('Authentication Flow', () => {
  it('registers and logs in user successfully', async () => {
    // Test registration
    const userData = { /* user data */ };
    const registerResponse = await authService.register(userData);
    expect(registerResponse.accessToken).toBeDefined();
    
    // Test login
    const loginResponse = await authService.login(userData.email, userData.password);
    expect(loginResponse.user.id).toBe(registerResponse.user.id);
  });
});
```

#### E2E Tests
```typescript
// Cypress E2E tests
describe('Marketplace User Flow', () => {
  it('creates listing and receives messages', () => {
    cy.login('testuser@example.com', 'password123');
    cy.visit('/create-listing');
    cy.fillListingForm();
    cy.contains('Listing created successfully').should('be.visible');
    
    // Test messaging
    cy.visit('/chat');
    cy.contains('John Doe').click();
    cy.typeMessage('Hello, is this still available?');
    cy.sendMessage();
    cy.contains('Hello, is this still available?').should('be.visible');
  });
});
```

### 10. Deployment Strategy

#### Environment Configuration
```typescript
// Environment variables
const config = {
  development: {
    API_URL: 'http://localhost:8080/api',
    WS_URL: 'ws://localhost:8080/ws',
    MAPS_API_KEY: process.env.REACT_APP_GOOGLE_MAPS_KEY_DEV,
  },
  production: {
    API_URL: process.env.REACT_APP_API_URL,
    WS_URL: process.env.REACT_APP_WS_URL,
    MAPS_API_KEY: process.env.REACT_APP_GOOGLE_MAPS_KEY_PROD,
  },
};
```

#### Build Optimization
```json
// package.json scripts
{
  "scripts": {
    "build": "react-scripts build",
    "build:analyze": "npm run build && npx bundle-analyzer build/static/js/*.js",
    "test": "react-scripts test",
    "e2e": "cypress open",
    "deploy:staging": "npm run build && aws s3 sync build/ s3://linka-staging",
    "deploy:production": "npm run build && aws s3 sync build/ s3://linka-production"
  }
}
```

### 11. Accessibility Features

#### Screen Reader Support
```typescript
// Accessible form components
const AccessibleInput: React.FC<InputProps> = ({ id, label, error, ...props }) => {
  const errorId = `${id}-error`;
  
  return (
    <div>
      <label htmlFor={id}>{label}</label>
      <input
        id={id}
        aria-describedby={error ? errorId : undefined}
        aria-invalid={!!error}
        {...props}
      />
      {error && (
        <div id={errorId} role="alert" aria-live="polite">
          {error}
        </div>
      )}
    </div>
  );
};
```

#### Keyboard Navigation
```typescript
// Custom keyboard navigation hooks
const useKeyboardNavigation = () => {
  useEffect(() => {
    const handleKeyPress = (event: KeyboardEvent) => {
      if (event.ctrlKey || event.metaKey) {
        switch (event.key) {
          case 'k':
            event.preventDefault();
            focusSearchInput();
            break;
          case '/':
            event.preventDefault();
            toggleKeyboardHelp();
            break;
        }
      }
    };
    
    document.addEventListener('keydown', handleKeyPress);
    return () => document.removeEventListener('keydown', handleKeyPress);
  }, []);
};
```

### 12. Internationalization (Future-Ready)

#### Translation Structure
```typescript
// i18n configuration
import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';

const resources = {
  en: {
    translation: {
      'auth.login': 'Login',
      'auth.register': 'Register',
      'marketplace.title': 'Marketplace',
      'chat.messages': 'Messages',
      // ... more translations
    }
  },
  lg: {
    translation: {
      'auth.login': 'Okuza',
      'auth.register': 'Kukyalira',
      'marketplace.title': 'Ebyokurya',
      'chat.messages': 'Amakuru',
      // ... Luganda translations
    }
  }
};

i18n
  .use(initReactI18next)
  .init({
    resources,
    lng: 'en', // Default language
    fallbackLng: 'en',
    interpolation: {
      escapeValue: false,
    },
  });
```

## Development Guidelines

### Code Quality Standards
- **TypeScript strict mode** enabled
- **ESLint + Prettier** for code formatting
- ** Husky** for pre-commit hooks
- **Conventional commits** for git messages
- **Test coverage** minimum 80%

### Performance Budgets
- **Bundle size**: < 250KB gzipped
- **First Contentful Paint**: < 2s
- **Time to Interactive**: < 3s
- **Lighthouse score**: > 90 across all metrics

### Browser Support
- **Modern browsers**: Chrome 90+, Firefox 88+, Safari 14+, Edge 90+
- **Progressive enhancement**: Core functionality works on older browsers
- **Mobile browsers**: iOS Safari 14+, Chrome Mobile 90+

## Implementation Priority

### Phase 1 (MVP - 4 weeks)
1. Authentication system
2. Basic listing browsing
3. User registration flows
4. Simple messaging

### Phase 2 (Enhanced Features - 6 weeks)
1. Advanced search and filtering
2. Listing creation workflow
3. Real-time messaging
4. User verification system

### Phase 3 (Advanced Features - 8 weeks)
1. Payment integration
2. Push notifications
3. Admin dashboard
4. Mobile app deployment

### Phase 4 (Optimization - 4 weeks)
1. Performance optimization
2. Accessibility improvements
3. Testing and bug fixes
4. Deployment and monitoring

## Success Metrics

### Technical Metrics
- **Application load time**: < 3 seconds
- **API response time**: < 500ms
- **Error rate**: < 1%
- **Test coverage**: > 85%

### User Experience Metrics
- **User registration completion rate**: > 70%
- **Listing creation completion rate**: > 60%
- **Average session duration**: > 5 minutes
- **User retention rate (7-day)**: > 40%

This comprehensive development prompt provides the foundation for building a production-ready React frontend that seamlessly integrates with the Linka backend, ensuring scalability, performance, and exceptional user experience across all platforms.