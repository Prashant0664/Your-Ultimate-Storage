# Your Ultimate Storage

<div align="center">

![Your Ultimate Storage Logo](src/assets/Logo.png)

**A modern, feature-rich cloud storage web application built with React**

[![React](https://img.shields.io/badge/React-19.2.0-61DAFB?style=flat-square&logo=react)](https://reactjs.org/)
[![Vite](https://img.shields.io/badge/Vite-7.2.4-646CFF?style=flat-square&logo=vite)](https://vitejs.dev/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-4.1.18-38B2AC?style=flat-square&logo=tailwind-css)](https://tailwindcss.com/)
[![License](https://img.shields.io/badge/License-MIT-green.svg?style=flat-square)](LICENSE)

[Features](#features) | [Installation](#installation) | [Usage](#usage-guide) | [API Reference](#api-reference) | [Contributing](#contributing)

</div>

---

## Table of Contents

- [Introduction](#introduction)
- [Screenshots](#screenshots)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Environment Variables](#environment-variables)
- [Running the Application](#running-the-application)
- [Usage Guide](#usage-guide)
- [API Reference](#api-reference)
- [Authentication](#authentication)
- [State Management](#state-management)
- [Component Architecture](#component-architecture)
- [Styling](#styling)
- [Build & Deployment](#build--deployment)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)
- [License](#license)
- [Author](#author)

---

## Introduction

**Your Ultimate Storage** is a modern cloud storage web application that allows users to upload, manage, and share files securely. Built with React 19 and powered by Vite, this application provides a seamless user experience with features like drag-and-drop uploads, real-time search, file tagging, and social features like liking and favouriting files.

The application supports both public and private file sharing, making it perfect for personal file management or sharing resources with a community. With Google OAuth integration and traditional email/password authentication, users can quickly get started and begin managing their files.

### Key Highlights

- **Modern UI/UX**: Beautiful dark theme with smooth animations and responsive design
- **Secure Authentication**: Google OAuth 2.0 and JWT-based email/password authentication
- **File Management**: Upload, download, delete, and organize files with tags
- **Social Features**: Like files, view favourites, and discover public files from the community
- **Search & Filter**: Powerful search by filename or tags with multiple filter options
- **Responsive Design**: Works seamlessly on desktop, tablet, and mobile devices

---

## Screenshots

### Home Page - Public Files Discovery
<img width="1724" height="897" alt="Screenshot 2026-01-22 at 11 40 26 AM" src="https://github.com/user-attachments/assets/8b17d04f-b627-4cdc-9b3e-09eb11643a6f" />


### File Detail View
<img width="1726" height="895" alt="Screenshot 2026-01-22 at 11 41 38 AM" src="https://github.com/user-attachments/assets/7d42d935-d5e0-48d4-a339-41f3c7ce3b13" />

### My Files - Personal Dashboard
<img width="1727" height="914" alt="Screenshot 2026-01-22 at 11 40 15 AM" src="https://github.com/user-attachments/assets/fd42fbf2-971e-4d7d-a1a5-a7225b49e210" />


### Login Page
<img width="1726" height="904" alt="Screenshot 2026-01-22 at 11 42 08 AM" src="https://github.com/user-attachments/assets/67756f6c-66d5-4458-bf33-6c800ca2e378" />


### Profile Page
<img width="1724" height="913" alt="Screenshot 2026-01-22 at 11 41 55 AM" src="https://github.com/user-attachments/assets/87703098-e0d8-4764-85d5-8f00dc525348" />


---

## Features

### Public Features (No Login Required)

| Feature | Description |
|---------|-------------|
| **Browse Public Files** | Discover files shared by the community in a beautiful grid or list view |
| **Search Files** | Search by filename or tags with instant results |
| **Filter & Sort** | Filter by file type (images, videos, documents, etc.) and sort by date, name, size, likes, or views |
| **View File Details** | See file metadata, tags, owner information, and preview images |
| **Download Files** | Download any public file |

### Authenticated User Features

| Feature | Description |
|---------|-------------|
| **Upload Files** | Drag-and-drop or click to upload with progress tracking |
| **Custom Filenames** | Rename files during upload |
| **Tag Management** | Add up to 10 tags per file (max 20 characters each) |
| **Privacy Control** | Toggle files between public and private visibility |
| **File Management** | View, edit, and delete your uploaded files |
| **Like & Favourite** | Like files and access them quickly from your Favourites page |
| **Profile Dashboard** | View your storage statistics, total files, and views |

### Search & Discovery

- **Search Types**: Switch between filename and tag search
- **File Type Filters**: All, Images, Videos, Audio, Documents, Archives
- **Sort Options**: Newest, Oldest, Name (A-Z/Z-A), Size, Most Liked, Most Viewed
- **Debounced Search**: Optimized search with 300ms debounce
- **Server-side Filtering**: Efficient filtering handled by the backend

### UI/UX Features

- **Grid & List Views**: Toggle between visual grid and detailed list layouts
- **Infinite Scroll**: Seamless pagination as you scroll
- **Skeleton Loading**: Beautiful loading states for better perceived performance
- **Error Handling**: Graceful error states with retry options
- **Keyboard Shortcuts**: Press `Escape` to close modals
- **Persistent Preferences**: View mode saved in localStorage

---

## Tech Stack

### Frontend

| Technology | Version | Purpose |
|------------|---------|---------|
| **React** | 19.2.0 | UI library with hooks and functional components |
| **React Router DOM** | 7.12.0 | Client-side routing and navigation |
| **Tailwind CSS** | 4.1.18 | Utility-first CSS framework |
| **Vite** | 7.2.4 | Next-generation build tool with HMR |

### Authentication

| Technology | Purpose |
|------------|---------|
| **@react-oauth/google** | Google OAuth 2.0 integration |
| **JWT** | JSON Web Token for session management |

### Development Tools

| Tool | Purpose |
|------|---------|
| **ESLint** | Code linting and style enforcement |
| **Vite Plugin React** | Fast Refresh for development |

---

## Project Structure

```
s3-storage-ui/
├── public/                     # Static assets
├── src/
│   ├── assets/                 # Images and static files
│   │   ├── Logo.png           # Application logo
│   │   ├── 3copy2.png         # Login background
│   │   └── BG_Circle.png      # Animated element
│   │
│   ├── components/             # React components
│   │   ├── auth/              # Authentication components
│   │   │   ├── AuthTabs.jsx   # Login/Signup tab switcher
│   │   │   ├── FormInput.jsx  # Reusable form input
│   │   │   ├── GoogleLoginButton.jsx
│   │   │   ├── LoginForm.jsx
│   │   │   ├── SignupForm.jsx
│   │   │   └── index.js
│   │   │
│   │   ├── common/            # Shared components
│   │   │   ├── ErrorBoundary.jsx
│   │   │   ├── LazyImage.jsx  # Lazy-loaded images
│   │   │   ├── TagInput.jsx   # Tag input component
│   │   │   ├── TagDisplay.jsx # Tag display component
│   │   │   └── index.js
│   │   │
│   │   ├── files/             # File-related components
│   │   │   ├── FileCard.jsx   # Single file card
│   │   │   ├── FileDetailModal.jsx
│   │   │   ├── FileGrid.jsx   # Grid/List view
│   │   │   ├── FileListView.jsx
│   │   │   └── index.js
│   │   │
│   │   ├── layout/            # Layout components
│   │   │   ├── Header.jsx     # Navigation header
│   │   │   ├── MainLayout.jsx # Page wrapper
│   │   │   ├── UploadModal.jsx
│   │   │   └── index.js
│   │   │
│   │   └── search/            # Search components
│   │       ├── SearchFilters.jsx
│   │       └── index.js
│   │
│   ├── context/               # React Context providers
│   │   ├── AuthContext.jsx    # Authentication state
│   │   ├── FileContext.jsx    # File operations state
│   │   └── SearchContext.jsx  # Search & filter state
│   │
│   ├── hooks/                 # Custom React hooks
│   │   └── useIntersectionObserver.js
│   │
│   ├── pages/                 # Page components
│   │   ├── AuthPage.jsx
│   │   ├── FileDetailPage.jsx
│   │   ├── HomePage.jsx
│   │   ├── LoginPage.jsx
│   │   └── NotFoundPage.jsx
│   │
│   ├── services/              # API integration
│   │   ├── authService.js     # Auth API calls
│   │   └── fileService.js     # File API calls
│   │
│   ├── App.jsx                # Main app with routes
│   ├── main.jsx               # Entry point
│   └── index.css              # Global styles
│
├── .env                       # Environment variables
├── .env.example               # Environment template
├── index.html                 # HTML template
├── package.json               # Dependencies
├── vite.config.js             # Vite configuration
├── eslint.config.js           # ESLint configuration
└── README.md                  # This file
```

---

## Prerequisites

Before you begin, ensure you have the following installed:

- **Node.js** (v18.0.0 or higher)
- **npm** (v9.0.0 or higher) or **yarn** (v1.22.0 or higher)
- **Git** (for cloning the repository)

### Backend Requirements

This frontend application requires a compatible backend API. The backend should provide:

- File upload/download endpoints
- User authentication (Google OAuth & Email/Password)
- File metadata management
- Like/Unlike functionality
- Tag management

---

## Installation

### 1. Clone the Repository

```bash
git clone https://github.com/Prashant0664/Your-Ultimate-Storage.git
cd s3-storage-ui
```

### 2. Install Dependencies

Using npm:
```bash
npm install
```

Using yarn:
```bash
yarn install
```

### 3. Configure Environment Variables

Create a `.env` file in the root directory:

```bash
cp .env.example .env
```

Edit the `.env` file with your configuration (see [Environment Variables](#environment-variables) section).

### 4. Start the Development Server

```bash
npm run dev
```

The application will be available at `http://localhost:5173`.

---

## Environment Variables

Create a `.env` file in the root directory with the following variables:

```env
# Google OAuth Configuration
VITE_GOOGLE_CLIENT_ID=your-google-client-id.apps.googleusercontent.com

# Backend API Configuration
VITE_API_BASE_URL=http://localhost:9090/api/v1

# Gateway Base URL (for thumbnails and file serving)
VITE_GATEWAY_BASE_URL=http://localhost:9090
```

### Variable Descriptions

| Variable | Required | Description |
|----------|----------|-------------|
| `VITE_GOOGLE_CLIENT_ID` | Yes | Your Google OAuth 2.0 Client ID from Google Cloud Console |
| `VITE_API_BASE_URL` | Yes | Base URL for the backend API endpoints |
| `VITE_GATEWAY_BASE_URL` | Yes | Base URL for file serving and thumbnails |

### Setting up Google OAuth

1. Go to the [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select an existing one
3. Navigate to **APIs & Services** > **Credentials**
4. Click **Create Credentials** > **OAuth Client ID**
5. Select **Web application** as the application type
6. Add your development URL to **Authorized JavaScript origins** (e.g., `http://localhost:5173`)
7. Copy the Client ID and add it to your `.env` file

---

## Running the Application

### Development Mode

```bash
npm run dev
```

This starts the development server with Hot Module Replacement (HMR) at `http://localhost:5173`.

### Production Build

```bash
npm run build
```

This creates an optimized production build in the `dist/` directory.

### Preview Production Build

```bash
npm run preview
```

This serves the production build locally for testing.

### Linting

```bash
npm run lint
```

This runs ESLint to check for code quality issues.

---

## Usage Guide

### Getting Started

1. **Browse Public Files**: Visit the homepage to see publicly shared files
2. **Search Files**: Use the search bar to find files by name or tag
3. **Filter Results**: Use the filter dropdowns to narrow down results
4. **Sign In**: Click "Sign In" to access additional features

### Uploading Files

1. Click the **Upload** button in the header
2. Drag and drop a file or click to browse
3. (Optional) Enter a custom filename
4. (Optional) Add tags for better organization
5. Choose visibility: **Public** or **Private**
6. Click **Upload** and wait for completion

### Managing Your Files

1. Navigate to **My Files** from the profile menu
2. Click on any file to view details
3. In the detail modal, you can:
   - Toggle visibility (public/private)
   - Edit tags
   - Download the file
   - Delete the file

### Using Tags

- Tags help organize and discover files
- Maximum 10 tags per file
- Each tag can be up to 20 characters
- Tags support: letters, numbers, hyphens, and underscores
- Click on a tag to search for files with that tag

### Favourites

1. Click the heart icon on any file to like it
2. Access your liked files from **Favourites** in the profile menu
3. Unlike a file by clicking the heart icon again

---

## API Reference

### Base URL

```
VITE_API_BASE_URL (default: http://localhost:9090/api/v1)
```

### Authentication Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/auth/google` | Authenticate with Google ID Token |
| `POST` | `/auth/login` | Login with email and password |
| `POST` | `/auth/signup` | Register a new user |

### File Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/files/public/paginated` | Get paginated public files |
| `GET` | `/files/public/filtered` | Get filtered public files |
| `GET` | `/files/my-files/paginated` | Get user's files (auth required) |
| `GET` | `/files/my-files/filtered` | Get filtered user files (auth required) |
| `GET` | `/files/liked/paginated` | Get liked files (auth required) |
| `POST` | `/files/upload` | Upload a file (auth required) |
| `DELETE` | `/files/{fileId}` | Delete a file (auth required) |
| `PATCH` | `/files/{fileId}/visibility` | Toggle file visibility (auth required) |
| `PATCH` | `/files/{fileId}/tags` | Update file tags (auth required) |
| `GET` | `/files/download/{fileId}` | Download a file |

### Like Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/files/{fileId}/like` | Like a file (auth required) |
| `DELETE` | `/files/{fileId}/like` | Unlike a file (auth required) |
| `GET` | `/files/{fileId}/likes/count` | Get like count |

### Query Parameters for Filtered Endpoints

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `page` | number | 0 | Page number (0-indexed) |
| `size` | number | 20 | Items per page |
| `fileType` | string | "all" | Filter: all, image, video, audio, document, archive |
| `sortBy` | string | "newest" | Sort: newest, oldest, name_asc, name_desc, size_asc, size_desc, most_liked, most_viewed |
| `search` | string | - | Search query |
| `searchType` | string | "filename" | Search type: filename, tag |

---

## Authentication

### Authentication Flow

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   User      │     │   Frontend  │     │   Backend   │
└──────┬──────┘     └──────┬──────┘     └──────┬──────┘
       │                   │                   │
       │ Click Login       │                   │
       │──────────────────>│                   │
       │                   │                   │
       │                   │ Google OAuth      │
       │                   │──────────────────>│
       │                   │                   │
       │                   │ Verify & JWT      │
       │                   │<──────────────────│
       │                   │                   │
       │                   │ Store Token       │
       │                   │ (localStorage)    │
       │                   │                   │
       │ Authenticated     │                   │
       │<──────────────────│                   │
       │                   │                   │
```

### Token Storage

- JWT tokens are stored in `localStorage`
- Tokens are automatically included in API requests via the `Authorization` header
- User data (email, name, picture) is also stored for UI display

### Protected Routes

The following routes require authentication:

| Route | Description |
|-------|-------------|
| `/my-files` | User's uploaded files |
| `/profile` | User profile and statistics |
| `/favourites` | Liked files |

Unauthenticated users are redirected to `/login`.

---

## State Management

The application uses React Context API for global state management, organized into three main contexts:

### AuthContext

Manages authentication state and user information.

```javascript
// Available values
{
  user,              // Current user object { email, name, pictureUrl }
  isAuthenticated,   // Boolean auth status
  loading,           // Auth check in progress
  error,             // Auth error message
  login,             // Email/password login function
  loginWithGoogle,   // Google OAuth function
  signup,            // Registration function
  logout,            // Logout function
  clearError         // Clear error messages
}
```

### FileContext

Manages file data and CRUD operations.

```javascript
// Available values
{
  // Public files
  publicFiles, isLoadingPublic, publicError, hasMorePublic,

  // User files
  userFiles, isLoadingUser, userError, hasMoreUser,

  // Favourites
  favouriteFiles, isLoadingFavourites, favouritesError,

  // Upload
  isUploading, uploadProgress, uploadError,

  // Functions
  fetchPublicFilesFiltered, fetchUserFilesFiltered,
  uploadFile, deleteFile, updateVisibility, updateFileTags,
  toggleLike, downloadFile, loadMorePublic, loadMoreUser
}
```

### SearchContext

Manages search, filter, and view preferences.

```javascript
// Available values
{
  searchQuery,       // Current search text
  searchType,        // 'filename' or 'tag'
  fileType,          // File type filter
  sortBy,            // Sort option
  viewMode,          // 'grid' or 'list'
  hasQuery,          // Boolean: has active search
  hasActiveFilters,  // Boolean: has active filters

  // Functions
  setSearchQuery, setSearchTypeFilter,
  setFileTypeFilter, setSortByFilter,
  clearFilters, setViewMode, toggleViewMode
}
```

---

## Component Architecture

### Layout Components

```
MainLayout
├── Header
│   ├── Logo
│   ├── SearchBar
│   ├── SearchTypeToggle
│   ├── UploadButton
│   └── ProfileMenu
└── Outlet (Page Content)
```

### File Display Components

```
FileGrid
├── SearchFilters
├── ViewModeToggle
├── FileCard (Grid) / FileListView (List)
│   ├── Thumbnail
│   ├── FileInfo
│   ├── TagDisplay
│   └── Actions (Like, Download, etc.)
├── LoadingSkeletons
├── EmptyState
└── ErrorState
```

### Modal Components

```
FileDetailModal
├── FilePreview
├── MetadataDisplay
├── TagEditor (owner only)
├── VisibilityToggle (owner only)
└── ActionButtons

UploadModal
├── DropZone
├── FilePreview
├── FilenameInput
├── TagInput
├── VisibilityToggle
└── UploadProgress
```

---

## Styling

### Theme

The application uses a dark theme with the following color palette:

| Element | Colors |
|---------|--------|
| Background | Black to zinc-900 gradient |
| Cards | zinc-900 with zinc-800 borders |
| Text | White (primary), zinc-400 (secondary), zinc-500 (muted) |
| Accents | Blue, green, red for states |
| Buttons | White (primary), zinc-800 (secondary) |

### Responsive Breakpoints

| Breakpoint | Width | Use Case |
|------------|-------|----------|
| `sm` | 640px | Small tablets, large phones |
| `md` | 768px | Tablets |
| `lg` | 1024px | Small laptops |
| `xl` | 1280px | Desktops |
| `2xl` | 1536px | Large screens |

### CSS Classes

The project uses Tailwind CSS utilities. Key patterns:

```css
/* Card styling */
bg-zinc-900/50 border border-zinc-800 rounded-xl

/* Button primary */
bg-white text-black font-medium rounded-lg hover:bg-zinc-200

/* Button secondary */
bg-zinc-800 text-white border border-zinc-700 rounded-lg hover:bg-zinc-700

/* Input styling */
bg-zinc-900 border border-zinc-800 rounded-xl text-white placeholder-zinc-500
```

---

## Build & Deployment

### Production Build

```bash
npm run build
```

This generates optimized files in the `dist/` directory:

```
dist/
├── index.html
├── assets/
│   ├── index-[hash].js      # Main JavaScript bundle
│   ├── index-[hash].css     # Compiled CSS
│   └── [assets with hashes] # Images and other assets
```

### Deployment Options

#### Static Hosting (Recommended)

Deploy the `dist/` folder to any static hosting service:

- **Vercel**: `vercel --prod`
- **Netlify**: Drag and drop `dist/` folder
- **GitHub Pages**: Use `gh-pages` package
- **AWS S3**: Upload to S3 bucket with CloudFront

#### Docker

```dockerfile
# Dockerfile
FROM node:18-alpine as build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

```bash
docker build -t s3-storage-ui .
docker run -p 80:80 s3-storage-ui
```

### Environment Variables in Production

For production deployments, ensure environment variables are set in your hosting platform:

- **Vercel**: Project Settings > Environment Variables
- **Netlify**: Site Settings > Build & Deploy > Environment
- **Docker**: Use `--env-file` or `-e` flags

---

## Troubleshooting

### Common Issues

#### "Invalid Google Client ID" Error

- Ensure `VITE_GOOGLE_CLIENT_ID` is correctly set in `.env`
- Verify the Client ID in Google Cloud Console
- Check that your domain is in Authorized JavaScript origins

#### API Connection Errors

- Verify `VITE_API_BASE_URL` points to a running backend
- Check CORS configuration on the backend
- Ensure the backend is accessible from your network

#### Files Not Uploading

- Check file size limits on the backend
- Verify authentication token is valid
- Check browser console for detailed errors

#### Thumbnails Not Loading

- Verify `VITE_GATEWAY_BASE_URL` is correct
- Check that the backend is serving thumbnails
- Inspect network requests for 404 errors

### Debug Mode

Open browser Developer Tools (F12) to:

- View console logs for errors
- Inspect network requests
- Check localStorage for auth tokens
- Monitor React component state

---

## Contributing

We welcome contributions! Please follow these steps:

### 1. Fork the Repository

Click the "Fork" button at the top right of this page.

### 2. Clone Your Fork

```bash
git clone https://github.com/Prashant0664/Your-Ultimate-Storage.git
cd s3-storage-ui
```

### 3. Create a Feature Branch

```bash
git checkout -b feature/your-feature-name
```

### 4. Make Your Changes

- Follow the existing code style
- Write meaningful commit messages
- Add tests if applicable

### 5. Run Linting

```bash
npm run lint
```

### 6. Commit Your Changes

```bash
git add .
git commit -m "feat: add your feature description"
```

### 7. Push to Your Fork

```bash
git push origin feature/your-feature-name
```

### 8. Create a Pull Request

Go to the original repository and click "New Pull Request".

### Commit Message Guidelines

Follow the [Conventional Commits](https://www.conventionalcommits.org/) specification:

| Prefix | Purpose |
|--------|---------|
| `feat:` | New feature |
| `fix:` | Bug fix |
| `docs:` | Documentation changes |
| `style:` | Code style changes (formatting, etc.) |
| `refactor:` | Code refactoring |
| `test:` | Adding or updating tests |
| `chore:` | Maintenance tasks |

---

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## Acknowledgments

- [React](https://reactjs.org/) - UI library
- [Vite](https://vitejs.dev/) - Build tool
- [Tailwind CSS](https://tailwindcss.com/) - CSS framework
- [Google OAuth](https://developers.google.com/identity) - Authentication
- [Heroicons](https://heroicons.com/) - Icons

---

## Author

**Prashant Thakran**

- GitHub: [@Prashant0664](https://github.com/Prashant0664)

---

<div align="center">

**Built by Prashant Thakran**

[Report Bug](https://github.com/Prashant0664/Your-Ultimate-Storage/issues) | [Request Feature](https://github.com/Prashant0664/Your-Ultimate-Storage/issues)

</div>
