export type Role = 'ADMIN' | 'USER'
export type ProjectRole = 'OWNER' | 'MAINTAINER' | 'MEMBER' | 'VIEWER'
export type TaskStatus = 'TODO' | 'DOING' | 'DONE'
export type Priority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'

export interface User {
  id: string
  name: string
  email: string
  roles: Role[]
}

export interface ProjectMember {
  id: string
  userId: string
  displayName: string
  email: string
  role: ProjectRole
}

export interface Project {
  id: string
  name: string
  description: string
  keyCode: string
  createdAt: string
  members: ProjectMember[]
}

export interface TaskComment {
  id: string
  authorId: string
  authorName: string
  body: string
  createdAt: string
}

export interface TaskItem {
  id: string
  projectId: string
  title: string
  description: string
  status: TaskStatus
  priority: Priority
  labels: string[]
  assigneeId?: string
  createdAt: string
  updatedAt: string
  comments: TaskComment[]
}

export interface TaskEvent {
  type: string
  projectId: string
  task: TaskItem
}

