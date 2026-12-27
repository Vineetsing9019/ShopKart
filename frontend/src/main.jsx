import { lazy, Suspense } from 'react'
import { createRoot } from 'react-dom/client'
import 'bootstrap/dist/css/bootstrap.min.css'
import './app.css'
import App from './App.jsx'
import { createBrowserRouter, RouterProvider } from 'react-router-dom'
import Home from './Home.jsx'
import { ShopProvider } from './store.jsx'

// Home loads straight away. Every other page is downloaded only when the user opens it (lazy loading),
// so the first screen has less JavaScript to fetch.
const Login = lazy(() => import('./Login.jsx'))
const Register = lazy(() => import('./Register.jsx'))
const AboutUs = lazy(() => import('./AboutUs.jsx'))
const ContactUs = lazy(() => import('./ContactUs.jsx'))
const Details = lazy(() => import('./Details.jsx'))
const AddProduct = lazy(() => import('./AddProduct.jsx'))
const UpdateProduct = lazy(() => import('./UpdateProduct.jsx'))
const CartList = lazy(() => import('./CartList.jsx'))
const NotFound = lazy(() => import('./NotFound.jsx'))

// shown for a moment while a page's code is downloading
function PageLoading() {
  return (
    <div className="sk-panel" aria-busy="true" aria-label="Loading page">
      <div className="sk-skel sk-skel-line mb-3" style={{ width: '40%' }}></div>
      <div className="sk-skel sk-skel-line mb-2"></div>
      <div className="sk-skel sk-skel-line" style={{ width: '70%' }}></div>
    </div>
  )
}

function page(element) {
  return <Suspense fallback={<PageLoading />}>{element}</Suspense>
}

const routerArray = createBrowserRouter([
  // route objects - array of routes
  {
    // base path- context path
    // localhost:5173
    path: '',
    element: <App />,
    children: [
      { path: '', element: <Home /> },
      { path: 'login', element: page(<Login />) },
      { path: 'register', element: page(<Register />) },
      { path: 'contactus', element: page(<ContactUs />) },
      { path: 'aboutus', element: page(<AboutUs />) },
      // localhost:5173/details/3
      { path: 'details/:pid', element: page(<Details />) },
      { path: 'add-product', element: page(<AddProduct />) },
      { path: 'update-product', element: page(<UpdateProduct />) },
      { path: 'my-cart', element: page(<CartList />) },
      { path: '*', element: page(<NotFound />) },
    ],
  },
], { basename: import.meta.env.BASE_URL })

createRoot(document.getElementById('root')).render(
  <ShopProvider>
    <RouterProvider router={routerArray} />
  </ShopProvider>
)
