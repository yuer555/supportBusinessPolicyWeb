# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 语言要求
全程使用中文对话

## Project Overview

A full-stack web application for managing business policies with:
- **Frontend**: Vue.js 3 with TypeScript, Vite, Vue Router, and Pinia, elementUI
- **Backend**: Node.js/Express with TypeScript
- **Architecture**: Client-server architecture with REST API communication

## Project Structure

```
.
├── client/              # Vue.js frontend
│   ├── src/
│   │   ├── App.vue     # Root component
│   │   ├── main.ts     # Application entry point
│   │   ├── assets/     # Static assets (images, styles)
│   │   ├── components/ # Reusable Vue components
│   │   ├── router/     # Vue Router configuration
│   │   ├── stores/     # Pinia state management stores
│   │   └── views/      # Page-level components
│   ├── package.json
│   └── vite.config.ts
│
├── server/              # Node.js/Express backend
│   ├── src/
│   │   └── index.ts    # Server entry point with Express setup
│   ├── package.json
│   └── tsconfig.json
│
└── package.json         # Root workspace scripts
```

## Development Commands

### Running the Application

From the **project root**:
- `npm run dev` - Run both client and server concurrently (recommended for development)
- `npm run dev:client` - Run only frontend on http://localhost:5173
- `npm run dev:server` - Run only backend on http://localhost:3000

From the **client directory**:
- `npm run dev` - Start Vite dev server with hot reload
- `npm run build` - Type-check and build for production
- `npm run preview` - Preview production build locally
- `npm run type-check` - Run TypeScript compiler type checking
- `npm run lint` - Lint and auto-fix code with ESLint

From the **server directory**:
- `npm run dev` - Start server with hot reload using nodemon and ts-node
- `npm run build` - Compile TypeScript to JavaScript in dist/
- `npm start` - Run compiled production server from dist/

### Testing

- `npm run test` - Run all tests (client and server)
- `npm run test:client` - Run client unit tests with Vitest
- From client directory: `npm run test:unit` - Run Vitest in watch mode

### Building for Production

- `npm run build` - Build both client and server
- `npm run build:client` - Build only client (outputs to client/dist)
- `npm run build:server` - Build only server (outputs to server/dist)

## Architecture Notes

### Frontend (Vue.js)

- **State Management**: Uses Pinia for global state. Stores are located in `client/src/stores/`
- **Routing**: Vue Router configured in `client/src/router/`
- **Components**:
  - Reusable components in `client/src/components/`
  - Page-level components (routes) in `client/src/views/`
- **API Communication**: Make API calls to backend at `http://localhost:3000/api/`
- **Build Tool**: Vite with HMR (Hot Module Replacement)
- **Testing**: Vitest for unit tests

### Backend (Express)

- **Entry Point**: `server/src/index.ts`
- **Middleware**: CORS enabled for cross-origin requests, JSON body parsing
- **Environment**: Configuration via .env file (copy from .env.example)
- **API Structure**: RESTful API with `/api/` prefix
- **Health Check**: `GET /api/health` endpoint for server status
- **TypeScript**: Compiles to CommonJS in `server/dist/`

### API Communication

- Frontend runs on port 5173 (Vite default)
- Backend runs on port 3000 (configurable via SERVER_PORT in .env)
- CORS is configured to allow frontend-to-backend communication
- API endpoints should be prefixed with `/api/`

## Environment Variables

Backend environment variables (create `server/.env` from `server/.env.example`):
- `PORT` - Server port (default: 3000)

## Code Patterns

### Adding a New API Endpoint

1. Add route handler in `server/src/index.ts` (or create separate route files)
2. Use TypeScript types for request/response
3. Follow RESTful conventions (GET, POST, PUT, DELETE)
4. Prefix all API routes with `/api/`

Example:
```typescript
app.get('/api/policies', (req: Request, res: Response) => {
  // Handler logic
});
```

### Adding a New Vue Component

1. Create component in `client/src/components/` for reusable components
2. Create component in `client/src/views/` for page-level components
3. Use `<script setup lang="ts">` for composition API
4. Define props and emits with TypeScript types
5. Add route in `client/src/router/` if it's a page component

### Adding a New Pinia Store

1. Create store file in `client/src/stores/`
2. Use composition API style with `defineStore`
3. Export state, getters, and actions
4. Import and use in components via `useStoreName()`

## TypeScript Configuration

- **Client**: Uses `@vue/tsconfig` base configuration with strict mode
- **Server**: Target ES2020, CommonJS modules, strict type checking enabled
- Both projects use separate tsconfig.json files for isolation

## Linting and Code Quality

- **ESLint**: Configured for Vue 3 and TypeScript in client
- **Conventions**:
  - Use TypeScript for all new code
  - Use composition API (`<script setup>`) for Vue components
  - Define explicit types for function parameters and return values
  - Use async/await for asynchronous operations

## Node Version

- Recommended: Node.js v20.19.0 or v22.12.0+
- Check with: `node --version`
