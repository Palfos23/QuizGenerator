<template>
  <!-- In the iOS app, after handing in a daily quiz that is still being marked: the moment a notification is
       obviously worth it. Shown until the player has answered iOS's question or closed it once. -->
  <div v-if="visible" class="push-prompt">
    <p class="push-prompt-text">{{ $t('Vil du få et varsel når quizen er rettet - og når en ny dagens quiz er klar?') }}</p>
    <div class="push-prompt-actions">
      <button type="button" class="btn btn-primary btn-sm" :disabled="push.busy" @click="turnOn">{{ $t('Slå på varsler') }}</button>
      <button type="button" class="btn btn-ghost btn-sm" @click="close">{{ $t('Ikke nå') }}</button>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { dismissPushPrompt, enablePush, push, pushPromptWanted } from '../services/push'

const closed = ref(false)
const visible = computed(() => !closed.value && pushPromptWanted())

async function turnOn() {
  await enablePush()
  close()
}

function close() {
  dismissPushPrompt()
  closed.value = true
}
</script>

<style scoped>
.push-prompt {
  margin-top: 14px;
  padding: 14px 16px;
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  background: rgb(var(--fg-rgb) / 0.04);
}
.push-prompt-text { margin: 0 0 10px; }
.push-prompt-actions { display: flex; gap: 8px; flex-wrap: wrap; }
</style>
