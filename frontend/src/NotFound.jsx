import { NavLink } from 'react-router-dom'

export default function NotFound() {
  return (
    <div className="sk-empty">
      <h2>Page not found</h2>
      <p className="mb-0">This page does not exist, or the link is old.</p>
      <NavLink to="/" className="btn btn-brand">Go to the products</NavLink>
    </div>
  )
}
