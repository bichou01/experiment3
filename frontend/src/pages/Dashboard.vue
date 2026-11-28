
<script setup>
import { ref, computed, onMounted } from 'vue'
import { getProducts, getProductStats } from '../services/productService'

const products = ref([])
const stats = ref({
  totalProducts: 0,
  inventoryValue: 0
})

const loading = ref(true)
const error = ref('')

const lowStockProducts = computed(() =>
  products.value.filter(product => product.stock <= 10)
)

const categories = computed(() => {
  const counts = {}

  products.value.forEach(product => {
    counts[product.category] = (counts[product.category] || 0) + 1
  })

  return Object.entries(counts).map(([name, count]) => ({
    name,
    count,
    percentage: products.value.length
      ? (count / products.value.length) * 100
      : 0
  }))
})

const formatPrice = value =>
  new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD'
  }).format(Number(value || 0))

const loadDashboard = async () => {
  loading.value = true
  error.value = ''

  try {
    const [productData, statsData] = await Promise.all([
      getProducts(),
      getProductStats()
    ])

    products.value = productData
    stats.value = statsData
  } catch (err) {
    console.error(err)
    error.value = 'Unable to connect to the inventory database.'
  } finally {
    loading.value = false
  }
}

onMounted(loadDashboard)
</script>

<template>
  <div class="dashboard">

    <!-- Editorial hero -->
    <section class="hero">
      <div class="hero-copy">
        <div class="eyebrow">INVENTORY MANAGEMENT / 02</div>

        <h1>
          Everything<br />
          <span>in its place.</span>
        </h1>

        <p>
          Your products, inventory and business essentials.
          All organized in one place.
        </p>

        <div class="hero-actions">
          <RouterLink to="/products" class="hero-button">
            Explore Collection ↗
          </RouterLink>

          <RouterLink to="/products/new" class="hero-link">
            Add a product +
          </RouterLink>
        </div>
      </div>

      <div class="hero-art">
        <div class="orbit orbit-one"></div>
        <div class="orbit orbit-two"></div>

        <div class="art-circle">
          <span>✳</span>
        </div>

        <div class="art-caption">
          <span>COLLECTION Nº 01</span>
          <strong>THE PRODUCT EDIT</strong>
        </div>

        <div class="art-index">P. / 02</div>
      </div>

      <div class="hero-side-text">PRODUCTORA</div>
    </section>

    <!-- Section heading -->
    <section class="section-heading">
      <div>
        <span class="eyebrow dark-eyebrow">CONTROL CENTER / 2026</span>
        <h2>Inventory overview</h2>
        <p>A clear view of your product collection.</p>
      </div>

      <button class="refresh-button" @click="loadDashboard">
        ↻ Refresh data
      </button>
    </section>

    <!-- Error -->
    <div v-if="error" class="error-message">
      {{ error }}
      <button @click="loadDashboard">Try again</button>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="loading">
      <div class="loader"></div>
      Loading your inventory...
    </div>

    <template v-else-if="!error">
      <!-- Statistics -->
      <section class="stats-grid"><article class="stat-card cream-stat"><div class="stat-top"><span>TOTAL STOCK</span></div><strong>{{ stats.totalStock }}</strong><small>Units across {{ stats.categoryCount }} categories</small></article>

        <article class="stat-card orange-stat">
          <div class="stat-top">
            <span>TOTAL PRODUCTS</span>
            <span class="stat-symbol">◈</span>
          </div>

          <strong>{{ stats.totalProducts }}</strong>
          <small>Registered in your collection</small>
        </article>

        <article class="stat-card cream-stat">
          <div class="stat-top">
            <span>INVENTORY VALUE</span>
            <span class="stat-symbol">＄</span>
          </div>

          <strong>{{ formatPrice(stats.inventoryValue) }}</strong>
          <small>Total value of available stock</small>
        </article>

        <article class="stat-card dark-stat">
          <div class="stat-top">
            <span>LOW STOCK ITEMS</span>
            <span class="stat-symbol">!</span>
          </div>

          <strong>{{ lowStockProducts.length }}</strong>
          <small>Products with 10 units or fewer</small>
        </article>

      </section>

      <!-- Main content -->
      <section class="content-grid">

        <!-- Product collection -->
        <div class="collection-panel">
          <div class="panel-heading">
            <div>
              <span class="eyebrow dark-eyebrow">THE COLLECTION</span>
              <h3>Recently added</h3>
            </div>

            <RouterLink to="/products" class="view-all">
              View all ↗
            </RouterLink>
          </div>

          <div v-if="products.length === 0" class="empty-state">
            No products registered yet.
          </div>

          <div v-else class="product-list">
            <RouterLink
              v-for="(product, index) in (stats.recentProducts || [])"
              :key="product.id"
              :to="`/products/${product.id}`"
              class="product-row"
            >
              <div class="product-index">
                0{{ index + 1 }}
              </div>

              <div class="product-info">
                <strong>{{ product.name }}</strong>
                <span>{{ product.category }}</span>
              </div>

              <div class="product-stock">
                {{ product.stock }} units
              </div>

              <div class="product-price">
                {{ formatPrice(product.price) }}
              </div>

              <span class="row-arrow">↗</span>
            </RouterLink>
          </div>
        </div>

        <!-- Category panel -->
        <aside class="category-panel">
          <span class="eyebrow dark-eyebrow">ORGANIZATION</span>
          <h3>Categories</h3>

          <div v-if="categories.length === 0" class="empty-state">
            No categories available.
          </div>

          <div
            v-for="category in categories"
            :key="category.name"
            class="category-item"
          >
            <div class="category-label">
              <strong>{{ category.name }}</strong>
              <span>{{ category.count }}</span>
            </div>

            <div class="category-track">
              <div
                class="category-progress"
                :style="{ width: `${category.percentage}%` }"
              ></div>
            </div>
          </div>

          <div class="category-footer">
            TOTAL CATEGORIES / {{ categories.length }}
          </div>
        </aside>

      </section>

      <!-- Low stock alert -->
      <section class="stock-alert">
        <div>
          <span class="eyebrow">INVENTORY NOTICE</span>
          <h3>Stock watch</h3>
          <p>
            {{ lowStockProducts.length }}
            products require your attention.
          </p>
        </div>

        <div class="stock-items">
          <div
            v-for="product in lowStockProducts"
            :key="product.id"
            class="stock-item"
          >
            <span>{{ product.name }}</span>
            <strong>{{ product.stock }} left</strong>
          </div>

          <span v-if="lowStockProducts.length === 0">
            All products have sufficient stock.
          </span>
        </div>
      </section>
    </template>

  </div>
</template>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 42px;
}

.hero {
  min-height: 390px;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  background: linear-gradient(115deg, #d97945, #bd603a 65%, #8e442e);
  color: #fff8ef;
  border-radius: 5px;
}

.hero-copy {
  position: relative;
  z-index: 2;
  padding: 48px 6%;
  width: 60%;
}

.eyebrow {
  font-size: 10px;
  letter-spacing: 3px;
  font-weight: 700;
  color: #ffdfc7;
}

.hero h1 {
  font-size: clamp(46px, 6vw, 78px);
  line-height: .99;
  letter-spacing: -5px;
  margin: 28px 0 20px;
  font-weight: 800;
}

.hero h1 span {
  color: #ffd0b1;
}

.hero-copy p {
  max-width: 380px;
  font-size: 14px;
  line-height: 1.8;
  color: #ffeadb;
}

.hero-actions {
  display: flex;
  align-items: center;
  gap: 28px;
  margin-top: 28px;
}

.hero-button {
  padding: 14px 23px;
  border-radius: 40px;
  background: #fff4e9;
  color: #87452e;
  font-size: 12px;
  font-weight: 700;
  transition: transform .2s;
}

.hero-button:hover {
  transform: translateY(-3px);
}

.hero-link {
  color: white;
  font-size: 12px;
}

.hero-art {
  position: absolute;
  right: 8%;
  width: 330px;
  height: 330px;
  display: grid;
  place-items: center;
}

.orbit {
  position: absolute;
  border: 1px solid #ffffff38;
  border-radius: 50%;
}

.orbit-one {
  width: 290px;
  height: 290px;
}

.orbit-two {
  width: 220px;
  height: 220px;
}

.art-circle {
  width: 155px;
  height: 155px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: radial-gradient(circle at 30% 25%, #ffd3b4, #a95136 65%, #663123);
  box-shadow: 15px 25px 60px #522b2c55;
}

.art-circle span {
  font-size: 70px;
  color: #fff3e8;
}

.art-caption {
  position: absolute;
  bottom: 10px;
  right: 0;
  display: flex;
  flex-direction: column;
  gap: 5px;
  font-size: 9px;
  letter-spacing: 1px;
}

.art-index {
  position: absolute;
  top: 20px;
  right: 0;
  font-size: 10px;
}

.hero-side-text {
  position: absolute;
  right: 10px;
  bottom: 25px;
  writing-mode: vertical-rl;
  font-size: 9px;
  letter-spacing: 4px;
  opacity: .55;
}

.section-heading {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dark-eyebrow {
  color: var(--orange-dark);
}

.section-heading h2 {
  font-size: 29px;
  margin: 10px 0 4px;
  letter-spacing: -1px;
}

.section-heading p {
  color: var(--muted);
  font-size: 13px;
}

.refresh-button {
  background: transparent;
  border: 1px solid var(--border);
  padding: 12px 19px;
  border-radius: 30px;
  color: var(--brown);
  font-size: 12px;
}

.refresh-button:hover {
  background: white;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.stat-card {
  min-height: 155px;
  padding: 24px;
  border-radius: 5px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.orange-stat {
  background: #d97945;
  color: white;
}

.cream-stat {
  background: #e9d7c4;
  color: #603c2b;
}

.dark-stat {
  background: #503327;
  color: #fff1e5;
}

.stat-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 10px;
  letter-spacing: 1.5px;
  opacity: .8;
}

.stat-symbol {
  font-size: 23px;
}

.stat-card strong {
  font-family: 'Manrope', sans-serif;
  font-size: 32px;
  letter-spacing: -1px;
}

.stat-card small {
  font-size: 11px;
  opacity: .75;
}

.content-grid {
  display: grid;
  grid-template-columns: 1.7fr 1fr;
  gap: 20px;
}

.collection-panel,
.category-panel {
  background: var(--paper);
  border: 1px solid var(--border);
  padding: 25px;
  border-radius: 5px;
}

.panel-heading {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.panel-heading h3,
.category-panel h3 {
  font-size: 21px;
  margin-top: 7px;
}

.view-all {
  font-size: 12px;
  color: var(--orange-dark);
  font-weight: 700;
}

.product-row {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 17px 0;
  border-top: 1px solid var(--border);
  transition: background .2s;
}

.product-row:hover {
  background: #f8eee4;
}

.product-index {
  font-size: 11px;
  color: var(--orange);
  width: 25px;
}

.product-info {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.product-info strong {
  font-size: 12px;
}

.product-info span,
.product-stock {
  color: var(--muted);
  font-size: 10px;
}

.product-price {
  font-size: 12px;
  font-weight: 700;
}

.row-arrow {
  color: var(--orange);
}

.category-panel h3 {
  margin-bottom: 30px;
}

.category-item {
  margin-bottom: 23px;
}

.category-label {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  margin-bottom: 9px;
}

.category-label span {
  color: var(--muted);
}

.category-track {
  height: 5px;
  background: #eee2d7;
  overflow: hidden;
  border-radius: 5px;
}

.category-progress {
  height: 100%;
  background: var(--orange);
  border-radius: 5px;
}

.category-footer {
  border-top: 1px solid var(--border);
  padding-top: 18px;
  margin-top: 28px;
  font-size: 9px;
  letter-spacing: 1.5px;
  color: var(--muted);
}

.stock-alert {
  padding: 25px;
  background: #f0dfce;
  display: flex;
  justify-content: space-between;
  gap: 25px;
  border-left: 4px solid var(--orange);
}

.stock-alert .eyebrow {
  color: var(--orange-dark);
}

.stock-alert h3 {
  font-size: 22px;
  margin: 8px 0;
}

.stock-alert p {
  font-size: 12px;
  color: var(--muted);
}

.stock-items {
  min-width: 40%;
  display: flex;
  flex-direction: column;
  gap: 12px;
  font-size: 11px;
}

.stock-item {
  display: flex;
  justify-content: space-between;
  gap: 15px;
}

.stock-item strong {
  color: var(--danger);
}

.empty-state {
  padding: 25px 0;
  color: var(--muted);
  font-size: 12px;
}

.loading {
  padding: 60px;
  text-align: center;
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

.error-message {
  background: #f8dfd8;
  color: #963f32;
  padding: 16px;
  font-size: 12px;
}

.error-message button {
  margin-left: 15px;
  border: none;
  background: transparent;
  text-decoration: underline;
  color: inherit;
}

@media (max-width: 850px) {
  .hero-art {
    right: -100px;
    opacity: .45;
  }

  .hero-copy {
    width: 85%;
  }

  .content-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .dashboard {
    gap: 25px;
  }

  .hero {
    min-height: 350px;
  }

  .hero h1 {
    font-size: 48px;
    letter-spacing: -3px;
  }

  .hero-art {
    right: -180px;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .section-heading {
    align-items: flex-start;
    gap: 15px;
  }

  .refresh-button {
    padding: 10px;
  }

  .stock-alert {
    flex-direction: column;
  }

  .product-row {
    gap: 8px;
  }

  .product-price {
    font-size: 10px;
  }
}
</style>
