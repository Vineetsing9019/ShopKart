import { useEffect, useState } from 'react'
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { useShop } from './store.jsx'

function App() {
  const { token, username, isAdmin, isUser, logout, notice, notify, clearNotice } = useShop();
  const [menuOpen, setMenuOpen] = useState(false); // the phone menu
  const location = useLocation();
  const navigate = useNavigate();

  // close the phone menu and go to the top whenever the page changes
  useEffect(() => {
    setMenuOpen(false);
    window.scrollTo(0, 0);
  }, [location.pathname]);

  function doLogout() {
    logout();
    notify('You are logged out.');
    navigate('/');
  }

  return (
    <>
      <nav className="navbar navbar-expand-lg sk-nav" data-bs-theme="dark" aria-label="Main menu">
        <div className="container-fluid">
          <NavLink className="navbar-brand" to="/">ShopKart</NavLink>
          <button className="navbar-toggler" type="button" aria-controls="mainMenu"
            aria-expanded={menuOpen} aria-label="Open or close the menu"
            onClick={() => setMenuOpen(!menuOpen)}>
            <span className="navbar-toggler-icon"></span>
          </button>
          <div className={'collapse navbar-collapse' + (menuOpen ? ' show' : '')} id="mainMenu">
            <ul className="navbar-nav me-auto mb-2 mb-lg-0 gap-lg-1">
              <li className="nav-item">
                <NavLink className="nav-link" to="/" end>Home</NavLink>
              </li>
              {isAdmin &&
                <li className="nav-item">
                  <NavLink className="nav-link" to="/add-product">Add Product</NavLink>
                </li>
              }
              {isUser &&
                <li className="nav-item">
                  <NavLink className="nav-link" to="/my-cart">My Cart</NavLink>
                </li>
              }
              <li className="nav-item">
                <NavLink className="nav-link" to="/aboutus">About Us</NavLink>
              </li>
              <li className="nav-item">
                <NavLink className="nav-link" to="/contactus">Contact Us</NavLink>
              </li>
            </ul>
            <ul className="navbar-nav mb-2 mb-lg-0 gap-lg-1">
              {!token &&
                <>
                  <li className="nav-item">
                    <NavLink className="nav-link" to="/register">Register</NavLink>
                  </li>
                  <li className="nav-item">
                    <NavLink className="nav-link" to="/login">Login</NavLink>
                  </li>
                </>
              }
              {token &&
                <>
                  <li className="nav-item sk-hello">Hi, {username}</li>
                  <li className="nav-item">
                    <button type="button" className="nav-link" onClick={doLogout}>Logout</button>
                  </li>
                </>
              }
            </ul>
          </div>
        </div>
      </nav>

      {/* short message after an action, e.g. "Added to cart". Tap it to close. */}
      <div aria-live="polite">
        {notice &&
          <button type="button" className={'sk-toast' + (notice.type === 'error' ? ' is-error' : '')}
            onClick={clearNotice}>
            {notice.text}
          </button>
        }
      </div>

      <main className="container sk-main" key={location.pathname}>
        <Outlet />
        {/* its a placeholder that renders the child component */}
      </main>

      <footer className="sk-footer">
        ShopKart: a demo store built with Spring Boot and React. <NavLink to="/contactus">Contact us</NavLink>
      </footer>
    </>
  )
}

export default App
