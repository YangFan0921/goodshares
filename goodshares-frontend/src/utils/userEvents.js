const USER_STATS_EVENT = 'goodshares:user-stats-changed'

export function emitUserStatsChanged() {
  window.dispatchEvent(new Event(USER_STATS_EVENT))
}

export function onUserStatsChanged(handler) {
  window.addEventListener(USER_STATS_EVENT, handler)
  return () => window.removeEventListener(USER_STATS_EVENT, handler)
}
