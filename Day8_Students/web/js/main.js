const CART_KEY = "catalog_ai_cart";

function getCart() {
    try {
        return JSON.parse(localStorage.getItem(CART_KEY)) || [];
    } catch (error) {
        return [];
    }
}

function saveCart(cart) {
    localStorage.setItem(CART_KEY, JSON.stringify(cart));
    renderCart();
}

function addToCart(id, name) {
    const cart = getCart();
    const existing = cart.find(item => item.id === id);
    if (existing) existing.qty += 1;
    else cart.push({ id, name, qty: 1 });
    saveCart(cart);
    openCartPanel();
}

function clearCart() {
    saveCart([]);
}

function checkout(method) {
    const cart = getCart();
    if (cart.length === 0) {
        alert("Your cart is empty. Please add products first.");
        return;
    }
    const totalQty = cart.reduce((sum, item) => sum + item.qty, 0);
    const totalAmount = totalQty * 99.99; // Mock price estimation

    if (method === 'Razorpay') {
        const options = {
            "key": "rzp_test_placeholderkey",
            "amount": Math.round(totalAmount * 100),
            "currency": "INR",
            "name": "Catalog AI",
            "description": "Test Order",
            "handler": function (response) {
                processBackendCheckout(totalAmount, 'Razorpay', response.razorpay_payment_id || 'mock_rzp_token');
            },
            "prefill": { "name": "Test User", "email": "test@example.com", "contact": "9999999999" }
        };
        try {
            const rzp = new window.Razorpay(options);
            rzp.on('payment.failed', function (resp){ alert("Payment Failed"); });
            rzp.open();
        } catch (e) {
            console.error(e);
            alert("Razorpay SDK not loaded properly. Simulating payment.");
            processBackendCheckout(totalAmount, 'Razorpay', 'mock_rzp_token');
        }
    } else if (method === 'Google Pay') {
        alert("Google Pay SDK initialized in test environment. Proceeding to backend.");
        processBackendCheckout(totalAmount, 'Google Pay', 'tok_gpay_' + Math.random().toString(36).substr(2, 9));
    } else if (method === 'PayPal') {
        alert("PayPal Popup initialized in test environment. Proceeding to backend.");
        processBackendCheckout(totalAmount, 'PayPal', 'tok_paypal_' + Math.random().toString(36).substr(2, 9));
    }
}

function processBackendCheckout(totalAmount, paymentMethod, paymentToken) {
    const params = new URLSearchParams();
    params.append('totalAmount', totalAmount.toFixed(2));
    params.append('paymentMethod', paymentMethod);
    params.append('paymentToken', paymentToken);

    fetch('checkout', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: params.toString()
    })
    .then(response => response.json())
    .then(data => {
        if (data.status === 'success') {
            alert('Payment Successful! ' + data.message);
            clearCart();
            closeCartPanel();
        } else {
            alert('Payment failed to save: ' + data.message);
        }
    })
    .catch(err => {
        console.error(err);
        alert('Server error during checkout.');
    });
}

function openCartPanel() {
    document.getElementById("cart-panel")?.classList.add("open");
    document.getElementById("cart-backdrop")?.classList.add("open");
}

function closeCartPanel() {
    document.getElementById("cart-panel")?.classList.remove("open");
    document.getElementById("cart-backdrop")?.classList.remove("open");
}

function renderCart() {
    const cart = getCart();
    const count = cart.reduce((total, item) => total + item.qty, 0);
    const countEl = document.getElementById("cart-count");
    const itemsEl = document.getElementById("cart-items");
    if (countEl) countEl.textContent = count;
    if (!itemsEl) return;

    if (cart.length === 0) {
        itemsEl.innerHTML = "<p class='muted'>Your cart is empty.</p>";
        return;
    }

    itemsEl.innerHTML = cart.map(item => `
        <div class="cart-line">
            <strong>${escapeHtml(item.name)}</strong>
            <span>x${item.qty}</span>
        </div>
    `).join("");
}

function validateProductForm(form) {
    const name = form.name.value.trim();
    const description = form.description.value.trim();
    const price = Number(form.price.value);
    const qty = Number(form.qty.value);
    const imageUrl = form.imageUrl.value.trim();
    const categoryId = form.categoryId.value;

    if (name.length < 3) {
        alert("Product name must be at least 3 characters.");
        form.name.focus();
        return false;
    }
    if (description.length < 10) {
        alert("Description must be at least 10 characters.");
        form.description.focus();
        return false;
    }
    if (!price || price <= 0) {
        alert("Price must be greater than 0.");
        form.price.focus();
        return false;
    }
    if (Number.isNaN(qty) || qty < 0) {
        alert("Quantity cannot be negative.");
        form.qty.focus();
        return false;
    }
    if (!imageUrl.startsWith("http://") && !imageUrl.startsWith("https://")) {
        alert("Please enter a valid image URL.");
        form.imageUrl.focus();
        return false;
    }
    if (!categoryId) {
        alert("Please choose a category.");
        form.categoryId.focus();
        return false;
    }
    return true;
}

function generateDescription() {
    const name = document.getElementById("name")?.value.trim();
    const categorySelect = document.getElementById("categoryId");
    const description = document.getElementById("description");
    if (!name || !categorySelect || !description) {
        alert("Enter a product name and category first.");
        return;
    }
    const category = categorySelect.options[categorySelect.selectedIndex]?.text || "selected category";
    description.value = `${name} is a carefully selected ${category.toLowerCase()} product designed for shoppers who want dependable quality, practical features, and strong value. Its listing is optimized for smart search, recommendations, and inventory analysis.`;
}

function escapeHtml(value) {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#39;");
}

document.addEventListener("DOMContentLoaded", () => {
    renderCart();
    initThreeJSBackground();
    init3DTiltEffect();
});

function initThreeJSBackground() {
    const canvas = document.getElementById('bg-canvas');
    if (!canvas || !window.THREE) return;

    const scene = new THREE.Scene();
    scene.fog = new THREE.FogExp2(0x0f172a, 0.001);

    const camera = new THREE.PerspectiveCamera(75, window.innerWidth / window.innerHeight, 0.1, 1000);
    const renderer = new THREE.WebGLRenderer({ canvas: canvas, alpha: true, antialias: true });
    
    renderer.setSize(window.innerWidth, window.innerHeight);
    renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));

    const geometry = new THREE.BufferGeometry();
    const particlesCount = 700;
    const posArray = new Float32Array(particlesCount * 3);

    for(let i = 0; i < particlesCount * 3; i++) {
        posArray[i] = (Math.random() - 0.5) * 15;
    }

    geometry.setAttribute('position', new THREE.BufferAttribute(posArray, 3));
    const material = new THREE.PointsMaterial({
        size: 0.02,
        color: 0x0f766e,
        transparent: true,
        opacity: 0.8,
        blending: THREE.AdditiveBlending
    });

    const particlesMesh = new THREE.Points(geometry, material);
    scene.add(particlesMesh);

    camera.position.z = 3;

    let mouseX = 0;
    let mouseY = 0;
    let targetX = 0;
    let targetY = 0;
    const windowHalfX = window.innerWidth / 2;
    const windowHalfY = window.innerHeight / 2;

    document.addEventListener('mousemove', (event) => {
        mouseX = (event.clientX - windowHalfX);
        mouseY = (event.clientY - windowHalfY);
    });

    const clock = new THREE.Clock();

    function animate() {
        requestAnimationFrame(animate);
        const elapsedTime = clock.getElapsedTime();

        targetX = mouseX * 0.001;
        targetY = mouseY * 0.001;
        
        particlesMesh.rotation.y += 0.001;
        particlesMesh.rotation.x += 0.0005;

        particlesMesh.rotation.y += 0.05 * (targetX - particlesMesh.rotation.y);
        particlesMesh.rotation.x += 0.05 * (targetY - particlesMesh.rotation.x);

        renderer.render(scene, camera);
    }
    animate();

    window.addEventListener('resize', () => {
        camera.aspect = window.innerWidth / window.innerHeight;
        camera.updateProjectionMatrix();
        renderer.setSize(window.innerWidth, window.innerHeight);
    });
}

function init3DTiltEffect() {
    const cards = document.querySelectorAll('.product-card');
    cards.forEach(card => {
        card.addEventListener('mousemove', e => {
            const rect = card.getBoundingClientRect();
            const x = e.clientX - rect.left;
            const y = e.clientY - rect.top;
            
            const centerX = rect.width / 2;
            const centerY = rect.height / 2;
            
            const rotateX = ((y - centerY) / centerY) * -10; // Max rotation 10deg
            const rotateY = ((x - centerX) / centerX) * 10;
            
            card.style.transform = `perspective(1000px) rotateX(${rotateX}deg) rotateY(${rotateY}deg) translateZ(10px)`;
        });
        
        card.addEventListener('mouseleave', () => {
            card.style.transform = `perspective(1000px) rotateX(0) rotateY(0) translateZ(0)`;
        });
    });
}
