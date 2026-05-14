import request from './request'

export interface PluginInfo {
  pluginId: string
  name: string
  version: string
  description: string
  author: string
  status: string
  toolCount: number
}

export function getPlugins() {
  return request.get<any, { code: number; data: PluginInfo[] }>('/plugins')
}

export function togglePlugin(pluginId: string) {
  return request.put(`/plugins/${pluginId}/toggle`)
}

export function getPluginConfig(pluginId: string) {
  return request.get(`/plugins/${pluginId}/config`)
}

export function savePluginConfig(pluginId: string, config: string) {
  return request.put(`/plugins/${pluginId}/config`, config)
}
