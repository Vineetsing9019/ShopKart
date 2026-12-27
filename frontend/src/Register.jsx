import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { NavLink, useNavigate } from 'react-router-dom';
import { API, NO_SERVER } from './api.js';
import { useShop } from './store.jsx';

export default function Register() {
  const { register, handleSubmit, formState: { errors } } = useForm();
  const navigate = useNavigate(); // for programatic navigation (without NavLink)
  const { notify } = useShop();
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);

  function doRegister(formData) {
    setError(null);
    if (formData.password !== formData.confirmPassword) {
      setError("Password and confirm password must be same");
      return;
    }
    setBusy(true);
    // POST request to api
    fetch(`${API}/users/register`, {
      headers: { "Content-Type": "application/json" },
      method: "POST",
      body: JSON.stringify({
        username: formData.username.trim(),
        email: formData.email.trim(),
        password: formData.password,
        mobile: formData.mobile,
      })
    })
      .then(resp => {
        if (resp.status === 201) {
          notify('Account created. Please log in.');
          navigate("/login");
          return null;
        }
        return resp.json().catch(() => ({}));
      })
      .then(data => {
        setBusy(false);
        // data is null after a successful register (we already navigated to login)
        if (data) {
          setError(data.message && data.message.length < 120 ? data.message
            : 'Could not create the account. Check the details and try again.');
        }
      })
      .catch(() => { setBusy(false); setError(NO_SERVER); });
  }

  // one input with its label and its error line
  function field(name, label, type, rules, extra = {}) {
    return (
      <div className="mb-3">
        <label className="form-label" htmlFor={'reg-' + name}>{label}</label>
        <input id={'reg-' + name} type={type} className={'form-control' + (errors[name] ? ' is-invalid' : '')}
          {...extra} {...register(name, rules)} />
        {errors[name] && <div className="sk-field-error">{errors[name].message}</div>}
      </div>
    );
  }

  return (
    <div className="sk-panel sk-form">
      <form onSubmit={handleSubmit(doRegister)} noValidate>
        <h1 className="sk-title">Register</h1>

        {error &&
          <div className="alert alert-danger" role="alert">
            {error}
          </div>
        }
        {field('username', 'Username', 'text', {
          "required": "Username is required",
          "minLength": { value: 3, message: "Username must have at least 3 characters" }
        }, { autoComplete: 'username' })}
        {field('email', 'Email address', 'email', {
          "required": "Email is required",
          pattern: { value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: "Please enter a valid email address" },
        }, { autoComplete: 'email' })}
        {field('password', 'Password', 'password', {
          "required": "Password is required",
          "minLength": { "value": 6, "message": "Password must have minimum 6 characters" },
          "maxLength": { "value": 12, "message": "Password can not have more than 12 characters" },
          "pattern": { "value": /^[a-zA-Z0-9@#_]*$/, "message": "Password can ONLY contain alphabets, digits and @_#" }
        }, { autoComplete: 'new-password' })}
        {field('confirmPassword', 'Confirm Password', 'password', {
          required: "Confirm Password is required"
        }, { autoComplete: 'new-password' })}
        {field('mobile', 'Mobile', 'tel', {
          "required": "Mobile is required",
          "pattern": { value: /^[7-9]{1}[0-9]{9}$/, "message": "Mobile must have exactly 10 digits and start with 7, 8 or 9" }
        }, { autoComplete: 'tel', inputMode: 'numeric', maxLength: 10 })}
        <button type="submit" className="btn btn-brand w-100" disabled={busy}
        >{busy ? 'Creating account…' : 'Register'}</button>
        <p className="text-center mt-3 mb-0">Already have an account? <NavLink to="/login" className="link-brand">Log in</NavLink></p>
      </form>
    </div>
  )
}
