import ProductCard from './components/ProductCard';
import './App.css';

function App() {
  const products = [
    {
      id: 1,
      name: "Смартфон iPhone 15 Pro",
      price: 99990,
      image: "https://avatars.mds.yandex.net/get-mpic/5146791/2a0000018df7498e689f54416184adf4c3a5/orig"
    },
    {
      id: 2,
      name: "Ноутбук MacBook Air",
      price: 124990,
      image: "https://avatars.mds.yandex.net/get-mpic/5395693/img_id5973380464078580067.jpeg/orig"
    },
    {
      id: 3,
      name: "Наушники Sony WH-1000XM4",
      price: 29990,
      image: "https://ir.ozone.ru/s3/multimedia-2/c1000/6766801130.jpg"
    },
    {
      id: 4,
      name: "Часы Apple Watch Series 9",
      price: 45990,
      image: "https://avatars.mds.yandex.net/get-mpic/12719412/2a00000195145b034de2cc335023152ca5f1/orig"
    },
    {
      id: 5,
      name: "Планшет iPad Air",
      price: 74990,
      image: "https://cdn1.ozone.ru/s3/multimedia-1-5/7402725545.jpg"
    },
    {
      id: 6,
      name: "Камера Canon EOS R6",
      price: 189990,
      image: "https://cdn1.ozone.ru/s3/multimedia-d/c600/6495096889.jpg"
    }
  ];

  return (
    <div className="App">
      <header className="app-header">
        <h1>Купиайфон</h1>
        <p>Лучшие товары по выгодным ценам</p>
      </header>
      
      <main className="products-container">
        {products.map(product => (
          <ProductCard
            key={product.id}
            name={product.name}
            price={product.price.toLocaleString()}
            image={product.image}
          />
        ))}
      </main>
      
      <footer className="app-footer">
        <p>© 2025 Магазин электроники. Все права защищены.</p>
      </footer>
    </div>
  );
}

export default App;