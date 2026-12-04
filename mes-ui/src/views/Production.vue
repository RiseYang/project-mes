<template>
  <div>
    <div class="row-actions no-print">
      <el-input v-model="keyword" placeholder="生产单 / 客人订单 / 产品" style="width: 240px" @keyup.enter.native="load" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="open = true">从客人订单开单</el-button>
    </div>
    <el-table class="no-print" :data="records" size="small" @row-click="openDetail">
      <el-table-column prop="productionNo" label="生产单" width="120" />
      <el-table-column prop="orderNo" label="客人订单" width="130" />
      <el-table-column prop="productCode" label="产品" width="120" />
      <el-table-column prop="productName" label="名称" />
      <el-table-column prop="bomName" label="BOM 快照" />
      <el-table-column prop="pieceQty" label="件数" width="80" />
      <el-table-column prop="status" label="状态" width="110" />
      <el-table-column prop="splitType" label="拆单" width="120" />
      <el-table-column prop="deliveryDate" label="交货" width="110" />
    </el-table>
    <div v-if="detail" class="sheet" style="margin-top: 16px">
      <div class="row-actions no-print">
        <el-button size="mini" @click="print">打印单据</el-button>
        <el-button size="mini" type="primary" @click="release" :disabled="detail.order.status !== 'DRAFT'">放号</el-button>
      </div>
      <h2>{{ detail.order.productionNo }}</h2>
      <p>{{ productName }} · {{ detail.order.bomName || '未挂 BOM' }} · {{ detail.order.fabricColor || '' }} · {{ detail.order.pieceQty }} 件 · {{ detail.order.status }}</p>
      <p v-if="detail.order.cutReduceNote">减裁确认：{{ detail.order.cutReduceNote }}</p>
      <h3>型号 / 落差 / 流水号 / 件数</h3>
      <el-table :data="detail.sizeLines" size="small">
        <el-table-column prop="sectionName" label="款式" />
        <el-table-column prop="specLabel" label="规格" />
        <el-table-column prop="serialFrom" label="流水起" />
        <el-table-column prop="serialTo" label="流水止" />
        <el-table-column prop="qty" label="件数" />
      </el-table>
      <div class="no-print" v-if="detail.order.status === 'DRAFT'">
        <el-input v-model="line.sizeCode" placeholder="型号 42" style="width: 100px" />
        <el-input v-model="line.dropLabel" placeholder="落差 6R" style="width: 100px" />
        <el-input v-model="line.serialFrom" placeholder="起" style="width: 80px" />
        <el-input v-model="line.serialTo" placeholder="止" style="width: 80px" />
        <el-input v-model="line.qty" placeholder="件数" style="width: 80px" />
        <el-button size="mini" @click="addLine">保存尺码行</el-button>
      </div>
      <h3>车间看的材料种类</h3>
      <el-table :data="detail.specItems" size="small">
        <el-table-column prop="section" label="部位" width="100" />
        <el-table-column prop="itemName" label="名称" />
        <el-table-column prop="itemValue" label="种类" />
      </el-table>
      <div class="no-print">
        <h3>工序负责人填区间</h3>
        <el-select v-model="range.processId" placeholder="工序" style="width: 180px">
          <el-option v-for="row in processes" :key="row.id" :label="row.processName" :value="row.id" />
        </el-select>
        <el-input v-model="range.serialFrom" placeholder="起" style="width: 90px" />
        <el-input v-model="range.serialTo" placeholder="止" style="width: 90px" />
        <el-button size="mini" @click="fill">填写</el-button>
        <el-table :data="detail.ranges" size="small">
          <el-table-column prop="processId" label="工序" />
          <el-table-column prop="serialFrom" label="起" />
          <el-table-column prop="serialTo" label="止" />
          <el-table-column label="放行"><template slot-scope="{ row }">{{ row.released ? '已放行' : '未放行' }} <el-button v-if="!row.released" type="text" @click="pass(row)">放行</el-button></template></el-table-column>
        </el-table>
        <h3>布料减裁（不新开单）</h3>
        <el-input v-model="cutNote" placeholder="给裁剪房的减裁说明" style="width: 320px" />
        <el-button size="mini" @click="cut">确认减裁</el-button>
        <h3>空运拆单 / 布料加裁</h3>
        <el-select v-model="split.splitType" style="width: 160px"><el-option label="空运拆单" value="AIR_SPLIT" /><el-option label="布料加裁" value="EXTRA_CUT" /></el-select>
        <el-input v-model="split.productionNo" placeholder="新生产单号，可空" style="width: 160px" />
        <el-button size="mini" @click="doSplit">新开一张生产单</el-button>
      </div>
    </div>
    <el-dialog title="开生产单" :visible.sync="open" width="480px" class="no-print">
      <el-select v-model="create.customerOrderId" filterable placeholder="客人订单" style="width: 100%">
        <el-option v-for="row in orders" :key="row.id" :label="row.orderNo + ' ' + row.productCode" :value="row.id" />
      </el-select>
      <el-input v-model="create.productionNo" placeholder="生产单号，如 NO.455，留空则自动编号" style="margin-top: 8px" />
      <el-button slot="footer" type="primary" @click="make">开单</el-button>
    </el-dialog>
  </div>
</template>

<script>
import http from '../api'
export default {
  data() { return { keyword: '', records: [], orders: [], processes: [], detail: null, open: false, create: {}, line: {}, range: {}, cutNote: '', split: { splitType: 'AIR_SPLIT' } } },
  computed: {
    productName() { return this.detail && this.detail.product ? this.detail.product.productName : '' }
  },
  async created() {
    this.orders = (await http.get('/customer-orders', { params: { page: 1, size: 50 } })).records || []
    this.processes = (await http.get('/master/processes', { params: { page: 1, size: 50 } })).records || []
    this.load()
  },
  methods: {
    async load() { this.records = (await http.get('/production-orders', { params: { keyword: this.keyword, page: 1, size: 50 } })).records || [] },
    async openDetail(row) { this.detail = await http.get('/production-orders/' + row.id) },
    async make() {
      const saved = await http.post('/production-orders', this.create)
      this.open = false
      await this.load()
      this.detail = await http.get('/production-orders/' + saved.id)
    },
    async addLine() {
      const line = { sizeCode: this.line.sizeCode, dropLabel: this.line.dropLabel, serialFrom: Number(this.line.serialFrom), serialTo: Number(this.line.serialTo), qty: Number(this.line.qty) }
      this.detail = await http.put('/production-orders/' + this.detail.order.id + '/size-lines', [...this.detail.sizeLines.map(row => ({ sectionName: row.sectionName, sizeCode: row.sizeCode, dropLabel: row.dropLabel, serialFrom: row.serialFrom, serialTo: row.serialTo, qty: row.qty })), line])
      this.line = {}
    },
    async release() { this.detail = await http.post('/production-orders/' + this.detail.order.id + '/release'); this.$message.success('流水号已生成') },
    async fill() {
      await http.post('/production-orders/' + this.detail.order.id + '/ranges', { processId: this.range.processId, serialFrom: Number(this.range.serialFrom), serialTo: Number(this.range.serialTo) })
      this.detail = await http.get('/production-orders/' + this.detail.order.id)
    },
    async pass(row) {
      await http.post('/serial-ranges/' + row.id + '/release')
      this.detail = await http.get('/production-orders/' + this.detail.order.id)
    },
    async cut() {
      await http.post('/production-orders/' + this.detail.order.id + '/cut-reduce', { note: this.cutNote })
      this.detail = await http.get('/production-orders/' + this.detail.order.id)
    },
    async doSplit() {
      const line = this.detail.sizeLines[0]
      if (!line) return this.$message.error('原单还没有尺码行，请在新单说明里先有一行可复制的区间')
      await http.post('/production-orders/' + this.detail.order.id + '/split', { ...this.split, sizeLines: [{ sizeCode: line.sizeCode, dropLabel: line.dropLabel, serialFrom: line.serialFrom, serialTo: line.serialTo, qty: line.qty }] })
      this.$message.success('已新开生产单')
      this.load()
    },
    print() { window.print() }
  }
}
</script>
