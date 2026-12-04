<template>
  <div>
    <el-tabs v-model="tab">
      <el-tab-pane label="手册结余" name="balance">
        <el-table :data="balance" size="small">
          <el-table-column prop="handbookNo" label="手册号" />
          <el-table-column prop="fabricCode" label="面料号" />
          <el-table-column prop="fabricName" label="面料" />
          <el-table-column prop="qtyIn" label="入库" />
          <el-table-column prop="qtyExported" label="已报关" />
          <el-table-column prop="qtyLeft" label="结余" />
          <el-table-column prop="unit" label="单位" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="手册入库" name="in">
        <el-form label-width="90px" style="max-width: 520px">
          <el-form-item label="手册号"><el-input v-model="book.handbookNo" /></el-form-item>
          <el-form-item label="面料号"><el-input v-model="book.fabricCode" /></el-form-item>
          <el-form-item label="米数"><el-input v-model="book.qty" /></el-form-item>
          <el-button type="primary" @click="receive">按手册入库</el-button>
        </el-form>
      </el-tab-pane>
      <el-tab-pane label="出口报关" name="export">
        <p class="hint">按客人订单扣手册米数，不新开生产单。结余看左边的视图。</p>
        <el-form label-width="90px" style="max-width: 520px">
          <el-form-item label="手册号"><el-input v-model="exp.handbookNo" /></el-form-item>
          <el-form-item label="面料号"><el-input v-model="exp.fabricCode" /></el-form-item>
          <el-form-item label="扣减米数"><el-input v-model="exp.qty" /></el-form-item>
          <el-button type="primary" @click="deduct">扣减</el-button>
        </el-form>
      </el-tab-pane>
      <el-tab-pane label="发料" name="out">
        <p class="hint">布料类辅料由裁剪房发。拉链、线和纽扣按 BOM 从辅料仓领。面料走面料出库。</p>
        <el-form inline>
          <el-select v-model="issue.productionOrderId" filterable placeholder="生产单" style="width: 200px">
            <el-option v-for="row in productions" :key="row.id" :label="row.productionNo" :value="row.id" />
          </el-select>
          <el-select v-model="issue.warehouseId" placeholder="仓库" style="width: 180px">
            <el-option v-for="row in warehouses" :key="row.id" :label="row.whName" :value="row.id" />
          </el-select>
          <el-select v-model="issue.issueRoute" style="width: 180px">
            <el-option label="辅料仓领料" value="ACCESSORY_WH" />
            <el-option label="裁剪房发料" value="CUTTING_ROOM" />
            <el-option label="面料出库" value="FABRIC" />
          </el-select>
          <el-button type="primary" @click="fromBom">按 BOM 发料</el-button>
        </el-form>
      </el-tab-pane>
      <el-tab-pane label="库存" name="stock">
        <el-table :data="inventory" size="small">
          <el-table-column prop="stockCode" label="库存编号" />
          <el-table-column prop="materialName" label="物料" />
          <el-table-column prop="qty" label="数量" />
          <el-table-column prop="unit" label="单位" />
          <el-table-column prop="location" label="位置" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import http from '../api'
export default {
  data() { return { tab: 'balance', balance: [], inventory: [], productions: [], warehouses: [], book: {}, exp: {}, issue: { issueRoute: 'ACCESSORY_WH' } } },
  async created() {
    this.warehouses = (await http.get('/master/warehouses', { params: { page: 1, size: 20 } })).records || []
    this.productions = (await http.get('/production-orders', { params: { page: 1, size: 50 } })).records || []
    this.reload()
  },
  methods: {
    async reload() {
      this.balance = await http.get('/handbooks/balance')
      this.inventory = await http.get('/inventory')
    },
    async receive() {
      await http.post('/handbooks', { handbookNo: this.book.handbookNo, lines: [{ fabricCode: this.book.fabricCode, qty: Number(this.book.qty) }] })
      this.$message.success('已按手册入库')
      this.reload()
    },
    async deduct() {
      await http.post('/handbooks/export', { ...this.exp, qty: Number(this.exp.qty) })
      this.$message.success('已扣减手册米数')
      this.reload()
    },
    async fromBom() {
      await http.post('/stock-out/from-bom', this.issue)
      this.$message.success('已发料')
      this.reload()
    }
  }
}
</script>
