import { useEffect, useMemo, useState, useCallback } from 'react';

import { apiClient } from './api/client.js';
import { normalizeCartItems } from './utils/cart.js';

import AuthScreen from './pages/AuthScreen.jsx';
import Orders from './pages/Orders.jsx';
import Admin from './pages/Admin.jsx';

import Sidebar from './components/Sidebar.jsx';
import Storefront from './components/Storefront.jsx';

export default function App() {
  const [auth, setAuth] = useState(() => JSON.parse(localStorage.getItem('ezcart.auth') || 'null'));
  const [products, setProducts] = useState([]);
  const [orders, setOrders] = useState([]);
  const [cart, setCart] = useState([]);
  const [tab, setTab] = useState('shop');
  const [query, setQuery] = useState('');
  const [toast, setToast] = useState('');

  const token = auth?.token || auth?.jwt || auth?.accessToken;
  const request = useMemo(() => apiClient(token), [token]);
  const isAdmin = auth?.user?.role === 'ADMIN';

  const flash = useCallback((msg) => {
    setToast(msg);
    setTimeout(() => setToast(''), 2400);
  }, []);

  const loadOrders = useCallback(async () => {
    try {
      const data = await request(isAdmin ? '/admin/orders' : '/orders/me');
      console.log('Loaded orders:', data);
      setOrders(Array.isArray(data) ? data : []);
    } catch (err) {
      console.error('Orders API failed:', err.message);
      setOrders([]);
    }
  }, [request, isAdmin]);

  const clearCart = useCallback(async () => {
    try {
      await request('/cart', { method: 'DELETE' });
      setCart([]);
    } catch (e) {
      console.error('Failed to clear cart:', e.message);
    }
  }, [request]);

  useEffect(() => {
    if (auth) {
      localStorage.setItem('ezcart.auth', JSON.stringify(auth));
    } else {
      localStorage.removeItem('ezcart.auth');
    }
  }, [auth]);

  useEffect(() => {
    if (!auth) return;

    request('/products')
      .then(data => setProducts(Array.isArray(data) ? data : []))
      .catch(err => {
        console.error('Failed to load products:', err.message);
        setProducts([]);
      });

    loadOrders();

    request('/cart')
      .then(data => setCart(normalizeCartItems(data)))
      .catch(err => {
        console.error('Failed to load cart:', err.message);
        setCart([]);
      });
  }, [auth, request, loadOrders]);

  const filteredProducts = products.filter(p =>
    `${p.name} ${p.category}`.toLowerCase().includes(query.toLowerCase())
  );

  const subtotal = cart.reduce((sum, item) => sum + item.price * item.quantity, 0);

  async function addToCart(product) {
    try {
      const updatedCart = await request('/cart/items', {
        method: 'POST',
        body: JSON.stringify({
          productId: product.id,
          quantity: 1
        })
      });

      setCart(normalizeCartItems(updatedCart));
      flash(`${product.name} added to cart`);
    } catch (e) {
      flash(e.message || 'Failed to add item to cart.');
    }
  }

  async function removeFromCart(productId) {
    try {
      const updatedCart = await request(`/cart/items/${productId}`, {
        method: 'DELETE'
      });

      setCart(normalizeCartItems(updatedCart));
      flash('Item removed from cart.');
    } catch (e) {
      flash(e.message || 'Failed to remove item.');
    }
  }

  async function placeOrder() {
    try {
      if (!cart.length) {
        flash('Your cart is empty.');
        return;
      }

      await request('/orders', {
        method: 'POST',
        body: JSON.stringify({
          items: cart.map(item => ({
            productId: item.productId || item.id,
            quantity: item.quantity
          }))
        })
      });

      await loadOrders();
      await clearCart();
      flash('Order placed. Confirmation email queued.');
      setTab('orders');
    } catch (e) {
      flash(e.message || 'Failed to place order.');
    }
  }

async function payWithRazorpay() {
  try {
    if (!cart.length) {
      flash('Your cart is empty.');
      return;
    }

    const order = await request('/orders', {
      method: 'POST',
      body: JSON.stringify({
        items: cart.map(item => ({
          productId: item.productId || item.id,
          quantity: item.quantity
        }))
      })
    });

    const paymentOrder = await request('/payments/razorpay/order', {
      method: 'POST',
      body: JSON.stringify({ orderId: order.id })
    });

    const options = {
      key: 'rzp_test_yourKeyId',
      amount: Number(paymentOrder.amount) * 100,
      currency: paymentOrder.currency,
      name: 'EZCart',
      description: `Payment for Order #${order.id}`,
      order_id: paymentOrder.razorpayOrderId,
      handler: async function () {
        await loadOrders();
        await clearCart();
        flash('Test payment successful.');
        setTab('orders');
      },
      prefill: {
        name: `${auth.user.firstName} ${auth.user.lastName}`,
        email: auth.user.email
      },
      theme: {
        color: '#111827'
      }
    };

    const rzp = new window.Razorpay(options);
    rzp.open();
  } catch (e) {
    flash(e.message || 'Payment failed.');
  }
}

  async function updateStatus(orderId, status) {
    try {
      const updated = await request(`/admin/orders/${orderId}/status`, {
        method: 'PATCH',
        body: JSON.stringify({ status })
      });

      setOrders(prev => prev.map(o => o.id === orderId ? updated : o));
      flash(`Order marked ${status}`);
    } catch (e) {
      flash(e.message || 'Failed to update order.');
    }
  }

  function logout() {
    localStorage.removeItem('ezcart.auth');
    setAuth(null);
    setCart([]);
    setOrders([]);
    setTab('shop');
  }

  if (!auth) return <AuthScreen setAuth={setAuth} />;

  return (
    <div className="app-shell">
      {toast && <div className="toast">{toast}</div>}

      <Sidebar tab={tab} setTab={setTab} isAdmin={isAdmin} logout={logout} />

      <main>
        {tab === 'shop' && (
          <Storefront
            products={filteredProducts}
            query={query}
            setQuery={setQuery}
            addToCart={addToCart}
            removeFromCart={removeFromCart}
            cart={cart}
            subtotal={subtotal}
            placeOrder={placeOrder}
            payWithRazorpay={payWithRazorpay}
          />
        )}

        {tab === 'orders' && (
          <Orders orders={orders} isAdmin={isAdmin} updateStatus={updateStatus} />
        )}

        {tab === 'admin' && (
          <Admin
            orders={orders}
            setProducts={setProducts}
            request={request}
            flash={flash}
          />
        )}
      </main>
    </div>
  );
}