# PEP Management System UI

## Overview
The PEP Management System now includes a complete web interface with three main functionalities:

## Pages Structure

### 1. Home Page (`home.html`)
- **URL**: `/` or `/home.html`
- **Features**: Navigation hub with three main options
- **Buttons**:
  - **Add Record**: Navigate to add new PEP records
  - **Upload**: Navigate to Excel file upload
  - **Screening**: Navigate to PEP search and matching

### 2. Add Record Page (`add-record.html`)
- **URL**: `/add-record.html`
- **API**: `POST /api/pep/save`
- **Features**: 
  - Form to add individual PEP records
  - Fields: Name*, Short Name, Father, Mother, Spouse, Nationality
  - Real-time validation
  - Success/Error feedback

### 3. Upload Page (`upload.html`)
- **URL**: `/upload.html`
- **API**: `POST /api/excel/upload`
- **Features**:
  - Drag & drop Excel file upload
  - File validation (Excel files only, max 10MB)
  - Progress indication
  - File requirements display

### 4. Screening Page (`index.html`)
- **URL**: `/index.html`
- **API**: `POST /api/pep/match`
- **Features**:
  - Search form for PEP matching
  - Advanced search with multiple fields
  - Results display with scoring
  - Existing functionality maintained

## API Endpoints

### PEP Management
- `POST /api/pep/save` - Add new PEP records
- `POST /api/pep/match` - Search and match PEP records
- `POST /api/pep/delete` - Delete PEP records

### Excel Processing
- `POST /api/excel/upload` - Upload and process Excel files

## File Structure
```
src/main/resources/static/
├── home.html              # Main navigation page
├── home-styles.css        # Styles for home page
├── add-record.html        # Add individual records
├── add-record.js          # Add record functionality
├── upload.html            # Excel file upload
├── upload.js              # Upload functionality
├── index.html             # PEP search/screening
├── script.js              # Search functionality
└── styles.css             # Common styles
```

## Navigation Flow
1. **Home** → Choose operation
2. **Add Record** → Add individual PEP records
3. **Upload** → Bulk upload via Excel
4. **Screening** → Search and match existing records

## Technical Features
- Responsive design
- Modern UI with gradient backgrounds
- Form validation
- File upload with drag & drop
- Loading states and progress indicators
- Error handling and user feedback
- CORS configuration for API communication

## Usage
1. Start the Spring Boot application
2. Navigate to `http://localhost:8080`
3. Use the home page to access different functionalities
4. Each page includes a "Back to Home" button for easy navigation