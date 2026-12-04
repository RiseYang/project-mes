<template>
  <div>
    <div class="metrics">
      <div class="card metric"><div class="num bad">{{ board.overdueCount || 0 }}</div><div>超交货日未完工</div></div>
      <div class="card metric"><div class="num">{{ board.openOrders || 0 }}</div><div>未结生产单</div></div>
      <div class="card metric"><div class="num">{{ (board.lowStock || []).length }}</div><div>低于预警的辅料</div></div>
      <div class="card metric"><div class="num">{{ (board.recentScans || []).length }}</div><div>最近扫码</div></div>
    </div>
    <div class="card">
      <h3>超期生产单</h3>
      <el-table :data="board.overdue || []" size="small">
        <el-table-column prop="productionNo" label="生产单" width="120" />
        <el-table-column prop="customerOrderNo" label="客人订单" width="120" />
        <el-table-column prop="customerName" label="客户" />
        <el-table-column prop="productCode" label="产品" width="120" />
        <el-table-column prop="deliveryDate" label="交货日" width="120" />
        <el-table-column prop="status" label="状态" width="110" />
        <el-table-column prop="overdueDays" label="超期天数" width="100" />
        <el-table-column prop="ownerName" label="负责人" width="120" />
      </el-table>
    </div>
    <div class="card">
      <h3>库存预警</h3>
      <p class="hint">空白水洗唛只在这里预警，不进入成品 BOM。</p>
      <el-table :data="board.lowStock || []" size="small">
        <el-table-column prop="accessoryCode" label="辅料编号" />
        <el-table-column prop="accessoryName" label="名称" />
        <el-table-column prop="qty" label="库存" />
        <el-table-column prop="alertQty" label="预警线" />
        <el-table-column label="空白水洗唛">
          <template slot-scope="{ row }">{{ row.blankWashLabel ? '是' : '' }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
import http from '../api'
export default {
  data() { return { board: {} } },
  async created() { this.board = await http.get('/board') }
}
</script>
