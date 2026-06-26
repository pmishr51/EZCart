import { useState } from 'react';
import { Mail } from 'lucide-react';
import Metric from '../components/Metric.jsx';

export default function Admin({ orders, setProducts, request, flash }) {
  const [form, setForm] = useState({
    name: '',
    category: 'Mobile',
    price: '',
    stock: ''
  });

  const counts = orders.reduce((acc, o) => {
    acc[o.status || 'PLACED'] = (acc[o.status || 'PLACED'] || 0) + 1;
    return acc;
  }, { PLACED: 0, ACCEPTED: 0, CANCELLED: 0 });

  async function addProduct(e) {
    e.preventDefault();

    const payload = {
      ...form,
      price: Number(form.price),
      stock: Number(form.stock)
    };

    try {
      const saved = await request('/products', {
        method: 'POST',
        body: JSON.stringify(payload)
      });

      setProducts(p => [saved, ...p]);
      flash('Product saved');
    } catch (e) {
      flash(e.message || 'Failed to save product.');
    }
  }

  return (
    <div className="admin-grid">
      <section className="panel">
        <h2>Add product</h2>

        <form className="admin-form" onSubmit={addProduct}>
          <input placeholder="Product name" onChange={e => setForm({ ...form, name: e.target.value })} />
          <input placeholder="Category" onChange={e => setForm({ ...form, category: e.target.value })} />
          <input placeholder="Price" type="number" onChange={e => setForm({ ...form, price: e.target.value })} />
          <input placeholder="Stock" type="number" onChange={e => setForm({ ...form, stock: e.target.value })} />
          <button>Save product</button>
        </form>
      </section>

      <section className="panel">
        <h2>Order counts</h2>

        <div className="count-grid">
          <Metric label="Placed" value={counts.PLACED || 0} />
          <Metric label="Accepted" value={counts.ACCEPTED || 0} />
          <Metric label="Cancelled" value={counts.CANCELLED || 0} />
        </div>

        <div className="email-note">
          <Mail /> SES/SNS-ready order notifications
        </div>
      </section>
    </div>
  );
}