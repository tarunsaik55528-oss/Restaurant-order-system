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

    // Load ingredients for the wastage form
    function loadIngredientsForForm() {
        $.ajax({
            url: apiBase + '/inventory/ingredients',
            type: 'GET',
            success: function(ingredients) {
                var select = $('#wastageIngredient');
                select.empty();
                select.append('<option value="">Select ingredient</option>');
                ingredients.forEach(function(ing) {
                    select.append('<option value="' + ing.ingredient_id + '">' + ing.ingredient_name + '</option>');
                });
            },
            error: function(xhr) {
                showToast('Error loading ingredients', 'error');
            }
        });
    }

    // Load wastage history
    function loadWastageHistory() {
        $.ajax({
            url: apiBase + '/wastage/records',
            type: 'GET',
            success: renderWastageHistory,
            error: function(xhr) {
                showToast('Error loading wastage history', 'error');
            }
        });
    }

    function renderWastageHistory(records) {
        var tbody = $('#wastageHistoryBody');

        if (!records || records.length === 0) {
            tbody.html('<tr><td colspan="7" class="text-center py-4">No wastage records found</td></tr>');
            return;
        }

        var html = '';
        records.forEach(function(record, index) {
            var reasonClass = '';
            switch (record.reason) {
                case 'SPOILED': reasonClass = 'reason-spoiled'; break;
                case 'EXPIRED': reasonClass = 'reason-expired'; break;
                case 'BURNT': reasonClass = 'reason-burnt'; break;
                case 'DAMAGED': reasonClass = 'reason-damaged'; break;
                case 'OVER_PREPARED': reasonClass = 'reason-over-prepared'; break;
                default: reasonClass = 'reason-other'; break;
            }

            var quantity = parseFloat(record.quantity) || 0;
            var displayQuantity = quantity.toFixed(2) + ' ' + (record.unit || 'g');

            html += '<tr>' +
                '<td>' + (index + 1) + '</td>' +
                '<td>' + record.ingredient_name + '</td>' +
                '<td>' + displayQuantity + '</td>' +
                '<td><span class="wastage-reason-badge ' + reasonClass + '">' + record.reason + '</span></td>' +
                '<td>' + (record.recorded_by_name || '—') + '</td>' +
                '<td>' + (record.created_at ? new Date(record.created_at).toLocaleDateString() : '—') + '</td>' +
                '<td>' +
                '<button class="btn btn-sm btn-outline-danger delete-wastage-btn" ' +
                'data-wastage-id="' + record.wastage_id + '">Delete</button>' +
                '</td>' +
                '</tr>';
        });

        tbody.html(html);

        // Attach delete button handlers
        $('.delete-wastage-btn').on('click', function() {
            var wastageId = $(this).data('wastage-id');
            if (confirm('Delete this wastage record?')) {
                $.ajax({
                    url: apiBase + '/wastage/records/' + wastageId,
                    type: 'DELETE',
                    success: function() {
                        showToast('Wastage record deleted', 'success');
                        loadWastageHistory();
                    },
                    error: function(xhr) {
                        showToast('Failed to delete wastage record: ' + (xhr.responseText || 'Unknown error'), 'error');
                    }
                });
            }
        });
    }

    // Handle wastage form submission
    $('#wastageForm').on('submit', function(e) {
        e.preventDefault();

        var ingredientId = $('#wastageIngredient').val();
        var quantity = parseFloat($('#wastageQuantity').val());
        var reason = $('#wastageReason').val();
        var notes = $('#wastageNotes').val();

        if (!ingredientId || !quantity || !reason) {
            showToast('Please fill in all required fields', 'warning');
            return;
        }

        if (quantity <= 0) {
            showToast('Quantity must be greater than zero', 'warning');
            return;
        }

        $.ajax({
            url: apiBase + '/wastage/record',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ ingredientId: parseInt(ingredientId), quantity: quantity, reason: reason, notes: notes }),
            success: function(response) {
                showToast('Wastage recorded successfully', 'success');
                loadWastageHistory();
                loadIngredientsForForm();
                $('#wastageForm')[0].reset();
            },
            error: function(xhr) {
                showToast('Failed to record wastage: ' + (xhr.responseText || 'Unknown error'), 'error');
            }
        });
    });

    // Initial load
    loadIngredientsForForm();
    loadWastageHistory();

    // Refresh wastage history every 60 seconds
    setInterval(loadWastageHistory, 60000);
});