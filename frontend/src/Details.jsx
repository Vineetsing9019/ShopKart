import { useEffect, useState } from 'react'
import { NavLink, useNavigate, useParams } from 'react-router-dom'
import { API, authHeaders, money, NO_SERVER } from './api.js'
import { useShop } from './store.jsx'
import { ProductImage } from './Product.jsx'

export default function Details() {
    const params = useParams(); // to capture the dynamic parameters
    // localhost:5173/details/3  ->  {pid: 3}
    const navigate = useNavigate();
    const { token, userId, isUser, notify, logout } = useShop();
    const [selectedProdObj, setSelectedProdObj] = useState(null);
    const [status, setStatus] = useState('loading'); // loading, ok, missing, error
    const [adding, setAdding] = useState(false);
    const [reload, setReload] = useState(0);

    useEffect(() => {
        setStatus('loading');
        fetch(`${API}/products/${params.pid}?projection=productProjection`)
            .then(resp => {
                if (resp.status === 404) { setStatus('missing'); return null; }
                if (!resp.ok) throw new Error('load failed');
                return resp.json();
            })
            .then(data => {
                if (data) { setSelectedProdObj(data); setStatus('ok'); }
            })
            .catch(() => setStatus('error'));
    }, [params.pid, reload]);

    function addToCart(productId) {
        const cartObj = {
            user: `${API}/users/${userId}`,
            product: `${API}/products/${productId}`
        }
        setAdding(true);
        fetch(`${API}/carts`, {
            method: "POST",
            headers: authHeaders(token, true),
            body: JSON.stringify(cartObj)
        })
            .then(resp => {
                setAdding(false);
                if (resp.status === 201) {
                    notify('Added to your cart.');
                    navigate("/my-cart");
                }
                else if (resp.status === 401 || resp.status === 403) {
                    logout();
                    notify('Your login has ended. Please log in again.', 'error');
                    navigate('/login');
                }
                else {
                    notify('Could not add it to the cart. Please try again.', 'error');
                }
            })
            .catch(() => { setAdding(false); notify(NO_SERVER, 'error'); });
    }

    if (status === 'loading') {
        return (
            <div className="sk-panel" aria-busy="true" aria-label="Loading product">
                <div className='row g-3'>
                    <div className='col-12 col-md-5'><div className="sk-img sk-skel"></div></div>
                    <div className='col-12 col-md-7'>
                        <div className="sk-skel sk-skel-line mb-3" style={{ width: '25%' }}></div>
                        <div className="sk-skel mb-3" style={{ height: '1.6rem', width: '70%' }}></div>
                        <div className="sk-skel sk-skel-line mb-2"></div>
                        <div className="sk-skel sk-skel-line mb-3" style={{ width: '85%' }}></div>
                        <div className="sk-skel" style={{ height: 44, width: 180 }}></div>
                    </div>
                </div>
            </div>
        );
    }

    if (status === 'missing') {
        return (
            <div className="sk-empty">
                <h2>Product not found</h2>
                <p className="mb-0">This product was removed, or the link is wrong.</p>
                <NavLink to="/" className="btn btn-brand">See all products</NavLink>
            </div>
        );
    }

    if (status === 'error') {
        return (
            <div className="sk-empty" role="alert">
                <h2>Could not load this product</h2>
                <p className="mb-0">{NO_SERVER}</p>
                <button type="button" className="btn btn-brand" onClick={() => setReload(reload + 1)}>Try again</button>
            </div>
        );
    }

    return (
        <>
            <p className="mb-2"><NavLink to={'/'} className="link-brand d-inline-flex align-items-center"
                style={{ minHeight: 44 }}>&larr; Back to products</NavLink></p>
            <div className="sk-panel">
                <div className='row g-3'>
                    <div className='col-12 col-md-5'>
                        <ProductImage src={selectedProdObj.imagePath} name={selectedProdObj.name} eager />
                    </div>
                    <div className='col-12 col-md-7 d-flex flex-column gap-2'>
                        <span className="sk-chip">{selectedProdObj.category}</span>
                        <h1 className="sk-title mb-0">{selectedProdObj.name}</h1>
                        <p className="mb-0">{selectedProdObj.description}</p>
                        <p className="sk-price fs-4">{money(selectedProdObj.price)}</p>
                        <div>
                            {isUser
                                ? <button className="btn btn-brand" disabled={adding}
                                    onClick={() => addToCart(selectedProdObj.id)}
                                >{adding ? 'Adding…' : 'Add To Cart'}</button>
                                : <NavLink to="/login" className="btn btn-brand">Log in to add to cart</NavLink>
                            }
                        </div>
                    </div>
                </div>
            </div>
        </>
    )
}
