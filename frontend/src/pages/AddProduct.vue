
<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { createProduct } from '../services/productService'

const router = useRouter()

const form = ref({
  name: '',
  description: '',
  category: '',
  price: '',
  stock: ''
})

const loading = ref(false)
const error = ref('')
const success = ref(false)

const categories = [
  'Electronics',
  'Furniture',
  'Accessories',
  'Clothing',
  'Other'
]

const submitProduct = async () => {
  error.value = ''
  success.value = false

  if (
    !form.value.name.trim() ||
    !form.value.description.trim() ||
    !form.value.category ||
    form.value.price === '' ||
    form.value.stock === ''
  ) {
    error.value = 'Please complete all fields.'
    return
  }

  if (Number(form.value.price) <= 0 || Number(form.value.stock) < 0) {
    error.value = 'Enter a valid price and stock quantity.'
    return
  }

  loading.value = true

  try {
    await createProduct({
      name: form.value.name.trim(),
      description: form.value.description.trim(),
      category: form.value.category,
      price: Number(form.value.price),
      stock: Number(form.value.stock)
    })

    success.value = true

    setTimeout(() => {
      router.push('/products')
    }, 1000)

  } catch (err) {
    error.value =
      err.response?.data?.message ||
      'Unable to save product. Please try again.'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="add-page">

    <section class="page-heading">
      <div>
        <span class="eyebrow">PRODUCT REGISTRATION / 02.02</span>
        <h1>Create something <span>valuable.</span></h1>
        <p>Add a new product to your inventory collection.</p>
      </div>

      <div class="heading-number">02 / 02</div>
    </section>

    <section class="form-layout">

      <div class="form-card">

        <div class="form-header">
          <div>
            <span class="eyebrow">NEW INVENTORY ITEM</span>
            <h2>Product information</h2>
            <p>Enter the details of your new product below.</p>
          </div>

          <div class="form-icon">✳</div>
        </div>

        <form @submit.prevent="submitProduct">

          <div class="field">
            <label>PRODUCT NAME</label>
            <input
              v-model="form.name"
              type="text"
              placeholder="e.g. Wireless Headphones"
              required
            />
          </div>

          <div class="field">
            <label>DESCRIPTION</label>
            <textarea
              v-model="form.description"
              placeholder="Describe your product..."
              rows="4"
              required
            ></textarea>
          </div>

          <div class="field">
            <label>CATEGORY</label>
            <select v-model="form.category" required>
              <option value="" disabled>Select a category</option>
              <option
                v-for="category in categories"
                :key="category"
                :value="category"
              >
                {{ category }}
              </option>
            </select>
          </div>

          <div class="field-row">

            <div class="field">
              <label>UNIT PRICE ($)</label>
              <input
                v-model="form.price"
                type="number"
                min="0.01"
                step="0.01"
                placeholder="0.00"
                required
              />
            </div>

            <div class="field">
              <label>STOCK QUANTITY</label>
              <input
                v-model="form.stock"
                type="number"
                min="0"
                step="1"
                placeholder="0"
                required
              />
            </div>

          </div>

          <div v-if="error" class="message error">
            {{ error }}
          </div>

          <div v-if="success" class="message success">
            Product created successfully!
          </div>

          <div class="form-actions">
            <button
              type="button"
              class="cancel-button"
              @click="router.push('/products')"
            >
              Cancel
            </button>

            <button
              type="submit"
              class="submit-button"
              :disabled="loading"
            >
              {{ loading ? 'Saving...' : 'Create product ↗' }}
            </button>
          </div>

        </form>
      </div>

      <aside class="preview-panel">

        <span class="eyebrow">PRODUCT PREVIEW / LIVE</span>

        <div class="preview-art">
          <span>✳</span>
          <small>PRODUCTORA</small>
        </div>

        <div class="preview-info">
          <span class="eyebrow">YOUR NEW ITEM</span>

          <h2>{{ form.name || 'Product name' }}</h2>

          <p>
            {{ form.description || 'Your product description will appear here.' }}
          </p>

          <div class="preview-details">
            <div>
              <span>CATEGORY</span>
              <strong>{{ form.category || 'Not selected' }}</strong>
            </div>

            <div>
              <span>PRICE</span>
              <strong>${{ Number(form.price || 0).toFixed(2) }}</strong>
            </div>

            <div>
              <span>AVAILABLE STOCK</span>
              <strong>{{ form.stock || 0 }} units</strong>
            </div>
          </div>
        </div>

        <div class="preview-footer">
          PRODUCT COLLECTION / 2026
        </div>

      </aside>

    </section>

  </main>
</template>

<style scoped>
.add-page {
  padding: 65px 0 100px;
  color: #432e24;
}

.page-heading {
  display: flex;
  justify-content: space-between;
  align-items: end;
  margin-bottom: 45px;
}

.eyebrow {
  font-size: 10px;
  letter-spacing: 3px;
  font-weight: 700;
  color: #b76840;
}

.page-heading h1 {
  font-size: clamp(38px, 5vw, 65px);
  line-height: 1.05;
  letter-spacing: -3px;
  margin: 22px 0 12px;
}

.page-heading h1 span {
  color: #cc8051;
}

.page-heading p {
  color: #927e70;
  font-size: 14px;
}

.heading-number {
  font-size: 12px;
  letter-spacing: 2px;
  color: #b76840;
  padding-bottom: 15px;
}

.form-layout {
  display: grid;
  grid-template-columns: 1.35fr 0.85fr;
  gap: 24px;
  align-items: stretch;
}

.form-card {
  background: #fffaf4;
  border: 1px solid #eadfd1;
  border-radius: 5px;
  padding: 35px;
}

.form-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 35px;
}

.form-header h2 {
  font-size: 25px;
  margin: 12px 0 7px;
}

.form-header p {
  color: #9c8879;
  font-size: 13px;
}

.form-icon {
  width: 55px;
  height: 55px;
  border-radius: 50%;
  background: #efe0ce;
  color: #bd744c;
  display: grid;
  place-items: center;
  font-size: 30px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 24px;
  flex: 1;
}

.field label {
  font-size: 10px;
  letter-spacing: 2px;
  font-weight: 700;
  color: #97745d;
}

.field input,
.field textarea,
.field select {
  width: 100%;
  padding: 15px;
  background: #f8f1e8;
  border: 1px solid #e8dbcd;
  border-radius: 3px;
  color: #432e24;
  font: inherit;
  font-size: 13px;
  outline: none;
  box-sizing: border-box;
}

.field input:focus,
.field textarea:focus,
.field select:focus {
  border-color: #c8794b;
}

.field textarea {
  resize: vertical;
}

.field-row {
  display: flex;
  gap: 20px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 35px;
  padding-top: 25px;
  border-top: 1px solid #eadfd1;
}

.form-actions button {
  padding: 14px 23px;
  border-radius: 30px;
  cursor: pointer;
  font-weight: 600;
  font-size: 12px;
}

.cancel-button {
  background: transparent;
  border: 1px solid #e4d4c5;
  color: #765541;
}

.submit-button {
  background: #c9794b;
  color: white;
  border: 1px solid #c9794b;
}

.submit-button:disabled {
  opacity: 0.6;
  cursor: wait;
}

.preview-panel {
  background: #493126;
  color: #fff5e9;
  padding: 30px;
  border-radius: 5px;
  display: flex;
  flex-direction: column;
}

.preview-panel .eyebrow {
  color: #e0a47e;
}

.preview-art {
  min-height: 260px;
  margin: 25px 0;
  background: linear-gradient(140deg, #df9b6e, #a65336);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  border-radius: 3px;
}

.preview-art span {
  font-size: 90px;
  font-weight: 200;
}

.preview-art small {
  position: absolute;
  bottom: 15px;
  right: 15px;
  letter-spacing: 3px;
  font-size: 9px;
}

.preview-info h2 {
  font-size: 25px;
  margin: 15px 0;
  overflow-wrap: anywhere;
}

.preview-info p {
  font-size: 13px;
  color: #d5b9a4;
  line-height: 1.7;
}

.preview-details {
  margin-top: 30px;
  border-top: 1px solid #765647;
}

.preview-details div {
  padding: 17px 0;
  border-bottom: 1px solid #765647;
  display: flex;
  justify-content: space-between;
  gap: 10px;
}

.preview-details span {
  font-size: 9px;
  letter-spacing: 1px;
  color: #d5a88a;
}

.preview-details strong {
  font-size: 12px;
  text-align: right;
}

.preview-footer {
  margin-top: auto;
  padding-top: 30px;
  font-size: 9px;
  letter-spacing: 2px;
  color: #d5a88a;
}

.message {
  padding: 13px;
  margin: 15px 0;
  font-size: 13px;
}

.error {
  background: #f8e2dc;
  color: #a33d2b;
}

.success {
  background: #e5efdf;
  color: #426b3c;
}

@media (max-width: 850px) {
  .form-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 550px) {
  .form-card {
    padding: 22px;
  }

  .field-row {
    flex-direction: column;
    gap: 0;
  }

  .page-heading h1 {
    font-size: 39px;
  }
}
</style>
