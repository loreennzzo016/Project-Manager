import { defineStore } from 'pinia'
import { api } from '../api'
import type { Project } from '../types'

const demoProjectId = '11111111-1111-1111-1111-111111111111'

const demoProjects: Project[] = [
  {
    id: demoProjectId,
    name: 'Project Manager Pro',
    description: 'Launch the microservices Kanban workspace.',
    keyCode: 'PMP',
    createdAt: new Date().toISOString(),
    members: [
      {
        id: 'member-1',
        userId: '00000000-0000-0000-0000-000000000001',
        displayName: 'Admin User',
        email: 'admin@projectmanager.dev',
        role: 'OWNER'
      }
    ]
  }
]

export const useProjectStore = defineStore('projects', {
  state: () => ({
    projects: [] as Project[],
    selectedProjectId: demoProjectId,
    loading: false
  }),
  getters: {
    selectedProject: state => state.projects.find(project => project.id === state.selectedProjectId) ?? state.projects[0]
  },
  actions: {
    async loadProjects() {
      this.loading = true
      try {
        this.projects = await api<Project[]>('/api/projects')
      } catch {
        this.projects = demoProjects
      } finally {
        this.selectedProjectId = this.projects[0]?.id ?? demoProjectId
        this.loading = false
      }
    }
  }
})

