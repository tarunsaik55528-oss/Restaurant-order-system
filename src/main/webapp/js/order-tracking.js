// Order Tracking JavaScript for Phase 4 Restaurant Order Management System
// Handles order tracking page with visual progress tracker

document.addEventListener('DOMContentLoaded', function() {
    // Initialize order tracking page
    initOrderTracking();
    initStatusPolling();
    initToastNotifications();
});

/**
 * Initialize the order tracking page
 * Displays live order tracking with progress visualization
 */
function initOrderTracking() {
    // Get order ID from URL parameters
    const urlParams = new URLSearchParams(window.location.search);
    const orderId = urlParams.get('orderId');

    if (!orderId) {
        showOrderNotFound();
        return;
    }

    // In a real implementation, this would fetch from /api/orders/{id}/tracking
    // For demo, initialize with sample order data
    initOrderStatus(parseInt(orderId));
}

/**
 * Initialize order status with demo data
 * @param {number} orderId - The order ID to track
 */
function initOrderStatus(orderId) {
    // In real app: fetch(`/api/orders/${orderId}/tracking`)
    // For demo, set up sample order progress
    setupSampleOrderTracking(orderId);
}

/**
 * Set up sample order tracking with progress updates
 * @param {number} orderId - The order ID
 */
function setupSampleOrderTracking(orderId) {
    // Sample order data for tracking demo
    const sampleOrders = {
        1: { status: "COMPLETED", progress: 100, steps: ["Order Placed", "Confirmed", "Preparing", "Ready", "Out for Delivery", "Completed"] },
        2: { status: "OUT_FOR_DELIVERY", progress: 80, steps: ["Order Placed", "Confirmed", "Preparing", "Ready", "Out for Delivery", "Completed"] },
        3: { status: "PREPARING", progress: 50, steps: ["Order Placed", "Confirmed", "Preparing", "Ready", "Out for Delivery", "Completed"] },
        4: { status: "CONFIRMED", progress: 30, steps: ["Order Placed", "Confirmed", "Preparing", "Ready", "Out for Delivery", "Completed"] },
        5: { status: "PENDING", progress: 10, steps: ["Order Placed", "Confirmed", "Preparing", "Ready", "Out for Delivery", "Completed"] },
        6: { status: "PREPARING", progress: 65, steps: ["Order Placed", "Confirmed", "Preparing", "Ready", "Out for Delivery", "Completed"] }
    };

    const orderData = sampleOrders[orderId] || sampleOrders[5]; // Default to PENDING

    // Update progress tracker
    updateProgressTracker(orderData.progress, orderData.steps);

    // Update status badge
    updateStatusBadge(orderData.status);

    // Start polling for status updates (simulated)
    startSimulatedStatusPolling(orderId, orderData.status);
}

/**
 * Update the progress tracker visualization
 * @param {number} progress - Progress percentage (0-100)
 * @param {Array} steps - Array of step names in order
 */
function updateProgressTracker(progress, steps) {
    const progressBar = document.querySelector('.progress-bar');
    if (progressBar) {
        progressBar.style.width = progress + '%';
    }

    const progressText = document.getElementById('progressText');
    if (progressText) progressText.textContent = `${Math.round(progress)}% Complete`;

    // Update step highlights
    const stepElements = [
        document.getElementById('progressStep1'),
        document.getElementById('progressStep2'),
        document.getElementById('progressStep3'),
        document.getElementById('progressStep4'),
        document.getElementById('progressStep5'),
        document.getElementById('progressStep6')
    ];

    stepElements.forEach((element, index) => {
        if (element) {
            if (index < steps.length) {
                element.textContent = steps[index];
                if (index < Math.round(progress / 20)) { // Rough mapping
                    element.className = 'text-primary fw-bold';
                } else {
                    element.className = 'text-muted';
                }
            }
        }
    });
}

/**
 * Update the status badge color and text
 * @param {string} status - The current order status
 */
function updateStatusBadge(status) {
    const statusMap = {
        'PENDING': { text: 'Pending', class: 'secondary' },
        'CONFIRMED': { text: 'Confirmed', class: 'warning' },
        'PREPARING': { text: 'Preparing', class: 'warning' },
        'READY': { text: 'Ready', class: 'info' },
        'OUT_FOR_DELIVERY': { text: 'Out for Delivery', class: 'info' },
        'COMPLETED': { text: 'Completed', class: 'success' },
        'CANCELLED': { text: 'Cancelled', class: 'danger' }
    };

    const statusInfo = statusMap[status] || { text: status, class: 'secondary' };
    const statusBadge = document.querySelector('.order-status-badge') ||
                       document.getElementById('orderStatusBadge');

    if (statusBadge) {
        statusBadge.textContent = statusInfo.text;
        statusBadge.className = `order-status-badge bg-${statusInfo.class} text-white px-3 py-2 rounded-pill mb-3`;
    }
}

/**
 * Start simulated status polling for order tracking
 * In a real app, this would use WebSocket or periodic API calls
 * @param {number} orderId - The order ID
 * @param {string} initialStatus - The initial status
 */
function startSimulatedStatusPolling(orderId, initialStatus) {
    // Simulate status progression every 3 seconds
    const statusProgression = {
        PENDING: ['CONFIRMED'],
        CONFIRMED: ['PREPARING'],
        PREPARING: ['READY'],
        READY: ['OUT_FOR_DELIVERY'],
        OUT_FOR_DELIVERY: ['COMPLETED'],
        COMPLETED: [], // Terminal state
        CANCELLED: [] // Terminal state
    };

    let currentStatus = initialStatus;
    let pollCount = 0;

    const pollInterval = setInterval(() => {
        pollCount++;

        // Get next status
        const nextStatuses = statusProgression[currentStatus] || [];
        if (nextStatuses.length === 0 || currentStatus === 'COMPLETED' || currentStatus === 'CANCELLED') {
            // Order reached terminal state
            clearInterval(pollInterval);
            updateStatusBadge(currentStatus);
            showToast('Order ' + (currentStatus === 'COMPLETED' ? 'completed' : 'cancelled'), 'success');
            return;
        }

        // Move to next status (for demo, just take the first available)
        const nextStatus = nextStatuses[0];
        if (nextStatus && nextStatus !== currentStatus) {
            currentStatus = nextStatus;
            updateStatusBadge(currentStatus);
            updateProgressTracker( Math.round((statusOrderIndex(currentStatus) + 1) / 6 * 100), getStatusSteps(currentStatus) );
        }
    }, 3000); // Poll every 3 seconds

    // Auto-stop after 15 seconds (5 polls) for demo
    setTimeout(() => {
        clearInterval(pollInterval);
    }, 15000);
}

/**
 * Get the index of a status in the order flow
 * @param {string} status - The order status
 * @returns {number} Index (0-5)
 */
function statusOrderIndex(status) {
    const map = {
        PENDING: 0,
        CONFIRMED: 1,
        PREPARING: 2,
        READY: 3,
        OUT_FOR_DELIVERY: 4,
        COMPLETED: 5,
        CANCELLED: 5
    };
    return map[status] || 0;
}

/**
 * Get the status steps (descriptions) for a given status
 * @param {string} status - The order status
 * @returns {Array} Array of step description strings
 */
function getStatusSteps(status) {
    const stepsMap = {
        PENDING: ['Order Placed'],
        CONFIRMED: ['Order Placed', 'Confirmed'],
        PREPARING: ['Order Placed', 'Confirmed', 'Preparing'],
        READY: ['Order Placed', 'Confirmed', 'Preparing', 'Ready'],
        OUT_FOR_DELIVERY: ['Order Placed', 'Confirmed', 'Preparing', 'Ready', 'Out for Delivery'],
        COMPLETED: ['Order Placed', 'Confirmed', 'Preparing', 'Ready', 'Out for Delivery', 'Completed'],
        CANCELLED: ['Order Placed', 'Cancelled']
    };
    return stepsMap[status] || ['Order Placed'];
}

/**
 * Show order not found message
 */
function showOrderNotFound() {
    const trackContainer = document.querySelector('.order-tracking-container');
    if (trackContainer) {
        trackContainer.innerHTML = `
            <div class="alert alert-danger text-center py-5">
                <i class="fa fa-exclamation-circle fa-3x mb-3"></i>
                <h3>Order Not Found</h3>
                <p>The order tracking page could not be found. Please check the order ID and try again.</p>
                <hr>
                <a href="orders.html" class="btn btn-primary">View My Orders</a>
            </div>
        `;
    } else {
        alert('Order not found');
    }
}

/**
 * Initialize toast notifications
 */
function initToastNotifications() {
    if (!document.getElementById('toastContainer')) {
        const container = document.createElement('div');
        container.id = 'toastContainer';
        container.className = 'toast-container position-fixed bottom-0 end-0 p-3 z-index-1090';
        container.style.cssText = 'z-index: 1090;';
        document.body.appendChild(container);
    }
}

/**
 * Show a toast notification
 * @param {string} message - The message to display
 * @param {string} type - 'success' or 'error'
 */
function showToast(message, type = 'success') {
    const toastContainer = document.getElementById('toastContainer');
    if (!toastContainer) {
        alert(message);
        return;
    }

    const liveToast = document.getElementById('liveToast');
    if (!liveToast) return;

    // Set message
    const toastBody = liveToast.querySelector('.toast-body');
    if (toastBody) toastBody.textContent = message;

    // Update icon
    const iconEl = liveToast.querySelector('i.fa');
    if (iconEl) {
        iconEl.className = `fa fa-${type === 'success' ? 'check-circle' : 'exclamation-circle'}`;
    }

    // Update header colors
    const header = liveToast.querySelector('.toast-header');
    if (header) {
        header.style.background = type === 'success' ? '#d4edda' : '#f8d7da';
        header.style.color = type === 'success' ? '#155724' : '#721c24';
    }

    // Show the toast
    const toast = new bootstrap.Toast(liveToast);
    toast.show();
}