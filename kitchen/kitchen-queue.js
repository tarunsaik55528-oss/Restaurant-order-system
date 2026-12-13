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

    // API base path
    var apiBase = '/api';

    // Load priority queue sorted by priority then waiting time
    function loadPriorityQueue() {
        $.ajax({
            url: apiBase + '/kitchen/queue',
            type: 'GET',
            success: renderQueue,
            error: function(xhr) {
                showToast('Error loading queue', 'error');
                setTimeout(loadPriorityQueue, 5000);
            }
        });
    }

    function renderQueue(tasks) {
        var tbody = $('#queueTableBody');

        if (!tasks || tasks.length === 0) {
            tbody.html('<tr><td colspan="8" class="text-center py-4">No orders in queue</td></tr>');
            updatePriorityStats(0, 0, 0);
            return;
        }

        var html = '';
        var priorityCounts = { URGENT: 0, HIGH: 0, NORMAL: 0 };
        var statusCounts = { QUEUED: 0, ASSIGNED: 0, PREPARING: 0, COMPLETED: 0, CANCELLED: 0 };

        tasks.forEach(function(task, index) {
            // Priority badge class
            var priorityClass = '';
            var priorityText = '';
            switch (task.priorityScore) {
                case 50: priorityClass = 'priority-urgent'; priorityText = 'URGENT'; priorityCounts.URGENT++; break;
                case 30: priorityClass = 'priority-high'; priorityText = 'HIGH'; priorityCounts.HIGH++; break;
                default: priorityClass = 'priority-normal'; priorityText = 'NORMAL'; priorityCounts.NORMAL++; break;
            }

            // Status badge class
            var statusClass = '';
            var statusText = '';
            switch (task.taskStatus) {
                case 'QUEUED': statusClass = 'status-queued'; statusText = 'Queued'; statusCounts.QUEUED++; break;
                case 'ASSIGNED': statusClass = 'status-assigned'; statusText = 'Assigned'; statusCounts.ASSIGNED++; break;
                case 'PREPARING': statusClass = 'status-preparing'; statusText = 'Preparing'; statusCounts.PREPARING++; break;
                case 'COMPLETED': statusClass = 'status-completed'; statusText = 'Completed'; statusCounts.COMPLETED++; break;
                case 'CANCELLED': statusClass = 'status-cancelled'; statusText = 'Cancelled'; statusCounts.CANCELLED++; break;
            }

            // Calculate waiting time
            var waitingMinutes = task.assignedAt ?
                Math.round((new Date().getTime() - new Date(task.assignedAt).getTime()) / 60000) : 0;

            html += '<tr>' +
                '<td>' + (index + 1) + '</td>' +
                '<td>#' + task.orderId + '</td>' +
                '<td>' + (task.customerName || 'Walk-in') + '</td>' +
                '<td><span class="waiting-time small-text">' + waitingMinutes + ' min</span></td>' +
                '<td><span class="priority-badge ' + priorityClass + '" title="Priority ' + priorityText + '">' + priorityText + '</span></td>' +
                '<td>' + (task.itemsDescription || task.items || 'TBD') + '</td>' +
                '<td>' + (task.staffName || '—') + '</td>' +
                '<td><span class="status-badge ' + statusClass + '" title="Status ' + statusText + '">' + statusText + '</span></td>' +
                '</tr>';
        });

        tbody.html(html);
        updatePriorityStats(priorityCounts.URGENT, priorityCounts.HIGH, priorityCounts.NORMAL);
    }

    function updatePriorityStats(urgentCount, highCount, normalCount) {
        // Update priority badge counts in the header
        $('#urgentCount').text(urgentCount);
        $('#highCount').text(highCount);
        $('#normalCount').text(normalCount);
    }

    // Update the dashboard statistic counters
    function updateCounter(elementId, count) {
        var el = $(elementId);
        if (el.length) {
            el.text(count);
        }
    }

    // Handle task action buttons via event delegation
    $(document).on('click', '.assign-task-btn', function(e) {
        e.preventDefault();
        var taskId = $(this).data('task-id');
        var staffSelect = $('#assignStaffSelect' + taskId);

        var selectedStaffId = staffSelect.val();
        if (!selectedStaffId) {
            showToast('Please select a staff member', 'warning');
            return;
        }

        $.ajax({
            url: apiBase + '/kitchen/tasks/' + taskId + '/assign',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ staffId: parseInt(selectedStaffId) }),
            success: function(response) {
                showToast('Task assigned to staff', 'success');
                loadPriorityQueue();
                // Close assign modal
                $('#assignTaskModal' + taskId).modal('hide');
            },
            error: function(xhr) {
                showToast('Failed to assign task: ' + (xhr.responseText || 'Unknown error'), 'error');
            }
        });
    });

    // Handle start task
    $(document).on('click', '.start-task-btn', function(e) {
        e.preventDefault();
        var taskId = $(this).data('task-id');

        $.ajax({
            url: apiBase + '/kitchen/tasks/' + taskId + '/start',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({}),
            success: function(response) {
                showToast('Task started', 'success');
                loadPriorityQueue();
            },
            error: function(xhr) {
                showToast('Failed to start task: ' + (xhr.responseText || 'Unknown error'), 'error');
            }
        });
    });

    // Handle complete task
    $(document).on('click', '.complete-task-btn', function(e) {
        e.preventDefault();
        var taskId = $(this).data('task-id');

        $.ajax({
            url: apiBase + '/kitchen/tasks/' + taskId + '/complete',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ actualMinutes: 30 }),
            success: function(response) {
                showToast('Task completed', 'success');
                loadPriorityQueue();
            },
            error: function(xhr) {
                showToast('Failed to complete task: ' + (xhr.responseText || 'Unknown error'), 'error');
            }
        });
    });

    // Handle cancel task
    $(document).on('click', '.cancel-task-btn', function(e) {
        e.preventDefault();
        var taskId = $(this).data('task-id');

        if (confirm('Cancel this task?')) {
            $.ajax({
                url: apiBase + '/kitchen/tasks/' + taskId + '/cancel',
                type: 'POST',
                contentType: 'application/json',
                data: JSON.stringify({}),
                success: function(response) {
                    showToast('Task cancelled', 'success');
                    loadPriorityQueue();
                },
                error: function(xhr) {
                    showToast('Failed to cancel task: ' + (xhr.responseText || 'Unknown error'), 'error');
                }
            });
        }
    });

    // Initialize priority badge clicks
    $(document).on('click', '.priority-badge', function(e) {
        e.preventDefault();
        showToast('Priority filter clicked: ' + $(this).text(), 'info');
    });

    // Initial load
    loadPriorityQueue();

    // Refresh queue every 10 seconds
    setInterval(loadPriorityQueue, 10000);

    // Pause refresh when modal is open (user is interacting)
    $('.modal').on('shown.bs.modal', function() {
        // User is interacting, could pause refresh
    });
});