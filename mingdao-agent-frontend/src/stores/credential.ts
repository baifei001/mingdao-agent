import { defineStore } from 'pinia'
import { ref } from 'vue'
import {
  getCredentials,
  createCredential,
  updateCredential,
  deleteCredential,
  type Credential
} from '@/api/credential'

export const useCredentialStore = defineStore('credential', () => {
  const credentials = ref<Credential[]>([])
  const loading = ref(false)

  async function loadCredentials() {
    loading.value = true
    try {
      const res = await getCredentials()
      credentials.value = res.data
    } finally {
      loading.value = false
    }
  }

  async function add(credential: Partial<Credential>) {
    await createCredential(credential)
    await loadCredentials()
  }

  async function update(id: string, credential: Partial<Credential>) {
    await updateCredential(id, credential)
    await loadCredentials()
  }

  async function remove(id: string) {
    await deleteCredential(id)
    await loadCredentials()
  }

  return { credentials, loading, loadCredentials, add, update, remove }
})
