import request from './request'

export interface MigrationRequest {
  sourceAppId: string
  sourceCredentialId: string
  targetAppId: string
  targetCredentialId: string
  targetAppName?: string
  createNewApp?: boolean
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

export function analyzeSource(request: MigrationRequest) {
  return request.post<any, { code: number; data: MigrationPlan }>('/migration/analyze', request)
}

export function getFieldMapping(request: MigrationRequest) {
  return request.post<any, { code: number; data: TableMapping[] }>('/migration/field-mapping', request)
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
