import React from 'react'
import './Product.css'
import { NavLink, useNavigate } from 'react-router-dom';

export default function Product(props) {
  // console.log(props);
  const productObject = props.obj;
  // console.log(productObject);
  const roles = localStorage.getItem("roles");
  const token = localStorage.getItem("token");
  const navigate = useNavigate();
  
  // const name = props.name;
  function deleteProduct(productId, productTitle){
    const c = window.confirm("Do you really want to delete '"+productTitle+"' ?");
    if(c){
      fetch(`${import.meta.env.VITE_API_URL}/products/${productId}`,{
        headers:{ "Authorization":`Bearer ${token}`},
        method:"DELETE"
      })
      .then(resp => {
        alert("Product deleted successfully!!");
        window.location.href=import.meta.env.BASE_URL;
      })
    }

  }
  
  return (
    <div className="col-12 col-md-4 mt-2">
      {/* Card  - {name} */}
      <div className="card card-hover" style={{ width: "100%" }}>
        <img src={productObject.imagePath} className="card-img-top" alt="..." height="200px" />
        <div className="card-body">
          <h5 className="card-title">{productObject.name}</h5>
          <h6>Category: {productObject.category}</h6>
          <p className="card-text">{(productObject.description || "").slice(0,50)} <NavLink to={`/details/${productObject.id}`}>Read More</NavLink> </p>
          <p>Price: <strong>Rs. {productObject.price}</strong></p>
          <NavLink to={`/details/${productObject.id}`} className="btn btn-primary">Details</NavLink>
         {

          roles?.includes("ADMIN") && 
         <>
          <button className="btn btn-danger ms-2" 
          onClick={()=>deleteProduct(productObject.id, productObject.name)}>
            Delete</button>
          <NavLink to={'/update-product'} 
          state={{object:productObject}} className="btn btn-warning ms-2">Update</NavLink>
        </>
         }
        </div>
      </div>
    </div>
  )
}
