
<script setup>
import ProductImage from '../components/ProductImage.vue'
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getProductById, deleteProduct } from '../services/productService'

const route = useRoute()
const router = useRouter()

const product = ref(null)
const loading = ref(true)
const error = ref('')

const loadProduct = async () => {
  try {
    loading.value = true
    error.value = ''

    product.value = await getProductById(route.params.id)
  } catch (err) {
    error.value = err.response?.status === 404
      ? 'Product not found.'
      : 'Unable to load product information.'
  } finally {
    loading.value = false
  }
}

const formatDate = (date) => {
  if (!date) return 'Not available'
  return new Date(date).toLocaleString()
}

watch(() => route.params.id, loadProduct, {immediate:true})
async function remove(){if(!confirm('Delete this product?'))return;try{await deleteProduct(product.value.id);router.push('/products')}catch{error.value='Unable to delete product.'}}
</script>

<template>
  <main class="details-page"><p v-if="route.query.saved" class="success-box" role="status">Product saved successfully.</p>

    <button class="back-button" @click="router.push('/products')">
      ← Back to collection
    </button>

    <div v-if="loading" class="message">
      Loading product information...
    </div>

    <div v-else-if="error" class="message error">
      {{ error }}
      <button @click="loadProduct">Try again</button>
    </div>

    <template v-else-if="product">

      <div class="eyebrow">PRODUCT ARCHIVE / 02.03</div><div class="actions"><RouterLink :to="`/products/${product.id}/edit`" class="primary">Edit product</RouterLink><button class="secondary" @click="remove">Delete product</button></div>

      <header class="page-heading">
        <div>
          <h1>Product <span>details.</span></h1>
          <p>Everything you need to know about this inventory item.</p>
        </div>

        <div class="product-number">
          NO. {{ String(product.id).padStart(3, '0') }}
        </div>
      </header>

      <section class="details-grid">

        <article class="main-card">

          <div class="product-visual">
            <ProductImage :product="product" />
            
          </div>

          <div class="product-content">
            <div class="eyebrow">{{ product.category }}</div>

            <h2>{{ product.name }}</h2>

            <p class="description">
              {{ product.description || 'No description available.' }}
            </p>

            <div class="information-grid">

              <div class="info-item">
                <span>UNIT PRICE</span>
                <strong>${{ Number(product.price).toFixed(2) }}</strong>
              </div>

              <div class="info-item">
                <span>AVAILABLE STOCK</span>
                <strong>{{ product.stock }} units</strong>
              </div>

              <div class="info-item">
                <span>CATEGORY</span>
                <strong>{{ product.category }}</strong>
              </div>

              <div class="info-item">
                <span>PRODUCT ID</span>
                <strong>#{{ product.id }}</strong>
              </div>

            </div>
          </div>
        </article>

        <aside class="side-card">

          <div class="eyebrow">INVENTORY STATUS</div>

          <div
            class="stock-indicator"
            :class="product.stock <= 10 ? 'low' : 'available'"
          >
            <span class="status-dot"></span>
            {{ !product.stock ? 'OUT OF STOCK' : product.stock <= 10 ? 'LOW STOCK' : 'IN STOCK' }}
          </div>

          <div class="stock-number">
            {{ product.stock }}
            <span>units available</span>
          </div>

          <div class="side-divider"></div>

          <div class="side-information">
            <span>INVENTORY VALUE</span>
            <strong>
              ${{ (Number(product.price) * Number(product.stock)).toFixed(2) }}
            </strong>
          </div>

          <div class="side-information">
            <span>CREATED AT</span>
            <strong>{{ formatDate(product.createdAt) }}</strong>
          </div>

          <div class="side-divider"></div>

          <p class="side-note">
            Product information retrieved directly from your inventory database.
          </p>

          <button class="collection-button" @click="router.push('/products')">
            Return to collection ↗
          </button>

        </aside>

      </section>

      <footer class="details-footer">
        PRODUCTORA © 2026
        <span>PRODUCT MANAGEMENT SYSTEM / EXPERIMENT 02</span>
      </footer>

    </template>
  </main>
</template>

<style scoped>
.details-page {
  padding: 55px 0;
  color: #402d23;
}

.back-button {
  background: transparent;
  border: 1px solid #e8d9ca;
  padding: 12px 20px;
  border-radius: 30px;
  color: #81553d;
  cursor: pointer;
  margin-bottom: 55px;
}

.eyebrow {
  font-size: 10px;
  letter-spacing: 3px;
  font-weight: 700;
  color: #b5653d;
  text-transform: uppercase;
}

.page-heading {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 45px;
}

.page-heading h1 {
  font-size: clamp(38px, 5vw, 65px);
  letter-spacing: -3px;
  margin: 15px 0;
}

.page-heading h1 span {
  color: #c77c4d;
}

.page-heading p {
  color: #9b8778;
}

.product-number {
  color: #c77c4d;
  letter-spacing: 3px;
  font-size: 13px;
}

.details-grid {
  display: grid;
  grid-template-columns: 1.6fr 0.9fr;
  gap: 25px;
}

.main-card,
.side-card {
  border: 1px solid #e9ddd1;
  border-radius: 5px;
  overflow: hidden;
  background: #fffaf4;
}

.product-visual {
  height: 280px;
  background: linear-gradient(120deg, #d58b5d, #955039);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  color: #fff7ed;
}

.visual-symbol {
  font-size: 85px;
}

.visual-brand {
  position: absolute;
  bottom: 20px;
  right: 25px;
  font-size: 10px;
  letter-spacing: 4px;
}

.product-content {
  padding: 35px;
}

.product-content h2 {
  font-size: 32px;
  margin: 15px 0;
}

.description {
  color: #998477;
  line-height: 1.8;
}

.information-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
  margin-top: 40px;
  padding-top: 30px;
  border-top: 1px solid #eadfd4;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item span,
.side-information span {
  font-size: 10px;
  letter-spacing: 2px;
  color: #a48c7c;
}

.info-item strong {
  font-size: 17px;
}

.side-card {
  background: #493227;
  color: #fff7ed;
  padding: 35px;
}

.side-card .eyebrow {
  color: #dc9c71;
}

.stock-indicator {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  margin-top: 35px;
  padding: 9px 13px;
  border-radius: 30px;
  font-size: 10px;
  letter-spacing: 1px;
}

.available {
  background: #e5eadb;
  color: #526a45;
}

.low {
  background: #f3d9c9;
  color: #9b482d;
}

.status-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: currentColor;
}

.stock-number {
  font-size: 55px;
  margin-top: 20px;
}

.stock-number span {
  display: block;
  font-size: 13px;
  color: #c9ad9a;
}

.side-divider {
  height: 1px;
  background: #705648;
  margin: 30px 0;
}

.side-information {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 25px;
}

.side-information strong {
  font-size: 17px;
  overflow-wrap: anywhere;
}

.side-note {
  color: #c9ad9a;
  font-size: 13px;
  line-height: 1.8;
}

.collection-button {
  width: 100%;
  padding: 15px;
  border: none;
  border-radius: 30px;
  background: #d18758;
  color: white;
  cursor: pointer;
  margin-top: 20px;
}

.message {
  padding: 40px;
  background: #fffaf4;
  border-radius: 5px;
}

.error {
  color: #a34430;
}

.error button {
  display: block;
  margin-top: 15px;
}

.details-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 65px;
  padding-top: 25px;
  border-top: 1px solid #e8d9ca;
  color: #a48c7c;
  font-size: 10px;
  letter-spacing: 1px;
}

@media (max-width: 800px) {
  .details-grid {
    grid-template-columns: 1fr;
  }

  .page-heading {
    align-items: flex-start;
    gap: 15px;
  }

  .details-footer {
    flex-direction: column;
    gap: 15px;
  }
}
</style>
