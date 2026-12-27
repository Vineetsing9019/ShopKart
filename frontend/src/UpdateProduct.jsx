import { Navigate, useLocation } from 'react-router-dom'
import ProductForm from './ProductForm.jsx'

export default function UpdateProduct() {
  // the product comes from the "Edit" button on the product card (NavLink state)
  const locationState = useLocation();
  const receivedProduct = locationState.state?.object;

  // opened directly, without picking a product: go back to the list
  if (!receivedProduct) {
    return <Navigate to="/" replace />
  }
  return <ProductForm product={receivedProduct} />
}
