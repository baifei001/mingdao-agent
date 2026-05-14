import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getPlugins, togglePlugin, type PluginInfo } from '@/api/plugin'

export const usePluginStore = defineStore('plugin', () => {
  const plugins = ref<PluginInfo[]>([])
  const loading = ref(false)

  async function loadPlugins() {
    loading.value = true
    try {
      const res = await getPlugins()
      plugins.value = res.data
    } finally {
      loading.value = false
    }
  }

  async function toggle(pluginId: string) {
    await togglePlugin(pluginId)
    await loadPlugins()
  }

  const enabledPlugins = computed(() => plugins.value.filter(p => p.status === 'ENABLED'))

  return { plugins, loading, enabledPlugins, loadPlugins, toggle }
})
