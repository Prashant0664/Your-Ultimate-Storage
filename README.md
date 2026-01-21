<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring%20Boot-4.0-green?style=for-the-badge&logo=springboot" alt="Spring Boot">
  <img src="https://img.shields.io/badge/React-19-blue?style=for-the-badge&logo=react" alt="React">
  <img src="https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker" alt="Docker">
</p>

# "Your Ultimate Storage" - Distributed File Storage System

A production-grade, distributed file storage system inspired by Amazon S3 and Google Cloud Storage. Built with microservices architecture, featuring content-addressable storage, automatic deduplication, fault tolerance, and a modern discovery-focused UI.

---

## Demo Video

<p align="center">
  <a href="https://www.youtube.com/watch?v=YOUR_VIDEO_ID"> //todo
    <img src="docs/screenshots/video-thumbnail.png" alt="Watch the Technical Demo Video" width="600">
  </a>
</p>

<p align="center">
  <strong>▶️ <a href="https://www.youtube.com/watch?v=YOUR_VIDEO_ID">Watch the Full Technical Demo Video</a></strong>
</p>

---

## Screenshots

<p align="center">
  <img src="docs/screenshots/grid-view.png" alt="Grid View - Discovery Page" width="45%">
  <img src="docs/screenshots/upload-modal.png" alt="Upload Modal with Tags" width="45%">
</p>

<p align="center">
  <img src="docs/screenshots/my-files.png" alt="My Files - List View" width="45%">
  <img src="docs/screenshots/search-results.png" alt="Search Results" width="45%">
</p>

---

## Table of Contents

- [Overview](#overview)
- [Key Features](#key-features)
  - [User Experience](#-user-experience)
  - [Backend & Distributed Systems](#️-backend--distributed-systems)
- [Tech Stack](#tech-stack)
- [System Architecture](#system-architecture)
- [System Design Highlights](#system-design-highlights)
- [Services Overview](#services-overview)
- [Getting Started](#getting-started)
- [API Reference](#api-reference)
- [Database Schema](#database-schema)
- [Configuration](#configuration)
- [Development](#development)
- [Testing](#testing)
- [Deployment](#deployment)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)
- [License](#license)

---

## Overview

"Your Ultimate Storage" is a distributed object storage system that provides:

- **Reliable Storage**: Files are chunked, hashed, and replicated across multiple storage nodes
- **Content Deduplication**: Identical files share physical storage using SHA-256 content addressing
- **Fault Tolerance**: Automatic failover when storage nodes go offline
- **Discovery Interface**: Browsing with thumbnails, likes, views, and tags
- **Full-Text Search**: Elasticsearch-powered search across filenames and tags

### Why this?

| Traditional Storage | "Your Ultimate Storage" |
|---------------------|------------|
| Single point of failure | Replicated across N nodes |
| Duplicate files waste space | Content-addressable deduplication |
| No built-in search | Elasticsearch full-text search |
| Basic file listing | Engagement metrics (views, likes) |
| Manual organization | Tag-based categorization |

---

## Key Features

### 🎨 User Experience

| Feature | Description |
|---------|-------------|
| **YouTube-Style Discovery** | Grid-based homepage with automated file snapshots (thumbnails) for visual browsing |
| **Intelligent Search** | Multi-match fuzzy search by filename and tags using Elasticsearch with boosting |
| **Dual Search Modes** | Toggle between filename search or tag search for precise results |
| **Advanced Privacy** | Granular Public/Private visibility toggles per file |
| **Social & Engagement** | Favorites/Likes system and real-time view counters |
| **Smart Sharing** | Secure, link-based file sharing with permission checks |
| **File Management** | Dynamic sorting (newest, oldest, size, likes, views), filtering by type, and dual List/Grid view modes |
| **Tag Organization** | Up to 10 tags per file for semantic categorization |
| **Auto Thumbnails** | Automatic preview generation for images, videos, PDFs, and documents |

### ⚙️ Backend & Distributed Systems

| Feature | Description |
|---------|-------------|
| **Zero-Downtime Resharding** | Consistent Hashing with virtual nodes allows adding/removing storage nodes without system downtime |
| **Content-Addressable Storage** | Inline SHA-256 deduplication ensures identical files occupy physical space only once |
| **Self-Healing & Reliability** | Automated replication (factor of 2) ensures data survives node failures |
| **Fault-Tolerant Downloads** | Automatic failover to healthy replicas when a storage node is offline |
| **Asynchronous Pipeline** | RabbitMQ-driven Snapshot Service for non-blocking thumbnail generation |
| **Event-Driven Architecture** | File uploads, tag updates, and thumbnails processed via message queues |
| **Polyglot Persistence** | Strategic use of MySQL (relational metadata), MongoDB (chunk maps), and Elasticsearch (search index) |
| **Service Discovery** | Netflix Eureka enables dynamic service registration and health monitoring |
| **API Gateway Pattern** | Centralized authentication, routing, and CORS handling |
| **Chunk-Based Storage** | Files split into 5MB chunks for efficient distribution and parallel operations |

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| **Frontend** | React 19, Tailwind CSS 4, React Router 7, [@react-oauth/google](https://www.npmjs.com/package/@react-oauth/google), Vite 7 |
| **Backend** | Java 21, Spring Boot 4.0, Spring Cloud 2025.1.0 |
| **Microservices** | Netflix Eureka (Service Discovery), Spring Cloud Gateway (API Gateway) |
| **Storage & DB** | MySQL 8.0, MongoDB (Latest), Elasticsearch 9.2 |
| **Messaging** | RabbitMQ 3 (with Management UI) |
| **Infrastructure** | Docker, Docker Compose |
| **Security** | OAuth2 (Google), JWT (HS256), Spring Security |

---

## System Architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              CLIENTS                                         │
│                    (React UI / Mobile App / CLI)                             │
└─────────────────────────────────────────────────────────────────────────────┘
                                      │
                                      ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                           API GATEWAY (:9090)                                │
│                    JWT Validation │ Rate Limiting │ Routing                  │
└─────────────────────────────────────────────────────────────────────────────┘
                                      │
           ┌──────────────────────────┼──────────────────────────┐
           ▼                          ▼                          ▼
┌─────────────────────┐   ┌─────────────────────┐   ┌─────────────────────┐
│  IDENTITY SERVICE   │   │ COORDINATOR SERVICE │   │   SEARCH SERVICE    │
│      (:8085)        │   │      (:8080)        │   │      (:8084)        │
│                     │   │                     │   │                     │
│  • User Management  │   │  • File Operations  │   │  • Full-text Search │
│  • JWT Generation   │   │  • Chunk Management │   │  • Tag Search       │
│  • Google OAuth     │   │  • Deduplication    │   │  • Elasticsearch    │
└─────────────────────┘   └─────────────────────┘   └─────────────────────┘
           │                          │                          │
           │                          ▼                          │
           │              ┌─────────────────────┐                │
           │              │  SNAPSHOT SERVICE   │                │
           │              │      (:8086)        │                │
           │              │                     │                │
           │              │  • Thumbnail Gen    │                │
           │              │  • Image/Video/PDF  │                │
           │              └─────────────────────┘                │
           │                          │                          │
           ▼                          ▼                          ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                           MESSAGE BROKER                                     │
│                         RabbitMQ (:5672)                                     │
│            file.upload.queue │ file.tag.update │ thumbnail.queue             │
└─────────────────────────────────────────────────────────────────────────────┘
                                      │
           ┌──────────────────────────┼──────────────────────────┐
           ▼                          ▼                          ▼
┌─────────────────────┐   ┌─────────────────────┐   ┌─────────────────────┐
│    STORAGE NODE 1   │   │    STORAGE NODE 2   │   │    STORAGE NODE 3   │
│      (:8081)        │   │      (:8082)        │   │      (:8083)        │
│                     │   │                     │   │                     │
│  • Chunk Storage    │   │  • Chunk Storage    │   │  • Chunk Storage    │
│  • Health Metrics   │   │  • Health Metrics   │   │  • Health Metrics   │
└─────────────────────┘   └─────────────────────┘   └─────────────────────┘
                                      │
┌─────────────────────────────────────────────────────────────────────────────┐
│                            DATA STORES                                       │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │    MySQL     │  │   MongoDB    │  │Elasticsearch │  │   Eureka     │     │
│  │   (:3306)    │  │   (:27017)   │  │   (:9200)    │  │   (:8761)    │     │
│  │              │  │              │  │              │  │              │     │
│  │ • Metadata   │  │ • Chunk Maps │  │ • Search     │  │ • Service    │     │
│  │ • Users      │  │ • Registry   │  │   Index      │  │   Discovery  │     │
│  │ • Likes      │  │              │  │              │  │              │     │
│  └──────────────┘  └──────────────┘  └──────────────┘  └──────────────┘     │
└─────────────────────────────────────────────────────────────────────────────┘
```

### Data Flow

#### Upload Flow
```
1. Client → API Gateway (JWT validation)
2. API Gateway → Coordinator Service
3. Coordinator:
   a. Create PENDING record in MySQL
   b. Split file into 5MB chunks
   c. Calculate SHA-256 hash for each chunk
   d. Check ChunkRegistry for existing chunks (DEDUPLICATION)
   e. Upload new chunks to Storage Nodes (replication factor = 2)
   f. Store chunk map in MongoDB
   g. Update status to ACTIVE in MySQL
   h. Publish FileUploadEvent to RabbitMQ
4. Search Service → Index file in Elasticsearch
5. Snapshot Service → Generate thumbnail
```

#### Download Flow
```
1. Client → API Gateway (JWT validation)
2. API Gateway → Coordinator Service
3. Coordinator:
   a. Fetch metadata from MySQL (check visibility/authorization)
   b. Fetch chunk map from MongoDB
   c. For each chunk:
      - Query Eureka for healthy storage nodes
      - Download chunk from available replica (FAULT TOLERANCE)
   d. Stream stitched file to client
   e. Increment view count
```

---

## System Design Highlights

> 💡 **This section explains the complex distributed systems problems solved in this project.**

### 1. Consistent Hashing for Node Selection

**Problem:** How do we distribute chunks across storage nodes evenly, and add/remove nodes without reshuffling all data?

**Solution:** Consistent Hashing with Virtual Nodes

```
┌─────────────────────────────────────────────────────────────────┐
│                    CONSISTENT HASH RING                         │
│                                                                 │
│                         Node-1 (VN1)                            │
│                              ●                                  │
│                         /         \                             │
│                   ●                   ●                         │
│              Node-3 (VN2)        Node-2 (VN1)                   │
│                   |                   |                         │
│                   ●                   ●                         │
│              Node-1 (VN2)        Node-3 (VN1)                   │
│                         \         /                             │
│                              ●                                  │
│                         Node-2 (VN2)                            │
│                                                                 │
│  Chunk Hash → Find next node clockwise → Store on that node    │
└─────────────────────────────────────────────────────────────────┘
```

- **Virtual Nodes** prevent data skew by giving each physical node multiple positions on the ring
- **Adding a node** only affects the chunks in one segment of the ring
- **Removing a node** redistributes only its chunks to the next node clockwise

### 2. SHA-256 Deduplication Flow

**Problem:** How do we avoid storing the same file content multiple times?

**Solution:** Content-Addressable Storage with Reference Counting

```
┌──────────────────────────────────────────────────────────────────────────┐
│                     DEDUPLICATION FLOW                                    │
│                                                                          │
│  User A uploads "report.pdf"              User B uploads same file       │
│         │                                          │                     │
│         ▼                                          ▼                     │
│  ┌──────────────┐                          ┌──────────────┐              │
│  │ Split into   │                          │ Split into   │              │
│  │ 5MB chunks   │                          │ 5MB chunks   │              │
│  └──────────────┘                          └──────────────┘              │
│         │                                          │                     │
│         ▼                                          ▼                     │
│  ┌──────────────┐                          ┌──────────────┐              │
│  │ SHA-256 Hash │                          │ SHA-256 Hash │              │
│  │ = abc123...  │                          │ = abc123...  │ (SAME!)      │
│  └──────────────┘                          └──────────────┘              │
│         │                                          │                     │
│         ▼                                          ▼                     │
│  ┌──────────────┐                          ┌──────────────┐              │
│  │ Check Chunk  │                          │ Check Chunk  │              │
│  │ Registry     │                          │ Registry     │              │
│  │ EXISTS? NO   │                          │ EXISTS? YES! │              │
│  └──────────────┘                          └──────────────┘              │
│         │                                          │                     │
│         ▼                                          ▼                     │
│  ┌──────────────┐                          ┌──────────────┐              │
│  │ Upload to    │                          │ Add reference│              │
│  │ Storage Nodes│                          │ (NO UPLOAD!) │              │
│  └──────────────┘                          └──────────────┘              │
│         │                                          │                     │
│         ▼                                          ▼                     │
│  ┌─────────────────────────────────────────────────────────────────┐     │
│  │                    CHUNK REGISTRY (MongoDB)                      │     │
│  │  {                                                               │     │
│  │    "_id": "abc123...",                                          │     │
│  │    "referencingFileIds": ["file-A", "file-B"],  ← Both files!   │     │
│  │    "nodeIds": ["node-1", "node-2"]                              │     │
│  │  }                                                               │     │
│  └─────────────────────────────────────────────────────────────────┘     │
│                                                                          │
│  RESULT: 2 files, 1 physical copy. Storage saved: 50%                   │
└──────────────────────────────────────────────────────────────────────────┘
```

- **Chunk-level deduplication**: Even partially similar files share common chunks
- **Reference counting**: Chunks are only deleted when no files reference them
- **Garbage collection safe**: `isOrphan()` check before physical deletion

### 3. JWT Authentication Flow

**Problem:** How does the API Gateway validate tokens and pass user identity to downstream services?

**Solution:** Shared Secret JWT Validation

```
┌──────────────────────────────────────────────────────────────────────────┐
│                     JWT AUTHENTICATION FLOW                              │
│                                                                          │
│  1. USER LOGIN                                                           │
│     ┌────────┐      Google OAuth      ┌─────────────────┐               │
│     │ Client │ ───────────────────────│ Identity Service │               │
│     └────────┘                        └─────────────────┘               │
│                                               │                          │
│                                     Sign JWT with SECRET                 │
│                                               │                          │
│                                               ▼                          │
│     ┌────────────────────────────────────────────────────────┐          │
│     │ JWT Token:                                              │          │
│     │ {                                                       │          │
│     │   "sub": "user@gmail.com",                             │          │
│     │   "role": "ROLE_USER",                                 │          │
│     │   "iat": 1705312000,                                   │          │
│     │   "exp": 1705398400                                    │          │
│     │ }                                                       │          │
│     │ Signed with: HS256 + JWT_SECRET                        │          │
│     └────────────────────────────────────────────────────────┘          │
│                                                                          │
│  2. API REQUEST                                                          │
│     ┌────────┐   Authorization: Bearer <token>   ┌─────────────┐        │
│     │ Client │ ──────────────────────────────────│ API Gateway │        │
│     └────────┘                                   └─────────────┘        │
│                                                         │                │
│                                         Verify JWT with SAME SECRET      │
│                                                         │                │
│                                                         ▼                │
│                                               ┌─────────────────┐        │
│                                               │ Extract email   │        │
│                                               │ from JWT claims │        │
│                                               └─────────────────┘        │
│                                                         │                │
│                                          Add X-User-Email header         │
│                                                         │                │
│                                                         ▼                │
│     ┌─────────────────────────────────────────────────────────────┐     │
│     │ Downstream Service receives:                                 │     │
│     │ Headers:                                                     │     │
│     │   X-User-Email: user@gmail.com                              │     │
│     │   Authorization: Bearer <token>                              │     │
│     └─────────────────────────────────────────────────────────────┘     │
│                                                                          │
│  KEY: API Gateway and Identity Service share the same JWT_SECRET        │
└──────────────────────────────────────────────────────────────────────────┘
```

- **Stateless**: No session storage required
- **Shared secret**: Gateway validates tokens without calling Identity Service
- **User context**: Email extracted and passed as header to downstream services

### 4. Fault Tolerance & Self-Healing

**Problem:** What happens when a storage node goes offline?

**Solution:** Replication + Eureka Health Checks + Fallback Logic

```
┌──────────────────────────────────────────────────────────────────────────┐
│                     FAULT TOLERANCE FLOW                                 │
│                                                                          │
│  NORMAL STATE:                                                           │
│     Chunk "abc123" stored on: [node-1, node-2]                          │
│                                                                          │
│  NODE-1 FAILS:                                                           │
│     ┌─────────┐         ┌─────────┐         ┌─────────┐                 │
│     │ Node-1  │   ✗     │ Node-2  │   ✓     │ Node-3  │                 │
│     │ OFFLINE │         │ HEALTHY │         │ HEALTHY │                 │
│     └─────────┘         └─────────┘         └─────────┘                 │
│                                                                          │
│  DOWNLOAD REQUEST:                                                       │
│     1. Coordinator fetches chunk map: ["node-1", "node-2"]              │
│     2. Query Eureka for node-1 → NOT FOUND                              │
│     3. Query Eureka for node-2 → FOUND, healthy                         │
│     4. Download chunk from node-2 → SUCCESS                             │
│                                                                          │
│  SELF-HEALING (Background):                                              │
│     1. Monitor detects node-1 offline                                   │
│     2. For each chunk on node-1:                                        │
│        - If replica count < desired (2)                                 │
│        - Replicate to new node (node-3)                                 │
│     3. Update ChunkRegistry: ["node-2", "node-3"]                       │
│                                                                          │
│  NODE-1 RECOVERS:                                                        │
│     - Re-registers with Eureka                                          │
│     - Old chunks still valid (content-addressed)                        │
│     - Participates in new uploads                                       │
└──────────────────────────────────────────────────────────────────────────┘
```

---

## Services Overview

### 1. API Gateway (Port 9090)
The entry point for all client requests.

**Responsibilities:**
- JWT token validation using shared secret
- Request routing to downstream services
- Adding `X-User-Email` header after authentication
- CORS handling for frontend

**Routes:**
| Path | Service |
|------|---------|
| `/api/v1/auth/*` | Identity Service |
| `/api/v1/files/*` | Coordinator Service |
| `/api/v1/search/*` | Search Service |

---

### 2. Identity Service (Port 8085)
Handles user authentication and authorization.

**Features:**
- Google OAuth 2.0 integration
- JWT token generation (HS256)
- User profile management
- Role-based access control

**Database:** MySQL (`identity_db`)

---

### 3. Coordinator Service (Port 8080)
The brain of the storage system.

**Responsibilities:**
- File upload/download orchestration
- Chunk distribution with consistent hashing
- SHA-256 deduplication logic
- Metadata management (MySQL)
- Chunk mapping (MongoDB)
- Visibility and access control
- Like/unlike functionality
- Tag management

**Databases:**
- MySQL (`s3_metadata`) - File metadata, likes
- MongoDB (`s3_chunks`) - Chunk maps, registry

---

### 4. Storage Node Service (Ports 8081-8083)
Stateless chunk storage workers.

**Features:**
- Store and retrieve chunks by SHA-256 hash
- Report health and disk metrics to Eureka
- Content-addressable filesystem layout

**Storage:** Local filesystem (`/data/chunks`)

---

### 5. Search Service (Port 8084)
Elasticsearch-powered search.

**Features:**
- Real-time indexing via RabbitMQ events
- Filename search with fuzzy matching
- Tag-based search
- Multi-field search with field boosting

**Database:** Elasticsearch

---

### 6. Snapshot Service (Port 8086)
Generates visual previews asynchronously.

**Supported Types:**
| Content Type | Processing |
|--------------|------------|
| Images | Resize to 200x200, compress |
| Videos | Extract frame at 1 second |
| PDFs | Render first page as image |
| Documents | Generate file-type icon |

**Integration:** Listens to `FileUploadEvent` from RabbitMQ

---

### 7. Eureka Server (Port 8761)
Service discovery and registry.

**Features:**
- Service health monitoring (heartbeats)
- Dynamic service lookup for load balancing
- Dashboard for monitoring registered services

---

## Getting Started

### Prerequisites

| Requirement | Version | Notes |
|-------------|---------|-------|
| Docker Desktop | v24+ | With Docker Compose |
| Java | 21 | For local development |
| Maven | 3.9+ | For building |
| Node.js | 20+ | For frontend |
| RAM | 8GB+ | Elasticsearch needs memory |
| Google Cloud Console | - | For OAuth Client ID |

### Quick Start

```bash
# 1. Clone the repository
git clone https://github.com/Prashant0664/Your-Ultimate-Storage.git
cd Your-Ultimate-Storage

# 2. Configure environment variables
# Edit docker-compose.yaml or create .env file:
#   - JWT_SECRET: Your 256-bit secret key
#   - GOOGLE_CLIENT_ID: From Google Cloud Console
#   - GOOGLE_CLIENT_SECRET: From Google Cloud Console

# 3. Build all services
./build-all.sh
# OR manually:
cd common-project-lib && mvn clean install -DskipTests && cd ..
cd coordinator-service && mvn clean package -DskipTests && cd ..
cd identity-service && mvn clean package -DskipTests && cd ..
cd search-service && mvn clean package -DskipTests && cd ..
cd snapshot-service && mvn clean package -DskipTests && cd ..
cd storage-node-service && mvn clean package -DskipTests && cd ..
cd api-gateway && mvn clean package -DskipTests && cd ..
cd eureka-server && mvn clean package -DskipTests && cd ..

# 4. Launch the entire cluster
docker-compose up --build

# 5. Wait for services to be healthy (2-3 minutes)
# Check Eureka dashboard: http://localhost:8761

# 6. Start the frontend
cd s3-storage-ui
npm install
npm run dev
```

### Access Points

| Service | URL | Credentials |
|---------|-----|-------------|
| **Frontend** | http://localhost:5173 | Google Sign-In |
| **API Gateway** | http://localhost:9090 | JWT Token |
| **Eureka Dashboard** | http://localhost:8761 | - |
| **RabbitMQ Management** | http://localhost:15672 | guest / guest |
| **Kibana** | http://localhost:5601 | - |
| **Elasticsearch** | http://localhost:9200 | - |

---

## API Reference

### Authentication

All protected endpoints require:
```
Authorization: Bearer <jwt_token>
```

### File Operations

#### Upload File
```bash
curl -X POST http://localhost:9090/api/v1/files/upload \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@document.pdf" \
  -F "isPublic=true" \
  -F "tags=work,invoice,2024" \
  -F "fileName=Q4-Invoice.pdf"
```

#### Download File
```bash
curl http://localhost:9090/api/v1/files/download/{fileId} \
  -H "Authorization: Bearer $TOKEN" \
  -o downloaded-file.pdf
```

#### List Public Files (with Filters)
```bash
curl "http://localhost:9090/api/v1/files/public/filtered?page=0&size=20&fileType=image&sortBy=newest&search=vacation&searchType=tag"
```

**Parameters:**
| Parameter | Type | Default | Options |
|-----------|------|---------|---------|
| page | int | 0 | 0-indexed |
| size | int | 20 | 1-100 |
| fileType | string | all | all, image, video, audio, document, archive |
| sortBy | string | newest | newest, oldest, name_asc, name_desc, size_asc, size_desc, most_liked, most_viewed |
| search | string | - | Search query |
| searchType | string | filename | filename, tag |

#### Update Visibility
```bash
curl -X PATCH "http://localhost:9090/api/v1/files/{fileId}/visibility?isPublic=true" \
  -H "Authorization: Bearer $TOKEN"
```

#### Update Tags
```bash
curl -X PATCH http://localhost:9090/api/v1/files/{fileId}/tags \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '["work", "invoice", "q4-2024"]'
```

#### Like/Unlike File
```bash
# Like
curl -X POST http://localhost:9090/api/v1/files/{fileId}/like \
  -H "Authorization: Bearer $TOKEN"

# Unlike
curl -X DELETE http://localhost:9090/api/v1/files/{fileId}/like \
  -H "Authorization: Bearer $TOKEN"
```

### Search Operations

#### Search by Filename
```bash
curl "http://localhost:9090/api/v1/search/public?name=report"
```

#### Advanced Search (Filename + Tags)
```bash
curl "http://localhost:9090/api/v1/search/public/advanced?query=invoice"
```

#### Search by Tag
```bash
curl "http://localhost:9090/api/v1/search/public/tag?tag=work"
```

---

## Database Schema

### MySQL - File Metadata

```sql
CREATE TABLE file_metadata (
    file_id VARCHAR(36) PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    total_size BIGINT NOT NULL,
    content_type VARCHAR(100),
    owner_email VARCHAR(255) NOT NULL,
    is_public BOOLEAN DEFAULT FALSE,
    view_count BIGINT DEFAULT 0,
    thumbnail_id VARCHAR(36),
    status ENUM('PENDING', 'ACTIVE', 'DELETED'),
    tags JSON,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE file_likes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_id VARCHAR(36) NOT NULL,
    user_email VARCHAR(255) NOT NULL,
    liked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_like (file_id, user_email)
);

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    name VARCHAR(255),
    picture_url TEXT,
    role VARCHAR(50) DEFAULT 'ROLE_USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### MongoDB - Chunk Registry

```javascript
// Collection: file_maps
{
    "_id": "file-uuid",
    "chunks": [
        {
            "index": 0,
            "chunkId": "sha256-hash",
            "nodeIds": ["node-1", "node-2"]
        }
    ]
}

// Collection: chunk_registry
{
    "_id": "sha256-hash",
    "referencingFileIds": ["file-1", "file-2"],
    "nodeIds": ["node-1", "node-2"],
    "createdAt": ISODate(),
    "lastAccessedAt": ISODate()
}
```

### Elasticsearch - Search Index

```json
{
    "fileId": "uuid",
    "fileName": "document.pdf",
    "ownerEmail": "prashant@mydomain.com",
    "isPublic": true,
    "contentType": "application/pdf",
    "tags": ["work", "invoice"],
    "uploadTimestamp": "2024-01-15T10:30:00Z"
}
```

---

## Configuration

### Environment Variables

#### Identity Service
```properties
JWT_SECRET=your-256-bit-secret-key
GOOGLE_CLIENT_ID=your-google-client-id.apps.googleusercontent.com
GOOGLE_CLIENT_SECRET=GOCSPX-your-secret
```

#### Coordinator Service
```properties
SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/s3_metadata
SPRING_DATA_MONGODB_URI=mongodb://mongodb:27017/s3_chunks
EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka/
```

#### Storage Node
```properties
PORT=8081
NODE_ID=node-1
STORAGE_PATH=/data/chunks
```

### Application Profiles

- `default`: Local development
- `docker`: Docker Compose deployment
- `prod`: Production settings

---

## Development

### Project Structure

```
"Your Ultimate Storage"/
├── api-gateway/                 # API Gateway service
├── common-project-lib/          # Shared DTOs and utilities
├── coordinator-service/         # Core file management
├── eureka-server/              # Service discovery
├── identity-service/           # Authentication
├── search-service/             # Elasticsearch integration
├── snapshot-service/           # Thumbnail generation
├── storage-node-service/       # Chunk storage
├── s3-storage-ui/              # React frontend
├── docker-compose.yaml         # Container orchestration
└── docs/                       # Documentation
```

### Building Individual Services

```bash
# Build common library first (dependency for all services)
cd common-project-lib && mvn clean install

# Build specific service
cd coordinator-service && mvn clean package -DskipTests
```

### Hot Reload with Docker Compose Watch

```bash
docker-compose up --watch
```

---

## Testing

### Running Tests

```bash
# Run all tests
mvn clean test

# Run specific service tests
cd coordinator-service && mvn test

# Run with coverage
mvn test jacoco:report
```

### Manual Testing

```bash
# Health check
curl http://localhost:9090/actuator/health

# Upload test
curl -X POST http://localhost:9090/api/v1/files/upload \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@test.pdf" \
  -F "isPublic=true"

# List public files
curl http://localhost:9090/api/v1/files/public/filtered
```

---

## Deployment

### Production Checklist

- [ ] Change default passwords (MySQL, RabbitMQ)
- [ ] Set secure JWT secret (256-bit minimum)
- [ ] Configure proper Google OAuth credentials
- [ ] Enable TLS/HTTPS
- [ ] Set up persistent volumes for data
- [ ] Configure resource limits
- [ ] Set up monitoring (Prometheus + Grafana)
- [ ] Configure log aggregation
- [ ] Set up backup strategy

---

## Troubleshooting

### Common Issues

**Elasticsearch fails to start on Mac M1/M2:**
```yaml
environment:
  - "ES_JAVA_OPTS=-Xms512m -Xmx512m -XX:UseSVE=0 -Djdk.util.zip.disableMemoryMap=true"
```

**Services can't connect to Eureka:**
- Wait 30-60 seconds for Eureka to be fully ready
- Check `http://localhost:8761` for registered services

**Upload fails with "Chunk upload failed":**
- Ensure storage nodes are registered in Eureka
- Check storage node logs for disk space issues

**Search returns no results:**
- Verify Elasticsearch is running: `curl localhost:9200/_cluster/health`
- Check if search index exists: `curl localhost:9200/_cat/indices`

---

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

### Code Style

- Follow Google Java Style Guide
- Use meaningful variable and method names
- Add Javadoc for public APIs
- Write unit tests for new features

---

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## Acknowledgments

- Inspired by [Amazon S3](https://aws.amazon.com/s3/) architecture
- Deduplication concepts from [Venti](https://en.wikipedia.org/wiki/Venti_(software))
- Consistent Hashing from [Dynamo Paper](https://www.allthingsdistributed.com/files/amazon-dynamo-sosp2007.pdf)
- UI inspiration from YouTube's discovery interface

---

## Contact

**Prashant Kumar**
- GitHub: [@Prashant0664](https://github.com/Prashant0664)
- Email: prashant201103@gmail.com

---

<p align="center">
  Made with ❤️ for distributed systems enthusiasts
</p>
