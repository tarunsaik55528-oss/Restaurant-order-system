// Orders JavaScript for Phase 4 Restaurant Order Management System
// Handles displaying customer orders, filters, and order list functionality

document.addEventListener('DOMContentLoaded', function() {
    // Initialize orders page
    initOrdersPage();
    initOrderFilters();
    initToastNotifications();
});

/**
 * Initialize the orders page
 * Fetches and displays customer's orders from the API
 */
function initOrdersPage() {
    // In a real implementation, this would fetch from /api/orders
    // For demo, render sample orders
    renderOrders(sampleCustomerOrders);
    updateOrderCount();
}

/**
 * Sample customer orders data - in real app, fetched from API
 * @type {Array}
 */
const sampleCustomerOrders = [
    {
        orderId: 1,
        orderTime: "2026-12-10 14:30:00",
        status: "DELIVERED",
        items: 3,
        total: 450.00,
        paid: true
    },
    {
        orderId: 2,
        orderTime: "2026-12-05 19:15:00",
        status: "OUT_FOR_DELIVERY",
        items: 2,
        total: 320.50,
        paid: true
    },
    {
        orderId: 3,
        orderTime: "2026-11-28 12:45:00",
        status: "COMPLETED",
        items: 1,
        total: 180.00,
        paid: true
    }
];

/**
 * Render the orders table
 * @param {Array} orders - List of order objects
 */
function renderOrders(orders) {
    const tableBody = document.getElementById('ordersTableBody');
    const noOrdersSection = document.getElementById('noOrdersSection');

    if (!orders || orders.length === 0) {
        if (noOrdersSection) noOrdersSection.style.display = 'block';
        if (tableBody) tableBody.innerHTML = '';
        return;
    }

    if (noOrdersSection) noOrdersSection.style.display = 'none';

    let html = '';
    orders.forEach(order => {
        const statusClass = getStatusClass(order.status);
        const statusText = getStatusText(order.status);

        html += `
            <tr>
                <td>
                    <a href="order-details.html?orderId=${order.orderId}" class="text-primary fw-bold">
                        #${order.orderId}
                    </a>
                </td>
                <td>${order.orderTime}</td>
                <td><span class="status-badge bg-${statusClass} text-white">${statusText}</span></td>
                <td>${order.items}</td>
                <td>₹${order.total.toFixed(2)}</td>
                <td>${order.paid ? 'Yes' : 'No'}</td>
            </tr>
        `;
    });

    if (tableBody) tableBody.innerHTML = html;
}

/**
 * Update the summary stats shown on the orders page
 * @param {Array} orders - List of order objects
 */
function updateOrderCount() {
    const totalOrdersEl = document.getElementById('totalOrders');
    const totalSpentEl = document.getElementById('totalSpent');
    const completedOrdersEl = document.getElementById('completedOrders');
    const pendingOrdersEl = document.getElementById('pendingOrders');

    if (!sampleCustomerOrders || sampleCustomerOrders.length === 0) {
        if (totalOrdersEl) totalOrdersEl.textContent = 0;
        if (totalSpentEl) totalSpentEl.textContent = '₹0.00';
        if (completedOrdersEl) completedOrdersEl.textContent = 0;
        if (pendingOrdersEl) pendingOrdersEl.textContent = 0;
        return;
    }

    const total = sampleCustomerOrders.length;
    const totalAmount = sampleCustomerOrders.reduce((sum, o) => sum + o.total, 0);
    const completed = sampleCustomerOrders.filter(o => o.status === 'COMPLETED' || o.status === 'DELIVERED').length;
    const pending = sampleCustomerOrders.filter(o => o.status === 'PENDING' || o.status === 'CONFIRMED' || o.status === 'PREPARING' || o.status === 'READY' || o.status === 'OUT_FOR_DELIVERY').length;

    if (totalOrdersEl) totalOrdersEl.textContent = total;
    if (totalSpentEl) totalSpentEl.textContent = '₹' + totalAmount.toFixed(2);
    if (completedOrdersEl) completedOrdersEl.textContent = completed;
    if (pendingOrdersEl) pendingOrdersEl.textContent = pending;
}

/**
 * Initialize status filters (if any exist on the page)
 */
function initOrderFilters() {
    // Filter buttons - in a full implementation, these would filter the orders
    const filterBtns = document.querySelectorAll('.status-filter .status-btn');

    if (filterBtns.length > 0) {
        filterBtns.forEach(btn => {
            btn.addEventListener('click', function() {
                // Update active state
                filterBtns.forEach(b => b.classList.remove('active'));
                this.classList.add('active');

                const statusFilter = this.getAttribute('data-status');
                filterOrdersByStatus(statusFilter);
            });
        });
    });
}

/**
 * Filter orders by status
 * @param {string} status - The status filter (all, PENDING, CONFIRMED, etc.)
 */
function filterOrdersByStatus(status) {
    const rows = document.querySelectorAll('#ordersTableBody tr');

    if (status === 'all') {
        rows.forEach(row => row.style.display = '');
        return;
    }

    rows.forEach(row => {
        const statusCell = row.querySelector('.status-badge');
        if (statusCell) {
            const rowStatus = statusCell.textContent.trim();
            if (rowStatus === status || status === 'all') {
                row.style.display = '';
            } else {
                row.style.display = 'none';
            }
        }
    });
}

/**
 * Get CSS class for status badge
 * @param {string} status - The order status
 * @returns {string} CSS class name
 */
function getStatusClass(status) {
    const map = {
        'COMPLETED': 'success',
        'DELIVERED': 'success',
        'COMPLETED': 'success',
        'OUT_FOR_DELIVERY': 'info',
        'READY': 'info',
        'PREPARING': 'warning',
        'CONFIRMED': 'warning',
        'PENDING': 'secondary'
    };
    return map[status] || 'secondary';
}

/**
 * Get display text for status
 * @param {string} status - The order status
 * @returns {string} Display text
 */
function getStatusText(status) {
    const map = {
        'COMPLETED': 'Completed',
        'DELIVERED': 'Delivered',
        'COMPLETED': 'Completed',
        'OUT_FOR_DELIVERY': 'Out for Delivery',
        'READY': 'Ready',
        'PREPARING': 'Preparing',
        'CONFIRMED': 'Confirmed',
        'PENDING': 'Pending'
    };
    return map[status] || status;
}

/**
 * Initialize toast notifications system
 */
function initToastNotifications() {
    // Ensure toast container exists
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