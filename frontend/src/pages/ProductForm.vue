<script setup>
import { ref, computed, watch, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getProductById, createProduct, updateProduct, uploadImage } from '../services/productService'
import ProductImage from '../components/ProductImage.vue'
const route=useRoute(), router=useRouter(), editing=computed(()=>!!route.params.id)
const form=ref({name:'',description:'',category:'',price:'',stock:'',imageUrl:null})
const loading=ref(false), saving=ref(false), error=ref(''), file=ref(null), preview=ref(''), mode=ref('url')
watch(()=>route.params.id, async id=>{ if(!id)return; loading.value=true; try {form.value=await getProductById(id)} catch {error.value='Unable to load this product.'} finally {loading.value=false} },{immediate:true})
function choose(e){error.value='';const f=e.target.files[0];if(preview.value)URL.revokeObjectURL(preview.value); preview.value='';file.value=null;if(!f)return;if(!['image/jpeg','image/png','image/webp'].includes(f.type)||f.size>5242880){error.value='Choose a JPEG, PNG or WebP image up to 5 MB.';e.target.value='';return} file.value=f;preview.value=URL.createObjectURL(f)}
onUnmounted(()=>{if(preview.value)URL.revokeObjectURL(preview.value)})
async function save(){saving.value=true;error.value='';try{const data={...form.value,name:form.value.name.trim(),category:form.value.category.trim(),price:Number(form.value.price),stock:Number(form.value.stock)};if(!Number.isInteger(data.stock))throw Error('Stock must be a whole number.');if(mode.value==='upload'&&file.value)data.imageUrl=(await uploadImage(file.value)).imageUrl;else data.imageUrl=data.imageUrl?.trim()||null;const result=editing.value?await updateProduct(route.params.id,data):await createProduct(data);router.push({path:`/products/${result.id}`,query:{saved:'1'}})}catch(e){error.value=e.response?.data?.message||e.message||'Unable to save product.'}finally{saving.value=false}}
</script>
<template>
  <div class="page-title"><span class="eyebrow">INVENTORY / {{ editing?'EDIT PRODUCT':'NEW PRODUCT' }}</span><h1>{{ editing?'Refine the details.':'Make room for something new.' }}</h1><p>Keep your collection accurate, organized and beautifully documented.</p></div>
  <p v-if="loading" role="status">Loading product…</p>
  <form v-else @submit.prevent="save" class="editor-layout">
    <section class="panel"><h2>Product information</h2><p class="muted">The essentials for your inventory.</p>
      <label for="name">Product name</label><input id="name" v-model="form.name" required maxlength="150" placeholder="e.g. Wireless Headphones">
      <label for="description">Description</label><textarea id="description" v-model="form.description" rows="5" maxlength="10000" placeholder="Materials, features and useful details"></textarea>
      <label for="category">Category</label><input id="category" v-model="form.category" required maxlength="100" list="categories" placeholder="Select or enter a category"><datalist id="categories"><option v-for="c in ['Electronics','Furniture','Accessories','Clothing','Other']" :key="c">{{ c }}</option></datalist>
      <div class="two-columns"><div><label for="price">Unit price ($)</label><input id="price" v-model="form.price" type="number" min="0.01" max="99999999.99" step="0.01" required></div><div><label for="stock">Stock quantity</label><input id="stock" v-model="form.stock" type="number" min="0" max="2147483647" step="1" required></div></div>
      <p v-if="error" class="error-box" role="alert">{{ error }}</p><div class="actions"><button class="primary" :disabled="saving||loading">{{ saving?'Saving…':editing?'Save changes':'Create product' }}</button><RouterLink :to="editing?`/products/${route.params.id}`:'/products'" class="secondary">Cancel</RouterLink></div>
    </section>
    <aside class="panel"><h2>Product photograph</h2><p class="muted">Upload a photograph or link to an existing image.</p><div class="form-preview"><ProductImage :product="{name:form.name,imageUrl:mode==='upload'&&preview?preview:form.imageUrl}" /></div><div class="actions"><button type="button" :class="mode==='url'?'primary':'secondary'" @click="mode='url'">Image URL</button><button type="button" :class="mode==='upload'?'primary':'secondary'" @click="mode='upload'">Upload image</button></div><template v-if="mode==='url'"><label for="imageUrl">External image URL</label><input id="imageUrl" v-model="form.imageUrl" :type="form.imageUrl?.startsWith('/uploads/')?'text':'url'" placeholder="https://example.com/product.jpg"></template><template v-else><label for="image">Select photograph</label><input id="image" type="file" accept="image/jpeg,image/png,image/webp" @change="choose"><p class="muted">JPEG, PNG or WebP · maximum 5 MB</p></template><p class="muted">The current photograph is kept when no replacement is selected.</p></aside>
  </form>
</template>
