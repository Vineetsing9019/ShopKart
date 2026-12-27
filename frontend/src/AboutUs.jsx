import { NavLink } from 'react-router-dom'

export default function AboutUs() {
  return (
    <div className="sk-panel">
      <h1 className="sk-title">About ShopKart</h1>
      <p>ShopKart is a demo online store. You can look for products by category, name and price,
        open a product to read about it, and add it to your cart.</p>
      <p>An admin can also add, change and delete products.</p>
      <p className="mb-3">It is built with Spring Boot (REST API, Spring Security with JWT, Spring Data JPA) and React.</p>
      <NavLink to="/" className="btn btn-brand">See the products</NavLink>
    </div>
  )
}
