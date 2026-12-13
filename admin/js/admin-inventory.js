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

    // Check low stock alerts
    function checkLowStockAlerts() {
        $.ajax({
            url: apiBase + '/inventory/low-stock',
            type: 'GET',
            success: renderLowStockAlerts,
            error: function(xhr) {
                showToast('Error checking low stock', 'error');
            }
        });
    }

    function renderLowStockAlerts(alerts) {
        var tbody = $('#lowStockAlertsBody');

        if (!alerts || alerts.length === 0) {
            tbody.html('<tr><td colspan="4" class="text-center py-4">All ingredients at sufficient levels</td></tr>');
            return;
        }

        var html = '';
        alerts.forEach(function(alert) {
            html += '<tr>' +
                '<td>' + alert.ingredient_name + '</td>' +
                '<td>' + (alert.currentStock || 0) + ' ' + (alert.unit || 'g') + '</td>' +
                '<td>' + (alert.minimumStock || 5) + '</td>' +
                '<td>' +
                '<button class="btn btn-sm btn-warning restock-ingredient-btn" ' +
                'data-ingredient-id="' + alert.ingredient_id + '">Restock</button>' +
                '</td>' +
                '</tr>';
        });

        tbody.html(html);

        // Attach restock button handlers
        $('.restock-ingredient-btn').on('click', function() {
            var ingredientId = $(this).data('ingredient-id');
            showRestockModal(ingredientId);
        });
    }

    function showRestockModal(ingredientId) {
        $.ajax({
            url: apiBase + '/inventory/ingredients/' + ingredientId,
            type: 'GET',
            success: function(ingredient) {
                $('#restockIngredientName').text(ingredient.ingredient_name);
                $('#restockIngredientId').val(ingredient.ingredient_id);
                $('#restockQuantityInput').val('');
                $('#restockModal').modal('show');
            },
            error: function(xhr) {
                showToast('Error loading ingredient details', 'error');
            }
        });
    }

    $(document).on('click', '#confirmRestockBtn', function() {
        var ingredientId = $('#restockIngredientId').val();
        var restockQuantity = parseFloat($('#restockQuantityInput').val());

        if (isNaN(restockQuantity) || restockQuantity <= 0) {
            showToast('Please enter a valid restock quantity', 'warning');
            return;
        }

        $.ajax({
            url: apiBase + '/inventory/ingredients/' + ingredientId + '/restock',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ restockQuantity: restockQuantity }),
            success: function(response) {
                showToast('Ingredient restocked successfully', 'success');
                loadIngredients();
                checkLowStockAlerts();
                $('#restockModal').modal('hide');
            },
            error: function(xhr) {
                showToast('Failed to restock: ' + (xhr.responseText || 'Unknown error'), 'error');
            }
        });
    });

    // Initial load
    loadIngredientsForForm();
    checkLowStockAlerts();

    // Refresh low stock alerts every 30 seconds
    setInterval(checkLowStockAlerts, 30000);
});