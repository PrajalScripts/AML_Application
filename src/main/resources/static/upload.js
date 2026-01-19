document.addEventListener('DOMContentLoaded', function() {
    const form = document.getElementById('uploadForm');
    const fileInput = document.getElementById('fileInput');
    const fileUploadArea = document.getElementById('fileUploadArea');
    const fileInfo = document.getElementById('fileInfo');
    const fileName = document.getElementById('fileName');
    const removeFile = document.getElementById('removeFile');
    const uploadBtn = document.querySelector('.upload-btn');
    const spinner = document.getElementById('spinner');
    const btnText = document.querySelector('.btn-text');
    const successSection = document.getElementById('successSection');
    const errorSection = document.getElementById('errorSection');
    const successMessage = document.getElementById('successMessage');
    const errorMessage = document.getElementById('errorMessage');

    // File upload area click handler
    fileUploadArea.addEventListener('click', function() {
        fileInput.click();
    });

    // Drag and drop handlers
    fileUploadArea.addEventListener('dragover', function(e) {
        e.preventDefault();
        fileUploadArea.classList.add('drag-over');
    });

    fileUploadArea.addEventListener('dragleave', function(e) {
        e.preventDefault();
        fileUploadArea.classList.remove('drag-over');
    });

    fileUploadArea.addEventListener('drop', function(e) {
        e.preventDefault();
        fileUploadArea.classList.remove('drag-over');
        const files = e.dataTransfer.files;
        if (files.length > 0) {
            handleFileSelection(files[0]);
        }
    });

    // File input change handler
    fileInput.addEventListener('change', function(e) {
        if (e.target.files.length > 0) {
            handleFileSelection(e.target.files[0]);
        }
    });

    // Remove file handler
    removeFile.addEventListener('click', function(e) {
        e.stopPropagation();
        clearFileSelection();
    });

    // Form submit handler
    form.addEventListener('submit', async function(e) {
        e.preventDefault();
        
        if (!fileInput.files[0]) {
            showError('Please select a file to upload');
            return;
        }

        // Show loading state
        spinner.style.display = 'block';
        btnText.textContent = 'Uploading...';
        uploadBtn.disabled = true;
        
        // Hide previous messages
        successSection.style.display = 'none';
        errorSection.style.display = 'none';

        const formData = new FormData();
        formData.append('file', fileInput.files[0]);

        try {
            const response = await fetch('/api/excel/upload', {
                method: 'POST',
                body: formData
            });

            if (response.ok) {
                const result = await response.text();
                successMessage.textContent = result;
                successSection.style.display = 'block';
                clearFileSelection();
            } else {
                const error = await response.text();
                throw new Error(error || 'Failed to upload file');
            }
        } catch (error) {
            console.error('Error:', error);
            showError('Error uploading file: ' + error.message);
        } finally {
            // Reset loading state
            spinner.style.display = 'none';
            btnText.textContent = 'Upload File';
            uploadBtn.disabled = !fileInput.files[0];
        }
    });

    function handleFileSelection(file) {
        // Validate file type
        const allowedTypes = ['.xlsx', '.xls'];
        const fileExtension = '.' + file.name.split('.').pop().toLowerCase();
        
        if (!allowedTypes.includes(fileExtension)) {
            showError('Please select a valid Excel file (.xlsx or .xls)');
            return;
        }

        // Validate file size (10MB limit)
        const maxSize = 10 * 1024 * 1024; // 10MB in bytes
        if (file.size > maxSize) {
            showError('File size must be less than 10MB');
            return;
        }

        // Update UI
        fileName.textContent = file.name;
        fileInfo.style.display = 'flex';
        fileUploadArea.classList.add('file-selected');
        uploadBtn.disabled = false;
        
        // Clear any previous errors
        errorSection.style.display = 'none';
    }

    function clearFileSelection() {
        fileInput.value = '';
        fileInfo.style.display = 'none';
        fileUploadArea.classList.remove('file-selected');
        uploadBtn.disabled = true;
    }

    function showError(message) {
        errorMessage.textContent = message;
        errorSection.style.display = 'block';
        successSection.style.display = 'none';
    }
});