import { Search, ShoppingBag, Trash2 } from 'lucide-react';

export default function Storefront({
  products,
  query,
  setQuery,
  addToCart,
  removeFromCart,
  cart,
  subtotal,
  placeOrder,
  payWithRazorpay
}) {
  return (
    <div className="content-grid">
      <section>
        <div className="search">
          <Search />
          <input
            value={query}
            placeholder="Search products or categories"
            onChange={e => setQuery(e.target.value)}
          />
        </div>

        <div className="product-grid">
          {products.length === 0 ? (
            <p className="muted">No products found.</p>
          ) : (
            products.map(p => (
              <article className="product-card" key={p.id}>
                <div className="product-art"><ShoppingBag /></div>
                <span>{p.category}</span>
                <h3>{p.name}</h3>
                <p>₹{Number(p.price).toLocaleString('en-IN')}</p>
                <small>{p.stock} units available</small>
                <button onClick={() => addToCart(p)}>Add to cart</button>
              </article>
            ))
          )}
        </div>
      </section>

      <aside className="cart">
        <h2>Cart</h2>

        {cart.length === 0 ? (
          <p className="muted">Add items to start checkout.</p>
        ) : (
          cart.map(i => (
            <div className="cart-row" key={i.productId || i.id}>
              <span>{i.name} × {i.quantity}</span>
              <b>₹{(i.price * i.quantity).toLocaleString('en-IN')}</b>
              <button className="icon-btn" onClick={() => removeFromCart(i.productId || i.id)}>
                <Trash2 size={16} />
              </button>
            </div>
          ))
        )}

        <hr />

        <div className="total">
          <span>Total</span>
          <b>₹{subtotal.toLocaleString('en-IN')}</b>
        </div>

        <button disabled={!cart.length} onClick={placeOrder}>Place order</button>
        <button disabled={!cart.length} className="pay" onClick={payWithRazorpay}>Pay with Razorpay</button>
      </aside>
    </div>
  );
}