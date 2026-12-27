import { useState } from 'react'
import { NavLink, useNavigate } from 'react-router-dom';
import { API, NO_SERVER } from './api.js';
import { useShop } from './store.jsx';

export default function Login() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loginError, setLoginError] = useState(null);
  const [busy, setBusy] = useState(false);
  const navigate = useNavigate();
  const { login, notify } = useShop();

  function doLogin(e) {
    e.preventDefault();
    setLoginError(null);
    if (email.trim() === '' || password === '') {
      setLoginError("Enter your email and password");
      return;
    }
    const loginDetails = { "email": email.trim(), "password": password };
    setBusy(true);

    fetch(`${API}/users/login`, {
      headers: { "Content-Type": "application/json" },
      method: "POST",
      body: JSON.stringify(loginDetails)
    })
      .then(resp => resp.ok ? resp.json() : null)
      .then(data => {
        setBusy(false);
        // if login is successful, jwtToken is received
        if (data && data.jwtToken) {
          login(data.jwtToken);
          notify('You are logged in.');
          navigate("/");
        }
        else {
          // no token in the reply (wrong email or password)
          setLoginError("Email or password is wrong. Please check and try again.");
        }
      })
      .catch(() => {
        // the request itself failed: no internet, or the server is still waking up
        setBusy(false);
        setLoginError(NO_SERVER);
      });
  }

  return (
    <div className="sk-panel sk-form">
      <form onSubmit={doLogin} noValidate>
        <h1 className="sk-title">Login</h1>
        {import.meta.env.PROD && (
          <div className="alert alert-info small">
            Online demo logins<br />
            User: <b>demo@shopkart.com</b> / <b>demo@123</b><br />
            Admin: <b>admin@shopkart.com</b> / <b>admin@123</b><br />
            The first load can take up to a minute (free server).
          </div>
        )}
        {
          loginError &&
          <div className='alert alert-danger' role="alert">
            {loginError}
          </div>
        }
        <div className="mb-3">
          <label className="form-label" htmlFor="loginEmail">Email address</label>
          <input id="loginEmail" type="email" className="form-control" autoComplete="email"
            value={email} onChange={(e) => setEmail(e.target.value)} />
        </div>
        <div className="mb-3">
          <label className="form-label" htmlFor="loginPassword">Password</label>
          <input id="loginPassword" type="password" className="form-control" autoComplete="current-password"
            value={password} onChange={(e) => setPassword(e.target.value)} />
        </div>
        <button type="submit" className="btn btn-brand w-100" disabled={busy}
        >{busy ? 'Logging in…' : 'Login'}</button>
        <p className="text-center mt-3 mb-0">New here? <NavLink to="/register" className="link-brand">Create an account</NavLink></p>
      </form>
    </div>
  )
}
