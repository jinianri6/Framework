import { createApp } from 'vue'
import { createPinia } from 'pinia'
import 'normalize.css'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

import App from './App.vue'
import router from './router'
import { setupPermissionGuard } from './router/permission'
import './styles/index.scss'

const app = createApp(App)

// Element Plus
app.use(ElementPlus)
// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// Pinia
app.use(createPinia())

// Router
setupPermissionGuard(router)
app.use(router)

app.mount('#app')
