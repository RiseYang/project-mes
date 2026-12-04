<template>
  <div>
    <p class="hint">工序单价目前是 0，由管理员在这里维护。压衬、装线钉、画样板同属一组，工价记在其中一道上。</p>
    <el-table :data="processes" size="small">
      <el-table-column prop="processCode" label="编号" width="120" />
      <el-table-column prop="processName" label="工序" />
      <el-table-column prop="sectionName" label="工段" width="120" />
      <el-table-column label="单价">
        <template slot-scope="{ row }"><el-input v-model="row.unitPrice" size="mini" /></template>
      </el-table-column>
      <el-table-column label=""><template slot-scope="{ row }"><el-button type="text" @click="save(row)">保存</el-button></template></el-table-column>
    </el-table>
    <div class="card">
      <h3>奖励试算</h3>
      <el-form inline>
        <el-input v-model="preview.monthlyQty" placeholder="月产量" style="width: 120px" />
        <el-input v-model="preview.leaveDays" placeholder="请假天数" style="width: 120px" />
        <el-checkbox v-model="preview.absence">旷工</el-checkbox>
        <el-checkbox v-model="preview.mistake">出错</el-checkbox>
        <el-button type="primary" @click="calc">计算</el-button>
      </el-form>
      <p v-if="score">管理奖励 {{ score.manage }} 分，产量奖励 {{ score.output }} 分</p>
    </div>
    <div class="card">
      <h3>计件</h3>
      <el-select v-model="empId" placeholder="员工" style="width: 200px">
        <el-option v-for="row in employees" :key="row.id" :label="row.empName" :value="row.id" />
      </el-select>
      <el-button @click="wage">查看本月</el-button>
      <p v-if="piece">金额 {{ piece.wage }}</p>
      <el-table v-if="piece" :data="piece.rows" size="small">
        <el-table-column prop="processName" label="工序" />
        <el-table-column prop="qty" label="件数" />
        <el-table-column prop="unitPrice" label="单价" />
        <el-table-column prop="amount" label="金额" />
      </el-table>
    </div>
  </div>
</template>

<script>
import http from '../api'
export default {
  data() { return { processes: [], employees: [], preview: { monthlyQty: 11000, leaveDays: 0 }, score: null, empId: null, piece: null } },
  async created() {
    this.processes = (await http.get('/master/processes', { params: { page: 1, size: 50 } })).records || []
    this.employees = (await http.get('/master/employees', { params: { page: 1, size: 50 } })).records || []
  },
  methods: {
    async save(row) {
      await http.put('/master/processes/' + row.id, { ...row, unitPrice: Number(row.unitPrice) })
      this.$message.success('单价已保存')
    },
    async calc() {
      this.score = await http.post('/rewards/preview', { monthlyQty: Number(this.preview.monthlyQty), leaveDays: Number(this.preview.leaveDays), absence: this.preview.absence, mistake: this.preview.mistake })
    },
    async wage() { this.piece = await http.get('/rewards/piece', { params: { empId: this.empId } }) }
  }
}
</script>
