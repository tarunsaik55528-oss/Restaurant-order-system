$(document).ready(function() {
    var toastEl = document.getElementById('liveToast');
    var toast = new bootstrap.Toast(toastEl, { autohide: true, delayShow: 1000 });

    function showToast(message, type = 'info') {
        $('#toastMessage').text(message);
        var typeClasses = {
            'success': 'bg-success text-white',
            'error': 'bg-danger text-white',
            'info': 'bg-info text-white',
            'warning': 'bg-warning text-dark'
        };
        $('#toastHeader i').removeClass('bi bi-info-circle bi bi-check-circle bi bi-exclamation-circle')
            .addClass(typeClasses[type] || typeClasses['info']);
        toastEl.toast('show');
    }

    var apiBase = '/api';

    // Load ingredients for the substitution form
    function loadIngredientsForForm() {
        $.ajax({
            url: apiBase + '/inventory/ingredients',
            type: 'GET',
            success: function(ingredients) {
                var originalSelect = $('#subOriginalIngredient');
                var substituteSelect = $('#subSubstituteIngredient');

                originalSelect.empty();
                substituteSelect.empty();
                originalSelect.append('<option value="">Select original ingredient</option>');
                substituteSelect.append('<option value="">Select substitute ingredient</option>');

                ingredients.forEach(function(ing) {
                    originalSelect.append('<option value="' + ing.ingredient_id + '">' + ing.ingredient_name + '</option>');
                    substituteSelect.append('<option value="' + ing.ingredient_id + '">' + ing.ingredient_name + '</option>');
                });

                // Load current stock levels
                updateStockLabels(ingredients);
            },
            error: function(xhr) {
                showToast('Error loading ingredients', 'error');
            }
        });
    }

    function updateStockLabels(ingredients) {
        var originalStock = $('#subOriginalStock');
        var substituteStock = $('#subSubstituteStock');

        if (ingredients.length > 0) {
            originalStock.val(ingredients[0].currentStock || 0);
            substituteStock.val(ingredients[1] ? ingredients[1].currentStock || 0 : 0);
        }
    }

    // Load configured substitutions
    function loadSubstitutions() {
        $.ajax({
            url: apiBase + '/substitutions/configured',
            type: 'GET',
            success: renderSubstitutions,
            error: function(xhr) {
                showToast('Error loading substitutions', 'error');
            }
        });
    }

    function renderSubstitutions(substitutions) {
        var tbody = $('#substitutionsTableBody');

        if (!substitutions || substitutions.length === 0) {
            tbody.html('<tr><td colspan="7" class="text-center py-4">No substitutions configured</td></tr>');
            updateStats(0, 0, 0);
            return;
        }

        var html = '';
        var activeCount = 0;
        var inactiveCount = 0;

        substitutions.forEach(function(sub, index) {
            var isActive = sub.isActive;
            if (isActive) activeCount++; else inactiveCount++;

            html += '<tr>' +
                '<td>' + (index + 1) + '</td>' +
                '<td>' + sub.originalIngredientName + '</td>' +
                '<td>' + sub.substituteIngredientName + '</td>' +
                '<td>' + (sub.conversionRatio ? sub.conversionRatio.toFixed(2) : '1.00') + '</td>' +
                '<td>' +
                '<span class="ingredient-stock-badge bg-success">Original</span>' +
                ' / ' +
                '<span class="ingredient-stock-badge bg-warning">Substitute</span>' +
                '</td>' +
                '<td>' +
                '<span class="substitution-badge ' + (isActive ? 'bg-success' : 'bg-secondary') + '">' +
                (isActive ? 'Active' : 'Inactive') +
                '</span>' +
                '</td>' +
                '<td>' +
                '<button class="btn btn-sm btn-outline-primary toggle-substitution-btn" ' +
                'data-substitution-id="' + sub.substitutionId + '">' +
                (isActive ? 'Deactivate' : 'Activate') +
                '</button>' +
                ' <button class="btn btn-sm btn-outline-danger delete-substitution-btn" ' +
                'data-substitution-id="' + sub.substitutionId + '">Delete</button>' +
                '</td>' +
                '</tr>';
        });

        tbody.html(html);
        updateStats(activeCount, inactiveCount, substitutions.length);

        // Attach toggle button handlers
        $('.toggle-substitution-btn').on('click', function() {
            var subId = $(this).data('substitution-id');
            toggleSubstitution(subId);
        });

        // Attach delete button handlers
        $('.delete-substitution-btn').on('click', function() {
            var subId = $(this).data('substitution-id');
            if (confirm('Delete this substitution configuration?')) {
                deleteSubstitution(subId);
            }
        });
    }

    function updateStats(active, inactive, total) {
        // Stats updated in render function
    }

    // Toggle substitution active/inactive
    function toggleSubstitution(subId) {
        $.ajax({
            url: apiBase + '/substitutions/' + subId + '/toggle',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ active: true }),
            success: function() {
                showToast('Substitution updated', 'success');
                loadSubstitutions();
            },
            error: function(xhr) {
                showToast('Failed to toggle substitution: ' + (xhr.responseText || 'Unknown error'), 'error');
            }
        });
    }

    // Delete substitution
    function deleteSubstitution(subId) {
        $.ajax({
            url: apiBase + '/substitutions/' + subId,
            type: 'DELETE',
            success: function() {
                showToast('Substitution deleted', 'success');
                loadSubstitutions();
            },
            error: function(xhr) {
                showToast('Failed to delete substitution: ' + (xhr.responseText || 'Unknown error'), 'error');
            }
        });
    }

    // Handle form submission
    $('#substitutionForm').on('submit', function(e) {
        e.preventDefault();

        var originalIngredientId = $('#subOriginalIngredient').val();
        var substituteIngredientId = $('#subSubstituteIngredient').val();
        var conversionRatio = parseFloat($('#subConversionRatio').val());
        var notes = $('#subNotes').val();

        if (!originalIngredientId || !substituteIngredientId || !conversionRatio) {
            showToast('Please fill in all required fields', 'warning');
            return;
        }

        if (originalIngredientId === substituteIngredientId) {
            showToast('Original and substitute ingredients must be different', 'warning');
            return;
        }

        if (conversionRatio <= 0) {
            showToast('Conversion ratio must be greater than zero', 'warning');
            return;
        }

        $.ajax({
            url: apiBase + '/substitutions/configure',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({
                originalIngredientId: parseInt(originalIngredientId),
                substituteIngredientId: parseInt(substituteIngredientId),
                conversionRatio: conversionRatio,
                notes: notes
            }),
            success: function(response) {
                showToast('Substitution configured successfully', 'success');
                loadSubstitutions();
                loadIngredientsForForm();
                $('#substitutionForm')[0].reset();
            },
            error: function(xhr) {
                showToast('Failed to configure substitution: ' + (xhr.responseText || 'Unknown error'), 'error');
            }
        });
    });

    // Initial load
    loadIngredientsForForm();
    loadSubstitutions();

    // Refresh substitutions every 30 seconds
    setInterval(loadSubstitutions, 30000);
});