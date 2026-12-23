<template>
  <!-- "Timer: av / 15 s / 30 s / 60 s" - the same choice in every game's setup (off is the default). -->
  <ChoicePills
    :model-value="modelValue"
    :label="$t('Timer per tur')"
    :options="options"
    @update:model-value="$emit('update:modelValue', $event)"
  />
</template>

<script setup>
import { computed } from 'vue'
import ChoicePills from './ChoicePills.vue'
import { TURN_TIMER_OPTIONS } from '../composables/useTurnTimer'
import { t as _t } from '../i18n'

defineProps({ modelValue: { type: Number, default: 0 } })
defineEmits(['update:modelValue'])

const options = computed(() => TURN_TIMER_OPTIONS.map(s => ({ value: s, label: s ? `${s} s` : _t('Av§Timer') })))
</script>
