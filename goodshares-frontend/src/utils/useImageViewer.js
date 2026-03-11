let activeOverlay = null
let removeKeydownListener = null

export function openImageViewer(images, startIndex = 0) {
  const imageList = Array.isArray(images) ? images.filter(Boolean) : []
  if (!imageList.length) return

  closeActiveViewer()

  let currentIndex = Math.min(Math.max(startIndex, 0), imageList.length - 1)
  let scale = 1
  let translateX = 0
  let translateY = 0
  let isDragging = false
  let dragStartX = 0
  let dragStartY = 0
  let lastTranslateX = 0
  let lastTranslateY = 0

  const overlay = document.createElement('div')
  overlay.style.cssText = `
    position: fixed; inset: 0; z-index: 9999;
    background: rgba(0,0,0,0.82);
    display: flex; align-items: center; justify-content: center;
    cursor: grab; animation: fadeIn 0.2s ease; overflow: hidden;
  `

  const img = document.createElement('img')
  img.draggable = false
  img.style.cssText = `
    max-width: 90vw; max-height: 88vh; border-radius: 10px;
    box-shadow: 0 16px 48px rgba(0,0,0,0.5); object-fit: contain;
    transition: transform 0.15s ease, opacity 0.2s ease;
    user-select: none; -webkit-user-drag: none;
  `

  const bottomBar = document.createElement('div')
  bottomBar.style.cssText = `
    position: absolute; bottom: 20px; left: 50%; transform: translateX(-50%);
    display: flex; align-items: center; gap: 16px;
    padding: 6px 18px; border-radius: 24px;
    background: rgba(0,0,0,0.55); color: #fff; font-size: 13px;
    pointer-events: none; user-select: none;
  `

  const counterEl = document.createElement('span')
  const scaleEl = document.createElement('span')
  scaleEl.style.opacity = '0.7'
  bottomBar.appendChild(counterEl)
  bottomBar.appendChild(scaleEl)

  const navBtnCss = `
    position: absolute; top: 50%; transform: translateY(-50%);
    width: 44px; height: 44px; border-radius: 50%;
    border: none; background: rgba(255,255,255,0.15);
    color: #fff; font-size: 22px; cursor: pointer;
    display: flex; align-items: center; justify-content: center;
    backdrop-filter: blur(8px); transition: background 0.2s;
  `

  const prevBtn = document.createElement('button')
  prevBtn.innerHTML = '&#8249;'
  prevBtn.style.cssText = `${navBtnCss} left: 16px;`

  const nextBtn = document.createElement('button')
  nextBtn.innerHTML = '&#8250;'
  nextBtn.style.cssText = `${navBtnCss} right: 16px;`

  const closeBtn = document.createElement('button')
  closeBtn.innerHTML = '&times;'
  closeBtn.style.cssText = `
    position: absolute; top: 16px; right: 16px;
    width: 36px; height: 36px; border-radius: 50%;
    border: none; background: rgba(255,255,255,0.15);
    color: #fff; font-size: 20px; cursor: pointer;
    display: flex; align-items: center; justify-content: center;
    backdrop-filter: blur(8px); transition: background 0.2s;
  `

  overlay.appendChild(img)
  overlay.appendChild(bottomBar)
  overlay.appendChild(closeBtn)

  if (imageList.length > 1) {
    overlay.appendChild(prevBtn)
    overlay.appendChild(nextBtn)
  }

  function updateInfo() {
    counterEl.textContent = imageList.length > 1 ? `${currentIndex + 1} / ${imageList.length}` : ''
    scaleEl.textContent = scale !== 1 ? `${Math.round(scale * 100)}%` : ''
  }

  function applyTransform(smooth = true) {
    img.style.transition = smooth ? 'transform 0.15s ease, opacity 0.2s ease' : 'none'
    img.style.transform = `translate(${translateX}px, ${translateY}px) scale(${scale})`
    updateInfo()
  }

  function resetTransform() {
    scale = 1
    translateX = 0
    translateY = 0
    applyTransform(true)
  }

  function showImage(index) {
    currentIndex = (index + imageList.length) % imageList.length
    scale = 1
    translateX = 0
    translateY = 0
    img.style.opacity = '0'
    img.src = imageList[currentIndex]
    requestAnimationFrame(() => {
      img.style.opacity = '1'
      applyTransform(true)
    })
  }

  function closeOverlay() {
    overlay.style.opacity = '0'
    overlay.style.transition = 'opacity 0.2s ease'
    if (removeKeydownListener) {
      removeKeydownListener()
      removeKeydownListener = null
    }
    setTimeout(() => {
      overlay.remove()
      if (activeOverlay === overlay) {
        activeOverlay = null
      }
    }, 200)
  }

  const onKeyDown = event => {
    if (event.key === 'Escape') closeOverlay()
    if (event.key === 'ArrowLeft' && imageList.length > 1) showImage(currentIndex - 1)
    if (event.key === 'ArrowRight' && imageList.length > 1) showImage(currentIndex + 1)
  }

  removeKeydownListener = () => document.removeEventListener('keydown', onKeyDown)
  document.addEventListener('keydown', onKeyDown)

  prevBtn.addEventListener('click', event => {
    event.stopPropagation()
    showImage(currentIndex - 1)
  })
  nextBtn.addEventListener('click', event => {
    event.stopPropagation()
    showImage(currentIndex + 1)
  })
  closeBtn.addEventListener('click', event => {
    event.stopPropagation()
    closeOverlay()
  })

  ;[prevBtn, nextBtn, closeBtn].forEach(button => {
    button.addEventListener('mouseenter', () => {
      button.style.background = 'rgba(255,255,255,0.3)'
    })
    button.addEventListener('mouseleave', () => {
      button.style.background = 'rgba(255,255,255,0.15)'
    })
  })

  overlay.addEventListener(
    'wheel',
    event => {
      event.preventDefault()
      const delta = event.deltaY > 0 ? 0.9 : 1.1
      const newScale = Math.min(5, Math.max(0.5, scale * delta))
      const ratio = newScale / scale
      const cx = window.innerWidth / 2
      const cy = window.innerHeight / 2
      translateX = event.clientX - (event.clientX - cx - translateX) * ratio - cx
      translateY = event.clientY - (event.clientY - cy - translateY) * ratio - cy
      scale = newScale
      applyTransform(true)
    },
    { passive: false }
  )

  overlay.addEventListener('mousedown', event => {
    if (event.button !== 0 || event.target === prevBtn || event.target === nextBtn || event.target === closeBtn) {
      return
    }
    isDragging = true
    dragStartX = event.clientX
    dragStartY = event.clientY
    lastTranslateX = translateX
    lastTranslateY = translateY
    overlay.style.cursor = 'grabbing'
    event.preventDefault()
  })

  overlay.addEventListener('mousemove', event => {
    if (!isDragging) return
    translateX = lastTranslateX + (event.clientX - dragStartX)
    translateY = lastTranslateY + (event.clientY - dragStartY)
    applyTransform(false)
  })

  overlay.addEventListener('mouseup', event => {
    if (!isDragging) return
    isDragging = false
    overlay.style.cursor = 'grab'
    const moveDistance = Math.abs(event.clientX - dragStartX) + Math.abs(event.clientY - dragStartY)
    if (moveDistance < 5 && Math.abs(scale - 1) < 0.01 && translateX === 0 && translateY === 0) {
      closeOverlay()
    }
  })

  overlay.addEventListener('mouseleave', () => {
    if (!isDragging) return
    isDragging = false
    overlay.style.cursor = 'grab'
  })

  overlay.addEventListener('dblclick', event => {
    event.preventDefault()
    resetTransform()
  })

  showImage(currentIndex)
  document.body.appendChild(overlay)
  activeOverlay = overlay
}

function closeActiveViewer() {
  if (!activeOverlay) return
  activeOverlay.remove()
  activeOverlay = null
  if (removeKeydownListener) {
    removeKeydownListener()
    removeKeydownListener = null
  }
}
