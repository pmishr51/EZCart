import { useState } from 'react';
import { CreditCard } from 'lucide-react';
import { apiClient } from '../api/client.js';
import { getFriendlyError } from '../utils/errors.js';

export default function AuthScreen({ setAuth }) {
  const [mode, setMode] = useState('login');
  const [form, setForm] = useState({
    username: '',
    password: '',
    firstName: '',
    lastName: '',
    email: '',
    telephone: ''
  });

  const [fieldErrors, setFieldErrors] = useState({});
  const [msg, setMsg] = useState('');
  const request = apiClient();

  function updateField(field, value) {
    setForm(prev => ({ ...prev, [field]: value }));
    setFieldErrors(prev => ({ ...prev, [field]: '' }));
    setMsg('');
  }

  function validate() {
    const errors = {};

    if (mode === 'signup') {
      if (!form.firstName.trim()) errors.firstName = 'First name is required.';
      if (!form.lastName.trim()) errors.lastName = 'Last name is required.';

      if (!form.email.trim()) {
        errors.email = 'Email is required.';
      } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) {
        errors.email = 'Please enter a valid email address.';
      }

      if (!form.telephone.trim()) {
        errors.telephone = 'Phone number is required.';
      } else if (!/^[0-9]{10}$/.test(form.telephone)) {
        errors.telephone = 'Phone number must be 10 digits.';
      }
    }

    if (!form.username.trim()) errors.username = 'Username is required.';

    if (!form.password.trim()) {
      errors.password = 'Password is required.';
    } else if (form.password.length < 6) {
      errors.password = 'Password must be at least 6 characters.';
    }

    setFieldErrors(errors);
    return Object.keys(errors).length === 0;
  }

  async function submit(e) {
    e.preventDefault();
    setMsg('');
    setFieldErrors({});

    if (!validate()) return;

    try {
      const path = mode === 'login' ? '/auth/login' : '/auth/signup';
      const data = await request(path, {
        method: 'POST',
        body: JSON.stringify(form)
      });

      if (mode === 'signup') {
        setMode('login');
        setForm({
          username: '',
          password: '',
          firstName: '',
          lastName: '',
          email: '',
          telephone: ''
        });
        setMsg('Account created. Please log in.');
        return;
      }

      setAuth(data);
    } catch (err) {
      const friendly = getFriendlyError(err);

      if (friendly.field === 'general') {
        setMsg(friendly.message);
      } else {
        setFieldErrors(prev => ({ ...prev, [friendly.field]: friendly.message }));
      }
    }
  }

  function switchMode() {
    setMode(mode === 'login' ? 'signup' : 'login');
    setMsg('');
    setFieldErrors({});
  }

  return (
    <div className="auth-page">
      <section className="auth-copy">
        <p className="eyebrow"><CreditCard /> EZCart</p>
        <h1>Your One stop for all your needs</h1>
        <p></p>
      </section>

      <form className="auth-card" onSubmit={submit} noValidate>
        <h2>{mode === 'login' ? 'Welcome back' : 'Create account'}</h2>

        {mode === 'signup' && (
          <>
            <div className="field">
              <input placeholder="First name" value={form.firstName} onChange={e => updateField('firstName', e.target.value)} />
              {fieldErrors.firstName && <small className="field-error">{fieldErrors.firstName}</small>}
            </div>

            <div className="field">
              <input placeholder="Last name" value={form.lastName} onChange={e => updateField('lastName', e.target.value)} />
              {fieldErrors.lastName && <small className="field-error">{fieldErrors.lastName}</small>}
            </div>

            <div className="field">
              <input placeholder="Email" value={form.email} onChange={e => updateField('email', e.target.value)} />
              {fieldErrors.email && <small className="field-error">{fieldErrors.email}</small>}
            </div>

            <div className="field">
              <input placeholder="Telephone" value={form.telephone} onChange={e => updateField('telephone', e.target.value)} />
              {fieldErrors.telephone && <small className="field-error">{fieldErrors.telephone}</small>}
            </div>
          </>
        )}

        <div className="field">
          <input placeholder="Username" value={form.username} onChange={e => updateField('username', e.target.value)} />
          {fieldErrors.username && <small className="field-error">{fieldErrors.username}</small>}
        </div>

        <div className="field">
          <input placeholder="Password" type="password" value={form.password} onChange={e => updateField('password', e.target.value)} />
          {fieldErrors.password && <small className="field-error">{fieldErrors.password}</small>}
        </div>

        <button>{mode === 'login' ? 'Login' : 'Sign up'}</button>

        {msg && <p className="message">{msg}</p>}

        <a onClick={switchMode}>
          {mode === 'login' ? 'Need an account? Sign up' : 'Have an account? Log in'}
        </a>
      </form>
    </div>
  );
}