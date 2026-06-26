import { ShoppingBag, Package, ShieldCheck, LogOut, Truck, BarChart3 } from 'lucide-react';

export default function Sidebar({ tab, setTab, isAdmin, logout }) {
  return (
    <aside className="sidebar">
      <div className="brand">
        <div className="brand-icon"><ShoppingBag size={22} /></div>
        <div>
          <b>EZCart</b>
          <span>Commerce Cloud</span>
        </div>
      </div>

      <button className={tab === 'shop' ? 'active' : ''} onClick={() => setTab('shop')}>
        <Package /> Storefront
      </button>

      <button className={tab === 'orders' ? 'active' : ''} onClick={() => setTab('orders')}>
        <Truck /> {isAdmin ? 'All Orders' : 'My Orders'}
      </button>

      {isAdmin && (
        <button className={tab === 'admin' ? 'active' : ''} onClick={() => setTab('admin')}>
          <BarChart3 /> Admin Console
        </button>
      )}



      <button className="logout" onClick={logout}>
        <LogOut /> Logout
      </button>
    </aside>
  );
}