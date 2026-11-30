<template>
  <!-- A small row of choices (how many boards, random or pick yourself) - instead of a dropdown when there are only a few. -->
  <div class="cp">
    <span v-if="label" class="cp-label">{{ label }}</span>
    <div class="cp-row" role="radiogroup" :aria-label="label || null">
      <button
        v-for="o in normalized"
        :key="String(o.value)"
        type="button"
        role="radio"
        class="cp-pill"
        :class="{ 'is-on': o.value === modelValue }"
        :aria-checked="o.value === modelValue"
        @click="$emit('update:modelValue', o.value)"
      >{{ o.label }}</button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  modelValue: { type: [String, Number, Boolean], default: null },
  /** plain values, or { value, label } */
  options: { type: Array, required: true },
  label: { type: String, default: '' }
})
defineEmits(['update:modelValue'])

const normalized = computed(() => props.options.map(o => (o && typeof o === 'object') ? o : { value: o, label: String(o) }))
</script>

<style scoped>
.cp { display: flex; flex-direction: column; gap: 6px; }
.cp-label { font-size: 0.85rem; font-weight: 600; color: var(--text-dim); }
.cp-row { display: flex; flex-wrap: wrap; gap: 6px; }
.cp-pill {
  min-width: 44px;
  padding: 8px 14px;
  border: 1px solid var(--border);
  border-radius: 999px;
  background: transparent;
  color: var(--text);
  font-weight: 600;
  font-variant-numeric: tabular-nums;
  cursor: pointer;
  transition: border-color 0.15s ease, background 0.15s ease, color 0.15s ease;
}
.cp-pill:hover { border-color: rgb(var(--primary-rgb) / 0.6); }
.cp-pill.is-on { border-color: var(--primary); background: rgb(var(--primary-rgb) / 0.16); color: var(--primary); }
</style>
