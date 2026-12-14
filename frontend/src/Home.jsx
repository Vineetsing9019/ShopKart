import React, { useContext, useEffect, useState } from 'react'
import Product from './Product';

export default function Home() {

    const [allProducts, setAllProducts] = useState([]);
    const [allCategories, setAllCategories] = useState([]);
    const [selectedCategory, setSelectedCategory] = useState(null);
    const [name, setName] = useState(null);
    const [maxPrice, setMaxPrice] = useState(null);
    const [direction, setDirection] = useState('asc');
    // true until the first product list arrives (the free online server can take a minute to wake up)
    const [loading, setLoading] = useState(true);

    function searchProducts(){
        //console.log(selectedCategory, name, maxPrice);
        //search request
        let urlParams = new URLSearchParams();

        if(selectedCategory!== null && selectedCategory !== ""){
            urlParams.append("category", selectedCategory);
        }
        if(name!=null){
            urlParams.append("name", name);
        }
        if(maxPrice!=null){
            urlParams.append("maxPrice", maxPrice);
        }
        
        urlParams.append("sort",direction);
        
        fetch(`${import.meta.env.VITE_API_URL}/search-products?${urlParams.toString()}`)
        .then(resp => resp.json())
        .then(data => { setAllProducts(data); setLoading(false); })
        .catch(err => { console.log(err); setLoading(false); });

    }


    // fetch('https://dummyjson.com/products')
    // .then(resp => resp.json())
    // .then(data => setAllProducts(data.products))
    // .catch(err => console.log(err));

    // useEffect is used to avoid the side effect
    // useEffect(()=>{    }, []);
    // useEffect(function, dependency list-DL );
    // DL - if anything from this DL is updated then the function will be executed again

    // DL - lists all the dependencies
    // we can define 'states and props' on which the useEffect is depenedent on this DL
    // if there is any change in any DL - useEffect will execute the function

    const [count,setCount] = useState(0);

    useEffect(()=>{
        searchProducts();
    },[selectedCategory, name, maxPrice,direction]);

    useEffect(()=>{
        fetch(`${import.meta.env.VITE_API_URL}/categories`)
        .then(resp => resp.json())
        .then(data => {
            // console.log(data);
            // console.log(data._embedded.products);
            setAllCategories(data);
        })
        .catch(err => console.log(err));
    },[])

    // DL - [] ==> useEffect is NOT dependent on any of the state/props
    // DL - [count] ==> if count state is updated, iseEffect will execute the function again
    // DL is not mentioned - by default all states and props are the DL , by default the DL is [allProducts, count]

    // Rule: DL should not mention the state, which is getting updated within the function

  return (
    <>
        {/* <div>Home</div>
        <button onClick={()=>setCount(count+1)}>
            Current count { count }
        </button> */}
        <div className="row mt-2">
            <div className='col-6 col-md-2'>
                <select className="form-select" onChange={()=>setSelectedCategory(event.target.value)} >
                <option value="">All</option>
                {
                    allCategories &&
                    allCategories.map(category => 
                        <option value={category} key={category}>{category}</option>
                    )
                }
                </select>
            </div> 
            <div className="col-6 col-md-2">
                <input className='form-control' type="text" placeholder="search by name" 
                onChange={() => setName(event.target.value)}/>
            </div> 
            <div className="col-6 col-md-2">
                <input className='form-control' type="text" placeholder="enter max price"
                onChange={() => setMaxPrice(event.target.value)}/>
            </div> 
            <button className='col-6 col-md-2 btn btn-link '
            onClick={() => setDirection(direction==='asc'?'desc':'asc')}>
                {direction==='desc' ? 'Low-High' : 'High-Low'}</button>         
        </div>
        <h4>Product List</h4>
        {loading &&
            <div className="alert alert-info">
                <span className="spinner-border spinner-border-sm me-2"></span>
                Loading products... The free online server may take up to a minute to wake up. Please wait.
            </div>
        }
        {!loading && allProducts.length === 0 &&
            <div className="alert alert-secondary">No products found. Try another name, price or category.</div>
        }
        <div className="row">
        { allProducts && 
            allProducts.map(prodObj => <Product key={prodObj.id}  obj={prodObj} name={prodObj.title} />)
        }
        </div>
    </>
  )
}
