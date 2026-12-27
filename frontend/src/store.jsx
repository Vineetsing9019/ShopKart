/* eslint-disable react-refresh/only-export-components */
import { createContext, useContext, useEffect, useState } from 'react'
import { jwtDecode } from 'jwt-decode'

// One place for "who is logged in" and for the small message shown at the top of the page.
// Any page reads it with:  const { token, isAdmin, notify } = useShop();
const ShopContext = createContext(null);

function readLogin() {
  return {
    token: localStorage.getItem('token'),
    userId: localStorage.getItem('userId'),
    username: localStorage.getItem('username'),
    roles: localStorage.getItem('roles') || '',
  };
}

export function ShopProvider({ children }) {
  const [user, setUser] = useState(readLogin);
  const [notice, setNotice] = useState(null); // { text, type }

  // the message hides by itself after 4 seconds
  useEffect(() => {
    if (!notice) return;
    const timer = setTimeout(() => setNotice(null), 4000);
    return () => clearTimeout(timer);
  }, [notice]);

  function login(jwtToken) {
    const decoded = jwtDecode(jwtToken);
    localStorage.setItem('token', jwtToken);
    localStorage.setItem('userId', +decoded.sub);
    localStorage.setItem('roles', decoded.roles);
    localStorage.setItem('username', decoded.username);
    setUser(readLogin());
  }

  function logout() {
    localStorage.clear();
    setUser(readLogin());
  }

  function notify(text, type = 'success') {
    setNotice({ text, type });
  }

  const value = {
    ...user,
    isAdmin: user.roles.includes('ADMIN'),
    isUser: user.roles.includes('USER'),
    login,
    logout,
    notice,
    notify,
    clearNotice: () => setNotice(null),
  };

  return <ShopContext.Provider value={value}>{children}</ShopContext.Provider>;
}

export function useShop() {
  return useContext(ShopContext);
}
