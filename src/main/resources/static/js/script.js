
// ==========================================
// 1. LOAD SAVED DATA
// ==========================================

const cart = JSON.parse(localStorage.getItem("cart")) || [];

const API_BASE_URL = "http://localhost:8080";


// ==========================================
// 2. SELECT HTML ELEMENTS
// ==========================================

// Cart elements
const cartCount = document.querySelector(".cart-count");
const cartItemsContainer = document.querySelector("#cart-items");
const cartTotalElement = document.querySelector("#cart-total");
const clearCartButton = document.querySelector("#clear-cart");
const checkoutButton = document.querySelector("#checkout-btn");
const checkoutMessage = document.querySelector("#checkout-message");

// Product elements
const productsContainer = document.querySelector("#products-container");

// Authentication elements
const registerForm = document.querySelector("#register-form");
const loginForm = document.querySelector("#login-form");

const registerMessage = document.querySelector("#register-message");
const loginMessage = document.querySelector("#login-message");


// ==========================================
// 3. STORE BACKEND PRODUCTS
// ==========================================

let availableProducts = [];


// ==========================================
// 4. AUTHENTICATED FETCH HELPER
// ==========================================

function authenticatedFetch(url, options = {}) {

    const token = localStorage.getItem("token");
    const tokenType = localStorage.getItem("tokenType") || "Bearer";

    if (!token) {
        throw new Error("Please log in before placing an order.");
    }

    const headers = new Headers(options.headers || {});

    headers.set(
        "Authorization",
        `${tokenType} ${token}`
    );

    return fetch(url, {
        ...options,
        headers: headers
    });

}


// ==========================================
// 5. FETCH PRODUCTS
// ==========================================

async function fetchProducts() {

    try {

        productsContainer.textContent = "Loading products...";

        const response = await fetch(
            `${API_BASE_URL}/api/products`
        );

        if (!response.ok) {
            throw new Error("Failed to fetch products");
        }

        const products = await response.json();

        availableProducts = products;

        displayProducts(products);

    } catch (error) {

        console.error("Product loading error:", error);

        productsContainer.textContent =
            "Unable to load products. Please try again later.";

    }

}


// ==========================================
// 6. DISPLAY PRODUCTS
// ==========================================

function displayProducts(products) {

    productsContainer.innerHTML = "";

    if (products.length === 0) {

        productsContainer.textContent = "No products available.";

        return;

    }

    products.forEach(function(product) {

        const productCard = document.createElement("article");

        productCard.classList.add("product-card");


        const productBody = document.createElement("div");

        productBody.classList.add("product-body");


        const productName = document.createElement("h3");

        productName.textContent = product.name;


        const productDescription = document.createElement("p");

        productDescription.textContent =
            "Quality product available at MyStore.";


        const productPrice = document.createElement("p");

        productPrice.classList.add("price");

        productPrice.textContent = "₹" + product.price;


        const productStock = document.createElement("p");

        productStock.textContent =
            product.stock > 0
                ? "Stock available: " + product.stock
                : "Out of stock";


        const addButton = document.createElement("button");

        addButton.type = "button";

        addButton.classList.add("btn");

        addButton.textContent =
            product.stock > 0 ? "Add to Cart" : "Out of Stock";

        addButton.disabled = product.stock <= 0;


        addButton.addEventListener("click", function() {

            addToCart(product);

        });


        productBody.appendChild(productName);
        productBody.appendChild(productDescription);
        productBody.appendChild(productPrice);
        productBody.appendChild(productStock);
        productBody.appendChild(addButton);

        productCard.appendChild(productBody);

        productsContainer.appendChild(productCard);

    });

}


// ==========================================
// 7. ADD PRODUCT TO CART
// ==========================================

function addToCart(product) {

    const existingProduct = cart.find(function(item) {

        return item.id === product.id;

    });


    const requestedQuantity = existingProduct
        ? existingProduct.quantity + 1
        : 1;


    if (requestedQuantity > product.stock) {

        alert("Sorry, available stock is only " + product.stock);

        return;

    }


    if (existingProduct) {

        existingProduct.quantity++;

    } else {

        cart.push({

            id: product.id,
            name: product.name,
            price: product.price,
            quantity: 1

        });

    }


    updateCart();

    console.log(product.name + " added to cart!");

}


// ==========================================
// 8. DISPLAY CART
// ==========================================

function displayCart() {

    cartItemsContainer.innerHTML = "";

    if (cart.length === 0) {

        cartItemsContainer.textContent =
            "Your cart is empty. Start shopping!";

    } else {

        cart.forEach(function(item) {

            const cartItem = document.createElement("div");

            cartItem.textContent =
                item.name + " - ₹" + item.price +
                " × " + item.quantity;


            // Increase quantity
            const increaseButton = document.createElement("button");

            increaseButton.type = "button";

            increaseButton.textContent = "+";

            increaseButton.addEventListener("click", function() {

                const product = availableProducts.find(function(product) {

                    return product.id === item.id;

                });

                if (!product) {

                    alert("Product information unavailable.");

                    return;

                }

                if (item.quantity >= product.stock) {

                    alert("Maximum available stock reached.");

                    return;

                }

                item.quantity++;

                updateCart();

            });


            // Decrease quantity
            const decreaseButton = document.createElement("button");

            decreaseButton.type = "button";

            decreaseButton.textContent = "-";

            decreaseButton.addEventListener("click", function() {

                if (item.quantity > 1) {

                    item.quantity--;

                } else {

                    const itemIndex = cart.findIndex(function(cartProduct) {

                        return cartProduct.id === item.id;

                    });

                    cart.splice(itemIndex, 1);

                }

                updateCart();

            });


            // Remove product
            const removeButton = document.createElement("button");

            removeButton.type = "button";

            removeButton.textContent = "Remove";

            removeButton.addEventListener("click", function() {

                const itemIndex = cart.findIndex(function(cartProduct) {

                    return cartProduct.id === item.id;

                });

                cart.splice(itemIndex, 1);

                updateCart();

            });


            cartItem.appendChild(increaseButton);
            cartItem.appendChild(decreaseButton);
            cartItem.appendChild(removeButton);

            cartItemsContainer.appendChild(cartItem);

        });

    }


    // Calculate total price
    let totalPrice = 0;

    cart.forEach(function(item) {

        totalPrice += item.price * item.quantity;

    });


    // Calculate total quantity
    const totalQuantity = cart.reduce(function(total, item) {

        return total + item.quantity;

    }, 0);


    cartCount.textContent = totalQuantity;

    cartTotalElement.textContent = "Total: ₹" + totalPrice;

    checkoutButton.disabled = cart.length === 0;

}


// ==========================================
// 9. UPDATE CART
// ==========================================

function updateCart() {

    localStorage.setItem("cart", JSON.stringify(cart));

    displayCart();

}


// ==========================================
// 10. CLEAR CART
// ==========================================

clearCartButton.addEventListener("click", function() {

    cart.length = 0;

    updateCart();

    checkoutMessage.textContent = "";

});


// ==========================================
// 11. CHECKOUT
// ==========================================

checkoutButton.addEventListener("click", async function() {

    if (cart.length === 0) {

        checkoutMessage.textContent = "Your cart is empty.";

        return;

    }

    checkoutButton.disabled = true;

    checkoutMessage.textContent = "Placing your order...";


    try {

        // Build multi-product order request
        const orderPayload = {

            items: cart.map(function(item) {

                return {
                    productId: item.id,
                    quantity: item.quantity
                };

            })

        };


        // Send authenticated POST request
        const response = await authenticatedFetch(
            `${API_BASE_URL}/api/orders`,
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(orderPayload)

            }
        );


        // Backend returns text on successful order
        const responseText = await response.text();


        if (!response.ok) {

            let errorMessage = responseText;

            // Handle JSON error responses
            try {

                const errorData = JSON.parse(responseText);

                errorMessage =
                    errorData.message || responseText;

            } catch (error) {
                // Response was plain text
            }


            if (response.status === 401) {

                throw new Error(
                    "Your login session is invalid or expired. Please log in again."
                );

            }

            if (response.status === 403) {

                throw new Error(
                    "You do not have permission to place this order."
                );

            }

            if (response.status === 409) {

                throw new Error(
                    errorMessage || "Insufficient stock. Please review your cart."
                );

            }

            throw new Error(
                errorMessage || "Order failed. Status: " + response.status
            );

        }


        // SUCCESS: Clear cart only after backend confirms order
        cart.length = 0;

        updateCart();


        checkoutMessage.textContent =
            "Order successful! " + responseText;


        console.log("Order placed successfully:", responseText);


        // Refresh products to get updated stock
        await fetchProducts();


    } catch (error) {

        console.error("Checkout error:", error);

        checkoutMessage.textContent =
            "Checkout failed: " + error.message;

        // Cart is intentionally NOT cleared on failure

    } finally {

        checkoutButton.disabled = cart.length === 0;

    }

});


// ==========================================
// 12. USER REGISTRATION
// ==========================================

registerForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    registerMessage.textContent = "Registering...";


    const username =
        document.querySelector("#register-username").value.trim();

    const password =
        document.querySelector("#register-password").value;


    try {

        const response = await fetch(
            `${API_BASE_URL}/api/auth/register`,
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({

                    username: username,
                    password: password

                })

            }
        );


        const message = await response.text();


        if (!response.ok) {

            throw new Error(
                message || "Registration failed. Status: " + response.status
            );

        }


        registerMessage.textContent =
            message || "Registration successful! You can now log in.";

        registerForm.reset();

        console.log("Registration successful:", message);


    } catch (error) {

        console.error("Registration error:", error);

        registerMessage.textContent = error.message;

    }

});


// ==========================================
// 13. USER LOGIN
// ==========================================

loginForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    loginMessage.textContent = "Logging in...";


    const username =
        document.querySelector("#login-username").value.trim();

    const password =
        document.querySelector("#login-password").value;


    try {

        const response = await fetch(
            `${API_BASE_URL}/api/auth/login`,
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({

                    username: username,
                    password: password

                })

            }
        );


        if (!response.ok) {

            const errorMessage = await response.text();

            throw new Error(
                errorMessage || "Login failed. Check your credentials."
            );

        }


        const data = await response.json();


        if (!data.token) {

            throw new Error("Login response did not contain a JWT.");

        }


        // Save JWT
        localStorage.setItem("token", data.token);

        localStorage.setItem("tokenType", data.tokenType || "Bearer");


        loginMessage.textContent =
            "Login successful! Welcome, " + username;


        loginForm.reset();


        console.log("Login successful!");

        console.log("Token type:", data.tokenType || "Bearer");

        console.log("JWT saved successfully.");


    } catch (error) {

        console.error("Login error:", error);

        loginMessage.textContent = error.message;

    }

});


// ==========================================
// 14. INITIALIZE STORE
// ==========================================

async function initializeStore() {

    await fetchProducts();

    displayCart();

}


initializeStore();
