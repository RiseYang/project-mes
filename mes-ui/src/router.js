import Vue from 'vue'
import VueRouter from 'vue-router'
import Dashboard from './views/Dashboard.vue'
import Products from './views/Products.vue'
import Size from './views/Size.vue'
import Tech from './views/Tech.vue'
import Bom from './views/Bom.vue'
import Orders from './views/Orders.vue'
import Production from './views/Production.vue'
import Scan from './views/Scan.vue'
import Trace from './views/Trace.vue'
import Warehouse from './views/Warehouse.vue'
import Qc from './views/Qc.vue'
import Master from './views/Master.vue'
import Wage from './views/Wage.vue'
import Flow from './views/Flow.vue'

Vue.use(VueRouter)

export default new VueRouter({
  routes: [
    { path: '/', component: Dashboard, meta: { title: '车间总览' } },
    { path: '/products', component: Products, meta: { title: '产品' } },
    { path: '/size', component: Size, meta: { title: '尺码' } },
    { path: '/tech', component: Tech, meta: { title: '技术资料包' } },
    { path: '/bom', component: Bom, meta: { title: 'BOM' } },
    { path: '/orders', component: Orders, meta: { title: '客人订单' } },
    { path: '/flow', component: Flow, meta: { title: '流程控制' } },
    { path: '/production', component: Production, meta: { title: '生产单' } },
    { path: '/scan', component: Scan, meta: { title: '扫码工位' } },
    { path: '/trace', component: Trace, meta: { title: '流水号追溯' } },
    { path: '/warehouse', component: Warehouse, meta: { title: '仓库' } },
    { path: '/qc', component: Qc, meta: { title: '质检返工' } },
    { path: '/master', component: Master, meta: { title: '基础资料' } },
    { path: '/wage', component: Wage, meta: { title: '工序与计件' } }
  ]
})
