export default function ContactUs() {
  return (
    <div className="sk-panel">
      <h1 className="sk-title">Contact Us</h1>
      <p>ShopKart is a class project made at Itvedant, Thane. This is where to find the institute.</p>
      {/* the box keeps its shape while the map loads, and the map loads only when this page is opened */}
      <div className="ratio ratio-4x3" style={{ maxWidth: 560 }}>
        <iframe
          title="Map: Itvedant, Thane"
          src="https://www.google.com/maps/embed?pb=!1m18!1m12!1m3!1d3768.171820750498!2d72.9739874!3d19.1876963!2m3!1f0!2f0!3f0!3m2!1i1024!2i768!4f13.1!3m3!1m2!1s0x3be7b8d834c00235%3A0x89ff617b4a6cbf6f!2sItvedant%20-%20Thane!5e0!3m2!1sen!2sin!4v1795406975627!5m2!1sen!2sin"
          style={{ border: 0, borderRadius: '0.75rem' }} allowFullScreen loading="lazy"
          referrerPolicy="strict-origin-when-cross-origin"></iframe>
      </div>
    </div>
  )
}
