let cartService;

class ShoppingCartService {
    cart = { items: [], total: 0 };
    busy = false;
    pendingAdd = Promise.resolve();
    currency = new Intl.NumberFormat("en-US", { style: "currency", currency: "USD" });

    setCart(data) {
        this.cart = { items: Object.values(data.items), total: data.total };
        this.updateCartDisplay();
    }

    updateCartDisplay() {
        const badge = document.getElementById("cart-items");
        if (badge) badge.textContent = this.cart.items.length;
    }

    showError(error, message) {
        if (error.response?.status === 401) {
            userService.logout();
            message = "Your session expired. Log in again to continue.";
        }
        const notice = document.getElementById("cart-notice");
        if (notice) {
            notice.textContent = message;
            notice.hidden = false;
        } else {
            templateBuilder.append("error", { error: message }, "errors");
        }
    }

    addToCart(productId) {
        const user = userService.getCurrentUser();
        this.pendingAdd = this.pendingAdd.then(() => this.saveProduct(productId, user));
        return this.pendingAdd;
    }

    async saveProduct(productId, user) {
        if (user !== userService.getCurrentUser() || !userService.isLoggedIn()) return;
        try {
            const response = await axios.post(`${config.baseUrl}/cart/products/${productId}`, {}, {timeout: 12000});
            if (user !== userService.getCurrentUser()) return;
            this.setCart(response.data);
            return true;
        } catch (error) {
            if (user === userService.getCurrentUser()) this.showError(error, "Add to cart failed. Check your connection and try again.");
            return false;
        }
    }

    async loadCart(afterCheckout = false) {
        const user = userService.getCurrentUser();
        const previous = this.cart;
        try {
            const response = await axios.get(`${config.baseUrl}/cart`);
            if (user === userService.getCurrentUser() && previous === this.cart) {
                this.setCart(response.data);
            }
        } catch (error) {
            if (user !== userService.getCurrentUser()) return;
            if (afterCheckout) {
                this.showError({}, "Order saved. Could not load your cart. Refresh before shopping again.");
            } else {
                this.showError(error, "Could not load your cart.");
            }
        }
    }

    async loadCartPage() {
        if (!userService.isLoggedIn()) return showLoginForm();
        if (this.busy) return;
        const main = document.getElementById("main");
        const loading = document.createElement("p");
        loading.className = "basket";
        loading.textContent = "Loading cart…";
        main.replaceChildren(loading);
        try {
            await this.pendingAdd;
            if (!loading.isConnected) return;
            const [template, response] = await Promise.all([
                axios.get("templates/cart.html?v=2"),
                axios.get(`${config.baseUrl}/cart`)
            ]);
            if (!loading.isConnected) return;
            this.cartTemplate = template.data;
            this.setCart(response.data);
            this.renderCart();
        } catch (error) {
            if (!loading.isConnected) return;
            loading.textContent = "Could not load your cart. Select View Cart to try again.";
            if (error.response?.status === 401) this.showError(error);
        }
    }

    renderCart(order = null) {
        const items = this.cart.items.map(item => ({
            image: /^[a-z0-9_.-]+$/i.test(item.product.imageUrl || "") ? item.product.imageUrl : "no-image.jpg",
            quantity: item.quantity,
            unitPrice: this.currency.format(item.product.price),
            lineAmount: this.currency.format(item.lineTotal)
        }));
        const count = items.reduce((sum, item) => sum + item.quantity, 0);
        document.getElementById("main").innerHTML = Mustache.render(this.cartTemplate, {
            confirmed: !!order,
            orderId: order?.orderId,
            emptyCart: !order && items.length === 0,
            hasItems: !order && items.length > 0,
            items,
            quantityLabel: count === 1 ? "1 item" : count + " items",
            amount: this.currency.format(this.cart.total)
        });
        document.getElementById("basket-title").focus();
        if (order) {
            if (order.address) {
                document.getElementById("confirmed-address").textContent =
                    `Shipping to ${order.address}, ${order.city}, ${order.state} ${order.zip}`;
            }
            return;
        }
        if (!items.length) return;

        document.querySelectorAll(".basket-photo").forEach((button, index) => {
            const image = button.querySelector("img");
            const name = this.cart.items[index].product.name;
            button.closest("li").querySelector(".basket-name").textContent = name;
            image.alt = name;
            image.onerror = () => { image.onerror = null; image.src = "./images/products/no-image.jpg"; };
            button.onclick = () => showImageDetailForm(image.alt, image.src);
        });
        const dialog = document.getElementById("review-order");
        document.getElementById("clear-cart").onclick = () => this.clearCart();
        document.getElementById("checkout").onclick = () => this.reviewOrder(dialog);
        document.getElementById("cancel-order").onclick = () => dialog.close();
        document.getElementById("edit-shipping").onclick = () => {
            dialog.close();
            editProfile();
        };
        document.getElementById("place-order").onclick = () => this.placeOrder(dialog);
        dialog.oncancel = event => { if (this.busy) event.preventDefault(); };
    }

    async clearCart() {
        if (this.busy) return;
        const view = document.querySelector(".basket");
        const user = userService.getCurrentUser();
        this.busy = true;
        try {
            const response = await axios.delete(`${config.baseUrl}/cart`);
            if (user !== userService.getCurrentUser()) return;
            this.setCart(response.data);
            if (view.isConnected) this.renderCart();
        } catch (error) {
            if (view.isConnected) this.showError(error, "Could not clear your cart. Try again.");
        } finally {
            this.busy = false;
        }
    }

    async reviewOrder(dialog) {
        if (this.busy || !this.cart.items.length) return;
        const button = document.getElementById("checkout");
        this.busy = true;
        button.disabled = true;
        button.textContent = "Checking cart…";
        document.getElementById("cart-notice").hidden = true;
        try {
            const [profile, cart] = await Promise.all([
                axios.get(`${config.baseUrl}/profile`),
                axios.get(`${config.baseUrl}/cart`)
            ]);
            if (!dialog.isConnected) return;
            const previous = this.cart;
            this.setCart(cart.data);
            if (JSON.stringify(previous) !== JSON.stringify(this.cart)) {
                this.renderCart();
                this.showError({}, "Your cart changed. Review the updated items before checking out.");
                return;
            }
            const { address, city, state, zip } = profile.data;
            const complete = [address, city, state, zip].every(value => value?.trim());
            document.getElementById("shipping-address").textContent = complete
                ? `${address}\n${city}, ${state} ${zip}`
                : "Add your shipping address in Profile, then return to your cart.";
            document.getElementById("place-order").disabled = !complete;
            dialog.showModal();
        } catch (error) {
            if (dialog.isConnected) this.showError(error, "Could not load your cart or shipping details. Try again.");
        } finally {
            this.busy = false;
            button.disabled = false;
            button.textContent = "Checkout";
        }
    }

    async placeOrder(dialog) {
        if (this.busy || !dialog.open || !this.cart.items.length) return;
        this.busy = true;
        dialog.querySelectorAll("button").forEach(button => button.disabled = true);
        document.getElementById("place-order").textContent = "Placing order…";
        try {
            // Axios already has the login token. The server uses it to find the cart and profile.
            const response = await axios.post(`${config.baseUrl}/orders`, undefined, { timeout: 20000 });
            if (response.status !== 201 || !response.data?.orderId) {
                throw new Error("Missing order confirmation");
            }
            dialog.close();
            // OrderService clears these rows in the same transaction. Never DELETE the cart here.
            this.setCart({ items: {}, total: 0 });
            this.renderCart(response.data);
            this.loadCart(true);
        } catch (error) {
            dialog.close();
            dialog.querySelectorAll("button").forEach(button => button.disabled = false);
            document.getElementById("place-order").textContent = "Place order";
            if (error.response?.status === 401) {
                this.showError(error);
                return;
            }
            if (error.response?.status === 400) {
                this.setCart({ items: {}, total: 0 });
                this.renderCart();
                this.showError(error, "Your cart was empty. No order was placed.");
                return;
            }
            this.showError(error, "We could not confirm the order. Check your cart before trying again.");
        } finally {
            this.busy = false;
        }
    }
}

document.addEventListener("DOMContentLoaded", () => {
    cartService = new ShoppingCartService();
    if (userService.isLoggedIn()) cartService.loadCart();
});
