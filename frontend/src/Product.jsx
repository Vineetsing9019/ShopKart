import { useState } from 'react'
import { NavLink } from 'react-router-dom';
import { API, authHeaders, money, NO_SERVER } from './api.js';
import { useShop } from './store.jsx';

// the picture; if the address is wrong or empty a plain "No picture" box is shown instead
export function ProductImage({ src, name, eager }) {
  const [broken, setBroken] = useState(false);
  return (
    <div className="sk-img">
      {src && !broken
        ? <img src={src} alt={name} width="400" height="300"
            loading={eager ? 'eager' : 'lazy'} decoding="async"
            onError={() => setBroken(true)} />
        : <span>No picture</span>}
    </div>
  );
}

export default function Product(props) {
  const productObject = props.obj;
  const { token, isAdmin, notify, logout } = useShop();
  const [asking, setAsking] = useState(false);   // true while "Delete this?" is shown
  const [busy, setBusy] = useState(false);

  function deleteProduct() {
    setBusy(true);
    fetch(`${API}/products/${productObject.id}`, {
      headers: authHeaders(token),
      method: "DELETE"
    })
      .then(resp => {
        setBusy(false);
        setAsking(false);
        if (resp.ok) {
          notify(`"${productObject.name}" was deleted.`);
          props.onDeleted();   // Home loads the list again
        }
        else if (resp.status === 401 || resp.status === 403) {
          logout();
          notify('Your login has ended. Please log in again.', 'error');
        }
        else {
          notify('Could not delete it. It may be in a customer\'s cart.', 'error');
        }
      })
      .catch(() => { setBusy(false); notify(NO_SERVER, 'error'); });
  }

  return (
    <div className="col-12 col-sm-6 col-lg-4">
      <div className="sk-card">
        <NavLink to={`/details/${productObject.id}`} aria-label={productObject.name} tabIndex={-1}>
          <ProductImage src={productObject.imagePath} name={productObject.name} eager={props.eager} />
        </NavLink>
        <div className="sk-card-body">
          <span className="sk-chip">{productObject.category}</span>
          <NavLink to={`/details/${productObject.id}`} className="sk-name">{productObject.name}</NavLink>
          <p className="sk-desc">{productObject.description}</p>
          <p className="sk-price">{money(productObject.price)}</p>

          {!asking &&
            <div className="sk-actions">
              <NavLink to={`/details/${productObject.id}`} className="btn btn-outline-brand">View details</NavLink>
              {isAdmin &&
                <>
                  <NavLink to={'/update-product'} state={{ object: productObject }}
                    className="btn btn-outline-brand">Edit</NavLink>
                  <button type="button" className="btn btn-outline-danger"
                    onClick={() => setAsking(true)}>Delete</button>
                </>
              }
            </div>
          }
          {asking &&
            <div role="alertdialog" aria-label="Delete this product?">
              <p className="mb-2 fw-semibold">Delete this product?</p>
              <div className="sk-actions pt-0">
                <button type="button" className="btn btn-brand" onClick={() => setAsking(false)}>Keep</button>
                <button type="button" className="btn btn-outline-danger" disabled={busy}
                  onClick={deleteProduct}>{busy ? 'Deleting…' : 'Delete'}</button>
              </div>
            </div>
          }
        </div>
      </div>
    </div>
  )
}
