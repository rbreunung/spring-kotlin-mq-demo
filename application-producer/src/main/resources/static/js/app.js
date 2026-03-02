// DOM Elements
const messageForm = document.getElementById('messageForm');
const messageType = document.getElementById('messageType');
const messageContent = document.getElementById('messageContent');
const priority = document.getElementById('priority');
const correlationId = document.getElementById('correlationId');
const sendButton = document.getElementById('sendButton');
const responseArea = document.getElementById('responseArea');
const responseContent = document.getElementById('responseContent');
const closeResponse = document.getElementById('closeResponse');
const messageHistory = document.getElementById('messageHistory');
const shutdownButton = document.getElementById('shutdownButton');

// Toggle structured options based on message type
messageType.addEventListener('change', () => {
    const isStructured = messageType.value === 'STRUCTURED';
    document.querySelectorAll('.structured-options').forEach(el => {
        el.classList.toggle('visible', isStructured);
    });
});

// Handle form submission
messageForm.addEventListener('submit', async (e) => {
    e.preventDefault();

    const messageTypeValue = messageType.value;
    const messageContentValue = messageContent.value.trim();

    // Basic validation
    if (!messageContentValue) {
        showResponse('Error: Message content is required', true);
        return;
    }

    // Set loading state
    setLoading(true);

    try {
        let response;
        let data;

        switch (messageTypeValue) {
            case 'TEXT':
                response = await fetch('/api/messages/send', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({ message: messageContentValue })
                });
                data = await response.json();
                break;

            case 'STRUCTURED':
                response = await fetch('/api/messages/send/structured', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        type: messageTypeValue,
                        payload: messageContentValue,
                        priority: parseInt(priority.value) || 5,
                        correlationId: correlationId.value.trim() || null
                    })
                });
                data = await response.json();
                break;

            case 'HIGH_PRIORITY':
                response = await fetch('/api/messages/send/high-priority', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({ message: messageContentValue })
                });
                data = await response.json();
                break;

            default:
                throw new Error('Unknown message type');
        }

        if (response.ok) {
            showResponse(`Message sent successfully!\n\nMessage ID: ${data.messageId}\nTimestamp: ${data.timestamp}`, false);

            if (data.messageType) {
                addToHistory(messageTypeValue, data.messageId, data.timestamp, data.priority);
            } else {
                addToHistory(messageTypeValue, data.messageId, data.timestamp);
            }

            messageForm.reset();
            priority.value = 5;
            messageContent.focus();
        } else {
            showResponse(`Error sending message: ${data.error || 'Unknown error'}`, true);
        }
    } catch (error) {
        console.error('Error:', error);
        showResponse(`Error: ${error.message}`, true);
    } finally {
        setLoading(false);
    }
});

// Show response in response area
function showResponse(message, isError) {
    responseContent.innerHTML = `<pre class="${isError ? 'error-message' : 'success-message'}">${escapeHtml(message)}</pre>`;
    responseArea.classList.remove('hidden');
    responseArea.scrollIntoView({ behavior: 'smooth' });
}

// Set loading state on button
function setLoading(isLoading) {
    if (isLoading) {
        sendButton.classList.add('loading');
        sendButton.disabled = true;
    } else {
        sendButton.classList.remove('loading');
        sendButton.disabled = false;
    }
}

// Add message to history
function addToHistory(type, messageId, timestamp, priority = null) {
    const historyItem = document.createElement('div');
    historyItem.className = 'history-item';

    let details = `Type: ${type} | Timestamp: ${timestamp}`;
    if (priority !== null) {
        details += ` | Priority: ${priority}`;
    }

    historyItem.innerHTML = `
        <strong>${escapeHtml(messageId)}</strong>
        <div class="details">${escapeHtml(details)}</div>
    `;

    // Remove placeholder if exists
    const placeholder = messageHistory.querySelector('.history-placeholder');
    if (placeholder) {
        placeholder.remove();
    }

    // Add to top of history
    messageHistory.insertBefore(historyItem, messageHistory.firstChild);
}

// Close response area
closeResponse.addEventListener('click', () => {
    responseArea.classList.add('hidden');
});

// Escape HTML to prevent XSS
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// Shutdown button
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

// Make correlation ID field copyable
correlationId.addEventListener('click', function() {
    if (this.value) {
        navigator.clipboard.writeText(this.value)
            .then(() => {
                showResponse(`Correlation ID copied to clipboard: ${escapeHtml(this.value)}`, false);
            })
            .catch(err => {
                console.error('Failed to copy:', err);
                showResponse('Failed to copy correlation ID', true);
            });
    }
});