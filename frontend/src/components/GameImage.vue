<template>
  <span class="game-image" :class="{ 'is-ready': ready }">
    <img
      :src="src"
      v-bind="$attrs"
      :class="{ 'is-zoomable': zoomable }"
      @load="ready = true"
      @error="onError"
      @click="zoomable && imageViewer.open(src)"
    />
  </span>
</template>

<script setup>
// Drop-in replacement for a bare <img> on a game board: fades in once loaded
// instead of popping in mid-load, and hides itself on a broken URL exactly
// like every call site used to do by hand with @error. Pairs with
// services/imagePreload.js, which callers use to warm the browser's cache
// *before* an image is ever assigned here - between the two, a player should
// basically never see this component's own loading gap, only the fade.
import { ref, watch } from 'vue'
import imageViewer from '../services/imageViewer'

defineOptions({ inheritAttrs: false })
const props = defineProps({
  src: { type: String, default: '' },
  // Tapping the picture opens it full screen (services/imageViewer.js) - for boards whose pictures get small on a
  // phone. Only where the picture isn't itself a button.
  zoomable: { type: Boolean, default: false }
})

const ready = ref(false)

// A reused <img> element (e.g. a crest that swaps to a new URL on an
// already-mounted board) needs to re-hide until the new image is actually in.
watch(() => props.src, () => { ready.value = false })

function onError(event) {
  event.target.style.display = 'none'
}
</script>

<style scoped>
/* display:contents makes this wrapper invisible to layout and positioning -
   the <img> inside behaves exactly as if it were still a direct child of
   whatever this replaced. Several call sites (grid tiles) absolutely
   position the image relative to their own tile; a wrapper with any box of
   its own would break that. */
.game-image {
  display: contents;
}
.game-image img {
  opacity: 0;
  transition: opacity 0.2s ease;
}
.game-image.is-ready img {
  opacity: 1;
}
.game-image img.is-zoomable {
  cursor: zoom-in;
}
</style>
