<template>
  <div class="shell">
    <aside class="rail">
      <div class="brand">
        <small>CHUANGHUI</small>
        <strong>创慧服饰</strong>
      </div>
      <nav class="nav">
        <div class="group">现场</div>
        <router-link to="/">总览</router-link>
        <router-link to="/scan">扫码工位</router-link>
        <router-link to="/trace">流水号追溯</router-link>
        <div class="group">大货</div>
        <router-link to="/products">产品</router-link>
        <router-link to="/size">尺码</router-link>
        <router-link to="/tech">技术资料包</router-link>
        <router-link to="/bom">BOM</router-link>
        <router-link to="/orders">客人订单</router-link>
        <router-link to="/flow">流程控制</router-link>
        <router-link to="/production">生产单</router-link>
        <div class="group">仓与检</div>
        <router-link to="/warehouse">仓库</router-link>
        <router-link to="/qc">质检返工</router-link>
        <router-link to="/wage">工序与计件</router-link>
        <router-link to="/master">基础资料</router-link>
      </nav>
    </aside>
    <section class="main">
      <header class="top">
        <h1>{{ $route.meta.title }}</h1>
        <el-select v-model="empId" placeholder="当前员工" filterable style="width: 220px" @change="keep">
          <el-option v-for="emp in employees" :key="emp.id" :label="emp.empCode + ' ' + emp.empName" :value="emp.id" />
        </el-select>
      </header>
      <div class="page">
        <router-view />
      </div>
    </section>
  </div>
</template>

<script>
import http from './api'
export default {
  data() {
    return { employees: [], empId: null }
  },
  async created() {
    const page = await http.get('/master/employees', { params: { page: 1, size: 200 } })
    this.employees = page.records || []
    const saved = localStorage.getItem('mes-emp')
    if (saved) this.empId = JSON.parse(saved).id
  },
  methods: {
    keep(id) {
      const emp = this.employees.find(item => item.id === id)
      if (emp) localStorage.setItem('mes-emp', JSON.stringify(emp))
    }
  }
}
</script>
