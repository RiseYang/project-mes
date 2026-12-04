<template>
  <div>
    <div class="card">
      <h3>成品质检</h3>
      <el-form inline>
        <el-select v-model="form.productionOrderId" filterable placeholder="生产单" style="width: 180px">
          <el-option v-for="row in productions" :key="row.id" :label="row.productionNo" :value="row.id" />
        </el-select>
        <el-select v-model="form.qcType" placeholder="类型" style="width: 160px">
          <el-option label="产线中检" value="INLINE_MID" />
          <el-option label="产线尾检" value="INLINE_END" />
          <el-option label="成品初检" value="FG_FIRST" />
          <el-option label="成品尾检" value="FG_END" />
          <el-option label="成品总检" value="FG_FINAL" />
        </el-select>
        <el-input v-model="form.serialCode" placeholder="扫描流水号，带出尺码" style="width: 200px" />
        <el-input v-model="form.qty" placeholder="数量" style="width: 90px" />
        <el-select v-model="form.qcResult" style="width: 110px">
          <el-option label="通过" value="PASS" /><el-option label="不合格" value="FAIL" /><el-option label="部分" value="PARTIAL" />
        </el-select>
        <el-select v-model="form.defectOptionId" clearable placeholder="问题" style="width: 140px">
          <el-option v-for="row in defects" :key="row.id" :label="row.optionText" :value="row.id" />
        </el-select>
        <el-button type="primary" @click="inspect">提交</el-button>
      </el-form>
      <div v-if="measures.length">初检尺码：<span v-for="row in measures" :key="row.partCode">{{ row.partNameCn }} {{ row.measureCm }}　</span></div>
    </div>
    <el-table :data="reworks" size="small">
      <el-table-column prop="reworkNo" label="返工编号" />
      <el-table-column prop="problemDesc" label="问题" />
      <el-table-column prop="problemTeam" label="团队" />
      <el-table-column prop="status" label="状态" />
    </el-table>
  </div>
</template>

<script>
import http from '../api'
export default {
  data() { return { productions: [], defects: [], reworks: [], measures: [], form: { qcType: 'FG_FIRST', qcResult: 'PASS', qty: 1 } } },
  async created() {
    this.productions = (await http.get('/production-orders', { params: { page: 1, size: 50 } })).records || []
    this.defects = (await http.get('/master/defects', { params: { page: 1, size: 50 } })).records || []
    this.reworks = await http.get('/reworks')
  },
  methods: {
    async inspect() {
      const data = await http.post('/qc', { ...this.form, qty: Number(this.form.qty) })
      this.measures = data.measures || []
      this.reworks = await http.get('/reworks')
      this.$message.success(data.rework ? '已开返工' : '质检已记录')
    }
  }
}
</script>
