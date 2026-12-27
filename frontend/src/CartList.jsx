import { useState, useEffect, useMemo } from 'react'
import { NavLink } from 'react-router-dom'
import { API, authHeaders, money, NO_SERVER } from './api.js'
import { useShop } from './store.jsx'
import { ProductImage } from './Product.jsx'

export default function CartList() {
    // we need to send request to  http://localhost:8080/users/9/myCart
    const { token, userId, notify, logout } = useShop();
    const [cartList, setCartList] = useState([]);
    const [status, setStatus] = useState('loading'); // loading, ok, error
    const [askingId, setAskingId] = useState(null);  // the row that shows "Remove this?"
    const [busy, setBusy] = useState(false);
    const [reload, setReload] = useState(0);

    useEffect(() => {
        if (!token) return;
        setStatus('loading');
        fetch(`${API}/users/${userId}/myCart`, { headers: authHeaders(token) })
            .then(resp => {
                if (!resp.ok) throw new Error('cart failed');
                return resp.json();
            })
            .then(data => {
                setCartList(data._embedded?.carts || []);
                setStatus('ok');
            })
            .catch(() => setStatus('error'));
    }, [token, userId, reload]);

    const [count, totalBill] = useMemo(() => {
        let total = 0, count = 0;
        for (let cart of cartList) {
            count = count + cart.quantity;
            total = total + cart.quantity * cart.product.price;
        }
        return [count, total];
    }, [cartList])

    function deleteCart(cartId) {
        setBusy(true);
        fetch(`${API}/carts/${cartId}`, {
            method: "DELETE",
            headers: authHeaders(token)
        })
            .then(resp => {
                setBusy(false);
                setAskingId(null);
                if (resp.ok) {
                    setCartList(cartList.filter(cart => cart.id !== cartId));
                    notify('Removed from your cart.');
                }
                else if (resp.status === 401 || resp.status === 403) {
                    logout();
                    notify('Your login has ended. Please log in again.', 'error');
                }
                else {
                    notify('Could not remove it. Please try again.', 'error');
                }
            })
            .catch(() => { setBusy(false); notify(NO_SERVER, 'error'); });
    }

    if (!token) {
        return (
            <div className="sk-empty">
                <h2>Log in to see your cart</h2>
                <p className="mb-0">Your cart is saved with your account.</p>
                <NavLink to="/login" className="btn btn-brand">Log in</NavLink>
            </div>
        );
    }

    return (
        <>
            <h1 className="sk-title">My Cart</h1>

            {status === 'loading' &&
                <div className="d-flex flex-column gap-2" aria-busy="true" aria-label="Loading your cart">
                    {[1, 2].map(n =>
                        <div className="sk-cart-row" key={n}>
                            <div className="sk-img sk-skel"></div>
                            <div className="flex-grow-1">
                                <div className="sk-skel sk-skel-line mb-2" style={{ width: '60%' }}></div>
                                <div className="sk-skel sk-skel-line" style={{ width: '30%' }}></div>
                            </div>
                        </div>
                    )}
                </div>
            }

            {status === 'error' &&
                <div className="sk-empty" role="alert">
                    <h2>Could not load your cart</h2>
                    <p className="mb-0">{NO_SERVER}</p>
                    <button type="button" className="btn btn-brand" onClick={() => setReload(reload + 1)}>Try again</button>
                </div>
            }

            {status === 'ok' && cartList.length === 0 &&
                <div className="sk-empty">
                    <h2>Your cart is empty</h2>
                    <p className="mb-0">Open a product and tap "Add To Cart".</p>
                    <NavLink to="/" className="btn btn-brand">See the products</NavLink>
                </div>
            }

            {status === 'ok' && cartList.length > 0 &&
                <div className='row g-3'>
                    <div className='col-12 col-lg-8 d-flex flex-column gap-2'>
                        {cartList.map(cartObj =>
                            <div className="sk-cart-row" key={cartObj.id}>
                                <ProductImage src={cartObj.product.imagePath} name={cartObj.product.name} />
                                <div className="flex-grow-1" style={{ minWidth: 0 }}>
                                    <NavLink to={`/details/${cartObj.product.id}`} className="sk-name">{cartObj.product.name}</NavLink>
                                    <p className="mb-1 text-muted small">Quantity: {cartObj.quantity}</p>
                                    <p className="sk-price mb-2">{money(cartObj.product.price)}</p>
                                    {askingId !== cartObj.id &&
                                        <button type="button" className='btn btn-outline-danger btn-sm'
                                            onClick={() => setAskingId(cartObj.id)}>Remove</button>
                                    }
                                    {askingId === cartObj.id &&
                                        <div className="d-flex flex-wrap gap-2 align-items-center" role="alertdialog" aria-label="Remove this item?">
                                            <span className="fw-semibold w-100">Remove this item?</span>
                                            <button type="button" className="btn btn-outline-brand btn-sm"
                                                onClick={() => setAskingId(null)}>Keep</button>
                                            <button type="button" className="btn btn-outline-danger btn-sm" disabled={busy}
                                                onClick={() => deleteCart(cartObj.id)}>{busy ? 'Removing…' : 'Remove'}</button>
                                        </div>
                                    }
                                </div>
                            </div>
                        )}
                    </div>
                    <div className='col-12 col-lg-4'>
                        <div className="sk-panel">
                            <h2 className="h6 fw-bold mb-3">Summary</h2>
                            <p className="d-flex justify-content-between mb-2"><span>Items</span><span>{count}</span></p>
                            <p className="d-flex justify-content-between fw-bold fs-5 mb-3"><span>Total</span><span>{money(totalBill)}</span></p>
                            <NavLink to="/" className="btn btn-brand w-100">Continue shopping</NavLink>
                        </div>
                    </div>
                </div>
            }
        </>
    )
}
