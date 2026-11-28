
<script setup>
import ProductImage from '../components/ProductImage.vue'
import { ref, computed, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { getProducts, deleteProduct } from '../services/productService'

const products = ref([])
const loading = ref(true)
const error = ref('')
const search = ref('')
const selectedCategory = ref('All')
const sortBy = ref('newest')
const minPrice = ref('')
const maxPrice = ref('')

const categories = computed(() => [
  'All',
  ...new Set(products.value.map(p => p.category).filter(Boolean))
])

const filteredProducts = computed(() => {
  let result = [...products.value]

  const keyword = search.value.toLowerCase().trim()

  if (keyword) {
    result = result.filter(product =>
      product.name.toLowerCase().includes(keyword) ||
      (product.description || '').toLowerCase().includes(keyword) ||
      (product.category || '').toLowerCase().includes(keyword)
    )
  }

  if (selectedCategory.value !== 'All') {
    result = result.filter(
      product => product.category === selectedCategory.value
    )
  }

  // Minimum price filter
  if (minPrice.value !== '') {
    result = result.filter(
      product => Number(product.price) >= Number(minPrice.value)
    )
  }

  // Maximum price filter
  if (maxPrice.value !== '') {
    result = result.filter(
      product => Number(product.price) <= Number(maxPrice.value)
    )
  }

  switch (sortBy.value) {
    case 'name':
      result.sort((a, b) => a.name.localeCompare(b.name))
      break
    case 'price-low':
      result.sort((a, b) => Number(a.price) - Number(b.price))
      break
    case 'price-high':
      result.sort((a, b) => Number(b.price) - Number(a.price))
      break
    case 'stock':
      result.sort((a, b) => Number(a.stock) - Number(b.stock))
      break
    case 'newest':
      result.sort((a, b) => b.id - a.id)
      break
  }

  return result
})

const totalStock = computed(() =>
  products.value.reduce((sum, p) => sum + Number(p.stock || 0), 0)
)

const lowStockCount = computed(() =>
  products.value.filter(p => Number(p.stock) <= 10).length
)

const formatPrice = value =>
  new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD'
  }).format(Number(value || 0))

const loadProducts = async () => {
  loading.value = true
  error.value = ''

  try {
    products.value = await getProducts()
  } catch (err) {
    console.error(err)
    error.value = 'Unable to load your product collection.'
  } finally {
    loading.value = false
  }
}

const removeProduct = async (product) => {
  const confirmed = window.confirm(
    `Are you sure you want to delete "${product.name}"?`
  )

  if (!confirmed) return

  try {
    await deleteProduct(product.id)
    products.value = products.value.filter(
      p => p.id !== product.id
    )
  } catch (err) {
    console.error(err)
    alert('Unable to delete this product. Please try again.')
  }
}

onMounted(loadProducts)
</script>

<template>
  <div class="products-page">

    <!-- Page introduction -->
    <section class="collection-hero">
      <div>
        <span class="eyebrow">PRODUCT CATALOGUE / 02.01</span>
        <h1>
          The art of<br />
          <span>organization.</span>
        </h1>
        <p>
          Every product has its place.
          Discover and manage your entire inventory.
        </p>
      </div>

      <div class="hero-decoration">
        <div class="decoration-ring ring-one"></div>
        <div class="decoration-ring ring-two"></div>
        <div class="decoration-center">✳</div>
        <span class="decoration-caption">THE COLLECTION / 01</span>
      </div>
    </section>

    <!-- Page heading -->
    <section class="page-heading">
      <div>
        <span class="section-label">INVENTORY ARCHIVE / 2026</span>
        <h2>All products</h2>
        <p>Browse, organize and manage your collection.</p>
      </div>

      <RouterLink to="/products/new" class="add-button">
        + Add product
      </RouterLink>
    </section>

    <!-- Statistics -->
    <section class="mini-stats">
      <article class="mini-stat">
        <span>TOTAL PRODUCTS</span>
        <strong>{{ products.length }}</strong>
        <small>Registered products</small>
      </article>

      <article class="mini-stat">
        <span>TOTAL STOCK</span>
        <strong>{{ totalStock }}</strong>
        <small>Available units</small>
      </article>

      <article class="mini-stat warning-stat">
        <span>LOW STOCK</span>
        <strong>{{ lowStockCount }}</strong>
        <small>10 units or fewer</small>
      </article>
    </section>

    <!-- Filters -->
    <section class="filter-panel">
      <div class="filter-top">
        <div>
          <span class="section-label">FIND YOUR PRODUCT</span>
          <h3>Collection index</h3>
        </div>

        <button class="refresh-button" @click="loadProducts">
          ↻ Refresh
        </button>
      </div>

      <div class="filter-controls">
        <div class="search-box">
          <span>⌕</span>
          <input
            v-model="search"
            type="search"
            placeholder="Search name, description or category..."
          />
        </div>

        <!-- Advanced price filters -->
        <div class="price-filter">
          <input
            v-model="minPrice"
            type="number"
            min="0"
            step="0.01"
            placeholder="Min price ($)"
            aria-label="Minimum price"
          />

          <span>—</span>

          <input
            v-model="maxPrice"
            type="number"
            min="0"
            step="0.01"
            placeholder="Max price ($)"
            aria-label="Maximum price"
          />
        </div>

        <select v-model="sortBy" class="sort-select">
          <option value="newest">Newest first</option>
          <option value="name">Name A–Z</option>
          <option value="price-low">Price: Low to high</option>
          <option value="price-high">Price: High to low</option>
          <option value="stock">Lowest stock</option>
        </select>
      </div>

      <!-- Categories -->
      <div class="category-filters">
        <button
          v-for="category in categories"
          :key="category"
          :class="{ active: selectedCategory === category }"
          @click="selectedCategory = category"
        >
          {{ category }}
          <span v-if="category === 'All'">
            {{ products.length }}
          </span>
        </button>
      </div>
    </section>

    <!-- Loading -->
    <div v-if="loading" class="loading-state">
      <div class="loader"></div>
      Loading your collection...
    </div>

    <!-- Error -->
    <div v-else-if="error" class="error-state">
      <p>{{ error }}</p>
      <button @click="loadProducts">Try again</button>
    </div>

    <!-- Product collection -->
    <section v-else class="collection-section">

      <div class="results-heading">
        <span>SHOWING {{ filteredProducts.length }} OF {{ products.length }} PRODUCTS</span>
        <span>PRODUCTORA / COLLECTION Nº 01</span>
      </div>

      <div v-if="filteredProducts.length" class="product-grid">

        <article
          v-for="(product, index) in filteredProducts"
          :key="product.id"
          class="product-card"
        >
          <!-- Product visual -->
          <div class="product-visual">
            <span class="product-number">
              {{ String(index + 1).padStart(2, '0') }}
            </span>

            <ProductImage :product="product" />

            <span
              class="stock-badge"
              :class="Number(product.stock) <= 10 ? 'low-stock' : 'in-stock'"
            >
              {{ !Number(product.stock) ? 'OUT OF STOCK' : Number(product.stock) <= 10 ? 'LOW STOCK' : 'IN STOCK' }}
            </span>
          </div>

          <!-- Product information -->
          <div class="product-content">

            <div class="product-category">
              {{ product.category }}
            </div>

            <RouterLink
              :to="`/products/${product.id}`"
              class="product-name"
            >
              {{ product.name }}
            </RouterLink>

            <p class="product-description">
              {{ product.description || 'No description available.' }}
            </p>

            <div class="product-meta">
              <div>
                <span>PRICE</span>
                <strong>{{ formatPrice(product.price) }}</strong>
              </div>

              <div>
                <span>AVAILABLE</span>
                <strong>{{ product.stock }} units</strong>
              </div>
            </div>

            <div class="product-actions">
              <RouterLink
                :to="`/products/${product.id}/edit`"
                class="details-link"
              >
                Edit
              </RouterLink>

              <RouterLink
                :to="`/products/${product.id}`"
                class="details-link"
              >
                View details ↗
              </RouterLink>

              <button
                class="delete-button"
                @click="removeProduct(product)"
                title="Delete product"
              >
                Delete
              </button>
            </div>

          </div>
        </article>

      </div>

      <!-- Empty state -->
      <div v-else class="empty-state">
        <div class="empty-symbol">✳</div>
        <h3>No products found.</h3>
        <p>
          Try another search or category,
          or add a new product to your collection.
        </p>
        <RouterLink to="/products/new" class="add-button">
          + Add your first product
        </RouterLink>
      </div>

    </section>
  </div>
</template>

<style scoped>
.products-page {
  display: flex;
  flex-direction: column;
  gap: 35px;
  color: var(--brown);
}

.eyebrow,
.section-label {
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 2.5px;
  color: #ffdfc7;
}

.collection-hero {
  min-height: 300px;
  padding: 45px 6%;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(115deg, #d97945, #bd603a 65%, #8e442e);
  color: #fff8ef;
  border-radius: 5px;
}

.collection-hero h1 {
  font-size: clamp(42px, 5vw, 66px);
  line-height: 1;
  letter-spacing: -4px;
  margin: 23px 0 15px;
  font-weight: 800;
}

.collection-hero h1 span {
  color: #ffd0b1;
}

.collection-hero p {
  max-width: 370px;
  font-size: 13px;
  line-height: 1.8;
  color: #ffeadb;
}

.hero-decoration {
  position: absolute;
  right: 10%;
  top: 50%;
  transform: translateY(-50%);
  width: 240px;
  height: 240px;
  display: grid;
  place-items: center;
}

.decoration-ring {
  position: absolute;
  border: 1px solid #ffffff40;
  border-radius: 50%;
}

.ring-one {
  width: 235px;
  height: 235px;
}

.ring-two {
  width: 175px;
  height: 175px;
}

.decoration-center {
  width: 115px;
  height: 115px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  font-size: 55px;
  color: white;
  background: radial-gradient(circle at 30% 25%, #ffd3b4, #a95136 65%, #663123);
  box-shadow: 15px 25px 60px #522b2c55;
}

.decoration-caption {
  position: absolute;
  bottom: -5px;
  right: 0;
  font-size: 9px;
  letter-spacing: 2px;
}

.page-heading,
.filter-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 15px;
}

.dark-label,
.page-heading .section-label,
.filter-top .section-label {
  color: var(--orange-dark);
}

.page-heading h2 {
  font-size: 30px;
  margin: 8px 0 4px;
  letter-spacing: -1px;
}

.page-heading p {
  color: var(--muted);
  font-size: 13px;
}

.add-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 14px 23px;
  background: #d97945;
  color: white;
  border-radius: 35px;
  font-size: 12px;
  font-weight: 700;
  transition: .2s;
  border: none;
  cursor: pointer;
}

.add-button:hover {
  background: #a95231;
  transform: translateY(-2px);
}

.mini-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
}

.mini-stat {
  padding: 22px;
  min-height: 125px;
  display: flex;
  flex-direction: column;
  gap: 9px;
  background: #d97945;
  color: white;
  border-radius: 5px;
}

.mini-stat:nth-child(2) {
  background: #e9d7c4;
  color: #603c2b;
}

.mini-stat:nth-child(3) {
  background: #503327;
  color: white;
}

.mini-stat span {
  font-size: 9px;
  letter-spacing: 1.5px;
  opacity: .8;
}

.mini-stat strong {
  font-size: 30px;
  font-family: 'Manrope', sans-serif;
}

.mini-stat small {
  font-size: 10px;
  opacity: .75;
}

.filter-panel {
  padding: 26px;
  background: var(--paper);
  border: 1px solid var(--border);
  border-radius: 5px;
}

.filter-top h3 {
  font-size: 21px;
  margin-top: 8px;
}

.refresh-button {
  border: 1px solid var(--border);
  background: transparent;
  padding: 10px 17px;
  border-radius: 30px;
  color: var(--brown);
  cursor: pointer;
}

.refresh-button:hover {
  background: #f4e8dc;
}

.filter-controls {
  display: flex;
  gap: 12px;
  margin-top: 23px;
}

.search-box {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 16px;
  border: 1px solid var(--border);
  border-radius: 4px;
  background: #fffaf5;
}

.search-box span {
  font-size: 23px;
  color: var(--orange);
}

.search-box input {
  width: 100%;
  border: none;
  outline: none;
  background: transparent;
  padding: 14px 0;
  color: var(--brown);
  font-size: 12px;
}

.sort-select {
  min-width: 180px;
  padding: 12px;
  border: 1px solid var(--border);
  border-radius: 4px;
  background: #fffaf5;
  color: var(--brown);
  font-size: 12px;
  cursor: pointer;
}

.category-filters {
  display: flex;
  flex-wrap: wrap;
  gap: 9px;
  margin-top: 22px;
}

.category-filters button {
  padding: 9px 16px;
  border: 1px solid var(--border);
  border-radius: 25px;
  background: transparent;
  color: var(--muted);
  font-size: 11px;
  cursor: pointer;
  transition: .2s;
}

.category-filters button.active,
.category-filters button:hover {
  background: #503327;
  color: white;
  border-color: #503327;
}

.category-filters button span {
  margin-left: 5px;
  opacity: .7;
}

.results-heading {
  display: flex;
  justify-content: space-between;
  font-size: 9px;
  letter-spacing: 1.5px;
  color: var(--muted);
  margin-bottom: 17px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 19px;
}

.product-card {
  background: var(--paper);
  border: 1px solid var(--border);
  border-radius: 5px;
  overflow: hidden;
  transition: transform .2s, box-shadow .2s;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 28px #563c2812;
}

.product-visual {
  height: 170px;
  background: linear-gradient(135deg, #e9c5a7, #d97945);
  display: grid;
  place-items: center;
  position: relative;
  overflow: hidden;
}

.product-card:nth-child(3n + 2) .product-visual {
  background: linear-gradient(135deg, #e9d7c4, #c58e69);
}

.product-card:nth-child(3n) .product-visual {
  background: linear-gradient(135deg, #74503d, #503327);
}

.product-number {
  position: absolute;
  top: 16px;
  left: 17px;
  font-size: 10px;
  letter-spacing: 1px;
  color: #fff8ef;
}

.product-symbol {
  font-size: 70px;
  color: #fff7ec;
  opacity: .9;
}

.stock-badge {
  position: absolute;
  right: 12px;
  bottom: 12px;
  padding: 6px 10px;
  border-radius: 20px;
  font-size: 8px;
  font-weight: 700;
  letter-spacing: 1px;
}

.in-stock {
  background: #fff8ef;
  color: #56714b;
}

.low-stock {
  background: #503327;
  color: #ffd1b5;
}

.product-content {
  padding: 20px;
}

.product-category {
  color: var(--orange-dark);
  font-size: 9px;
  letter-spacing: 1.5px;
  text-transform: uppercase;
  font-weight: 700;
}

.product-name {
  display: block;
  margin: 9px 0;
  font-size: 17px;
  font-weight: 800;
  color: var(--brown);
}

.product-name:hover {
  color: var(--orange-dark);
}

.product-description {
  height: 36px;
  overflow: hidden;
  color: var(--muted);
  font-size: 11px;
  line-height: 1.6;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  padding: 17px 0;
  margin-top: 10px;
  border-top: 1px solid var(--border);
  border-bottom: 1px solid var(--border);
}

.product-meta div {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.product-meta span {
  font-size: 8px;
  letter-spacing: 1px;
  color: var(--muted);
}

.product-meta strong {
  font-size: 13px;
}

.product-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 17px;
}

.details-link {
  font-size: 11px;
  font-weight: 700;
  color: var(--orange-dark);
}

.delete-button {
  border: 1px solid #e8c8bd;
  color: #a84c3c;
  background: transparent;
  border-radius: 20px;
  padding: 7px 13px;
  font-size: 10px;
  cursor: pointer;
}

.delete-button:hover {
  background: #f8dfd8;
}

.empty-state {
  padding: 75px 20px;
  text-align: center;
  background: var(--paper);
  border: 1px solid var(--border);
}

.empty-symbol {
  font-size: 50px;
  color: var(--orange);
}

.empty-state h3 {
  margin: 15px 0 8px;
  font-size: 22px;
}

.empty-state p {
  color: var(--muted);
  font-size: 12px;
  margin-bottom: 22px;
}

.loading-state {
  text-align: center;
  padding: 60px;
  color: var(--muted);
  font-size: 13px;
}

.loader {
  width: 28px;
  height: 28px;
  margin: 0 auto 15px;
  border: 3px solid var(--border);
  border-top-color: var(--orange);
  border-radius: 50%;
  animation: spin .8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.error-state {
  padding: 30px;
  text-align: center;
  color: #963f32;
  background: #f8dfd8;
}

.error-state button {
  border: none;
  background: transparent;
  text-decoration: underline;
  cursor: pointer;
  color: inherit;
}

.collection-footer {
  display: flex;
  justify-content: space-between;
  padding: 22px 0;
  border-top: 1px solid var(--border);
  color: var(--muted);
  font-size: 9px;
  letter-spacing: 1px;
}

@media (max-width: 950px) {
  .product-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .hero-decoration {
    right: -40px;
    opacity: .5;
  }
}

@media (max-width: 600px) {
  .product-grid,
  .mini-stats {
    grid-template-columns: 1fr;
  }

  .collection-hero {
    min-height: 280px;
  }

  .collection-hero h1 {
    font-size: 45px;
  }

  .hero-decoration {
    right: -130px;
  }

  .filter-controls {
    flex-direction: column;
  }

  .sort-select {
    width: 100%;
  }

  .page-heading {
    align-items: flex-start;
    flex-direction: column;
  }

  .results-heading,
  .collection-footer {
    gap: 12px;
    flex-wrap: wrap;
  }
}

/* Advanced price filtering */
.price-filter {
  display: flex;
  align-items: center;
  gap: 8px;
}

.price-filter input {
  width: 115px;
  min-width: 0;
  padding: 13px 10px;
  border: 1px solid var(--border);
  border-radius: 4px;
  background: #fffaf5;
  color: var(--brown);
  font-size: 12px;
  outline: none;
}

.price-filter input:focus {
  border-color: var(--orange);
  box-shadow: 0 0 0 2px #d9794520;
}

.price-filter span {
  color: var(--muted);
}

@media (max-width: 600px) {
  .price-filter {
    width: 100%;
  }

  .price-filter input {
    flex: 1;
    width: 50%;
  }
}
</style>
