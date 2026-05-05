import { defineStore } from 'pinia'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client/dist/sockjs'
import { api, wsBaseUrl } from '../api'
import type { Priority, TaskEvent, TaskItem, TaskStatus } from '../types'

const now = () => new Date().toISOString()

const demoTasks = (projectId: string): TaskItem[] => [
  {
    id: 'task-1',
    projectId,
    title: 'Design auth flow',
    description: 'JWT login, refresh rotation and protected gateway routes.',
    status: 'DONE',
    priority: 'HIGH',
    labels: ['backend', 'security'],
    createdAt: now(),
    updatedAt: now(),
    comments: []
  },
  {
    id: 'task-2',
    projectId,
    title: 'Build Kanban board',
    description: 'Drag cards between todo, doing and done with filters.',
    status: 'DOING',
    priority: 'URGENT',
    labels: ['frontend', 'ux'],
    createdAt: now(),
    updatedAt: now(),
    comments: []
  },
  {
    id: 'task-3',
    projectId,
    title: 'Add realtime comments',
    description: 'Broadcast task comments to project subscribers.',
    status: 'TODO',
    priority: 'MEDIUM',
    labels: ['websocket'],
    createdAt: now(),
    updatedAt: now(),
    comments: [
      {
        id: 'comment-1',
        authorId: '00000000-0000-0000-0000-000000000001',
        authorName: 'Admin User',
        body: 'Socket channel ready for project updates.',
        createdAt: now()
      }
    ]
  }
]

export const useTaskStore = defineStore('tasks', {
  state: () => ({
    tasks: [] as TaskItem[],
    filter: '',
    priority: 'ALL' as Priority | 'ALL',
    label: 'ALL',
    selectedTask: null as TaskItem | null,
    socket: null as Client | null
  }),
  getters: {
    labels: state => Array.from(new Set(state.tasks.flatMap(task => task.labels))).sort(),
    filteredTasks: state => state.tasks.filter(task => {
      const matchesText = `${task.title} ${task.description}`.toLowerCase().includes(state.filter.toLowerCase())
      const matchesPriority = state.priority === 'ALL' || task.priority === state.priority
      const matchesLabel = state.label === 'ALL' || task.labels.includes(state.label)
      return matchesText && matchesPriority && matchesLabel
    }),
    byStatus(): Record<TaskStatus, TaskItem[]> {
      return {
        TODO: this.filteredTasks.filter(task => task.status === 'TODO'),
        DOING: this.filteredTasks.filter(task => task.status === 'DOING'),
        DONE: this.filteredTasks.filter(task => task.status === 'DONE')
      }
    }
  },
  actions: {
    async load(projectId: string) {
      try {
        const response = await api<TaskItem[]>(`/api/tasks?projectId=${projectId}`)
        this.tasks = response.length ? response : demoTasks(projectId)
      } catch {
        this.tasks = demoTasks(projectId)
      }
      this.connect(projectId)
    },
    async move(task: TaskItem, status: TaskStatus) {
      const previous = task.status
      task.status = status
      try {
        const updated = await api<TaskItem>(`/api/tasks/${task.id}/status`, {
          method: 'PATCH',
          body: JSON.stringify({ status })
        })
        this.upsert(updated)
      } catch {
        task.status = status || previous
      }
    },
    async comment(task: TaskItem, body: string, authorId: string, authorName: string) {
      const comment = {
        id: crypto.randomUUID(),
        authorId,
        authorName,
        body,
        createdAt: now()
      }
      task.comments.push(comment)
      try {
        const updated = await api<TaskItem>(`/api/tasks/${task.id}/comments`, {
          method: 'POST',
          body: JSON.stringify({ authorId, authorName, body })
        })
        this.upsert(updated)
      } catch {
        this.upsert(task)
      }
    },
    connect(projectId: string) {
      this.socket?.deactivate()
      const client = new Client({
        webSocketFactory: () => new SockJS(`${wsBaseUrl}/api/ws`),
        reconnectDelay: 5000,
        onConnect: () => {
          client.subscribe(`/topic/projects/${projectId}`, message => {
            const event = JSON.parse(message.body) as TaskEvent
            this.upsert(event.task)
          })
        }
      })
      client.activate()
      this.socket = client
    },
    upsert(task: TaskItem) {
      const index = this.tasks.findIndex(item => item.id === task.id)
      if (index >= 0) {
        this.tasks[index] = task
      } else {
        this.tasks.unshift(task)
      }
      if (this.selectedTask?.id === task.id) {
        this.selectedTask = task
      }
    }
  }
})
