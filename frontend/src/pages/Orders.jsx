export default function Orders({ orders, isAdmin, updateStatus }) {
  return (
    <section className="panel">
      <h2>{isAdmin ? 'Admin order queue' : 'My orders'}</h2>

      <div className="table">
        {orders.length === 0 ? (
          <p className="muted">No orders yet.</p>
        ) : (
          orders.map(o => (
            <div className="order-row" key={o.id}>
              <div>
                <b>Order #{o.id}</b>
                <span>
                  {(o.items || []).length
                    ? `${o.items.length} item(s)`
                    : 'Product'} · ₹{Number(o.total || 0).toLocaleString('en-IN')}
                </span>
              </div>

              <div>
                <span className={`pill ${o.status?.toLowerCase()}`}>{o.status || 'PLACED'}</span>
                <span className="pill paid">{o.paymentStatus || 'UNPAID'}</span>
              </div>

              {isAdmin && <button onClick={() => updateStatus(o.id, 'ACCEPTED')}>Accept</button>}
            </div>
          ))
        )}
      </div>
    </section>
  );
}