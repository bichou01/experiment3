
import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8081/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// Get all products
export const getProducts = async () => {
  const response = await api.get('/products')
  return response.data
}

// Get product by ID
export const getProductById = async (id) => {
  const response = await api.get(`/products/${id}`)
  return response.data
}

// Get dashboard statistics
export const getProductStats = async () => {
  const response = await api.get('/products/stats')
  return response.data
}

// Search products
export const searchProducts = async (keyword) => {
  const response = await api.get('/products/search', {
    params: { keyword }
  })
  return response.data
}

// Create product
export const createProduct = async (product) => {
  const response = await api.post('/products', product)
  return response.data
}

// Update product
export const updateProduct = async (id, product) => {
  const response = await api.put(`/products/${id}`, product)
  return response.data
}

// Delete product
export const deleteProduct = async (id) => {
  const response = await api.delete(`/products/${id}`)
  return response.data
}

export default api

export const uploadImage = async file => { const data=new FormData(); data.append('file',file); return (await api.post('/uploads',data,{headers:{'Content-Type':undefined}})).data }
