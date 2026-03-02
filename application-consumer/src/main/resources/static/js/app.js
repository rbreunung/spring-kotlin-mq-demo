// DOM Elements
const messageHistory = document.getElementById('messageHistory');
const totalMessagesEl = document.getElementById('totalMessages');
const lastReceivedEl = document.getElementById('lastReceived');
const refreshButton = document.getElementById('refreshMessages');
const clearButton = document.getElementById('clearMessages');
const shutdownButton = document.getElementById('shutdownButton');

// Load messages on page load
window.addEventListener('DOMContentLoaded', () => {
    loadMessages();
    startAutoRefresh();
});

// Refresh messages on button click
refreshButton.addEventListener('click', () => {
    loadMessages();
    showResponse('Messages refreshed', false);
});

// Clear messages on button click
clearButton.addEventListener('click', async () => {
    if (confirm('Are you sure you want to clear all messages?')) {
        try {
            const response = await fetch('/api/messages', {
                method: 'DELETE',
                headers: {
                    'Content-Type': 'application/json'
                }
            });

            if (response.ok) {
                loadMessages();
                showResponse('Messages cleared successfully', false);
            } else {
                showResponse('Error clearing messages', true);
            }
        } catch (error) {
            console.error('Error:', error);
            showResponse(`Error: ${error.message}`, true);
        }
    }
});

// Fetch all messages from the API
async function loadMessages() {
    try {
        const response = await fetch('/api/messages');

        if (!response.ok) {
            throw new Error('Failed to fetch messages');
        }

        const messages = await response.json();

        if (messages.length === 0) {
            messageHistory.innerHTML = '<p class="history-placeholder">No messages received yet</p>';
            totalMessagesEl.textContent = '0';
            lastReceivedEl.textContent = '-';
            return;
        }

        displayMessages(messages);
        updateStats(messages);

    } catch (error) {
        console.error('Error loading messages:', error);
        messageHistory.innerHTML = '<p class="error-message">Failed to load messages. Please check if the consumer service is running.</p>';
        totalMessagesEl.textContent = '-';
        lastReceivedEl.textContent = '-';
    }
}

// Display messages in the history
function displayMessages(messages) {
    messageHistory.innerHTML = '';

    messages.forEach(message => {
        const messageEl = document.createElement('div');
        messageEl.className = 'history-item';

        // Format timestamp
        const timestamp = formatTimestamp(message.timestamp);

        // Format priority badge
        const priorityBadge = message.priority > 7
            ? `<span class="priority-badge high">${message.priority}</span>`
            : message.priority > 3
                ? `<span class="priority-badge medium">${message.priority}</span>`
                : `<span class="priority-badge low">${message.priority}</span>`;

        // Format correlation ID if present
        const correlationId = message.correlationId
            ? `<div class="correlation-id">
                <strong>Correlation ID:</strong>
                <span class="correlation-value">${escapeHtml(message.correlationId)}</span>
                <button class="copy-button" data-id="${escapeHtml(message.correlationId)}" title="Copy">
                    <svg viewBox="0 0 24 24" width="16" height="16" fill="currentColor">
                        <path d="M16 1H4c-1.1 0-2 .9-2 2v14h2V3h12V1zm3 4H8c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h11c1.1 0 2-.9 2-2V7c0-1.1-.9-2-2-2zm0 16H8V7h11v14z"/>
                    </svg>
                </button>
               </div>`
            : '';

        messageEl.innerHTML = `
            <div class="message-header">
                <strong class="message-id">${escapeHtml(message.id)}</strong>
                <span class="message-type">${escapeHtml(message.messageType)}</span>
                ${priorityBadge}
            </div>
            <div class="message-content">${escapeHtml(message.payload)}</div>
            <div class="message-footer">
                <div class="timestamp">${timestamp}</div>
                <div class="source">Source: ${escapeHtml(message.source)}</div>
                ${correlationId}
            </div>
        `;

        messageHistory.appendChild(messageEl);
    });

    // Add event listeners for copy buttons
    document.querySelectorAll('.copy-button').forEach(button => {
        button.addEventListener('click', (e) => {
            const correlationId = e.target.getAttribute('data-id');
            navigator.clipboard.writeText(correlationId)
                .then(() => {
                    showResponse('Correlation ID copied to clipboard', false);
                })
                .catch(err => {
                    console.error('Failed to copy:', err);
                    showResponse('Failed to copy correlation ID', true);
                });
        });
    });
}

// Update statistics
function updateStats(messages) {
    totalMessagesEl.textContent = messages.length;

    if (messages.length > 0) {
        const lastMessage = messages[messages.length - 1];
        lastReceivedEl.textContent = formatTimestamp(lastMessage.timestamp);
    }
}

shutdownButton.addEventListener('click', async () => {
    if (!confirm('Are you sure you want to shut down the producer service?')) return;

    shutdownButton.disabled = true;
    shutdownButton.textContent = 'Shutting down...';

    try {
        const response = await fetch('/shutdown', { method: 'POST' });
        const data = await response.json();
        showResponse(`Shutdown initiated: ${escapeHtml(data.status)}`, false);
    } catch (error) {
        // Server closes the connection before the response arrives — that is expected
        showResponse('Shutdown initiated — server is stopping', false);
    }
});

// Auto-refresh messages every 5 seconds
let autoRefreshInterval;
function startAutoRefresh() {
    autoRefreshInterval = setInterval(() => {
        loadMessages();
    }, 5000);
}

// Format timestamp
function formatTimestamp(timestamp) {
    try {
        const date = new Date(timestamp);
        return date.toLocaleString();
    } catch (error) {
        return timestamp;
    }
}

// Show response in response area
function showResponse(message, isError) {
    // For now, just use console or simple alert
    if (isError) {
        console.error(message);
    } else {
        console.log(message);
    }
}

// Escape HTML to prevent XSS
function escapeHtml(text) {
    if (!text) return '';

    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}