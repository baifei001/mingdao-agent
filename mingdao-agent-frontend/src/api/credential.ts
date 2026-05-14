import request from './request'

export interface Credential {
  id: string
  name: string
  type: string
  properties: string
  createdAt?: string
  updatedAt?: string
}

export function getCredentials() {
  return request.get<any, { code: number; data: Credential[] }>('/credentials')
}

export function getCredential(id: string) {
  return request.get<any, { code: number; data: Credential }>(`/credentials/${id}`)
}

export function createCredential(credential: Partial<Credential>) {
  return request.post<any, { code: number; data: Credential }>('/credentials', credential)
}

export function updateCredential(id: string, credential: Partial<Credential>) {
  return request.put<any, { code: number; data: Credential }>(`/credentials/${id}`, credential)
}

export function deleteCredential(id: string) {
  return request.delete(`/credentials/${id}`)
}
