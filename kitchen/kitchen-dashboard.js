$(document).ready(function() {
    // Initialize toast
    var toastEl = document.getElementById('liveToast');
    var toast = new bootstrap.Toast(toastEl, { autohide: true, delayShow: 1000 });

    function showToast(message, type = 'info') {
        var toastBody = $('#toastMessage');
        var typeClasses = {
            'success': 'bg-success text-white',
            'error': 'bg-danger text-white',
            'info': 'bg-info text-white',
            'warning': 'bg-warning text-dark'
        };

        $('#toastMessage').text(message);
        $('#toastHeader i').removeClass('bi bi-info-circle bi bi-check-circle bi bi-exclamation-circle')
            .addClass(typeClasses[type] || typeClasses['info']);

        toastEl.toast('show');
    }

    // API base path - relative to context root
    var apiBase = '/api';

    // Load kitchen queue with priority sorting
    function loadKitchenQueue() {
        $.ajax({
            url: apiBase + '/kitchen/queue',
            type: 'GET',
            success: function(response) {
                renderQueue(response);
                updateDashboardStats(response);
            },
            error: function(xhr) {
                showToast('Error loading kitchen queue', 'error');
                // Retry after 5 seconds
                setTimeout(loadKitchenQueue, 5000);
            }
        });
    }

    function renderQueue(tasks) {
        var tbody = $('#queueTableBody');

        if (!tasks || tasks.length === 0) {
            tbody.html('<tr><td colspan="8" class="text-center py-4">No orders in queue</td></tr>');
            return;
        }

        var html = '';
        tasks.forEach(function(task, index) {
            var priorityClass = '';
            var priorityText = '';
            var statusClass = '';
            var statusText = '';

            // Determine priority badge class
            switch (task.priorityScore) {
                case 50: priorityClass = 'priority-urgent'; priorityText = 'URGENT'; break;
                case 30: priorityClass = 'priority-high'; priorityText = 'HIGH'; break;
                default: priorityClass = 'priority-normal'; priorityText = 'NORMAL'; break;
            }

            // Determine status badge class
            switch (task.taskStatus) {
                case 'QUEUED': statusClass = 'status-queued'; statusText = 'Queued'; break;
                case 'ASSIGNED': statusClass = 'status-assigned'; statusText = 'Assigned'; break;
                case 'PREPARING': statusClass = 'status-preparing'; statusText = 'Preparing'; break;
                case 'COMPLETED': statusClass = 'status-completed'; statusText = 'Completed'; break;
                case 'CANCELLED': statusClass = 'status-cancelled'; statusText = 'Cancelled'; break;
            }

            // Calculate waiting time
            var waitingMinutes = task.assignedAt ? Math.round((new Date().getTime() - new Date(task.assignedAt).getTime()) / 60000) : 0;

            html += '<tr>' +
                '<td>' + (index + 1) + '</td>' +
                '<td>#' + task.orderId + '</td>' +
                '<td>' + (task.customerName || 'Walk-in') + '</td>' +
                '<td><span class="waiting-time">' + waitingMinutes + ' min</span></td>' +
                '<td><span class="priority-badge ' + priorityClass + '">' + priorityText + '</span></td>' +
                '<td>' + (task.items ? task.items : 'TBD') + '</td>' +
                '<td>' + (task.staffName || '—') + '</td>' +
                '<td><span class="status-badge ' + statusClass + '">' + statusText + '</span></td>' +
                '</tr>';
        });

        tbody.html(html);
    }

    // Update dashboard summary stats
    function updateDashboardStats(tasks) {
        if (!tasks) return;

        var queuedCount = 0;
        var preparingCount = 0;
        var completedCount = 0;

        tasks.forEach(function(task) {
            switch (task.taskStatus) {
                case 'QUEUED': queuedCount++; break;
                case 'ASSIGNED': queuedCount++; break; // Count as waiting
                case 'PREPARING': preparingCount++; break;
                case 'COMPLETED': completedCount++; break;
                case 'CANCELLED': break;
            }
        });

        // Also count from the separate dashboard data
        // These will be updated separately via the dashboard API call
        updateCounter('#queuedCount', queuedCount);
        updateCounter('#preparingCount', preparingCount);
        updateCounter('#readyCount', completedCount);
        updateCounter('#completedCount', completedCount > 0 ? completedCount : 0);
    }

    function updateCounter(elementId, count) {
        var el = $(elementId);
        if (el.length) {
            el.text(count);
        }
    }

    // Load staff workload data
    function loadStaffData() {
        $.ajax({
            url: apiBase + '/kitchen/dashboard',
            type: 'GET',
            success: function(response) {
                renderStaff(response);
            },
            error: function(xhr) {
                showToast('Error loading staff data', 'error');
            }
        });
    }

    function renderStaff(dashboardData) {
        var tbody = $('#staffTableBody');

        if (!dashboardData) {
            tbody.html('<tr><td colspan="6" class="text-center py-4">No staff data available</td></tr>');
            return;
        }

        var html = '';
        // Render staff members if available
        if (dashboardData.staff && dashboardData.staff.length) {
            dashboardData.staff.forEach(function(staff) {
                var availableClass = staff.available ? 'bg-success' : 'bg-danger';
                var availableText = staff.available ? 'Yes' : 'No';
                var utilization = staff.currentTaskCount > 0 ?
                    Math.round((staff.currentTaskCount / staff.maxConcurrentTasks) * 100) + '%' : '0%';

                html += '<tr>' +
                    '<td>' + (staff.name || 'Staff ' + staff.staffId) + '</td>' +
                    '<td>' + (staff.specialization ? staff.specialization : 'General') + '</td>' +
                    '<td><span class="badge ' + availableClass + '">' + availableText + '</span></td>' +
                    '<td>' + staff.currentTaskCount + '</td>' +
                    '<td>' + staff.maxConcurrentTasks + '</td>' +
                    '<td><div class="progress" style="height: 8px;"><div class="progress-bar ' + availableClass + '" style="width: ' + utilization + '"></div></div></td>' +
                    '</tr>';
            });
        } else {
            // Fallback: show aggregate stats
            html += '<tr>' +
                '<td>Total Staff</td>' +
                '<td></td>' +
                '<td></td>' +
                '<td>' + (dashboardData.totalStaff || 0) + '</td>' +
                '<td></td>' +
                '<td></td>' +
                '</tr>';
        }

        tbody.html(html);
    }

    // Handle task action buttons
    $(document).on('click', '.task-action-assign', function(e) {
        e.preventDefault();
        var taskId = $(this).data('task-id');
        var staffId = $(this).data('staff-id');

        $.ajax({
            url: apiBase + '/kitchen/tasks/' + taskId + '/assign',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ staffId: staffId }),
            success: function(response) {
                showToast('Task assigned successfully', 'success');
                loadKitchenQueue();
            },
            error: function(xhr) {
                showToast('Failed to assign task: ' + (xhr.responseText || 'Unknown error'), 'error');
            }
        });
    });

    $(document).on('click', '.task-action-start', function(e) {
        e.preventDefault();
        var taskId = $(this).data('task-id');

        $.ajax({
            url: apiBase + '/kitchen/tasks/' + taskId + '/start',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({}),
            success: function(response) {
                showToast('Task started successfully', 'success');
                loadKitchenQueue();
            },
            error: function(xhr) {
                showToast('Failed to start task: ' + (xhr.responseText || 'Unknown error'), 'error');
            }
        });
    });

    $(document).on('click', '.task-action-complete', function(e) {
        e.preventDefault();
        var taskId = $(this).data('task-id');

        $.ajax({
            url: apiBase + '/kitchen/tasks/' + taskId + '/complete',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ actualMinutes: 30 }),
            success: function(response) {
                showToast('Task completed successfully', 'success');
                loadKitchenQueue();
            },
            error: function(xhr) {
                showToast('Failed to complete task: ' + (xhr.responseText || 'Unknown error'), 'error');
            }
        });
    });

    $(document).on('click', '.task-action-cancel', function(e) {
        e.preventDefault();
        var taskId = $(this).data('task-id');

        if (confirm('Are you sure you want to cancel this task?')) {
            $.ajax({
                url: apiBase + '/kitchen/tasks/' + taskId + '/cancel',
                type: 'POST',
                contentType: 'application/json',
                data: JSON.stringify({}),
                success: function(response) {
                    showToast('Task cancelled successfully', 'success');
                    loadKitchenQueue();
                },
                error: function(xhr) {
                    showToast('Failed to cancel task: ' + (xhr.responseText || 'Unknown error'), 'error');
                }
            });
        }
    });

    // Priority badge click handler for filtering
    $(document).on('click', '.priority-badge', function(e) {
        e.preventDefault();
        var priority = $(this).text();

        // Remove active class from all badges
        $('.priority-badge').removeClass('active');
        // Add active to clicked
        $(this).addClass('active');

        // Could filter queue by priority - currently just visual feedback
        showToast('Filtering by ' + priority + ' priority', 'info');
    });

    // Initial load
    loadKitchenQueue();
    loadStaffData();

    // Refresh queue every 10 seconds
    setInterval(loadKitchenQueue, 10000);
    setInterval(loadStaffData, 15000);

    // Handle window blur/focus to pause/resume refresh when tab is inactive
    var tabPaused = false;
    $(window).focus(function() {
        tabPaused = false;
        loadKitchenQueue();
        loadStaffData();
    });
    $(window).blur(function() {
        tabPaused = true;
    });
});