# Testing Report

## Backend (`mvn clean verify`)
- `AuthIntegrationTest`: 3/3 passed (login, registration, refresh rotation & reuse revocation, RBAC, validation envelope)
- `CommerceIntegrationTest`: 1/1 passed (category, product, warehouse, order, dashboard summary)
- `JwtServiceTest`: 3/3 passed
- `MediaStorageServiceTest`: 3/3 passed
- `ArchitectureTest`: 3/3 passed (ArchUnit layer boundaries)

## Admin Dashboard
- `npm run lint`: Passed (0 errors)
- `npm test`: Passed (2/2)
- `npm run build`: Passed (`tsc -b && vite build`)

## Online Store
- `npm run lint`: Passed (0 errors)
- `npm test`: Passed (2/2)
- `npm run build`: Passed (`tsc -b && vite build`)
