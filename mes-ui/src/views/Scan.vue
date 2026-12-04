<template>
  <div class="workshop">
    <h2>扫码工位</h2>
    <p>流水号是四位序号接生产单号，例如 2946NO.455。上一道扫码工序放行后，本工序才能扫。</p>
    <el-select v-model="processCode" placeholder="当前工序" style="width: 220px; margin-bottom: 12px">
      <el-option v-for="row in processes" :key="row.processCode" :label="row.processName" :value="row.processCode" />
    </el-select>
    <el-input ref="box" v-model="serialCode" placeholder="扫描或输入流水号后回车" @keyup.enter.native="scan" />
    <div v-if="result" class="scan-grid">
      <div class="card" style="background:#2a221c;color:#f6f1e8;border-color:#5c4632">
        <div style="font-family: var(--display); font-size: 40px">{{ result.serial.serialCode }}</div>
        <p>生产单 {{ result.order.productionNo }} · 尺码 {{ result.serial.sizeCode }} {{ result.serial.dropLabel }} · {{ result.serial.status }}</p>
      </div>
      <div class="card" style="background:#2a221c;color:#f6f1e8;border-color:#5c4632">
        <div v-for="row in result.measures" :key="row.partCode">{{ row.partNameCn }} {{ row.measureCm }} cm</div>
        <div v-if="!result.measures || !result.measures.length">这件还没有对应的尺码厘米数</div>
      </div>
    </div>
  </div>
</template>

<script>
import http from '../api'
export default {
  data() { return { processes: [], processCode: 'CUT', serialCode: '', result: null } },
  async created() {
    const rows = (await http.get('/master/processes', { params: { page: 1, size: 50 } })).records || []
    this.processes = rows.filter(row => row.isScanProcess === 1)
  },
  methods: {
    async scan() {
      this.result = await http.post('/scans', { serialCode: this.serialCode, processCode: this.processCode, result: 'OK' })
      this.serialCode = ''
    }
  }
}
</script>
