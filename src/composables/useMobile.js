import { onBeforeUnmount, onMounted, ref } from 'vue'

/**
 * 判断当前是否处于窄屏。
 * <p>
 * 用 matchMedia 而不是监听 resize：只在跨越断点时触发一次，
 * 不会在拖动窗口时高频重排表格列。
 */
export function useMobile(query = '(max-width: 768px)') {
  const isMobile = ref(false)
  let mql = null

  const update = (event) => {
    isMobile.value = event.matches
  }

  onMounted(() => {
    mql = window.matchMedia(query)
    isMobile.value = mql.matches
    mql.addEventListener('change', update)
  })

  onBeforeUnmount(() => {
    mql?.removeEventListener('change', update)
  })

  return isMobile
}
