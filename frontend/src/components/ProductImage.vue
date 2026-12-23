<script setup>
import { computed, ref, watch } from 'vue'
const props = defineProps({ product: { type: Object, required: true } })
const failed = ref(false)
const src = computed(() => props.product.imageUrl?.startsWith('/uploads/') ? `${(import.meta.env.VITE_API_URL || 'http://localhost:8081/api').replace(/\/api\/?$/, '')}${props.product.imageUrl}` : props.product.imageUrl)
watch(src, () => { failed.value = false })
</script>
<template><img v-if="src && !failed" :src="src" :alt="product.name" @error="failed = true" class="actual-image"><div v-else class="image-missing">{{ failed ? 'Image unavailable' : 'Photograph needed' }}</div></template>
<style scoped>.actual-image{width:100%;height:100%;object-fit:contain;background:#f2eee8}.image-missing{height:100%;min-height:140px;display:grid;place-items:center;color:#78695e;background:#eee7dd;font-size:13px}</style>
