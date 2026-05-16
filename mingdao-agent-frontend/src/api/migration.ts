import request from './request'

export interface MigrationRequest {
  sourceAppId: string
  sourceCredentialId: string
  targetAppId: string
  targetCredentialId: string
  targetAppName?: string
  createNewApp?: boolean
  selectedWorksheets?: string[] // 选中的工作表ID列表
}

export interface TablePlan {
  worksheetId: string
  worksheetName: string
  fieldCount: number
  selected: boolean
  fields: FieldPlan[]
}

export interface FieldPlan {
  fieldId: string
  fieldName: string
  fieldType: number
  typeName: string
  required: boolean
  isPrivate: boolean
  selected: boolean
  note?: string
}

export interface MigrationPlan {
  sourceAppId: string
  sourceAppName: string
  tables: TablePlan[]
  totalFields: number
  referencedWorksheets?: ReferencedWorksheet[]
}

export interface ReferencedWorksheet {
  worksheetId: string
  worksheetName: string
  referencedBy: string[]
  reason: string
}

export interface FieldMapping {
  sourceFieldId: string
  sourceFieldName: string
  sourceFieldType: number
  targetFieldName: string
  targetFieldType: number
  skipped: boolean
  targetFieldId?: string
}

export interface TableMapping {
  sourceWorksheetId: string
  sourceWorksheetName: string
  targetWorksheetName: string
  selected: boolean
  fieldMappings: FieldMapping[]
  hasConflicts: boolean
}

export interface MigrationStatus {
  taskId: number
  status: string
  progress: number
  totalTables: number
  completedTables: number
  errorMessage?: string
  createdAt: string
}

export interface MigrationHistory {
  taskId: number
  sourceAppName: string
  targetAppName: string
  mode: string
  status: string
  totalTables: number
  completedTables: number
  createdAt: string
}

export function analyzeSource(data: MigrationRequest) {
  return request.post<any, { code: number; data: MigrationPlan }>('/migration/analyze', data)
}

export function getFieldMapping(data: MigrationRequest) {
  return request.post<any, { code: number; data: TableMapping[] }>('/migration/field-mapping', data)
}

export function executeMigration(data: any) {
  return request.post<any, { code: number; data: MigrationStatus }>('/migration/execute', data)
}

export function getMigrationStatus(taskId: number) {
  return request.get<any, { code: number; data: MigrationStatus }>(`/migration/${taskId}/status`)
}

export function cancelMigration(taskId: number) {
  return request.post(`/migration/${taskId}/cancel`)
}

export function getMigrationHistory() {
  return request.get<any, { code: number; data: MigrationHistory[] }>('/migration/history')
}

export function getMigrationHistoryDetail(taskId: number) {
  return request.get<any, { code: number; data: MigrationHistory }>(`/migration/history/${taskId}`)
}

export function getMigrationLogs(taskId: number) {
  return request.get<any, { code: number; data: any[] }>(`/migration/history/${taskId}/logs`)
}

export function getAppInfo(credentialId: string) {
  return request.get<any, { code: number; data: { appId: string; name: string; description: string } }>('/migration/app-info', { params: { credentialId } })
}

export function getWorksheets(credentialId: string) {
  return request.get<any, { code: number; data: Array<{ worksheetId: string; name: string }> }>('/migration/worksheets', { params: { credentialId } })
}

export function deleteWorksheet(worksheetId: string, credentialId: string) {
  return request.delete(`/migration/worksheets/${worksheetId}`, { params: { credentialId } })
}
