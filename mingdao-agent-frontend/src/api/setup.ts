import request from './request'

export interface SetupStatus {
  configured: boolean
  credentialCount: number
}

export interface TestResult {
  success: boolean
  message: string
  appCount?: number
  fieldTypeCount?: number
}

export function getSetupStatus() {
  return request.get<any, { code: number; data: SetupStatus }>('/setup/status')
}

export function saveSetup(data: { name: string; baseUrl: string; appKey: string; appSecret: string }) {
  return request.post<any, { code: number; data: any }>('/setup/save', data)
}

export function testConnection(data: { baseUrl: string; appKey: string; appSecret: string }) {
  return request.post<any, { code: number; data: TestResult }>('/setup/test', data)
}
