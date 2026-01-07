import React, { useEffect, useState } from 'react';
import Layout from '../components/Layout';
import ProductCard from '../components/ProductCard';
import ProductDetailModal from '../components/ProductDetailModal';
import client from '../api/client';

const HomePage = () => {
    const [products, setProducts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [selectedProduct, setSelectedProduct] = useState(null);
    const [isModalOpen, setIsModalOpen] = useState(false);

    useEffect(() => {
        fetchProducts();
    }, []);

    const fetchProducts = async () => {
        try {
            const response = await client.get('/products');
            setProducts(response.data);
        } catch (error) {
            console.error('Failed to fetch products', error);
        } finally {
            setLoading(false);
        }
    };

    const handleProductClick = (product) => {
        if (product.stock <= 0) return;
        setSelectedProduct(product);
        setIsModalOpen(true);
    };

    const handleCloseModal = () => {
        setIsModalOpen(false);
        setSelectedProduct(null);
    };

    const handleBuy = async () => {
        console.log("Handle Buy Clicked"); // Debug log 1
        // Use selectedProduct instead of passing ID, to guarantee access to region
        if (!selectedProduct) {
            console.error("No selected product");
            return;
        }

        const token = localStorage.getItem('token');
        console.log("Current Token:", token); // Debug log 2

        if (!token) {
            alert('로그인이 필요합니다.');
            return;
        }

        console.log("Sending Order request for:", selectedProduct.id, selectedProduct.region); // Debug log 3

        try {
            const response = await client.post('/orders', {
                productId: selectedProduct.id,
                quantity: 1,
                region: selectedProduct.region
            });
            console.log("Order Response:", response);
            alert('구매가 완료되었습니다!');
            fetchProducts(); // Refresh stock status
            handleCloseModal();
        } catch (error) {
            console.error("Order Failed:", error);
            alert('구매 실패: ' + (error.response?.data || error.message));
        }
    };

    if (loading) return <div className="flex justify-center items-center h-screen">Loading...</div>;

    return (
        <Layout>
            <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-x-4 gap-y-12">
                {products.map(product => (
                    <ProductCard key={`${product.region}-${product.id}`} product={product} onClick={handleProductClick} />
                ))}
            </div>

            <ProductDetailModal
                product={selectedProduct}
                isOpen={isModalOpen}
                onClose={handleCloseModal}
                onBuy={handleBuy}
            />
        </Layout>
    );
};

export default HomePage;
