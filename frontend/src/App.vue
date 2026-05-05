<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { LayoutDashboard, LogOut, Moon, Plus, Search, Sun, Users } from 'lucide-vue-next'
import { useAuthStore } from './stores/auth'
import { useProjectStore } from './stores/projects'
import { useTaskStore } from './stores/tasks'
import type { TaskItem, TaskStatus } from './types'

const auth = useAuthStore()
const projects = useProjectStore()
const tasks = useTaskStore()
const dark = ref(localStorage.getItem('theme') === 'dark')
const email = ref('admin@projectmanager.dev')
const password = ref('admin123')
const comment = ref('')

const columns: Array<{ status: TaskStatus; title: string }> = [
  { status: 'TODO', title: 'To do' },
  { status: 'DOING', title: 'Doing' },
  { status: 'DONE', title: 'Done' }
]

const priorityClass = computed(() => ({
  LOW: 'bg-emerald-100 text-emerald-700 dark:bg-emerald-500/15 dark:text-emerald-300',
  MEDIUM: 'bg-sky-100 text-sky-700 dark:bg-sky-500/15 dark:text-sky-300',
  HIGH: 'bg-amber-100 text-amber-700 dark:bg-amber-500/15 dark:text-amber-300',
  URGENT: 'bg-rose-100 text-rose-700 dark:bg-rose-500/15 dark:text-rose-300'
}))

watch(dark, value => {
  document.documentElement.classList.toggle('dark', value)
  localStorage.setItem('theme', value ? 'dark' : 'light')
}, { immediate: true })

watch(() => projects.selectedProjectId, projectId => {
  if (projectId) tasks.load(projectId)
})

onMounted(async () => {
  if (auth.user) {
    await projects.loadProjects()
  }
})

async function login() {
  await auth.login(email.value, password.value)
  await projects.loadProjects()
}

function onDragStart(event: DragEvent, task: TaskItem) {
  event.dataTransfer?.setData('text/plain', task.id)
}

function onDrop(event: DragEvent, status: TaskStatus) {
  const id = event.dataTransfer?.getData('text/plain')
  const task = tasks.tasks.find(item => item.id === id)
  if (task) tasks.move(task, status)
}

function openTask(task: TaskItem) {
  tasks.selectedTask = task
  comment.value = ''
}

async function addComment() {
  if (!tasks.selectedTask || !auth.user || !comment.value.trim()) return
  await tasks.comment(tasks.selectedTask, comment.value.trim(), auth.user.id, auth.user.name)
  comment.value = ''
}
</script>

<template>
  <main class="min-h-screen bg-[#f6f7f9] text-slate-950 transition dark:bg-slate-950 dark:text-slate-100">
    <section v-if="!auth.user" class="grid min-h-screen grid-cols-1 lg:grid-cols-[1fr_420px]">
      <div class="flex items-center bg-[url('https://images.unsplash.com/photo-1552664730-d307ca884978?q=80&w=1600&auto=format&fit=crop')] bg-cover bg-center">
        <div class="min-h-screen w-full bg-slate-950/55 px-8 py-10 text-white sm:px-12 lg:px-16">
          <div class="flex items-center gap-3 text-sm font-semibold uppercase tracking-widest text-teal-200">
            <LayoutDashboard class="h-5 w-5" />
            Project Manager Pro
          </div>
          <div class="mt-[42vh] max-w-3xl">
            <h1 class="text-5xl font-semibold leading-tight sm:text-6xl">Project Manager Pro</h1>
            <p class="mt-5 max-w-2xl text-lg leading-8 text-slate-100">
              A full-stack workspace with JWT auth, microservices, PostgreSQL, WebSockets and a focused Kanban interface.
            </p>
          </div>
        </div>
      </div>

      <form class="flex flex-col justify-center px-7 py-10 sm:px-10" @submit.prevent="login">
        <div class="mb-8 flex items-center justify-between">
          <div>
            <p class="text-sm font-medium text-teal-600 dark:text-teal-300">Secure workspace</p>
            <h2 class="mt-1 text-3xl font-semibold">Sign in</h2>
          </div>
          <button type="button" class="rounded-md border border-slate-200 p-2 dark:border-slate-700" @click="dark = !dark" aria-label="Toggle theme">
            <Sun v-if="dark" class="h-5 w-5" />
            <Moon v-else class="h-5 w-5" />
          </button>
        </div>
        <label class="text-sm font-medium">Email</label>
        <input v-model="email" class="mt-2 rounded-md border border-slate-200 bg-white px-3 py-3 outline-none focus:border-teal-500 dark:border-slate-700 dark:bg-slate-900" />
        <label class="mt-5 text-sm font-medium">Password</label>
        <input v-model="password" type="password" class="mt-2 rounded-md border border-slate-200 bg-white px-3 py-3 outline-none focus:border-teal-500 dark:border-slate-700 dark:bg-slate-900" />
        <button class="mt-7 rounded-md bg-slate-950 px-4 py-3 font-semibold text-white hover:bg-teal-700 dark:bg-teal-500 dark:text-slate-950">
          {{ auth.loading ? 'Signing in...' : 'Enter workspace' }}
        </button>
        <p v-if="auth.offlineDemo" class="mt-4 text-sm text-amber-700 dark:text-amber-300">API unavailable, running the interactive demo locally.</p>
      </form>
    </section>

    <section v-else class="grid min-h-screen grid-cols-1 lg:grid-cols-[260px_1fr]">
      <aside class="border-b border-slate-200 bg-white px-5 py-5 dark:border-slate-800 dark:bg-slate-900 lg:border-b-0 lg:border-r">
        <div class="flex items-center justify-between">
          <div class="flex items-center gap-3">
            <div class="grid h-10 w-10 place-items-center rounded-md bg-teal-500 text-slate-950">
              <LayoutDashboard class="h-5 w-5" />
            </div>
            <div>
              <p class="text-sm font-semibold">Project Manager</p>
              <p class="text-xs text-slate-500">Microservices board</p>
            </div>
          </div>
          <button class="rounded-md border border-slate-200 p-2 dark:border-slate-700" @click="dark = !dark" aria-label="Toggle theme">
            <Sun v-if="dark" class="h-4 w-4" />
            <Moon v-else class="h-4 w-4" />
          </button>
        </div>

        <div class="mt-8">
          <p class="mb-3 text-xs font-semibold uppercase text-slate-500">Projects</p>
          <button
            v-for="project in projects.projects"
            :key="project.id"
            class="mb-2 flex w-full items-center gap-3 rounded-md px-3 py-3 text-left text-sm hover:bg-slate-100 dark:hover:bg-slate-800"
            :class="project.id === projects.selectedProjectId ? 'bg-slate-100 dark:bg-slate-800' : ''"
            @click="projects.selectedProjectId = project.id"
          >
            <span class="grid h-8 w-8 place-items-center rounded-md bg-cyan-100 font-semibold text-cyan-800 dark:bg-cyan-500/20 dark:text-cyan-200">{{ project.keyCode }}</span>
            <span class="min-w-0 truncate">{{ project.name }}</span>
          </button>
        </div>

        <div class="mt-8 rounded-md border border-slate-200 p-4 dark:border-slate-800">
          <div class="flex items-center gap-2 text-sm font-semibold">
            <Users class="h-4 w-4" />
            Team
          </div>
          <p v-for="member in projects.selectedProject?.members" :key="member.id" class="mt-3 text-sm text-slate-600 dark:text-slate-300">
            {{ member.displayName }} - {{ member.role }}
          </p>
        </div>

        <button class="mt-8 flex items-center gap-2 text-sm text-slate-500 hover:text-rose-600" @click="auth.logout">
          <LogOut class="h-4 w-4" />
          Sign out
        </button>
      </aside>

      <div class="min-w-0 px-4 py-5 sm:px-6 lg:px-8">
        <header class="flex flex-col gap-4 xl:flex-row xl:items-center xl:justify-between">
          <div>
            <p class="text-sm font-medium text-teal-600 dark:text-teal-300">{{ projects.selectedProject?.keyCode }}</p>
            <h1 class="text-3xl font-semibold">{{ projects.selectedProject?.name }}</h1>
            <p class="mt-1 text-sm text-slate-500">{{ projects.selectedProject?.description }}</p>
          </div>
          <div class="flex flex-col gap-3 sm:flex-row">
            <label class="flex min-w-64 items-center gap-2 rounded-md border border-slate-200 bg-white px-3 py-2 dark:border-slate-800 dark:bg-slate-900">
              <Search class="h-4 w-4 text-slate-400" />
              <input v-model="tasks.filter" class="w-full bg-transparent text-sm outline-none" placeholder="Search tasks" />
            </label>
            <select v-model="tasks.priority" class="rounded-md border border-slate-200 bg-white px-3 py-2 text-sm dark:border-slate-800 dark:bg-slate-900">
              <option value="ALL">All priorities</option>
              <option value="LOW">Low</option>
              <option value="MEDIUM">Medium</option>
              <option value="HIGH">High</option>
              <option value="URGENT">Urgent</option>
            </select>
            <select v-model="tasks.label" class="rounded-md border border-slate-200 bg-white px-3 py-2 text-sm dark:border-slate-800 dark:bg-slate-900">
              <option value="ALL">All labels</option>
              <option v-for="label in tasks.labels" :key="label" :value="label">{{ label }}</option>
            </select>
          </div>
        </header>

        <div class="mt-6 grid gap-4 xl:grid-cols-3">
          <section
            v-for="column in columns"
            :key="column.status"
            class="min-h-[560px] rounded-md border border-slate-200 bg-slate-100/70 p-3 dark:border-slate-800 dark:bg-slate-900/65"
            @dragover.prevent
            @drop="onDrop($event, column.status)"
          >
            <div class="mb-3 flex items-center justify-between px-1">
              <h2 class="text-sm font-semibold uppercase text-slate-500">{{ column.title }}</h2>
              <span class="rounded-md bg-white px-2 py-1 text-xs font-semibold dark:bg-slate-800">{{ tasks.byStatus[column.status].length }}</span>
            </div>

            <button
              v-for="task in tasks.byStatus[column.status]"
              :key="task.id"
              draggable="true"
              class="mb-3 w-full rounded-md border border-slate-200 bg-white p-4 text-left shadow-sm transition hover:-translate-y-0.5 hover:shadow-panel dark:border-slate-800 dark:bg-slate-950"
              @dragstart="onDragStart($event, task)"
              @click="openTask(task)"
            >
              <div class="flex items-start justify-between gap-3">
                <h3 class="text-sm font-semibold">{{ task.title }}</h3>
                <span class="shrink-0 rounded-md px-2 py-1 text-[11px] font-bold" :class="priorityClass[task.priority]">{{ task.priority }}</span>
              </div>
              <p class="mt-2 line-clamp-2 text-sm text-slate-500">{{ task.description }}</p>
              <div class="mt-4 flex flex-wrap gap-2">
                <span v-for="label in task.labels" :key="label" class="rounded-md bg-slate-100 px-2 py-1 text-xs text-slate-600 dark:bg-slate-800 dark:text-slate-300">{{ label }}</span>
              </div>
            </button>
          </section>
        </div>
      </div>

      <div v-if="tasks.selectedTask" class="fixed inset-0 z-20 bg-slate-950/45 p-4" @click.self="tasks.selectedTask = null">
        <section class="ml-auto flex h-full w-full max-w-xl flex-col rounded-md bg-white p-5 shadow-panel dark:bg-slate-900">
          <div class="flex items-start justify-between gap-4">
            <div>
              <p class="text-sm font-medium text-teal-600 dark:text-teal-300">{{ tasks.selectedTask.status }}</p>
              <h2 class="mt-1 text-2xl font-semibold">{{ tasks.selectedTask.title }}</h2>
            </div>
            <button class="rounded-md bg-slate-100 p-2 dark:bg-slate-800" @click="tasks.selectedTask = null" aria-label="Close task">x</button>
          </div>
          <p class="mt-4 text-sm leading-6 text-slate-600 dark:text-slate-300">{{ tasks.selectedTask.description }}</p>
          <div class="mt-5 flex flex-wrap gap-2">
            <span v-for="label in tasks.selectedTask.labels" :key="label" class="rounded-md bg-cyan-100 px-2 py-1 text-xs text-cyan-800 dark:bg-cyan-500/15 dark:text-cyan-200">{{ label }}</span>
          </div>

          <div class="mt-7 min-h-0 flex-1 overflow-auto border-t border-slate-200 pt-5 dark:border-slate-800">
            <h3 class="text-sm font-semibold">Comments</h3>
            <article v-for="item in tasks.selectedTask.comments" :key="item.id" class="mt-4 rounded-md bg-slate-100 p-3 dark:bg-slate-800">
              <p class="text-sm font-semibold">{{ item.authorName }}</p>
              <p class="mt-1 text-sm text-slate-600 dark:text-slate-300">{{ item.body }}</p>
            </article>
          </div>

          <form class="mt-4 flex gap-2" @submit.prevent="addComment">
            <input v-model="comment" class="min-w-0 flex-1 rounded-md border border-slate-200 bg-white px-3 py-2 outline-none focus:border-teal-500 dark:border-slate-700 dark:bg-slate-950" placeholder="Add a comment" />
            <button class="grid h-10 w-10 place-items-center rounded-md bg-teal-500 text-slate-950" aria-label="Add comment">
              <Plus class="h-5 w-5" />
            </button>
          </form>
        </section>
      </div>
    </section>
  </main>
</template>
