import React from 'react'
import { useForm } from 'react-hook-form';
import { useLocation, useNavigate } from 'react-router-dom'

export default function UpdateProduct() {

  const locationState = useLocation();
  // console.log(locationState.state.object);
  const receivedProduct = locationState.state.object;
  const token = localStorage.getItem("token");
  const navigate = useNavigate();

  const {register, handleSubmit, formState:{errors}} = useForm({
    defaultValues: receivedProduct
  });

  function updateProductData(formData){
    fetch(`${import.meta.env.VITE_API_URL}/products/${receivedProduct.id}`,{
      headers:{
        "Authorization":`Bearer ${token}`,
        "Content-Type":"application/json"
      },
      method:"PUT",
      body: JSON.stringify(formData)
    })
    .then(resp => {
      // console.log(resp);
      if (resp.status === 200 ){
        alert("Product updated successfully!!")
        navigate("/")
      }
      if(resp.status === 500){
        alert("Your session is expired. Please Login again");
        localStorage.clear();
        navigate("/login");
      }
    })
    .catch(err => {
      console.log(err);
    });
  }


  return (
    <div className="col-5 mx-auto border rounded shadow p-3 mt-3">
       <form onSubmit={handleSubmit(updateProductData)}>
         <h3>Update Product</h3>          
          <div className="mb-3">
           <label className="form-label">Product Name</label>
           <input type="text" className="form-control" 
              {...register('name')} />        
         </div>
         <div className="mb-3">
           <label className="form-label">Product Category</label>
           <input type="text" className="form-control" 
              {...register('category')} />        
         </div>
         <div className="mb-3">
           <label className="form-label">Description</label>
           <textarea className="form-control" 
              {...register('description')} />        
         </div>
         <div className="mb-3">
           <label className="form-label">Product Price</label>
           <input type="text" className="form-control" 
              {...register('price')} />        
         </div>
         <div className="mb-3">
           <label className="form-label">Image Path</label>
           <input type="text" className="form-control" 
              {...register('imagePath')} />        
         </div>
         <button type="submit" className="btn btn-primary"
         >Update Product</button>
       </form>
     </div>
  )
}
