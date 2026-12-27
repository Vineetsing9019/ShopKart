import { useState } from 'react'
import { useForm } from 'react-hook-form';
import { NavLink, useNavigate } from 'react-router-dom';
import { API, authHeaders, NO_SERVER } from './api.js';
import { useShop } from './store.jsx';

// One form used by both "Add Product" and "Update Product".
// product = null  -> add a new product (POST /products)
// product = {...} -> change that product (PUT /products/{id})
export default function ProductForm({ product }) {
  const { register, handleSubmit, formState: { errors } } = useForm({
    defaultValues: product || {}
  });
  const navigate = useNavigate();
  const { token, isAdmin, notify, logout } = useShop();
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState(null);
  const title = product ? 'Update Product' : 'Add Product';

  function saveProduct(formData) {
    // send only the product's own fields
    const body = {
      name: formData.name.trim(),
      category: formData.category.trim(),
      description: formData.description.trim(),
      price: Number(formData.price),
      imagePath: (formData.imagePath || '').trim(),
    };
    setError(null);
    setSaving(true);
    fetch(product ? `${API}/products/${product.id}` : `${API}/products`, {
      headers: authHeaders(token, true),
      method: product ? "PUT" : "POST",
      body: JSON.stringify(body)
    })
      .then(resp => {
        setSaving(false);
        if (resp.ok) {
          notify(product ? 'Product updated.' : 'Product added.');
          navigate("/");
        }
        else if (resp.status === 401 || resp.status === 403) {
          logout();
          notify('Your login has ended. Please log in again.', 'error');
          navigate("/login");
        }
        else {
          setError('Could not save the product. Check the details and try again.');
        }
      })
      .catch(() => { setSaving(false); setError(NO_SERVER); });
  }

  if (!isAdmin) {
    return (
      <div className="sk-empty">
        <h2>Admins only</h2>
        <p className="mb-0">Log in with an admin account to add or change products.</p>
        <NavLink to="/login" className="btn btn-brand">Log in</NavLink>
      </div>
    );
  }

  return (
    <div className="sk-panel sk-form">
      <form onSubmit={handleSubmit(saveProduct)} noValidate>
        <h1 className="sk-title">{title}</h1>
        {error && <div className="alert alert-danger" role="alert">{error}</div>}
        <div className="mb-3">
          <label className="form-label" htmlFor="pName">Product Name</label>
          <input id="pName" type="text" className={'form-control' + (errors.name ? ' is-invalid' : '')}
            {...register('name', {
              validate: v => (v || '').trim() !== '' || 'Product name is required',
              maxLength: { value: 255, message: 'Keep the name under 255 letters' }
            })} />
          {errors.name && <div className="sk-field-error">{errors.name.message}</div>}
        </div>
        <div className="mb-3">
          <label className="form-label" htmlFor="pCategory">Product Category</label>
          <input id="pCategory" type="text" className={'form-control' + (errors.category ? ' is-invalid' : '')}
            placeholder="e.g. Laptop"
            {...register('category', {
              validate: v => (v || '').trim() !== '' || 'Category is required',
              maxLength: { value: 255, message: 'Keep the category under 255 letters' }
            })} />
          {errors.category && <div className="sk-field-error">{errors.category.message}</div>}
        </div>
        <div className="mb-3">
          <label className="form-label" htmlFor="pDescription">Description</label>
          <textarea id="pDescription" rows="3" className={'form-control' + (errors.description ? ' is-invalid' : '')}
            {...register('description', {
              validate: v => (v || '').trim() !== '' || 'Description is required',
              maxLength: { value: 255, message: 'Keep the description under 255 letters' }
            })} />
          {errors.description && <div className="sk-field-error">{errors.description.message}</div>}
        </div>
        <div className="mb-3">
          <label className="form-label" htmlFor="pPrice">Product Price (Rs.)</label>
          <input id="pPrice" type="number" inputMode="numeric" min="1" step="1"
            className={'form-control' + (errors.price ? ' is-invalid' : '')}
            {...register('price', {
              required: 'Price is required',
              validate: v => (Number.isInteger(Number(v)) && Number(v) > 0) || 'Price must be a whole number above 0'
            })} />
          {errors.price && <div className="sk-field-error">{errors.price.message}</div>}
        </div>
        <div className="mb-3">
          <label className="form-label" htmlFor="pImage">Image Path (web address of the picture)</label>
          <input id="pImage" type="url" className={'form-control' + (errors.imagePath ? ' is-invalid' : '')}
            placeholder="https://..."
            {...register('imagePath', {
              maxLength: { value: 255, message: 'Keep the address under 255 letters' }
            })} />
          {errors.imagePath && <div className="sk-field-error">{errors.imagePath.message}</div>}
        </div>
        <div className="d-flex gap-2">
          <button type="submit" className="btn btn-brand flex-grow-1" disabled={saving}
          >{saving ? 'Saving…' : title}</button>
          <NavLink to="/" className="btn btn-outline-brand">Cancel</NavLink>
        </div>
      </form>
    </div>
  )
}
