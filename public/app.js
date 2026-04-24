// Application Controller Pattern

const app = {
    stateMap: ["PENDING", "CONFIRMED", "SHIPPED", "DELIVERED"],

    init() {
        console.log("App initialized");
        this.fetchOrder();
    },

    async promptNewOrder() {
        const { value: formValues } = await Swal.fire({
            title: 'Create Custom Order',
            html:
                '<input id="swal-input1" class="swal2-input" placeholder="Customer Name (e.g. John Doe)">' +
                '<input id="swal-input2" class="swal2-input" placeholder="Product Name (e.g. Laptop)">' +
                '<input id="swal-input3" class="swal2-input" type="number" placeholder="Quantity" value="1">' +
                '<input id="swal-input4" class="swal2-input" type="number" step="0.01" placeholder="Unit Price">',
            focusConfirm: false,
            showCancelButton: true,
            confirmButtonText: 'Place Order',
            confirmButtonColor: '#2ecc71',
            preConfirm: () => {
                return {
                    customer: document.getElementById('swal-input1').value || 'Anonymous',
                    product: document.getElementById('swal-input2').value || 'Generic Item',
                    qty: document.getElementById('swal-input3').value || 1,
                    price: document.getElementById('swal-input4').value || 0
                }
            }
        });

        if (formValues) {
            let encodedCust = encodeURIComponent(formValues.customer);
            let encodedProd = encodeURIComponent(formValues.product);
            let url = `/api/order/create?customer=${encodedCust}&product=${encodedProd}&qty=${formValues.qty}&price=${formValues.price}`;
            
            this.addToHistory(`> Generating new custom order for ${formValues.customer}...`, "action");

            try {
                const response = await fetch(url, { method: 'POST' });
                const data = await response.json();
                
                if (data.success) {
                    Swal.fire({
                        icon: "success",
                        title: "Custom Order Created!",
                        text: "Starting State: PENDING",
                        timer: 2000,
                        showConfirmButton: false,
                        toast: true,
                        position: 'top-end'
                    });
                    this.addToHistory(`Success: Order created! Status is PENDING.`, "success");
                    this.updateUI(data.order);
                }
            } catch (e) {
                console.error("Failed to create order", e);
                this.addToHistory(`Error: Failed to create order.`, "error");
            }
        }
    },

    async fetchOrder() {
        try {
            const response = await fetch('/api/order');
            const data = await response.json();
            this.updateUI(data);
        } catch (e) {
            console.error("Could not fetch order from Java backend:", e);
            Swal.fire({
                icon: "error",
                title: "Connection Failed",
                text: "Ensure the Java WebServer is running."
            });
        }
    },

    async dispatchAction(actionName) {
        this.addToHistory(`> Dispatching action: '${actionName}'`, "action");
        try {
            const response = await fetch(`/api/order/action?type=${actionName}`, { method: 'POST' });
            const data = await response.json();

            if (data.success) {
                // Determine if it was a real state change by inspecting the message
                if (data.message.includes("rejected")) {
                    Swal.fire({
                        icon: "warning",
                        title: "Action Blocked by State Pattern",
                        text: data.message,
                        timer: 2500,
                        showConfirmButton: false,
                        toast: true,
                        position: 'top-end'
                    });
                    this.addToHistory(`Blocked: ${data.message}`, "warning");
                } else if (actionName === 'reset') {
                    Swal.fire({
                        icon: "info",
                        title: "System Reset",
                        text: "A new order has been generated.",
                        timer: 2000,
                        showConfirmButton: false,
                        toast: true,
                        position: 'top-end'
                    });
                } else {
                    Swal.fire({
                        icon: "success",
                        title: "State Transitioned!",
                        text: data.message,
                        timer: 2000,
                        showConfirmButton: false,
                        toast: true,
                        position: 'top-end'
                    });
                    this.addToHistory(`Transitioned: ${data.message}`, "success");
                }
                
                this.updateUI(data.order);
            } else {
                Swal.fire({ icon: "error", title: "Error", text: data.error });
                this.addToHistory(`Error: ${data.error}`, "error");
            }
        } catch (e) {
            console.error("Action error:", e);
            this.addToHistory(`Error: Server unreachable`, "error");
        }
    },

    updateUI(order) {
        // Update texts
        document.getElementById("display-id").innerText = order.orderId;
        document.getElementById("display-customer").innerText = order.customer;
        document.getElementById("display-total").innerText = order.total.toFixed(2);

        // Update exact pipeline logic
        this.renderPipeline(order.state);
    },

    renderPipeline(currentState) {
        // Handle Cancelled separately
        const overlay = document.getElementById("cancelled-overlay");
        if (currentState === "CANCELLED") {
            overlay.classList.remove("hidden");
            return;
        } else {
            overlay.classList.add("hidden");
        }

        let passed = true;
        this.stateMap.forEach((stateName, index) => {
            const stepEl = document.getElementById(`step-${stateName}`);
            const lineEl = document.getElementById(`line-${index}`); // Line before this step (doesn't exist for 0)

            // Reset classes
            stepEl.className = "step state-" + stateName;
            if (lineEl) lineEl.className = "line";

            if (stateName === currentState) {
                stepEl.classList.add("active");
                passed = false;
            } else if (passed) {
                stepEl.classList.add("completed");
                if (lineEl) lineEl.classList.add("filled");
            }

            // Fill line connecting to the current active step as well
            if (stateName === currentState && lineEl) {
                lineEl.classList.add("filled");
            }
        });
    },

    addToHistory(message, type = "system") {
        const logContainer = document.getElementById("history-log");
        const entry = document.createElement("div");
        entry.className = `log-entry ${type}`;
        
        const time = new Date().toLocaleTimeString();
        entry.innerText = `[${time}] ${message}`;
        
        logContainer.appendChild(entry);
        logContainer.scrollTop = logContainer.scrollHeight;
    }
};

// Bootstrap
document.addEventListener('DOMContentLoaded', () => {
    app.init();
});
