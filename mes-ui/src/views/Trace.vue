<template>
  <div>
    <div class="row-actions">
      <el-input v-model="serialCode" placeholder="2946NO.455" style="width: 280px" @keyup.enter.native="load" />
      <el-button type="primary" @click="load">追溯</el-button>
    </div>
    <div v-if="data" class="card">
      <h3>{{ data.serial.serialCode }}</h3>
      <p>生产单 {{ data.order.productionNo }} · 客人订单 {{ data.order.customerOrderId }} · 当前状态 {{ data.serial.status }}</p>
      <el-table :data="data.scans" size="small">
        <el-table-column prop="processName" label="工序" />
        <el-table-column prop="empName" label="责任人" />
        <el-table-column label="结果"><template slot-scope="{ row }">{{ row.scan.scanResult }}</template></el-table-column>
        <el-table-column label="时间"><template slot-scope="{ row }">{{ row.scan.scannedAt }}</template></el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
import http from '../api'
export default {
  data() { return { serialCode: '', data: null } },
  methods: {
    async load() { this.data = await http.get('/serials/trace', { params: { serialCode: this.serialCode } }) }
  }
}
</script>
