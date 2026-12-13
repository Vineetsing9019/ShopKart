import React, { useState, useEffect, useMemo} from 'react'

export default function CartList() {
     // we need to send request to  http://localhost:8080/users/9/myCart
    const userId = localStorage.getItem("userId");
    const token = localStorage.getItem("token");
    const [cartList, setCartList] = useState(null);

    useEffect(()=>{
        fetch(`${import.meta.env.VITE_API_URL}/users/${userId}/myCart`)
        .then(resp => resp.json())
        .then(data => {
            console.log(data._embedded.carts)
            setCartList(data._embedded.carts)
        })
        .catch(err => console.log("Error: "+err));        
    },[]);

    const [count, totalBill] = useMemo(()=>{
        let total=0, count=0;
        if(cartList){
            count = cartList.length;
            for(let cart of cartList){
                total = total + cart.quantity * cart.product.price;
            }            
        }
        return [count, total];
    }, [cartList])

    function deleteCart(cartId, productName){
        const c = window.confirm("Do you really wish to delete '"+productName+"'?")
        if(c){
            fetch(`${import.meta.env.VITE_API_URL}/carts/${cartId}`,{
                method:"DELETE",
                headers: {
                    "Authorization":"Bearer "+token
                }
            })
            .then(resp=>{
                // console.log(resp);
                if(resp.ok){
                    alert("Product deleted successfully from cart!!");
                    setCartList(cartList.filter(cart => cart.id !== cartId));
                }
            })
        }
    }
  return (
    <div className='row mt-2'>
        <div className='col-8'>
            <h4 style={{background:"yellow", color:"purple"}}
            className="mx-auto p-2">Cart Items</h4>
            {
                cartList &&
                cartList.map(cartObj => 
                    <div className="card  mt-2" key = {cartObj.id}>                
                        <div className='row'>
                            <div className='col-4'>
                                <img src={cartObj.product.imagePath} height="160px" width="100%" />
                            </div>
                            <div className='col-8'>
                                <div className="card-body">
                                    <h5 className="card-title">{cartObj.product.name}</h5>
                                    <p className="card-text">{cartObj.product.price}</p>
                                        <input type="number"
                                        value={cartObj.quantity}
                                        min="1" 
                                        readOnly
                                        style={{width:"30%"}}/>
                                        <button className=' m-1 btn btn-danger'
                                        onClick={()=>deleteCart(cartObj.id, cartObj.product.name)}>Delete</button>
                                </div>                        
                            </div>
                        </div>
                    </div>
                )
            }
        </div>
        <div className='col-4'>
            <h4 className="mx-auto p-2" style={{background:"yellow", color:"purple"}}>Summary</h4>
            <h6>Count : {count}</h6>
            <h6>Bill Amount : {totalBill}</h6>
        </div>
    </div>
  )
}
