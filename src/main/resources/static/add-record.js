document.addEventListener('DOMContentLoaded', function() {
    const form = document.getElementById('addRecordForm');
    const spinner = document.getElementById('spinner');
    const btnText = document.querySelector('.btn-text');
    const successSection = document.getElementById('successSection');
    const errorSection = document.getElementById('errorSection');
    const successMessage = document.getElementById('successMessage');
    const errorMessage = document.getElementById('errorMessage');

    form.addEventListener('submit', async function(e) {
        e.preventDefault();
        
        // Show loading state
        spinner.style.display = 'block';
        btnText.textContent = 'Adding...';
        form.querySelector('.submit-btn').disabled = true;
        
        // Hide previous messages
        successSection.style.display = 'none';
        errorSection.style.display = 'none';

        // Get form data
        const formData = new FormData(form);
        const recordData = {
            pepId: formData.get('pepId') || null,
            name: formData.get('name'),
            shortName: formData.get('shortName'),
            father: formData.get('father'),
            mother: formData.get('mother'),
            spouse: formData.get('spouse'),
            designation: formData.get('designation') ? formData.get('designation').split(',').map(s => s.trim()).filter(s => s) : null,
            party: formData.get('party') ? formData.get('party').split(',').map(s => s.trim()).filter(s => s) : null,
            birthDate: formData.get('birthDate') || null,
            gender: formData.get('gender') || null,
            imageUrl: formData.get('imageUrl') || null,
            relatives: formData.get('relatives') ? formData.get('relatives').split(',').map(s => s.trim()).filter(s => s) : null,
            source: formData.get('source') || null
        };
        
        // Remove null/empty values
        Object.keys(recordData).forEach(key => {
            if (recordData[key] === null || recordData[key] === '' || (Array.isArray(recordData[key]) && recordData[key].length === 0)) {
                delete recordData[key];
            }
        });

        try {
            const response = await fetch('/api/pep/add', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(recordData)
            });

            if (response.ok) {
                const result = await response.json();
                successMessage.textContent = 'Record added successfully!';
                successSection.style.display = 'block';
                form.reset();
            } else {
                const error = await response.text();
                throw new Error(error || 'Failed to add record');
            }
        } catch (error) {
            console.error('Error:', error);
            errorMessage.textContent = 'Error adding record: ' + error.message;
            errorSection.style.display = 'block';
        } finally {
            // Reset loading state
            spinner.style.display = 'none';
            btnText.textContent = 'Add Record';
            form.querySelector('.submit-btn').disabled = false;
        }
    });
});