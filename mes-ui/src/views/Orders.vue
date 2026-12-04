<template>
  <div>
    <div class="row-actions">
      <el-input v-model="keyword" placeholder="订单号 / 客户 / 产品" style="width: 240px" @keyup.enter.native="load" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="open = true">新建客人订单</el-button>
    </div>
    <el-table :data="records" size="small" @row-click="openDetail">
      <el-table-column prop="orderNo" label="客人订单" width="140" />
      <el-table-column prop="customerName" label="客户" />
      <el-table-column prop="productCode" label="产品" width="120" />
      <el-table-column prop="productName" label="产品名称" />
      <el-table-column prop="productCategory" label="类别" width="90" />
      <el-table-column prop="requestExFactory" label="希望出厂" width="120" />
      <el-table-column prop="transportMode" label="运输" width="90" />
    </el-table>
    <el-drawer :visible.sync="drawer" size="50%" :title="current && current.order ? current.order.orderNo : ''">
      <div v-if="current" style="padding: 0 16px 24px">
        <p>一张客人订单只有一个产品，可以拆成多张生产单。</p>
        <el-table :data="current.lines" size="small">
          <el-table-column prop="sizeCode" label="尺码" />
          <el-table-column prop="qty" label="数量" />
          <el-table-column prop="fabricColor" label="颜色" />
        </el-table>
        <h4>已拆生产单</h4>
        <el-table :data="current.productions" size="small">
          <el-table-column prop="productionNo" label="生产单" />
          <el-table-column prop="splitType" label="类型" />
          <el-table-column prop="status" label="状态" />
          <el-table-column prop="pieceQty" label="件数" />
        </el-table>
      </div>
    </el-drawer>
    <el-dialog title="客人订单" :visible.sync="open" width="640px">
      <el-form label-width="100px">
        <el-form-item label="订单编号"><el-input v-model="form.orderNo" /></el-form-item>
        <el-form-item label="客户">
          <el-select v-model="form.customerId" filterable><el-option v-for="row in customers" :key="row.id" :label="row.customerName" :value="row.id" /></el-select>
        </el-form-item>
        <el-form-item label="产品">
          <el-select v-model="form.productId" filterable><el-option v-for="row in products" :key="row.id" :label="row.productCode + ' ' + row.productName" :value="row.id" /></el-select>
        </el-form-item>
        <el-form-item label="希望出厂"><el-date-picker v-model="form.requestExFactory" value-format="yyyy-MM-dd" /></el-form-item>
        <el-form-item label="运输"><el-input v-model="form.transportMode" placeholder="Sea / Air" /></el-form-item>
        <el-form-item label="尺码行">
          <div v-for="(line, index) in form.lines" :key="index" class="row-actions">
            <el-input v-model="line.sizeCode" placeholder="尺码" style="width: 100px" />
            <el-input v-model="line.qty" placeholder="数量" style="width: 100px" />
            <el-input v-model="line.fabricColor" placeholder="颜色" style="width: 140px" />
          </div>
          <el-button size="mini" @click="form.lines.push({ sizeCode: '', qty: '' })">加尺码</el-button>
        </el-form-item>
      </el-form>
      <el-button slot="footer" type="primary" @click="create">保存</el-button>
    </el-dialog>
  </div>
</template>

<script>
import http from '../api'
export default {
  data() { return { keyword: '', records: [], open: false, drawer: false, current: null, customers: [], products: [], form: { lines: [{ sizeCode: '', qty: '' }] } } },
  async created() {
    this.customers = (await http.get('/master/customers', { params: { page: 1, size: 200 } })).records || []
    this.products = (await http.get('/products', { params: { page: 1, size: 100 } })).records || []
    this.load()
  },
  methods: {
    async load() {
      this.records = (await http.get('/customer-orders', { params: { keyword: this.keyword, page: 1, size: 50 } })).records || []
    },
    async openDetail(row) {
      this.current = await http.get('/customer-orders/' + row.id)
      this.drawer = true
    },
    async create() {
      const payload = { ...this.form, lines: this.form.lines.filter(line => line.sizeCode).map(line => ({ ...line, qty: Number(line.qty) })) }
      await http.post('/customer-orders', payload)
      this.open = false
      this.load()
    }
  }
}
</script>
