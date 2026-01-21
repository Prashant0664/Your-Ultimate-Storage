# YouTube-Style Homepage Implementation Plan

**Project:** S3 Storage UI
**Created:** 2026-01-10
**Status:** Planning Phase

---

## Overview

Transform the S3 Storage UI into a YouTube-style discovery platform where users can browse public files, search content, upload files, and manage their private storage.

---

## Phase 1: Route & Page Structure Refactoring

### 1.1 Rename & Restructure Pages

| Current | New | Route |
|---------|-----|-------|
| `AuthPage.jsx` | `LoginPage.jsx` | `/login` |
| `Dashboard` (in App.jsx) | `HomePage.jsx` | `/` (default) |
| - | `ProfilePage.jsx` | `/profile` |
| - | `MyFilesPage.jsx` | `/my-files` |

### 1.2 Updated Route Configuration

```
/                  → HomePage (public, shows discovery feed)
/login             → LoginPage (public, Google OAuth)
/profile           → ProfilePage (protected)
/my-files          → MyFilesPage (protected, private files)
/file/:id          → FileDetailPage (public/private based on file)
```

### 1.3 File Structure (Phase 1)

```
src/
├── components/
│   ├── auth/                    # Existing auth components
│   │   ├── GoogleLoginButton.jsx
│   │   └── ...
│   └── layout/                  # NEW
│       ├── Header.jsx           # Main navigation header
│       ├── SearchBar.jsx        # Search input component
│       ├── ProfileMenu.jsx      # Profile dropdown
│       └── MainLayout.jsx       # Layout wrapper
├── pages/
│   ├── LoginPage.jsx            # Renamed from AuthPage
│   ├── HomePage.jsx             # NEW - Discovery feed
│   ├── ProfilePage.jsx          # NEW - User profile
│   └── MyFilesPage.jsx          # NEW - Private files
├── context/
│   ├── AuthContext.jsx          # Existing
│   └── SearchContext.jsx        # NEW - Global search state
└── App.jsx                      # Updated routes
```

---

## Phase 2: Global State & Context Setup

### 2.1 Search Context

```javascript
// SearchContext will manage:
- searchQuery: string
- searchResults: File[]
- isSearching: boolean
- setSearchQuery: (query) => void
- clearSearch: () => void
```

### 2.2 File Context (New)

```javascript
// FileContext will manage:
- publicFiles: File[]           // Discovery feed
- userFiles: File[]             // User's private files
- isLoading: boolean
- fetchPublicFiles: () => void
- fetchUserFiles: () => void
- uploadFile: (file, metadata) => void
```

### 2.3 State Flow Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                        App.jsx                                   │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │                   AuthProvider                           │    │
│  │  ┌─────────────────────────────────────────────────┐    │    │
│  │  │              SearchProvider                      │    │    │
│  │  │  ┌─────────────────────────────────────────┐    │    │    │
│  │  │  │            FileProvider                  │    │    │    │
│  │  │  │                                          │    │    │    │
│  │  │  │   ┌──────────────────────────────┐      │    │    │    │
│  │  │  │   │         MainLayout            │      │    │    │    │
│  │  │  │   │   ┌────────────────────┐     │      │    │    │    │
│  │  │  │   │   │      Header        │     │      │    │    │    │
│  │  │  │   │   │  (uses all contexts)│     │      │    │    │    │
│  │  │  │   │   └────────────────────┘     │      │    │    │    │
│  │  │  │   │   ┌────────────────────┐     │      │    │    │    │
│  │  │  │   │   │   Page Content     │     │      │    │    │    │
│  │  │  │   │   └────────────────────┘     │      │    │    │    │
│  │  │  │   └──────────────────────────────┘      │    │    │    │
│  │  │  └─────────────────────────────────────────┘    │    │    │
│  │  └─────────────────────────────────────────────────┘    │    │
│  └─────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────┘
```

---

## Phase 3: Navigation Header Implementation

### 3.1 Header Layout

```
┌─────────────────────────────────────────────────────────────────────────┐
│ [Logo]                    [═══ Search Bar ═══]           [Upload] [👤] │
│                                                                         │
│ Left Section              Center Section                 Right Section  │
└─────────────────────────────────────────────────────────────────────────┘
```

### 3.2 Header Components

**Left Section:**
- Logo (clickable, navigates to `/`)
- App name "Your Ultimate Storage"

**Center Section:**
- SearchBar component
- Search icon
- Clear button (when text present)
- Debounced input (300ms)

**Right Section (Authenticated):**
- Upload button (opens modal)
- Profile picture (dropdown menu)

**Right Section (Not Authenticated):**
- "Sign In" button (navigates to `/login`)

### 3.3 Profile Dropdown Menu

```
┌─────────────────────┐
│ 👤 User Name        │
│    user@email.com   │
├─────────────────────┤
│ 📁 My Files         │ → /my-files
│ 👤 Profile          │ → /profile
├─────────────────────┤
│ 🚪 Sign Out         │
└─────────────────────┘
```

---

## Phase 4: File Grid & Card Components

### 4.1 File Grid Layout

```css
/* Responsive grid */
display: grid;
grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
gap: 24px;
padding: 24px;
```

### 4.2 File Card Component Structure

```
┌─────────────────────────────────┐
│                                 │
│     [Thumbnail / Preview]       │  ← 16:9 aspect ratio
│                                 │
├─────────────────────────────────┤
│ File Name.pdf                   │  ← Title (truncate if long)
│ 2.5 MB • John Doe               │  ← Size & Owner
│ [tag1] [tag2] [+3]              │  ← Tags (expandable)
└─────────────────────────────────┘
```

### 4.3 Card States

| State | Display |
|-------|---------|
| Loading | Skeleton shimmer animation |
| Hover | Slight scale up, shadow, show actions |
| Default | Static card with metadata |
| Error | Placeholder with retry option |

### 4.4 Thumbnail Types

| File Type | Thumbnail |
|-----------|-----------|
| Image | Actual image preview |
| PDF | First page preview |
| Video | Video frame snapshot |
| Audio | Waveform or audio icon |
| Document | File type icon |
| Other | Generic file icon |

---

## Phase 5: Search & Filtering

### 5.1 Search Flow

```
User Types → Debounce (300ms) → API Call → Update Results
     │                              │
     │                              ▼
     │                    ┌─────────────────┐
     │                    │ Search Service  │
     │                    │    (Backend)    │
     │                    └─────────────────┘
     │
     ▼
┌─────────────────────────────────────────────┐
│ searchQuery === ''                           │
│   ? Show Discovery Feed (public files)       │
│   : Show Search Results                      │
└─────────────────────────────────────────────┘
```

### 5.2 Search API Integration

```javascript
// Search endpoint
GET /api/files/search?q={query}&page={page}&limit={limit}

// Response
{
  files: File[],
  totalCount: number,
  page: number,
  totalPages: number
}
```

### 5.3 Filter Options (Future Enhancement)

- File type (images, documents, videos, etc.)
- Date range
- Size range
- Owner
- Tags

---

## Phase 6: Upload Modal

### 6.1 Upload Modal Layout

```
┌─────────────────────────────────────────────────────┐
│ Upload File                                    [X]  │
├─────────────────────────────────────────────────────┤
│                                                     │
│  ┌─────────────────────────────────────────────┐   │
│  │                                              │   │
│  │     📁 Drag & drop files here               │   │
│  │        or click to browse                    │   │
│  │                                              │   │
│  └─────────────────────────────────────────────┘   │
│                                                     │
│  File Name: [________________________]              │
│                                                     │
│  Tags:      [tag1] [tag2] [+ Add tag]              │
│                                                     │
│  Visibility: ○ Public  ● Private                   │
│                                                     │
│  ┌─────────────────────────────────────────────┐   │
│  │ file.pdf                          [Remove]  │   │
│  │ ████████████░░░░░░░░░░░░ 45%               │   │
│  └─────────────────────────────────────────────┘   │
│                                                     │
│                              [Cancel] [Upload]      │
└─────────────────────────────────────────────────────┘
```

### 6.2 Upload States

| State | UI |
|-------|-----|
| Empty | Drag & drop area |
| File Selected | Show file info, enable upload |
| Uploading | Progress bar, disable buttons |
| Success | Success message, close modal |
| Error | Error message, retry option |

### 6.3 Upload API Integration

```javascript
// Upload endpoint
POST /api/files/upload
Content-Type: multipart/form-data

// Body
- file: File
- name: string
- tags: string[]
- isPublic: boolean

// Response
{
  id: string,
  name: string,
  url: string,
  thumbnailUrl: string
}
```

---

## Phase 7: Performance Optimizations

### 7.1 Lazy Loading Images

```javascript
// Use Intersection Observer
- Only load thumbnails when card enters viewport
- Show placeholder/skeleton until loaded
- Use loading="lazy" attribute as fallback
```

### 7.2 Infinite Scroll / Pagination

```javascript
// Options:
1. Infinite scroll with Intersection Observer
2. "Load More" button
3. Traditional pagination

// Recommended: Infinite scroll for discovery, pagination for search
```

### 7.3 Caching Strategy

```javascript
// Cache public files list (short TTL: 5 min)
// Cache thumbnails aggressively (long TTL: 1 day)
// Use React Query or SWR for data fetching
```

---

## Phase 8: Security & Access Control

### 8.1 File Access Logic

```
User clicks file thumbnail
         │
         ▼
┌─────────────────┐
│ Is file public? │
└────────┬────────┘
         │
    ┌────┴────┐
    │         │
   YES        NO
    │         │
    ▼         ▼
┌───────┐  ┌─────────────────┐
│ Allow │  │ Is user logged  │
│ View  │  │ in & is owner?  │
└───────┘  └────────┬────────┘
                    │
               ┌────┴────┐
               │         │
              YES        NO
               │         │
               ▼         ▼
          ┌───────┐  ┌──────────────┐
          │ Allow │  │ Redirect to  │
          │ View  │  │ /login       │
          └───────┘  └──────────────┘
```

### 8.2 Download Flow

```
Authenticated User → Direct download from Coordinator Service
Guest User (public file) → Redirect to login OR allow anonymous download
Guest User (private file) → Redirect to login
```

---

## Implementation Phases Summary

### Phase 1: Foundation (Week 1)
- [ ] Rename AuthPage to LoginPage
- [ ] Create HomePage component
- [ ] Update routing (/ → HomePage, /login → LoginPage)
- [ ] Create MainLayout wrapper
- [ ] Create basic Header component

### Phase 2: State Management (Week 1)
- [ ] Create SearchContext
- [ ] Create FileContext
- [ ] Integrate contexts with App

### Phase 3: Header Implementation (Week 2)
- [ ] Implement SearchBar with debouncing
- [ ] Implement ProfileMenu dropdown
- [ ] Implement Upload button
- [ ] Conditional rendering (auth state)

### Phase 4: File Grid (Week 2-3)
- [ ] Create FileCard component
- [ ] Create FileGrid component
- [ ] Implement skeleton loading
- [ ] Create thumbnail components for different file types

### Phase 5: Search Integration (Week 3)
- [ ] Connect SearchBar to SearchContext
- [ ] Implement search API integration
- [ ] Dynamic view switching (discovery/search)

### Phase 6: Upload Feature (Week 3-4)
- [ ] Create UploadModal component
- [ ] Implement drag & drop
- [ ] Implement file upload with progress
- [ ] Add metadata form (name, tags, visibility)

### Phase 7: Performance (Week 4)
- [ ] Implement lazy loading for images
- [ ] Add infinite scroll
- [ ] Optimize API calls

### Phase 8: Polish & Security (Week 4)
- [ ] Implement access control logic
- [ ] Add error handling
- [ ] Responsive design testing
- [ ] Cross-browser testing

---

## API Endpoints Required (Backend)

| Endpoint | Method | Description | Auth |
|----------|--------|-------------|------|
| `/api/files/public` | GET | Get public files (discovery) | No |
| `/api/files/search` | GET | Search files | No |
| `/api/files/my-files` | GET | Get user's files | Yes |
| `/api/files/upload` | POST | Upload file | Yes |
| `/api/files/:id` | GET | Get file details | Depends |
| `/api/files/:id/download` | GET | Download file | Depends |
| `/api/files/:id/thumbnail` | GET | Get thumbnail | No (public) |

---

## Component Hierarchy

```
App
├── AuthProvider
│   └── SearchProvider
│       └── FileProvider
│           └── Routes
│               ├── MainLayout
│               │   ├── Header
│               │   │   ├── Logo
│               │   │   ├── SearchBar
│               │   │   ├── UploadButton
│               │   │   └── ProfileMenu (or SignInButton)
│               │   └── <Outlet /> (page content)
│               │       ├── HomePage
│               │       │   ├── FileGrid
│               │       │   │   └── FileCard (multiple)
│               │       │   └── LoadingSkeletons
│               │       ├── MyFilesPage
│               │       │   └── FileGrid
│               │       └── ProfilePage
│               └── LoginPage (no MainLayout)
└── UploadModal (portal)
```

---

## Design Tokens (Dark Theme)

```css
/* Colors */
--bg-primary: #000000;
--bg-secondary: #0a0a0f;
--bg-card: #18181b;        /* zinc-900 */
--bg-hover: #27272a;       /* zinc-800 */

--text-primary: #ffffff;
--text-secondary: #a1a1aa; /* zinc-400 */
--text-muted: #71717a;     /* zinc-500 */

--border: #27272a;         /* zinc-800 */
--accent: #3b82f6;         /* blue-500 */

/* Spacing */
--header-height: 64px;
--grid-gap: 24px;
--card-radius: 12px;
```

---

## Questions to Clarify Before Implementation

1. **Thumbnail Service:** Is there an existing service that generates thumbnails, or should we use placeholder icons?

2. **Search Service:** What's the expected search endpoint and response format?

3. **File Types:** What file types are supported for upload?

4. **Storage Quota:** Should we display user's storage usage?

5. **Sharing:** Will there be a "Share" feature for files?

6. **Comments/Likes:** Any social features planned?

7. **Notifications:** Should users be notified of uploads/downloads?

---

## Next Steps

1. Review and approve this plan
2. Clarify open questions
3. Begin Phase 1 implementation
4. Set up API mocks for frontend development
