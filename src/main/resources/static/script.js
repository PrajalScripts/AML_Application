class PEPSearchApp {
    constructor() {
        this.form = document.getElementById('searchForm');
        this.resultsSection = document.getElementById('resultsSection');
        this.resultsContainer = document.getElementById('resultsContainer');
        this.errorSection = document.getElementById('errorSection');
        this.errorMessage = document.getElementById('errorMessage');
        this.spinner = document.getElementById('spinner');
        this.btnText = document.querySelector('.btn-text');
        this.exportBtn = document.getElementById('exportBtn');
        this.lastSearchData = null;
        this.lastTopK = null;
        
        this.initEventListeners();
    }

    initEventListeners() {
        this.form.addEventListener('submit', (e) => this.handleSubmit(e));
    }

    async handleSubmit(e) {
        e.preventDefault();
        
        const formData = new FormData(this.form);
        const searchData = {};
        const nameFields = ['name', 'shortName', 'father', 'mother', 'spouse'];
        
        // Build search object with lowercase conversion for name fields
        for (let [key, value] of formData.entries()) {
            if (value.trim() && key !== 'topK') {
                searchData[key] = nameFields.includes(key) ? value.trim().toLowerCase() : value.trim();
            }
        }
        
        const topK = formData.get('topK') || 3;
        
        // Validate at least one field is filled
        if (Object.keys(searchData).length === 0) {
            this.showError('Please fill at least one search field');
            return;
        }
        
        this.showLoading(true);
        this.hideError();
        this.hideResults();
        
        try {
            const results = await this.performSearch(searchData, topK);
            this.lastSearchData = searchData;
            this.lastTopK = topK;
            this.displayResults(results);
        } catch (error) {
            this.showError(error.message);
        } finally {
            this.showLoading(false);
        }
    }

    async performSearch(searchData, topK) {
        const url = `http://localhost:8080/api/search/pep?topK=${topK}`;
        
        const response = await fetch(url, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(searchData)
        });
        
        if (!response.ok) {
            throw new Error(`Search failed: ${response.status} ${response.statusText}`);
        }
        
        return await response.json();
    }

    displayResults(results) {
        if (!results || results.length === 0) {
            this.resultsContainer.innerHTML = '<div class="no-results">No results found</div>';
            this.exportBtn.style.display = 'none';
        } else {
            this.resultsContainer.innerHTML = results.map(result => this.createResultCard(result)).join('');
            this.exportBtn.style.display = 'inline-block';
        }
        
        this.showResults();
    }

    createResultCard(result) {
        const fieldScores = result.fieldScores || {};
        
        return `
            <div class="result-card">
                <div class="result-header">
                    <div class="result-name">${this.escapeHtml(result.name || 'N/A')}</div>
                    <div class="overall-score">${(result.overallScore || 0).toFixed(3)}</div>
                </div>
                
                <div class="result-details">
                    <div class="detail-item">
                        <span class="detail-label">PEP ID</span>
                        <span class="detail-value">${this.escapeHtml(result.pepId || 'N/A')}</span>
                    </div>
                    <div class="detail-item">
                        <span class="detail-label">Short Name</span>
                        <span class="detail-value">${this.escapeHtml(result.shortName || 'N/A')}</span>
                    </div>
                    <div class="detail-item">
                        <span class="detail-label">Father</span>
                        <span class="detail-value">${this.escapeHtml(result.father || 'N/A')}</span>
                    </div>
                    <div class="detail-item">
                        <span class="detail-label">Mother</span>
                        <span class="detail-value">${this.escapeHtml(result.mother || 'N/A')}</span>
                    </div>
                    <div class="detail-item">
                        <span class="detail-label">Spouse</span>
                        <span class="detail-value">${this.escapeHtml(result.spouse || 'N/A')}</span>
                    </div>
                </div>
                
                ${Object.keys(fieldScores).length > 0 ? `
                    <div class="field-scores">
                        <h4>Field Scores</h4>
                        <div class="score-grid">
                            ${Object.entries(fieldScores).map(([field, score]) => `
                                <div class="score-item">
                                    <span class="score-label">${this.formatFieldName(field)}</span>
                                    <span class="score-value">${(score || 0).toFixed(3)}</span>
                                </div>
                            `).join('')}
                        </div>
                    </div>
                ` : ''}
            </div>
        `;
    }

    formatFieldName(field) {
        const fieldNames = {
            'name': 'Name',
            'shortName': 'Short Name',
            'father': 'Father',
            'mother': 'Mother',
            'spouse': 'Spouse',
            'imageUrl': 'Image'
        };
        return fieldNames[field] || field;
    }

    escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }

    showLoading(show) {
        const submitBtn = this.form.querySelector('.search-btn');
        
        if (show) {
            submitBtn.disabled = true;
            this.btnText.textContent = 'Searching...';
            this.spinner.style.display = 'block';
        } else {
            submitBtn.disabled = false;
            this.btnText.textContent = 'Search';
            this.spinner.style.display = 'none';
        }
    }

    async exportResults() {
        if (!this.lastSearchData || !this.lastTopK) {
            this.showError('No search data available for export');
            return;
        }
        
        try {
            const url = `http://localhost:8080/api/search/pep/export?topK=${this.lastTopK}`;
            
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(this.lastSearchData)
            });
            
            if (!response.ok) {
                throw new Error(`Export failed: ${response.status} ${response.statusText}`);
            }
            
            const blob = await response.blob();
            const downloadUrl = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = downloadUrl;
            a.download = 'search_results.xlsx';
            document.body.appendChild(a);
            a.click();
            document.body.removeChild(a);
            window.URL.revokeObjectURL(downloadUrl);
        } catch (error) {
            this.showError('Export failed: ' + error.message);
        }
    }
    
    showResults() {
        this.resultsSection.style.display = 'block';
        this.resultsSection.scrollIntoView({ behavior: 'smooth' });
    }

    hideResults() {
        this.resultsSection.style.display = 'none';
    }

    showError(message) {
        this.errorMessage.textContent = message;
        this.errorSection.style.display = 'block';
        this.errorSection.scrollIntoView({ behavior: 'smooth' });
    }

    hideError() {
        this.errorSection.style.display = 'none';
    }
}

// Global function for export button
function exportResults() {
    if (window.pepSearchApp) {
        window.pepSearchApp.exportResults();
    }
}

// Initialize the app when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    window.pepSearchApp = new PEPSearchApp();
});