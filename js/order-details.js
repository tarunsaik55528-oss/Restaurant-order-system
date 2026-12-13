// Order Details JavaScript for Phase 4 Restaurant Order Management System
// Handles order details page functionality

document.addEventListener('DOMContentLoaded', function() {
    // Initialize order details page
    initOrderDetails();
    initOrderTracking();
    initToastNotifications();
});

/**
 * Initialize order details page
 * Fetches and displays specific order details
 */
function initOrderDetails() {
    // Get order ID from URL parameters
    const urlParams = new URLSearchParams(window.location.search);
    const orderId = urlParams.get('orderId');

    if (!orderId) {
        showError('Order ID not specified');
        return;
    }

    // In a real implementation, fetch from /api/orders/{orderId}
    // For demo, load sample order details
    loadOrderDetails(parseInt(orderId));
}

/**
 * Load order details from API or demo data
 * @param {number} orderId - The order ID to load
 */
function loadOrderDetails(orderId) {
    // In real app: fetch(`/api/orders/${orderId}`)
    // For demo, use sample data and check if order exists
    const order = getSampleOrderById(orderId);

    if (!order) {
        showError('Order not found');
        return;
    }

    renderOrderDetails(order);
}

/**
 * Get sample order by ID from demo data
 * @param {number} orderId - The order ID
 * @returns {Object|undefined} Order object or undefined
 */
function getSampleOrderById(orderId) {
    const orders = [
        {
            orderId: 1,
            orderTime: "2026-12-10 14:30:00",
            status: "DELIVERED",
            customerName: "John Doe",
            customerPhone: "98765 43210",
            deliveryAddress: "123 Main Street",
            deliveryCity: "Mumbai",
            deliveryPincode: "400001",
            specialInstructions: "No onions, extra spice",
            paymentMethod: "UPI",
            paidAt: "2026-12-10 14:55:00",
            items: [
                { name: "Paneer Butter Masala", quantity: 2, price: 280.00 },
                { name: "Garlic Naan", quantity: 1, price: 60.00 },
                { name: "Cold Drink", quantity: 2, price: 40.00 }
            ],
            subtotal: 420.00,
            tax: 21.00,
            discount: 0.00,
            deliveryFee: 10.00,
            grandTotal: 451.00
        },
        {
            orderId: 2,
            orderTime: "2026-12-05 19:15:00",
            status: "OUT_FOR_DELIVERY",
            customerName: "Jane Smith",
            customerPhone: "87654 32109",
            deliveryAddress: "45 Park Avenue",
            deliveryCity: "Delhi",
            deliveryPincode: "110001",
            specialInstructions: "Extra cheese",
            paymentMethod: "Card",
            paidAt: "2026-12-05 19:45:00",
            items: [
                { name: "Veg Pizza", quantity: 1, price: 350.00 }
            ],
            subtotal: 350.00,
            tax: 17.50,
            discount: 17.50, // 5% discount for order >= 50
            deliveryFee: 0.00, // Free delivery (above threshold)
            grandTotal: 350.00
        }
    ];

    return orders.find(o => o.orderId === orderId) || undefined;
}

/**
 * Render order details HTML
 * @param {Object} order - Order object to render
 */
function renderOrderDetails(order) {
    // Set order ID and time
    const orderIdEl = document.querySelector('h4 small') || document.getElementById('detailOrderId');
    if (orderIdEl) orderIdEl.textContent = '#' + order.orderId;

    // Set order time
    const orderTimeEl = document.getElementById('detailOrderTime');
    if (orderTimeEl) orderTimeEl.textContent = 'Order placed on ' + order.orderTime;

    // Set customer details
    setTextIfExists('detailCustomerName', order.customerName);
    setTextIfExists('detailCustomerPhone', order.customerPhone);
    setTextIfExists('detailDeliveryAddress', order.deliveryAddress);
    setTextIfExists('detailDeliveryCity', order.deliveryCity);
    setTextIfExists('detailDeliveryPincode', order.deliveryPincode);

    // Set special instructions
    setTextIfExists('detailSpecialInstructions', order.specialInstructions || 'No special instructions');

    // Set payment method
    const paymentMethodEl = document.getElementById('detailPaymentMethod');
    if (paymentMethodEl) {
        const paymentMap = {
            'CASH': 'Cash on Delivery',
            'UPI': 'UPI / PhonePe / Google Pay',
            'CARD': 'Credit/Debit Card',
            'NETBANKING': 'Net Banking'
        };
        paymentMethodEl.textContent = paymentMap[order.paymentMethod] || order.paymentMethod;
    }

    // Set paid at
    setTextIfExists('detailPaidAt', order.paidAt || 'Not yet paid');

    // Render items
    renderOrderItems(order.items);

    // Set order summary
    setTextIfExists('detailSubtotal', '₹' + order.subtotal.toFixed(2));
    setTextIfExists('detailTax', '₹' + order.tax.toFixed(2));
    setTextIfExists('detailDiscount', '₹' + order.discount.toFixed(2));
    setTextIfExists('detailDeliveryFee', '₹' + order.deliveryFee.toFixed(2));
    setTextIfExists('detailGrandTotal', '₹' + order.grandTotal.toFixed(2));

    // Set item count
    const itemCountEl = document.getElementById('detailItemCount');
    if (itemCountEl) itemCountEl.textContent = order.items.length;

    // Set status badge
    setOrderStatusBadge(order.status);

    // Set order progress
    setOrderProgress(order.status);
}

/**
 * Set text content if element exists
 * @param {string|undefined} elementId - The element ID or reference
 * @param {string} text - The text to set
 */
function setTextIfExists(elementId, text) {
    const el = typeof elementId === 'string' ? document.getElementById(elementId) : elementId;
    if (el) el.textContent = text;
}

/**
 * Render order items in the details page
 * @param {Array} items - List of order items
 */
function renderOrderItems(items) {
    const container = document.getElementById('orderItemsContainer');
    if (!container) return;

    if (!items || items.length === 0) {
        container.innerHTML = '<p class="text-muted">No items found</p>';
        return;
    }

    let html = '';
    items.forEach(item => {
        html += `
            <div class="food-item">
                <span class="food-item-name">${item.name}</span>
                <span>Qty: ${item.quantity} | ₹${item.price.toFixed(2)} each</span>
            </div>
        `;
    });
    container.innerHTML = html;
}

/**
 * Set the status badge color and text
 * @param {string} status - The order status
 */
function setOrderStatusBadge(status) {
    const statusMap = {
        'PENDING': { text: 'Pending', class: 'secondary' },
        'CONFIRMED': { text: 'Confirmed', class: 'warning' },
        'PREPARING': { text: 'Preparing', class: 'warning' },
        'READY': { text: 'Ready', class: 'info' },
        'OUT_FOR_DELIVERY': { text: 'Out for Delivery', class: 'info' },
        'COMPLETED': { text: 'Completed', class: 'success' },
        'CANCELLED': { text: 'Cancelled', class: 'danger' },
        'DELIVERED': { text: 'Delivered', class: 'success' }
    };

    const statusInfo = statusMap[status] || { text: status, class: 'secondary' };
    const statusBadge = document.getElementById('detailStatus');
    if (statusBadge) {
        statusBadge.textContent = statusInfo.text;
        statusBadge.className = `status-badge bg-${statusInfo.class} text-white`;
    }
}

/**
 * Set the order progress tracker
 * @param {string} currentStatus - The current order status
 */
function setOrderProgress(currentStatus) {
    const statusOrder = ['PENDING', 'CONFIRMED', 'PREPARING', 'READY', 'OUT_FOR_DELIVERY', 'COMPLETED'];
    const currentIndex = statusOrder.indexOf(currentStatus);
    const totalSteps = statusOrder.length;
    const progressPercentage = ((currentIndex + 1) / totalSteps) * 100;

    const progressBar = document.querySelector('.progress-bar');
    if (progressBar) {
        progressBar.style.width = progressPercentage + '%';
    }

    const progressText = document.getElementById('progressText');
    if (progressText) progressText.textContent = currentStatus;

    // Update step highlights
    const steps = ['progressStep1', 'progressStep2', 'progressStep3', 'progressStep4', 'progressStep5', 'progressStep6'];
    steps.forEach((stepId, index) => {
        const element = document.getElementById(stepId);
        if (element) {
            if (index <= currentIndex) {
                element.className = 'text-primary fw-bold';
            } else {
                element.className = 'text-muted';
            }
        }
    });
}

/**
 * Show error message on the order details page
 * @param {string} message - The error message
 */
function showError(message) {
    const orderDetails = document.querySelector('.card-body');
    if (orderDetails) {
        orderDetails.innerHTML = `
            <div class="alert alert-danger">
                <i class="fa fa-exclamation-circle me-2"></i>${message}
            </div>
        `;
    } else {
        alert(message);
    }
}

/**
 * Initialize order tracking functionality
 */
function initOrderTracking() {
    // In a real app, this would set up polling or WebSocket for live order tracking
    // For demo, just initialize the progress tracker
    const orderStatus = document.getElementById('detailStatus')?.textContent;
    if (orderStatus) {
        setOrderProgress(orderStatus);
    }
}

/**
 * Initialize toast notifications system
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