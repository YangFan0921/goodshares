<template>
  <div
    ref="previewRef"
    class="rich-html-preview"
    :style="{ maxHeight: `${maxHeight}px` }"
    @click.stop="handlePreviewClick"
  >
    <div v-if="hasContent" class="rich-html-body" v-html="sanitizedHtml"></div>
    <span v-else class="rich-html-empty">{{ emptyText }}</span>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { openImageViewer } from '../../utils/useImageViewer'

const props = defineProps({
  html: {
    type: String,
    default: ''
  },
  maxHeight: {
    type: Number,
    default: 180
  },
  emptyText: {
    type: String,
    default: '-'
  }
})

const previewRef = ref(null)

const sanitizedHtml = computed(() => sanitizePreviewHtml(props.html))
const hasContent = computed(() => !!sanitizedHtml.value.trim())

function handlePreviewClick(event) {
  const target = event.target
  if (!(target instanceof HTMLImageElement) || !target.src) return

  const container = previewRef.value
  if (!container) return

  const images = Array.from(container.querySelectorAll('img'))
    .map(img => img.getAttribute('src') || '')
    .filter(Boolean)

  const currentIndex = images.findIndex(src => src === target.currentSrc || src === target.src)
  openImageViewer(images, currentIndex >= 0 ? currentIndex : 0)
}

function sanitizePreviewHtml(html) {
  if (!html || !html.trim()) return ''

  const parser = new DOMParser()
  const doc = parser.parseFromString(html, 'text/html')
  const allowedTags = new Set([
    'P',
    'BR',
    'STRONG',
    'B',
    'EM',
    'I',
    'U',
    'S',
    'UL',
    'OL',
    'LI',
    'BLOCKQUOTE',
    'PRE',
    'CODE',
    'SPAN',
    'DIV',
    'IMG',
    'A'
  ])
  const blockedTags = new Set(['SCRIPT', 'IFRAME', 'OBJECT', 'EMBED', 'STYLE', 'LINK', 'META'])

  traverse(doc.body)
  return doc.body.innerHTML

  function traverse(root) {
    const children = Array.from(root.childNodes)
    children.forEach(node => {
      if (node.nodeType !== Node.ELEMENT_NODE) return

      const element = node
      const tagName = element.tagName.toUpperCase()

      if (blockedTags.has(tagName)) {
        element.remove()
        return
      }

      if (!allowedTags.has(tagName)) {
        traverse(element)
        unwrapElement(element)
        return
      }

      sanitizeAttributes(element, tagName)
      traverse(element)
    })
  }

  function sanitizeAttributes(element, tagName) {
    Array.from(element.attributes).forEach(attribute => {
      const name = attribute.name.toLowerCase()

      if (name.startsWith('on')) {
        element.removeAttribute(attribute.name)
        return
      }

      if (tagName === 'IMG') {
        if (!['src', 'alt'].includes(name)) {
          element.removeAttribute(attribute.name)
        }
        return
      }

      if (tagName === 'A') {
        if (name === 'href') {
          element.setAttribute('target', '_blank')
          element.setAttribute('rel', 'noopener noreferrer')
          return
        }
        if (!['target', 'rel'].includes(name)) {
          element.removeAttribute(attribute.name)
        }
        return
      }

      if (name !== 'class') {
        element.removeAttribute(attribute.name)
      }
    })
  }

  function unwrapElement(element) {
    const parent = element.parentNode
    if (!parent) return
    while (element.firstChild) {
      parent.insertBefore(element.firstChild, element)
    }
    parent.removeChild(element)
  }
}
</script>

<style scoped>
.rich-html-preview {
  overflow: auto;
  line-height: 1.7;
  word-break: break-word;
  padding-right: 4px;
}

.rich-html-empty {
  color: #9d8d7a;
}

.rich-html-body {
  color: #4a3b30;
  font-size: 14px;
}

.rich-html-body :deep(p),
.rich-html-body :deep(div),
.rich-html-body :deep(blockquote),
.rich-html-body :deep(pre),
.rich-html-body :deep(ul),
.rich-html-body :deep(ol) {
  margin: 0 0 8px;
}

.rich-html-body :deep(ul),
.rich-html-body :deep(ol) {
  padding-left: 18px;
}

.rich-html-body :deep(blockquote) {
  padding-left: 12px;
  border-left: 3px solid rgba(198, 123, 52, 0.22);
  color: #7e6854;
}

.rich-html-body :deep(pre) {
  padding: 10px 12px;
  border-radius: 10px;
  background: #f7f2ea;
  overflow: auto;
  font-size: 12px;
}

.rich-html-body :deep(code) {
  font-family: Consolas, Monaco, monospace;
}

.rich-html-body :deep(img) {
  width: 72px;
  height: 72px;
  object-fit: cover;
  border-radius: 8px;
  margin: 4px 8px 4px 0;
  cursor: zoom-in;
  display: inline-block;
  vertical-align: top;
  box-shadow: 0 4px 12px rgba(57, 40, 26, 0.12);
}

.rich-html-body :deep(a) {
  color: #b66423;
}
</style>
