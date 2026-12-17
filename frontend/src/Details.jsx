import React, { useEffect, useState } from 'react'
import {  NavLink, useNavigate, useParams } from 'react-router-dom'

export default function Details() {
   const params =  useParams(); // to capture the dynamic parameters
   // localhost:5173/details/3
   console.log(params); // {pid: 3}
    const navigate = useNavigate();
    const [selectedProdObj, setSelectedProdObj] = useState(null);

   useEffect(()=>{    
        fetch(`${import.meta.env.VITE_API_URL}/products/${params.pid}?projection=productProjection`)
        .then(resp => resp.json())
        .then(data => {
            console.log(data);            
            setSelectedProdObj(data);
            })
        .catch(err => console.error(err));
   },[]);   

   function addToCart(productId){
    const userId = localStorage.getItem("userId");
    const token = localStorage.getItem("token");

    const cartObj = {
        user:`${import.meta.env.VITE_API_URL}/users/${userId}`,
        product: `${import.meta.env.VITE_API_URL}/products/${productId}`
    }

    fetch(`${import.meta.env.VITE_API_URL}/carts`,{
        method:"POST",
        headers:{
            "Content-Type":"application/json",
            "Authorization":`Bearer ${token}`
        },
        body: JSON.stringify(cartObj)
    })
    .then(resp=>{
        if(resp.status===201){
            alert("Product added to cart successfully!");
            navigate("/");
        }
    })
   }

  return (
     selectedProdObj && 
        <div className="card mt-3">
            <h5 className="card-header">{selectedProdObj.name}</h5>
            <div className='row'>
                <div className='col-4'>
                    <img src={selectedProdObj.imagePath} width="100%" />
                </div>
                <div className='col-8'>
                    <div className="card-body">
                        <h5 className="card-title">Category: {selectedProdObj.category}</h5>
                        <h5 className="card-title">Brand: {selectedProdObj.brand}</h5>
                        <p>{selectedProdObj.description}</p>                     
                        <p>Return Policy: {selectedProdObj.returnPolicy}</p>
                        <p><strong>Price: Rs. {selectedProdObj.price}</strong></p>
                        <button className="btn btn-primary"
                        onClick={()=>addToCart(selectedProdObj.id)}
                        >Add To Cart</button>
                        <p><NavLink to={'/'} className="btn btn-primary mt-2">Back</NavLink></p>
                    </div>
                </div>
            </div>
        </div>
    
  )
}
