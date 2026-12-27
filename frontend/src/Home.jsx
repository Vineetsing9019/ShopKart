import { useEffect, useState } from 'react'
import Product from './Product';
import { API, NO_SERVER } from './api.js';

const PAGE_SIZE = 9; // products on one page (3 rows of 3 on a laptop)

// grey boxes in the shape of product cards, shown while the list is loading
function LoadingCards() {
  return (
    <div className="row g-3" aria-busy="true" aria-label="Loading products">
      {[1, 2, 3, 4, 5, 6].map(n =>
        <div className="col-12 col-sm-6 col-lg-4" key={n}>
          <div className="sk-card">
            <div className="sk-img sk-skel" style={{ borderRadius: 0 }}></div>
            <div className="sk-card-body">
              <div className="sk-skel sk-skel-line" style={{ width: '30%' }}></div>
              <div className="sk-skel sk-skel-line" style={{ width: '80%' }}></div>
              <div className="sk-skel sk-skel-line"></div>
              <div className="sk-skel sk-skel-line" style={{ width: '40%' }}></div>
              <div className="sk-skel mt-2" style={{ height: 44 }}></div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default function Home() {

    const [allProducts, setAllProducts] = useState([]);
    const [allCategories, setAllCategories] = useState([]);
    const [selectedCategory, setSelectedCategory] = useState('');
    // what the user is typing ...
    const [nameText, setNameText] = useState('');
    const [priceText, setPriceText] = useState('');
    // ... and what is sent to the server a moment after they stop typing
    const [name, setName] = useState('');
    const [maxPrice, setMaxPrice] = useState('');
    const [sortBy, setSortBy] = useState('price-asc'); // price-asc, price-desc, name-asc
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(1);
    const [totalProducts, setTotalProducts] = useState(0);
    // 'loading' until the list arrives, then 'ok' or 'error'
    const [status, setStatus] = useState('loading');
    const [slow, setSlow] = useState(false);  // true when loading takes more than 4 seconds
    const [reload, setReload] = useState(0);   // change it to load the list again

    // wait until the user stops typing (0.4 s), then search. Saves one request per key press.
    useEffect(() => {
        const timer = setTimeout(() => {
            setName(nameText.trim());
            setMaxPrice(priceText.trim());
            setPage(0);
        }, 400);
        return () => clearTimeout(timer);
    }, [nameText, priceText]);

    // useEffect(function, dependency list-DL );
    // DL - if anything from this DL is updated then the function will be executed again
    useEffect(() => {
        //search request
        let urlParams = new URLSearchParams();
        if (selectedCategory !== '') {
            urlParams.append("category", selectedCategory);
        }
        if (name !== '') {
            urlParams.append("name", name);
        }
        if (maxPrice !== '' && !isNaN(maxPrice)) {
            urlParams.append("maxPrice", maxPrice);
        }
        const [field, direction] = sortBy.split('-');
        urlParams.append("sortBy", field);
        urlParams.append("sort", direction);
        urlParams.append("page", page);
        urlParams.append("size", PAGE_SIZE);

        const stop = new AbortController(); // cancels this request if a newer search starts
        const slowTimer = setTimeout(() => setSlow(true), 4000);
        setStatus('loading');

        fetch(`${API}/search-products?${urlParams.toString()}`, { signal: stop.signal })
            .then(resp => {
                if (!resp.ok) throw new Error('search failed');
                return resp.json();
            })
            .then(data => {
                // new server: { content, totalPages, ... }. An older server sends the whole list.
                if (Array.isArray(data)) {
                    setAllProducts(data);
                    setTotalPages(1);
                    setTotalProducts(data.length);
                }
                else {
                    setAllProducts(data.content);
                    setTotalPages(Math.max(data.totalPages, 1));
                    setTotalProducts(data.totalElements);
                }
                setStatus('ok');
            })
            .catch(err => {
                if (err.name !== 'AbortError') setStatus('error');
            })
            .finally(() => { clearTimeout(slowTimer); setSlow(false); });

        return () => { stop.abort(); clearTimeout(slowTimer); };
    }, [selectedCategory, name, maxPrice, sortBy, page, reload]);

    useEffect(() => {
        fetch(`${API}/categories`)
            .then(resp => resp.json())
            .then(data => setAllCategories(data))
            .catch(() => { /* the category list is optional: the search still works without it */ });
    }, [reload])

    function clearFilters() {
        setSelectedCategory('');
        setNameText('');
        setPriceText('');
        setPage(0);
    }

    const filtered = selectedCategory !== '' || name !== '' || maxPrice !== '';

    return (
        <>
            <h1 className="sk-title">Products</h1>
            <div className="row g-2 mb-3">
                <div className='col-6 col-md-3'>
                    <label className="visually-hidden" htmlFor="filterCategory">Category</label>
                    <select id="filterCategory" className="form-select" value={selectedCategory}
                        onChange={(e) => { setSelectedCategory(e.target.value); setPage(0); }} >
                        <option value="">All categories</option>
                        {allCategories.map(category =>
                            <option value={category} key={category}>{category}</option>
                        )}
                    </select>
                </div>
                <div className="col-6 col-md-3">
                    <label className="visually-hidden" htmlFor="filterSort">Sort</label>
                    <select id="filterSort" className="form-select" value={sortBy}
                        onChange={(e) => { setSortBy(e.target.value); setPage(0); }}>
                        <option value="price-asc">Price: low to high</option>
                        <option value="price-desc">Price: high to low</option>
                        <option value="name-asc">Name: A to Z</option>
                    </select>
                </div>
                <div className="col-6 col-md-3">
                    <label className="visually-hidden" htmlFor="filterName">Search by name</label>
                    <input id="filterName" className='form-control' type="search" placeholder="Search by name"
                        value={nameText} onChange={(e) => setNameText(e.target.value)} />
                </div>
                <div className="col-6 col-md-3">
                    <label className="visually-hidden" htmlFor="filterPrice">Highest price in rupees</label>
                    <input id="filterPrice" className='form-control' type="number" inputMode="numeric" min="0"
                        placeholder="Max price (Rs.)"
                        value={priceText} onChange={(e) => setPriceText(e.target.value)} />
                </div>
            </div>

            {status === 'loading' &&
                <>
                    {slow &&
                        <div className="alert alert-info" role="status">
                            Still loading. The free online server can take up to a minute to wake up. Please wait.
                        </div>
                    }
                    <LoadingCards />
                </>
            }

            {status === 'error' &&
                <div className="sk-empty" role="alert">
                    <h2>Could not load the products</h2>
                    <p className="mb-0">{NO_SERVER}</p>
                    <button type="button" className="btn btn-brand" onClick={() => setReload(reload + 1)}>Try again</button>
                </div>
            }

            {status === 'ok' && allProducts.length === 0 &&
                <div className="sk-empty">
                    <h2>No products found</h2>
                    <p className="mb-0">{filtered ? 'Nothing matches this search. Try another name, price or category.'
                        : 'There are no products yet.'}</p>
                    {filtered &&
                        <button type="button" className="btn btn-brand" onClick={clearFilters}>Show all products</button>
                    }
                </div>
            }

            {status === 'ok' && allProducts.length > 0 &&
                <>
                    <p className="text-muted small mb-2">{totalProducts} {totalProducts === 1 ? 'product' : 'products'}</p>
                    <div className="row g-3">
                        {allProducts.map((prodObj, index) =>
                            <Product key={prodObj.id} obj={prodObj} eager={index < 3}
                                onDeleted={() => setReload(reload + 1)} />)}
                    </div>
                    {totalPages > 1 &&
                        <nav className="d-flex justify-content-center align-items-center gap-3 mt-4" aria-label="Pages">
                            <button type="button" className="btn btn-outline-brand" disabled={page === 0}
                                onClick={() => setPage(page - 1)}>Previous</button>
                            <span>Page {page + 1} of {totalPages}</span>
                            <button type="button" className="btn btn-outline-brand" disabled={page + 1 >= totalPages}
                                onClick={() => setPage(page + 1)}>Next</button>
                        </nav>
                    }
                </>
            }
        </>
    )
}
