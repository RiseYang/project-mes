<template>
  <div>
    <p class="hint">发布前要过齐套、面料、采购/工艺/生产三方确认。裁剪差异默认允许 3%。未质检、返工未完、发货超量会被拦住。</p>
    <div class="card">
      <el-select v-model="productionId" filterable placeholder="生产单" style="width: 220px" @change="loadTrace">
        <el-option v-for="row in productions" :key="row.id" :label="row.productionNo + ' ' + row.status" :value="row.id" />
      </el-select>
      <div class="row-actions" style="margin-top: 12px">
        <el-button @click="fabric">面料交期检查</el-button>
        <el-button @click="confirm('PURCHASE')">采购确认</el-button>
        <el-button @click="confirm('PROCESS')">工艺确认</el-button>
        <el-button @click="confirm('PRODUCTION')">生产确认</el-button>
        <el-button @click="purchase">辅料缺口</el-button>
        <el-button type="primary" @click="schedule">排产日期</el-button>
      </div>
    </div>
    <div class="card">
      <h3>裁剪、水洗唛、RFID</h3>
      <el-input v-model="sizeCode" placeholder="尺码" style="width: 80px" />
      <el-input v-model="orderQty" placeholder="订单件数" style="width: 110px" />
      <el-button @click="startCut">开始裁剪</el-button>
      <el-input v-model="actualQty" placeholder="实裁" style="width: 90px" />
      <el-input v-model="rack" placeholder="裁片架" style="width: 100px" />
      <el-button @click="finishCut">完成裁剪</el-button>
      <el-button @click="printLabel">打印水洗唛</el-button>
      <el-input v-model="tag" placeholder="RFID" style="width: 140px" />
      <el-input v-model="serialCode" placeholder="流水号" style="width: 160px" />
      <el-button @click="bind">绑定</el-button>
    </div>
    <div class="card">
      <h3>入库与发货</h3>
      <el-input v-model="fgQty" placeholder="入库数量" style="width: 110px" />
      <el-button @click="inbound">成品入库</el-button>
      <el-button @click="ship">发货</el-button>
    </div>
    <div class="card" v-if="trace">
      <h3>追溯</h3>
      <p>客人订单 {{ trace.customerOrder && trace.customerOrder.orderNo }} · 状态 {{ label(trace.customerOrder && trace.customerOrder.flowStatus) }}</p>
      <p>生产单 {{ trace.production && trace.production.productionNo }} · {{ label(trace.production && trace.production.flowStatus) }} · 面料到位 {{ trace.production && trace.production.fabricReady ? '是' : '否' }}</p>
      <p>RFID {{ (trace.rfid || []).length }} · 质检 {{ (trace.qc || []).length }} · 返工 {{ (trace.rework || []).length }} · 异常 {{ (trace.exceptions || []).length }}</p>
    </div>
    <el-table :data="exceptions" size="small">
      <el-table-column prop="exNo" label="异常号" width="180" />
      <el-table-column prop="exType" label="类型" width="140" />
      <el-table-column prop="dutyRole" label="责任岗位" width="100" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="status" label="状态" width="90" />
    </el-table>
  </div>
</template>

<script>
import http from '../api'
export default {
  data() {
    return { productions: [], productionId: null, sizeCode: '42', orderQty: 2, actualQty: 2, rack: 'A-01', tag: '', serialCode: '', fgQty: 2, cutId: null, trace: null, exceptions: [] }
  },
  async created() {
    this.productions = (await http.get('/production-orders', { params: { page: 1, size: 50 } })).records || []
    this.exceptions = await http.get('/flow/exceptions')
  },
  methods: {
    label(code) {
      return ({ DRAFT: '草稿', CONFIRMED: '已确认', PLANNING: '生产计划中', RELEASED: '已发布', IN_PRODUCTION: '生产中', QC: '质检中', REWORK: '返工中', WAIT_IN: '待入库', STOCKED: '已入库', WAIT_SHIP: '待发货', SHIPPED: '已发货', CLOSED: '已关闭', CANCELLED: '已取消' })[code] || code || ''
    },
    async fabric() { const data = await http.post('/flow/production/' + this.productionId + '/fabric-check'); this.$message[data.ready ? 'success' : 'warning'](data.ready ? '面料满足交期' : '已生成面料异常'); this.loadTrace() },
    async confirm(role) { await http.post('/flow/production/' + this.productionId + '/confirm', { role }); this.$message.success('已确认') },
    async purchase() { const rows = await http.get('/flow/production/' + this.productionId + '/purchase-need'); this.$alert(rows.length ? rows.map(row => row.materialName + ' 采购 ' + row.buyQty).join('；') : '辅料库存够用') },
    async schedule() { const data = await http.post('/flow/production/' + this.productionId + '/schedule'); this.$message.success('排产 ' + data.productionDate + ' 至 ' + data.planEnd) },
    async startCut() { const task = await http.post('/flow/cut/start', { productionOrderId: this.productionId, sizeCode: this.sizeCode, orderQty: Number(this.orderQty) }); this.cutId = task.id; this.$message.success('排料图 ' + task.markerName) },
    async finishCut() { const data = await http.post('/flow/cut/' + this.cutId + '/finish', { actualQty: Number(this.actualQty), rackCode: this.rack }); this.$message[data.accepted ? 'success' : 'warning'](data.accepted ? '裁剪数量已回写' : '超出允许范围，已通知订单') },
    async printLabel() { const row = await http.post('/flow/wash-print', { productionOrderId: this.productionId, version: 'V1' }); this.$message.success('打印 ' + row.qty + ' 张，版本 ' + row.printVersion) },
    async bind() { await http.post('/flow/rfid', { tagCode: this.tag, serialCode: this.serialCode }); this.$message.success('已绑定'); this.loadTrace() },
    async inbound() { await http.post('/flow/fg-in', { productionOrderId: this.productionId, warehouseId: 3, location: 'FG-01', qty: Number(this.fgQty) }); this.$message.success('已入库'); this.loadTrace() },
    async ship() { await http.post('/flow/ship', { productionOrderId: this.productionId, qty: Number(this.fgQty) }); this.$message.success('已发货'); this.loadTrace() },
    async loadTrace() { if (this.productionId) { const row = this.productions.find(item => item.id === this.productionId); this.trace = await http.get('/flow/trace', { params: { productionNo: row.productionNo } }); this.exceptions = await http.get('/flow/exceptions') } }
  }
}
</script>
